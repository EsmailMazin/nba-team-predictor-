// Type your PredictionController class here

package com.nba.predictor.controller;

import com.nba.predictor.dto.PredictionRequest;
import com.nba.predictor.dto.PredictionResponse;
import com.nba.predictor.entity.GamePrediction;
import com.nba.predictor.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController

@RequestMapping("/api/prediction")

@CrossOrigin(origins = "*")
public class PredictionController {
    @Autowired
    private PredictionService predictionService;

    @PostMapping("/predict")
    public ResponseEntity<PredictionResponse> predictGame(@RequestBody PredictionRequest request) {
     try {
        PredictionResponse response = predictionService.predictGame(request);
        return ResponseEntity.ok(response);
     } catch (Exception e) {
        return ResponseEntity.badRequest().build();
     }
    }
    @GetMapping("/all")
    public ResponseEntity<List<GamePrediction>> getAllPredictions() {
        List<GamePrediction> predictions = predictionService.getAllPredictions();
        return ResponseEntity.ok(predictions);
    }
    
    @GetMapping("/teams/{homeTeam}/{awayTeam}")
    public ResponseEntity<List<GamePrediction>> getPredictionsByTeams(@PathVariable String homeTeam, @PathVariable String awayTeam) {
        List<GamePrediction> predictions = predictionService.getPredictionsByTeams(homeTeam, awayTeam);
        return ResponseEntity.ok(predictions);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        
        return ResponseEntity.ok("NBA Predictor API is running!");
    }
}
