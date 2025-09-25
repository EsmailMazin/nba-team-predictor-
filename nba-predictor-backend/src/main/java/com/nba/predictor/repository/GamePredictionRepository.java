// Type your GamePredictionRepository interface here

package com.nba.predictor.repository;

import com.nba.predictor.entity.GamePrediction;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface GamePredictionRepository extends JpaRepository<GamePrediction, Long> {

    List<GamePrediction> findByHomeTeamAndAwayTeam(String homeTeam, String awayTeam);

    List<GamePrediction> findByPredictionDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);

    List<GamePrediction> findByConfidenceGreaterThan(Double confidence);
}