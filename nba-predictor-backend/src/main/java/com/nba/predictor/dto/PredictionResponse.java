// Type your PredictionResponse DTO class here

package com.nba.predictor.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class PredictionResponse {

    private String homeTeam;
    private String awayTeam;
    private String predictedWinner;
    private String confidence;
    private Double homeWinProbability;
    private Map<String, Double> individualPredictions;
    private InjuryImpact injuryImpact;
    private String lastUpdated;

    public PredictionResponse() {}

    public PredictionResponse(String homeTeam, String awayTeam, String predictedWinner, Double confidence, 
                            Double homeWinProbability, Map<String, Double> individualPredictions) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.predictedWinner = predictedWinner;
        this.confidence = String.format("%.1f%%", confidence * 100);
        this.homeWinProbability = homeWinProbability;
        this.individualPredictions = individualPredictions;
        this.lastUpdated = LocalDateTime.now().toString();
    }

    public PredictionResponse(String homeTeam, String awayTeam, String predictedWinner, String confidence,
                            Double homeWinProbability, Map<String, Double> individualPredictions,
                            InjuryImpact injuryImpact, String lastUpdated) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.predictedWinner = predictedWinner;
        this.confidence = confidence;
        this.homeWinProbability = homeWinProbability;
        this.individualPredictions = individualPredictions;
        this.injuryImpact = injuryImpact;
        this.lastUpdated = lastUpdated;
    }

    public String getHomeTeam() { return homeTeam; }

    public void setHomeTeam(String homeTeam) { this.homeTeam = homeTeam; }

    public String getAwayTeam() { return awayTeam; }

    public void setAwayTeam(String awayTeam) { this.awayTeam = awayTeam; }

    public String getPredictedWinner() { return predictedWinner; }

    public void setPredictedWinner(String predictedWinner) { this.predictedWinner = predictedWinner; }

    public String getConfidence() { return confidence; }

    public void setConfidence(String confidence) { this.confidence = confidence; }

    public Double getHomeWinProbability() { return homeWinProbability; }

    public void setHomeWinProbability(Double homeWinProbability) { this.homeWinProbability = homeWinProbability; }
    
    public Map<String, Double> getIndividualPredictions() { return individualPredictions; }

    public void setIndividualPredictions(Map<String, Double> individualPredictions) { this.individualPredictions = individualPredictions; }

    public InjuryImpact getInjuryImpact() { return injuryImpact; }

    public void setInjuryImpact(InjuryImpact injuryImpact) { this.injuryImpact = injuryImpact; }

    public String getLastUpdated() { return lastUpdated; }

    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}