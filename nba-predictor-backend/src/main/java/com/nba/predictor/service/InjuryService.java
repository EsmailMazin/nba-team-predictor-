package com.nba.predictor.service;

import com.nba.predictor.dto.InjuryImpact;
import com.nba.predictor.dto.PlayerInjuryDto;
import com.nba.predictor.entity.PlayerInjury;
import com.nba.predictor.repository.PlayerInjuryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InjuryService {
    
    @Autowired
    private PlayerInjuryRepository injuryRepository;
    
    public InjuryImpact calculateInjuryImpact(String homeTeam, String awayTeam, 
                                            String originalWinner, Double originalConfidence) {
        // Get active injuries for both teams
        List<PlayerInjury> homeInjuries = injuryRepository.findActiveInjuriesByTeam(homeTeam);
        List<PlayerInjury> awayInjuries = injuryRepository.findActiveInjuriesByTeam(awayTeam);
        
        // Calculate impact scores for each team
        Double homeTeamImpact = calculateTeamImpact(homeInjuries);
        Double awayTeamImpact = calculateTeamImpact(awayInjuries);
        
        // Adjust prediction based on injury impact
        String adjustedWinner = originalWinner;
        Double adjustedConfidence = originalConfidence;
        Boolean winnerChanged = false;
        
        // If home team has significantly more injuries, favor away team
        if (homeTeamImpact > awayTeamImpact + 0.2) {
            if (originalWinner.equals(homeTeam)) {
                adjustedWinner = awayTeam;
                winnerChanged = true;
                adjustedConfidence = Math.max(0.1, originalConfidence - 0.2);
            }
        }
        // If away team has significantly more injuries, favor home team
        else if (awayTeamImpact > homeTeamImpact + 0.2) {
            if (originalWinner.equals(awayTeam)) {
                adjustedWinner = homeTeam;
                winnerChanged = true;
                adjustedConfidence = Math.max(0.1, originalConfidence - 0.2);
            }
        }
        // If injuries are roughly equal, reduce confidence
        else if (homeTeamImpact > 0.1 || awayTeamImpact > 0.1) {
            adjustedConfidence = Math.max(0.1, originalConfidence - 0.1);
        }
        
        // Create prediction adjustment
        InjuryImpact.PredictionAdjustment adjustment = new InjuryImpact.PredictionAdjustment(
            String.format("%.1f%%", originalConfidence * 100),
            String.format("%.1f%%", adjustedConfidence * 100),
            String.format("%+.1f%%", (adjustedConfidence - originalConfidence) * 100),
            winnerChanged
        );
        
        // Convert entities to DTOs
        List<PlayerInjuryDto> homeInjuryDtos = convertToDtos(homeInjuries);
        List<PlayerInjuryDto> awayInjuryDtos = convertToDtos(awayInjuries);
        
        return new InjuryImpact(homeInjuryDtos, awayInjuryDtos, homeTeamImpact, awayTeamImpact, adjustment);
    }
    
    private Double calculateTeamImpact(List<PlayerInjury> injuries) {
        if (injuries.isEmpty()) {
            return 0.0;
        }
        
        Double totalImpact = 0.0;
        int count = 0;
        
        for (PlayerInjury injury : injuries) {
            Double impact = injury.getEstimatedImpact();
            if (impact != null) {
                // Weight by severity
                switch (injury.getInjurySeverity()) {
                    case OUT:
                        totalImpact += impact * 1.0;
                        break;
                    case DOUBTFUL:
                        totalImpact += impact * 0.7;
                        break;
                    case QUESTIONABLE:
                        totalImpact += impact * 0.4;
                        break;
                    case PROBABLE:
                        totalImpact += impact * 0.1;
                        break;
                }
                count++;
            }
        }
        
        return count > 0 ? Math.min(1.0, totalImpact / count * injuries.size() / 10.0) : 0.0;
    }
    
    private List<PlayerInjuryDto> convertToDtos(List<PlayerInjury> injuries) {
        return injuries.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private PlayerInjuryDto convertToDto(PlayerInjury injury) {
        return new PlayerInjuryDto(
            injury.getPlayerId(),
            injury.getPlayerName(),
            injury.getTeam(),
            injury.getInjuryType(),
            injury.getInjurySeverity().toString(),
            injury.getInjuryDescription(),
            injury.getReportedTime().toString(),
            injury.getEstimatedImpact()
        );
    }
    
    public List<PlayerInjury> getActiveInjuriesForTeam(String team) {
        return injuryRepository.findActiveInjuriesByTeam(team);
    }
    
    public List<PlayerInjury> getRecentInjuries() {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        return injuryRepository.findRecentInjuries(since);
    }
    
    public void addInjury(PlayerInjury injury) {
        injuryRepository.save(injury);
    }
    
    public void updateInjuryStatus(Long injuryId, Boolean isActive) {
        PlayerInjury injury = injuryRepository.findById(injuryId).orElse(null);
        if (injury != null) {
            injury.setIsActive(isActive);
            injuryRepository.save(injury);
        }
    }
}
