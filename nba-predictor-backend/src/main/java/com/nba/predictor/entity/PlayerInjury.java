package com.nba.predictor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "player_injuries")
public class PlayerInjury {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "player_id", nullable = false)
    private String playerId;
    
    @Column(name = "player_name", nullable = false)
    private String playerName;
    
    @Column(name = "team", nullable = false)
    private String team;
    
    @Column(name = "injury_type")
    private String injuryType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "injury_severity", nullable = false)
    private InjurySeverity injurySeverity;
    
    @Column(name = "injury_description", columnDefinition = "TEXT")
    private String injuryDescription;
    
    @Column(name = "reported_time", nullable = false)
    private LocalDateTime reportedTime;
    
    @Column(name = "estimated_impact")
    private Double estimatedImpact; // 0-1 scale
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Constructors
    public PlayerInjury() {}
    
    public PlayerInjury(String playerId, String playerName, String team, String injuryType, 
                       InjurySeverity injurySeverity, String injuryDescription, 
                       LocalDateTime reportedTime, Double estimatedImpact) {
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
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public InjurySeverity getInjurySeverity() {
        return injurySeverity;
    }
    
    public void setInjurySeverity(InjurySeverity injurySeverity) {
        this.injurySeverity = injurySeverity;
    }
    
    public String getInjuryDescription() {
        return injuryDescription;
    }
    
    public void setInjuryDescription(String injuryDescription) {
        this.injuryDescription = injuryDescription;
    }
    
    public LocalDateTime getReportedTime() {
        return reportedTime;
    }
    
    public void setReportedTime(LocalDateTime reportedTime) {
        this.reportedTime = reportedTime;
    }
    
    public Double getEstimatedImpact() {
        return estimatedImpact;
    }
    
    public void setEstimatedImpact(Double estimatedImpact) {
        this.estimatedImpact = estimatedImpact;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public enum InjurySeverity {
        OUT, DOUBTFUL, QUESTIONABLE, PROBABLE
    }
}
