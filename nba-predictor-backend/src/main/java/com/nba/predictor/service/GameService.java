package com.nba.predictor.service;

import com.nba.predictor.dto.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class GameService {
    
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    
    @Autowired
    private NbaApiService nbaApiService;
    
    public List<Game> getTodaysGames() {
        logger.info("Fetching games for today: {}", LocalDate.now());
        
        try {
            // Use NBA API service to get today's games
            List<Game> games = nbaApiService.getGamesForDate(LocalDate.now());
            
            if (games.isEmpty()) {
                logger.info("No games found for today from NBA API, using fallback");
                return getDefaultTodaysGames();
            }
            
            logger.info("Found {} games for today", games.size());
            return games;
            
        } catch (Exception e) {
            logger.error("Error getting today's games: {}", e.getMessage());
            // Return default games if API fails
            return getDefaultTodaysGames();
        }
    }
    
    /**
     * Get games for a specific date
     */
    public List<Game> getGamesForDate(LocalDate date) {
        logger.info("Fetching games for date: {}", date);
        
        try {
            return nbaApiService.getGamesForDate(date);
        } catch (Exception e) {
            logger.error("Error getting games for date {}: {}", date, e.getMessage());
            return new ArrayList<>();
        }
    }
    
    private List<Game> getDefaultTodaysGames() {
        LocalDate today = LocalDate.now();
        List<Game> defaultGames = new ArrayList<>();
        
        // NBA 2025-26 Season Schedule (Official Dates)
        // October 2nd - First preseason game (NBA Abu Dhabi Games)
        if (today.isEqual(LocalDate.of(2025, 10, 2))) {
            defaultGames.add(new Game("PHI", "NYK", "Philadelphia 76ers", "New York Knicks", 
                                    "9:00 AM PDT", "Etihad Arena, Abu Dhabi", "Scheduled", today.toString()));
        }
        // October 3rd - 2 games (Melbourne Series + Lakers vs Suns)
        else if (today.isEqual(LocalDate.of(2025, 10, 3))) {
            defaultGames.add(new Game("NOP", "MEL", "New Orleans Pelicans", "Melbourne United", 
                                    "2:30 AM PDT", "Melbourne Park, Australia", "Scheduled", today.toString()));
            defaultGames.add(new Game("PHX", "LAL", "Phoenix Suns", "Los Angeles Lakers", 
                                    "7:00 PM PDT", "Crypto.com Arena", "Scheduled", today.toString()));
        }
        // October 4th - 4 games
        else if (today.isEqual(LocalDate.of(2025, 10, 4))) {
            defaultGames.add(new Game("NYK", "PHI", "New York Knicks", "Philadelphia 76ers", 
                                    "8:00 AM PDT", "Etihad Arena, Abu Dhabi", "Scheduled", today.toString()));
            defaultGames.add(new Game("BKN", "JER", "Brooklyn Nets", "Jerusalem Hapoel Jerusalem", 
                                    "5:00 PM PDT", "Barclays Center", "Scheduled", today.toString()));
            defaultGames.add(new Game("ORL", "MIA", "Orlando Magic", "Miami Heat", 
                                    "5:00 PM PDT", "Amway Center", "Scheduled", today.toString()));
            defaultGames.add(new Game("MIN", "DEN", "Minnesota Timberwolves", "Denver Nuggets", 
                                    "6:00 PM PDT", "Target Center", "Scheduled", today.toString()));
        }
        // October 5th - 2 games
        else if (today.isEqual(LocalDate.of(2025, 10, 5))) {
            defaultGames.add(new Game("OKC", "CHA", "Oklahoma City Thunder", "Charlotte Hornets", 
                                    "2:00 PM PDT", "Paycom Center", "Scheduled", today.toString()));
            defaultGames.add(new Game("LAL", "GSW", "Los Angeles Lakers", "Golden State Warriors", 
                                    "5:30 PM PDT", "Crypto.com Arena", "Scheduled", today.toString()));
        }
        // October 6th - 5 games (NBA Canada Series + others)
        else if (today.isEqual(LocalDate.of(2025, 10, 6))) {
            defaultGames.add(new Game("MIL", "MIA", "Milwaukee Bucks", "Miami Heat", 
                                    "4:30 PM PDT", "Fiserv Forum", "Scheduled", today.toString()));
            defaultGames.add(new Game("ATL", "HOU", "Atlanta Hawks", "Houston Rockets", 
                                    "5:00 PM PDT", "State Farm Arena", "Scheduled", today.toString()));
            defaultGames.add(new Game("DET", "MEM", "Detroit Pistons", "Memphis Grizzlies", 
                                    "5:00 PM PDT", "Little Caesars Arena", "Scheduled", today.toString()));
            defaultGames.add(new Game("OKC", "DAL", "Oklahoma City Thunder", "Dallas Mavericks", 
                                    "5:30 PM PDT", "Paycom Center", "Scheduled", today.toString()));
            defaultGames.add(new Game("DEN", "TOR", "Denver Nuggets", "Toronto Raptors", 
                                    "7:00 PM PDT", "Rogers Arena, Vancouver", "Scheduled", today.toString()));
        }
        
        // Regular Season 2025-26 (October 21st onwards)
        else if (today.isEqual(LocalDate.of(2025, 10, 21))) {
            // Opening Night 2025-26
            defaultGames.add(new Game("BOS", "MIA", "Boston Celtics", "Miami Heat", 
                                    "8:00 PM EST", "TD Garden", "Scheduled", today.toString()));
            defaultGames.add(new Game("LAL", "DEN", "Los Angeles Lakers", "Denver Nuggets", 
                                    "10:30 PM PST", "Crypto.com Arena", "Scheduled", today.toString()));
        }
        // For any other date, show a message or no games
        else {
            // Return empty list for dates outside preseason
        }
        
        return defaultGames;
    }
    
    private List<Game> getDefaultTodaysGamesWithPredictions() {
        List<Game> defaultGames = new ArrayList<>();
        
        // Add some default games with predictions for demonstration
        Game game1 = new Game("LAL", "GSW", "Los Angeles Lakers", "Golden State Warriors", 
                            "8:00 PM EST", "Crypto.com Arena", "Scheduled", LocalDate.now().toString());
        game1.setPredictedWinner("LAL");
        game1.setConfidence("85%");
        defaultGames.add(game1);
        
        Game game2 = new Game("BOS", "MIA", "Boston Celtics", "Miami Heat", 
                            "7:30 PM EST", "TD Garden", "Scheduled", LocalDate.now().toString());
        game2.setPredictedWinner("BOS");
        game2.setConfidence("72%");
        defaultGames.add(game2);
        
        return defaultGames;
    }
    
    public Game getGamePrediction(String homeTeam, String awayTeam) {
        try {
            // Call Python script to get prediction for specific game
            ProcessBuilder pb = new ProcessBuilder("python3", "ultra_accurate_predictor.py", homeTeam, awayTeam);
            pb.directory(new java.io.File("."));
            Process process = pb.start();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            String predictedWinner = "";
            String confidence = "";
            
            // Parse prediction output
            while ((line = reader.readLine()) != null) {
                if (line.contains("Prediction:")) {
                    // Format: "Prediction: GSW to win (55.1% confidence)"
                    String[] parts = line.split("to win");
                    if (parts.length > 0) {
                        predictedWinner = parts[0].replace("Prediction:", "").trim();
                    }
                    
                    // Extract confidence from the same line
                    if (line.contains("(") && line.contains("%")) {
                        String confidenceStr = line.substring(line.indexOf("(") + 1, line.indexOf("%"));
                        confidence = confidenceStr + "%";
                    }
                }
            }
            
            process.waitFor();
            
            // Create game object with prediction
            String homeTeamName = getTeamFullName(homeTeam);
            String awayTeamName = getTeamFullName(awayTeam);
            
            Game game = new Game(homeTeam, awayTeam, homeTeamName, awayTeamName, 
                               "TBD", "TBD", "Scheduled", LocalDate.now().toString());
            game.setPredictedWinner(predictedWinner);
            game.setConfidence(confidence);
            
            return game;
            
        } catch (Exception e) {
            System.err.println("Error getting game prediction: " + e.getMessage());
            // Return fallback prediction
            return getFallbackPrediction(homeTeam, awayTeam);
        }
    }
    
    private Game getFallbackPrediction(String homeTeam, String awayTeam) {
        String homeTeamName = getTeamFullName(homeTeam);
        String awayTeamName = getTeamFullName(awayTeam);
        
        Game game = new Game(homeTeam, awayTeam, homeTeamName, awayTeamName, 
                           "TBD", "TBD", "Scheduled", LocalDate.now().toString());
        
        // Simple fallback prediction
        game.setPredictedWinner(homeTeam);
        game.setConfidence("60%");
        
        return game;
    }
    
    private String getTeamFullName(String abbreviation) {
        // Map team abbreviations to full names
        switch (abbreviation.toUpperCase()) {
            case "LAL": return "Los Angeles Lakers";
            case "GSW": return "Golden State Warriors";
            case "BOS": return "Boston Celtics";
            case "MIA": return "Miami Heat";
            case "LAC": return "Los Angeles Clippers";
            case "PHX": return "Phoenix Suns";
            case "DEN": return "Denver Nuggets";
            case "MIL": return "Milwaukee Bucks";
            case "PHI": return "Philadelphia 76ers";
            case "BKN": return "Brooklyn Nets";
            case "NYK": return "New York Knicks";
            case "CHI": return "Chicago Bulls";
            case "CLE": return "Cleveland Cavaliers";
            case "DET": return "Detroit Pistons";
            case "IND": return "Indiana Pacers";
            case "ATL": return "Atlanta Hawks";
            case "CHA": return "Charlotte Hornets";
            case "ORL": return "Orlando Magic";
            case "WAS": return "Washington Wizards";
            case "TOR": return "Toronto Raptors";
            case "MEM": return "Memphis Grizzlies";
            case "NOP": return "New Orleans Pelicans";
            case "DAL": return "Dallas Mavericks";
            case "HOU": return "Houston Rockets";
            case "SAS": return "San Antonio Spurs";
            case "OKC": return "Oklahoma City Thunder";
            case "MIN": return "Minnesota Timberwolves";
            case "POR": return "Portland Trail Blazers";
            case "SAC": return "Sacramento Kings";
            case "UTA": return "Utah Jazz";
            default: return abbreviation;
        }
    }
}
