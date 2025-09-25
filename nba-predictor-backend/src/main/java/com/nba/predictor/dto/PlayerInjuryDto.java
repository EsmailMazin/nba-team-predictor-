package com.nba.predictor.dto;

import java.time.LocalDateTime;

public class PlayerInjuryDto {
    private String playerId;
    private String playerName;
    private String team;
    private String injuryType;
    private String injurySeverity;
    private String injuryDescription;
    private String reportedTime;
    private Double estimatedImpact;
    
    // Constructors
    public PlayerInjuryDto() {}
    
    public PlayerInjuryDto(String playerId, String playerName, String team, String injuryType,
                          String injurySeverity, String injuryDescription, String reportedTime,
                          Double estimatedImpact) {
        this.playerId = playerId;
        this.playerName = playerName;
        this.team = team;
        this.injuryType = injuryType;
        this.injurySeverity = injurySeverity;
        this.injuryDescription = injuryDescription;
        this.reportedTime = reportedTime;
        this.estimatedImpact = estimatedImpact;
    }
    
    // Getters and Setters
    public String getPlayerId() {
        return playerId;
    }
    
    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public String getTeam() {
        return team;
    }
    
    public void setTeam(String team) {
        this.team = team;
    }
    
    public String getInjuryType() {
        return injuryType;
    }
    
    public void setInjuryType(String injuryType) {
        this.injuryType = injuryType;
    }
    
    public String getInjurySeverity() {
        return injurySeverity;
    }
    
    public void setInjurySeverity(String injurySeverity) {
        this.injurySeverity = injurySeverity;
    }
    
    public String getInjuryDescription() {
        return injuryDescription;
    }
    
    public void setInjuryDescription(String injuryDescription) {
        this.injuryDescription = injuryDescription;
    }
    
    public String getReportedTime() {
        return reportedTime;
    }
    
    public void setReportedTime(String reportedTime) {
        this.reportedTime = reportedTime;
    }
    
    public Double getEstimatedImpact() {
        return estimatedImpact;
    }
    
    public void setEstimatedImpact(Double estimatedImpact) {
        this.estimatedImpact = estimatedImpact;
    }
}
