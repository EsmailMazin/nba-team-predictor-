package com.nba.predictor.dto;

import java.time.LocalDateTime;

public class Game {
    private String homeTeam;
    private String awayTeam;
    private String homeTeamName;
    private String awayTeamName;
    private String gameTime;
    private String venue;
    private String gameStatus;
    private String gameDate;
    private LocalDateTime gameDateTime;
    private String predictedWinner;
    private String confidence;

    public Game() {}

    public Game(String homeTeam, String awayTeam, String homeTeamName, String awayTeamName, 
                String gameTime, String venue, String gameStatus, String gameDate) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeTeamName = homeTeamName;
        this.awayTeamName = awayTeamName;
        this.gameTime = gameTime;
        this.venue = venue;
        this.gameStatus = gameStatus;
        this.gameDate = gameDate;
    }

    // Getters and Setters
    public String getHomeTeam() { return homeTeam; }
    public void setHomeTeam(String homeTeam) { this.homeTeam = homeTeam; }

    public String getAwayTeam() { return awayTeam; }
    public void setAwayTeam(String awayTeam) { this.awayTeam = awayTeam; }

    public String getHomeTeamName() { return homeTeamName; }
    public void setHomeTeamName(String homeTeamName) { this.homeTeamName = homeTeamName; }

    public String getAwayTeamName() { return awayTeamName; }
    public void setAwayTeamName(String awayTeamName) { this.awayTeamName = awayTeamName; }

    public String getGameTime() { return gameTime; }
    public void setGameTime(String gameTime) { this.gameTime = gameTime; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getGameStatus() { return gameStatus; }
    public void setGameStatus(String gameStatus) { this.gameStatus = gameStatus; }

    public String getGameDate() { return gameDate; }
    public void setGameDate(String gameDate) { this.gameDate = gameDate; }

    public LocalDateTime getGameDateTime() { return gameDateTime; }
    public void setGameDateTime(LocalDateTime gameDateTime) { this.gameDateTime = gameDateTime; }

    public String getPredictedWinner() { return predictedWinner; }
    public void setPredictedWinner(String predictedWinner) { this.predictedWinner = predictedWinner; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }
}
