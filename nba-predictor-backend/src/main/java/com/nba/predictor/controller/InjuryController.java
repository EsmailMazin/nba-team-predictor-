package com.nba.predictor.controller;

import com.nba.predictor.dto.InjuryImpact;
import com.nba.predictor.dto.PlayerInjuryDto;
import com.nba.predictor.entity.PlayerInjury;
import com.nba.predictor.service.InjuryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/injuries")
@CrossOrigin(origins = "*")
public class InjuryController {
    
    @Autowired
    private InjuryService injuryService;
    
    @GetMapping("/team/{team}")
    public ResponseEntity<List<PlayerInjury>> getInjuriesByTeam(@PathVariable String team) {
        List<PlayerInjury> injuries = injuryService.getActiveInjuriesForTeam(team);
        return ResponseEntity.ok(injuries);
    }
    
    @GetMapping("/recent")
    public ResponseEntity<List<PlayerInjury>> getRecentInjuries() {
        List<PlayerInjury> injuries = injuryService.getRecentInjuries();
        return ResponseEntity.ok(injuries);
    }
    
    @PostMapping("/add")
    public ResponseEntity<String> addInjury(@RequestBody PlayerInjury injury) {
        try {
            injuryService.addInjury(injury);
            return ResponseEntity.ok("Injury added successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error adding injury: " + e.getMessage());
        }
    }
    
    @PutMapping("/{injuryId}/status")
    public ResponseEntity<String> updateInjuryStatus(@PathVariable Long injuryId, 
                                                   @RequestParam Boolean isActive) {
        try {
            injuryService.updateInjuryStatus(injuryId, isActive);
            return ResponseEntity.ok("Injury status updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating injury status: " + e.getMessage());
        }
    }
    
    @GetMapping("/impact/{homeTeam}/{awayTeam}")
    public ResponseEntity<InjuryImpact> calculateInjuryImpact(@PathVariable String homeTeam, 
                                                            @PathVariable String awayTeam) {
        // This would typically be called with original prediction data
        // For now, we'll use default values
        InjuryImpact impact = injuryService.calculateInjuryImpact(homeTeam, awayTeam, homeTeam, 0.7);
        return ResponseEntity.ok(impact);
    }
}
