package com.nba.predictor.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ApplicationRunner implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        System.out.println("NBA Predictor Backend is starting up...");
        System.out.println("Available endpoints:");
        System.out.println("- GET /api/model/status - Check model status");
        System.out.println("- POST /api/prediction/predict - Make game prediction");
        System.out.println("- GET /api/prediction/all - Get all predictions");
        System.out.println("- GET /api/prediction/teams/{homeTeam}/{awayTeam} - Get predictions by teams");
        System.out.println("- GET /api/prediction/health - Health check");
        System.out.println("- GET /api/teams/validate/{team} - Validate team code");
        System.out.println("NBA Predictor Backend is ready!");
    }
}