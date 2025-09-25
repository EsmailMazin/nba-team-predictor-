package com.nba.predictor.dto;

import java.util.List;

public class InjuryImpact {
    private List<PlayerInjuryDto> homeTeamInjuries;
    private List<PlayerInjuryDto> awayTeamInjuries;
    private Double homeTeamImpact; // Overall impact on home team (0-1)
    private Double awayTeamImpact; // Overall impact on away team (0-1)
    private PredictionAdjustment predictionAdjustment;
    
    // Constructors
    public InjuryImpact() {}
    
    public InjuryImpact(List<PlayerInjuryDto> homeTeamInjuries, List<PlayerInjuryDto> awayTeamInjuries,
                       Double homeTeamImpact, Double awayTeamImpact, PredictionAdjustment predictionAdjustment) {
        this.homeTeamInjuries = homeTeamInjuries;
        this.awayTeamInjuries = awayTeamInjuries;
        this.homeTeamImpact = homeTeamImpact;
        this.awayTeamImpact = awayTeamImpact;
        this.predictionAdjustment = predictionAdjustment;
    }
    
    // Getters and Setters
    public List<PlayerInjuryDto> getHomeTeamInjuries() {
        return homeTeamInjuries;
    }
    
    public void setHomeTeamInjuries(List<PlayerInjuryDto> homeTeamInjuries) {
        this.homeTeamInjuries = homeTeamInjuries;
    }
    
    public List<PlayerInjuryDto> getAwayTeamInjuries() {
        return awayTeamInjuries;
    }
    
    public void setAwayTeamInjuries(List<PlayerInjuryDto> awayTeamInjuries) {
        this.awayTeamInjuries = awayTeamInjuries;
    }
    
    public Double getHomeTeamImpact() {
        return homeTeamImpact;
    }
    
    public void setHomeTeamImpact(Double homeTeamImpact) {
        this.homeTeamImpact = homeTeamImpact;
    }
    
    public Double getAwayTeamImpact() {
        return awayTeamImpact;
    }
    
    public void setAwayTeamImpact(Double awayTeamImpact) {
        this.awayTeamImpact = awayTeamImpact;
    }
    
    public PredictionAdjustment getPredictionAdjustment() {
        return predictionAdjustment;
    }
    
    public void setPredictionAdjustment(PredictionAdjustment predictionAdjustment) {
        this.predictionAdjustment = predictionAdjustment;
    }
    
    public static class PredictionAdjustment {
        private String originalConfidence;
        private String adjustedConfidence;
        private String confidenceChange;
        private Boolean winnerChanged;
        
        // Constructors
        public PredictionAdjustment() {}
        
        public PredictionAdjustment(String originalConfidence, String adjustedConfidence, 
                                  String confidenceChange, Boolean winnerChanged) {
            this.originalConfidence = originalConfidence;
            this.adjustedConfidence = adjustedConfidence;
            this.confidenceChange = confidenceChange;
            this.winnerChanged = winnerChanged;
        }
        
        // Getters and Setters
        public String getOriginalConfidence() {
            return originalConfidence;
        }
        
        public void setOriginalConfidence(String originalConfidence) {
            this.originalConfidence = originalConfidence;
        }
        
        public String getAdjustedConfidence() {
            return adjustedConfidence;
        }
        
        public void setAdjustedConfidence(String adjustedConfidence) {
            this.adjustedConfidence = adjustedConfidence;
        }
        
        public String getConfidenceChange() {
            return confidenceChange;
        }
        
        public void setConfidenceChange(String confidenceChange) {
            this.confidenceChange = confidenceChange;
        }
        
        public Boolean getWinnerChanged() {
            return winnerChanged;
        }
        
        public void setWinnerChanged(Boolean winnerChanged) {
            this.winnerChanged = winnerChanged;
        }
    }
}
