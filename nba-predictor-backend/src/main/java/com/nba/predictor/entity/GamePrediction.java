package com.nba.predictor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_predictions")
public class GamePrediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "home_team")
    private String homeTeam;

    @Column(name = "away_team")
    private String awayTeam;

    @Column(name = "predicted_winner")
    private String predictedWinner;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "home_win_probability")
    private Double homeWinProbability;

    @Column(name = "prediction_date")
    private LocalDateTime predictionDate;

    @Column(name = "game_date")
    private String gameDate;

    public GamePrediction() {}

    public GamePrediction(String homeTeam, String awayTeam, String predictedWinner,
                        Double confidence, Double homeWinProbability, String gameDate) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.predictedWinner = predictedWinner;
        this.confidence = confidence;
        this.homeWinProbability = homeWinProbability;
        this.gameDate = gameDate;
        this.predictionDate = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getHomeTeam() { return homeTeam; }

    public void setHomeTeam(String homeTeam) { this.homeTeam = homeTeam; }

    public String getAwayTeam() { return awayTeam; }

    public void setAwayTeam(String awayTeam) { this.awayTeam = awayTeam; }

    public String getPredictedWinner() { return predictedWinner; }

    public void setPredictedWinner(String predictedWinner) { this.predictedWinner = predictedWinner; }

    public Double getConfidence() { return confidence; }

    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public Double getHomeWinProbability() { return homeWinProbability; }

    public void setHomeWinProbability(Double homeWinProbability) { this.homeWinProbability = homeWinProbability; }

    public LocalDateTime getPredictionDate() { return predictionDate; }

    public void setPredictionDate(LocalDateTime predictionDate) { this.predictionDate = predictionDate; }

    public String getGameDate() { return gameDate; }

    public void setGameDate(String gameDate) { this.gameDate = gameDate; }
}