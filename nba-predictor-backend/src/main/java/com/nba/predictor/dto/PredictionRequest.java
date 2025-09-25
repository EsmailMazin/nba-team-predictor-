// Type your PredictionRequest DTO class here

package com.nba.predictor.dto;

import jakarta.validation.constraints.NotBlank;

public class PredictionRequest {
    @NotBlank(message = "Home team is required")
    private String homeTeam;

    @NotBlank(message = "Away team is required")
    private String awayTeam;

    private String gameDate;


    public PredictionRequest() {}

    public PredictionRequest(String homeTeam, String awayTeam, String gameDate)
    {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.gameDate = gameDate;
    }

    public String getHomeTeam() { return homeTeam; }

    public void setHomeTeam(String homeTeam) { this.homeTeam = homeTeam; }

    public String getAwayTeam() { return awayTeam; }

    public void setAwayTeam(String awayTeam) { this.awayTeam = awayTeam; }

    public String getGameDate() { return gameDate; }

    public void setGameDate(String gameDate) { this.gameDate = gameDate; }
    

    
}