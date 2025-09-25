package com.nba.predictor.config;

import com.nba.predictor.entity.PlayerInjury;
import com.nba.predictor.repository.PlayerInjuryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class InjuryDataSeeder implements CommandLineRunner {
    
    @Autowired
    private PlayerInjuryRepository injuryRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Only seed if no injuries exist
        if (injuryRepository.count() == 0) {
            seedInjuryData();
        }
    }
    
    private void seedInjuryData() {
        LocalDateTime now = LocalDateTime.now();
        
        // Sample injuries for different teams
        injuryRepository.save(new PlayerInjury(
            "player001", "LeBron James", "LAL", "Ankle Sprain", 
            PlayerInjury.InjurySeverity.PROBABLE, "Minor ankle sprain, expected to play", 
            now.minusHours(2), 0.3
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player002", "Stephen Curry", "GSW", "Knee Soreness", 
            PlayerInjury.InjurySeverity.QUESTIONABLE, "Knee soreness, game-time decision", 
            now.minusHours(1), 0.5
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player003", "Kevin Durant", "BKN", "Hamstring Strain", 
            PlayerInjury.InjurySeverity.DOUBTFUL, "Hamstring strain, unlikely to play", 
            now.minusMinutes(30), 0.7
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player004", "Giannis Antetokounmpo", "MIL", "Back Spasms", 
            PlayerInjury.InjurySeverity.OUT, "Back spasms, will not play", 
            now.minusMinutes(15), 0.9
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player005", "Luka Doncic", "DAL", "Ankle Injury", 
            PlayerInjury.InjurySeverity.OUT, "Ankle injury, out indefinitely", 
            now.minusDays(1), 0.8
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player006", "Jayson Tatum", "BOS", "Wrist Soreness", 
            PlayerInjury.InjurySeverity.PROBABLE, "Minor wrist soreness", 
            now.minusHours(3), 0.2
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player007", "Joel Embiid", "PHI", "Knee Soreness", 
            PlayerInjury.InjurySeverity.QUESTIONABLE, "Knee soreness, monitoring", 
            now.minusHours(4), 0.4
        ));
        
        injuryRepository.save(new PlayerInjury(
            "player008", "Nikola Jokic", "DEN", "Rest", 
            PlayerInjury.InjurySeverity.PROBABLE, "Rest day, expected to play", 
            now.minusHours(6), 0.1
        ));
        
        System.out.println("Sample injury data seeded successfully!");
    }
}
