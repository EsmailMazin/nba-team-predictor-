package com.nba.predictor.service;

import com.nba.predictor.dto.PredictionRequest;
import com.nba.predictor.dto.PredictionResponse;
import com.nba.predictor.dto.InjuryImpact;
import com.nba.predictor.entity.GamePrediction;
import com.nba.predictor.repository.GamePredictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PredictionService {
    
    @Autowired
    private GamePredictionRepository predictionRepository;
    
    @Autowired
    private InjuryService injuryService;
    
    public PredictionResponse predictGame(PredictionRequest request) {
        try {
            ProcessBuilder pb = new ProcessBuilder("python3", "ultra_accurate_predictor.py", 
                                                 request.getHomeTeam(), request.getAwayTeam());
            pb.directory(new java.io.File("."));
            Process process = pb.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            Map<String, Double> individualPredictions = new HashMap<>();
            String predictedWinner = "";
            Double confidence = 0.0;
            Double homeWinProbability = 0.0;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("Prediction:")) {
                    String[] parts = line.split("to win");
                    if (parts.length > 0) {
                        predictedWinner = parts[0].replace("Prediction:", "").trim();
                    }
                } else if (line.contains("confidence")) {
                    String confidenceStr = line.substring(line.indexOf("(") + 1, line.indexOf("%"));
                    confidence = Double.parseDouble(confidenceStr) / 100.0;
                }
            }
            
            process.waitFor();
            
            // Calculate injury impact
            InjuryImpact injuryImpact = injuryService.calculateInjuryImpact(
                request.getHomeTeam(), 
                request.getAwayTeam(), 
                predictedWinner, 
                confidence
            );
            
            // Adjust prediction based on injuries
            String finalWinner = predictedWinner;
            Double finalConfidence = confidence;
            
            if (injuryImpact.getPredictionAdjustment().getWinnerChanged()) {
                finalWinner = finalWinner.equals(request.getHomeTeam()) ? request.getAwayTeam() : request.getHomeTeam();
            }
            
            // Parse adjusted confidence
            String adjustedConfStr = injuryImpact.getPredictionAdjustment().getAdjustedConfidence().replace("%", "");
            finalConfidence = Double.parseDouble(adjustedConfStr) / 100.0;
            
            PredictionResponse response = new PredictionResponse(
                request.getHomeTeam(),
                request.getAwayTeam(),
                finalWinner,
                String.format("%.1f%%", finalConfidence * 100),
                homeWinProbability,
                individualPredictions,
                injuryImpact,
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );
            
            GamePrediction prediction = new GamePrediction(
                request.getHomeTeam(),
                request.getAwayTeam(),
                finalWinner,
                finalConfidence,
                homeWinProbability,
                request.getGameDate()
            );
            predictionRepository.save(prediction);
            
            return response;
            
        } catch (Exception e) {
            throw new RuntimeException("Error making prediction: " + e.getMessage());
        }
    }
    
    public List<GamePrediction> getAllPredictions() {
        return predictionRepository.findAll();
    }
    
    public List<GamePrediction> getPredictionsByTeams(String homeTeam, String awayTeam) {
        return predictionRepository.findByHomeTeamAndAwayTeam(homeTeam, awayTeam);
    }
}