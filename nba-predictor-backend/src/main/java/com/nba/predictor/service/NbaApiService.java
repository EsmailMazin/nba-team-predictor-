package com.nba.predictor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nba.predictor.dto.Game;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NbaApiService {
    
    private static final Logger logger = LoggerFactory.getLogger(NbaApiService.class);
    
    @Value("${nba.api.key:}")
    private String nbaApiKey;
    
    @Value("${nba.api.base.url:https://api.sportsdata.io/v3/nba/scores/json}")
    private String nbaApiBaseUrl;
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    // Cache for games by date
    private final Map<String, List<Game>> gamesCache = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> cacheTimestamps = new ConcurrentHashMap<>();
    
    // Team name mapping from API to our system
    private static final Map<String, String> TEAM_MAPPING = new HashMap<>();
    
    static {
        TEAM_MAPPING.put("LAL", "Los Angeles Lakers");
        TEAM_MAPPING.put("GSW", "Golden State Warriors");
        TEAM_MAPPING.put("BOS", "Boston Celtics");
        TEAM_MAPPING.put("MIA", "Miami Heat");
        TEAM_MAPPING.put("MIL", "Milwaukee Bucks");
        TEAM_MAPPING.put("BKN", "Brooklyn Nets");
        TEAM_MAPPING.put("PHI", "Philadelphia 76ers");
        TEAM_MAPPING.put("TOR", "Toronto Raptors");
        TEAM_MAPPING.put("CHI", "Chicago Bulls");
        TEAM_MAPPING.put("CLE", "Cleveland Cavaliers");
        TEAM_MAPPING.put("ATL", "Atlanta Hawks");
        TEAM_MAPPING.put("CHA", "Charlotte Hornets");
        TEAM_MAPPING.put("DET", "Detroit Pistons");
        TEAM_MAPPING.put("IND", "Indiana Pacers");
        TEAM_MAPPING.put("ORL", "Orlando Magic");
        TEAM_MAPPING.put("WAS", "Washington Wizards");
        TEAM_MAPPING.put("NYK", "New York Knicks");
        TEAM_MAPPING.put("DAL", "Dallas Mavericks");
        TEAM_MAPPING.put("HOU", "Houston Rockets");
        TEAM_MAPPING.put("SAS", "San Antonio Spurs");
        TEAM_MAPPING.put("OKC", "Oklahoma City Thunder");
        TEAM_MAPPING.put("MEM", "Memphis Grizzlies");
        TEAM_MAPPING.put("NOP", "New Orleans Pelicans");
        TEAM_MAPPING.put("DEN", "Denver Nuggets");
        TEAM_MAPPING.put("PHX", "Phoenix Suns");
        TEAM_MAPPING.put("UTA", "Utah Jazz");
        TEAM_MAPPING.put("POR", "Portland Trail Blazers");
        TEAM_MAPPING.put("SAC", "Sacramento Kings");
        TEAM_MAPPING.put("LAC", "Los Angeles Clippers");
        TEAM_MAPPING.put("MIN", "Minnesota Timberwolves");
    }
    
    @Autowired
    public NbaApiService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl("https://site.api.espn.com/apis/site/v2/sports").build();
        this.objectMapper = objectMapper;
    }
    
    /**
     * Fetch games for a specific date from NBA API
     */
    public List<Game> getGamesForDate(LocalDate date) {
        String dateKey = date.toString();
        
        // Check cache first (cache for 1 hour)
        if (gamesCache.containsKey(dateKey)) {
            LocalDateTime cacheTime = cacheTimestamps.get(dateKey);
            if (cacheTime != null && cacheTime.isAfter(LocalDateTime.now().minusHours(1))) {
                logger.info("Returning cached games for date: {}", date);
                return gamesCache.get(dateKey);
            }
        }
        
        // Fetch from ESPN API
        List<Game> games = fetchGamesFromEspnApi(date);
        
        // Cache the results
        gamesCache.put(dateKey, games);
        cacheTimestamps.put(dateKey, LocalDateTime.now());
        
        return games;
    }
    
    /**
     * Fetch games from ESPN API (free, no authentication required)
     */
    private List<Game> fetchGamesFromEspnApi(LocalDate date) {
        try {
            String dateStr = date.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String url = String.format("/basketball/nba/scoreboard?dates=%s", dateStr);
            
            logger.info("Fetching games from ESPN API for date: {}", date);
            
            String response = webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .block();
            
            if (response != null && !response.isEmpty()) {
                return parseEspnGamesResponse(response, date);
            }
            
        } catch (WebClientResponseException e) {
            logger.error("Error fetching games from ESPN API: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            logger.error("Unexpected error fetching games from ESPN API", e);
        }
        
        // Fallback to default games if API fails
        logger.info("Using fallback games for date: {}", date);
        return getFallbackGamesForDate(date);
    }
    
    /**
     * Parse games from ESPN API response
     */
    private List<Game> parseEspnGamesResponse(String response, LocalDate date) {
        List<Game> games = new ArrayList<>();
        
        try {
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode eventsNode = jsonNode.path("events");
            
            if (eventsNode.isArray()) {
                for (JsonNode eventNode : eventsNode) {
                    try {
                        Game game = parseEspnGameFromJson(eventNode, date);
                        if (game != null) {
                            games.add(game);
                        }
                    } catch (Exception e) {
                        logger.warn("Error parsing individual game: {}", e.getMessage());
                    }
                }
            }
            
            logger.info("Successfully parsed {} games from ESPN API for date: {}", games.size(), date);
            
        } catch (Exception e) {
            logger.error("Error parsing ESPN API response", e);
        }
        
        return games;
    }
    
    /**
     * Parse individual game from ESPN JSON
     */
    private Game parseEspnGameFromJson(JsonNode eventNode, LocalDate date) {
        try {
            JsonNode competitions = eventNode.path("competitions");
            if (competitions.isArray() && competitions.size() > 0) {
                JsonNode competition = competitions.get(0);
                JsonNode competitors = competition.path("competitors");
                
                if (competitors.isArray() && competitors.size() >= 2) {
                    JsonNode homeTeamNode = null;
                    JsonNode awayTeamNode = null;
                    
                    // Find home and away teams
                    for (JsonNode competitor : competitors) {
                        if (competitor.path("homeAway").asText().equals("home")) {
                            homeTeamNode = competitor;
                        } else if (competitor.path("homeAway").asText().equals("away")) {
                            awayTeamNode = competitor;
                        }
                    }
                    
                    if (homeTeamNode != null && awayTeamNode != null) {
                        String homeTeamCode = homeTeamNode.path("team").path("abbreviation").asText();
                        String awayTeamCode = awayTeamNode.path("team").path("abbreviation").asText();
                        
                        String homeTeamName = homeTeamNode.path("team").path("displayName").asText();
                        String awayTeamName = awayTeamNode.path("team").path("displayName").asText();
                        
                        String gameTime = "TBD";
                        String venue = "TBD";
                        String status = "Scheduled";
                        
                        // Get game time
                        if (competition.has("date")) {
                            String dateTimeStr = competition.get("date").asText();
                            try {
                                LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr.substring(0, 19));
                                gameTime = dateTime.format(DateTimeFormatter.ofPattern("h:mm a"));
                            } catch (Exception e) {
                                logger.warn("Could not parse game time: {}", dateTimeStr);
                            }
                        }
                        
                        // Get venue
                        if (competition.has("venue")) {
                            JsonNode venueNode = competition.path("venue");
                            venue = venueNode.path("fullName").asText();
                        }
                        
                        // Get status
                        if (competition.has("status")) {
                            JsonNode statusNode = competition.path("status");
                            status = statusNode.path("type").path("name").asText();
                        }
                        
                        return new Game(homeTeamCode, awayTeamCode, homeTeamName, awayTeamName, 
                                       gameTime, venue, status, date.toString());
                    }
                }
            }
            
        } catch (Exception e) {
            logger.warn("Error parsing ESPN game JSON: {}", e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get team code from team name
     */
    private String getTeamCode(String teamName) {
        return TEAM_MAPPING.entrySet().stream()
            .filter(entry -> entry.getValue().equals(teamName))
            .map(Map.Entry::getKey)
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Fallback games when API is unavailable
     */
    private List<Game> getFallbackGamesForDate(LocalDate date) {
        List<Game> games = new ArrayList<>();
        
        // NBA 2025-26 Season Schedule (Official Dates)
        // Preseason 2025-26 (October 2-17, 2025)
        if (date.isEqual(LocalDate.of(2025, 10, 2))) {
            // NBA Abu Dhabi Games - 76ers vs Knicks
            games.add(new Game("PHI", "NYK", "Philadelphia 76ers", "New York Knicks", 
                            "9:00 AM PDT", "Etihad Arena, Abu Dhabi", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 3))) {
            // Melbourne Series + Lakers vs Suns
            games.add(new Game("NOP", "MEL", "New Orleans Pelicans", "Melbourne United", 
                            "2:30 AM PDT", "Melbourne Park, Australia", "Scheduled", date.toString()));
            games.add(new Game("PHX", "LAL", "Phoenix Suns", "Los Angeles Lakers", 
                            "7:00 PM PDT", "Crypto.com Arena", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 4))) {
            games.add(new Game("NYK", "PHI", "New York Knicks", "Philadelphia 76ers", 
                            "8:00 AM PDT", "Etihad Arena, Abu Dhabi", "Scheduled", date.toString()));
            games.add(new Game("BKN", "JER", "Brooklyn Nets", "Jerusalem Hapoel Jerusalem", 
                            "5:00 PM PDT", "Barclays Center", "Scheduled", date.toString()));
            games.add(new Game("ORL", "MIA", "Orlando Magic", "Miami Heat", 
                            "5:00 PM PDT", "Amway Center", "Scheduled", date.toString()));
            games.add(new Game("MIN", "DEN", "Minnesota Timberwolves", "Denver Nuggets", 
                            "6:00 PM PDT", "Target Center", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 5))) {
            games.add(new Game("OKC", "CHA", "Oklahoma City Thunder", "Charlotte Hornets", 
                            "2:00 PM PDT", "Paycom Center", "Scheduled", date.toString()));
            games.add(new Game("LAL", "GSW", "Los Angeles Lakers", "Golden State Warriors", 
                            "5:30 PM PDT", "Crypto.com Arena", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 6))) {
            // NBA Canada Series + other games
            games.add(new Game("MIL", "MIA", "Milwaukee Bucks", "Miami Heat", 
                            "4:30 PM PDT", "Fiserv Forum", "Scheduled", date.toString()));
            games.add(new Game("ATL", "HOU", "Atlanta Hawks", "Houston Rockets", 
                            "5:00 PM PDT", "State Farm Arena", "Scheduled", date.toString()));
            games.add(new Game("DET", "MEM", "Detroit Pistons", "Memphis Grizzlies", 
                            "5:00 PM PDT", "Little Caesars Arena", "Scheduled", date.toString()));
            games.add(new Game("OKC", "DAL", "Oklahoma City Thunder", "Dallas Mavericks", 
                            "5:30 PM PDT", "Paycom Center", "Scheduled", date.toString()));
            games.add(new Game("DEN", "TOR", "Denver Nuggets", "Toronto Raptors", 
                            "7:00 PM PDT", "Rogers Arena, Vancouver", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 7))) {
            games.add(new Game("CHI", "CLE", "Chicago Bulls", "Cleveland Cavaliers", 
                            "4:00 PM PDT", "United Center", "Scheduled", date.toString()));
            games.add(new Game("IND", "MIN", "Indiana Pacers", "Minnesota Timberwolves", 
                            "5:00 PM PDT", "Gainbridge Fieldhouse", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 8))) {
            games.add(new Game("SAS", "MIA", "San Antonio Spurs", "Miami Heat", 
                            "4:30 PM PDT", "AT&T Center", "Scheduled", date.toString()));
            games.add(new Game("BOS", "MEM", "Boston Celtics", "Memphis Grizzlies", 
                            "5:00 PM PDT", "TD Garden", "Scheduled", date.toString()));
        }
        
        // Regular Season 2025-26 (October 2025 - April 2026)
        else if (date.isEqual(LocalDate.of(2025, 10, 21))) {
            // Opening Night 2025-26
            games.add(new Game("BOS", "MIA", "Boston Celtics", "Miami Heat", 
                            "8:00 PM EST", "TD Garden", "Scheduled", date.toString()));
            games.add(new Game("LAL", "DEN", "Los Angeles Lakers", "Denver Nuggets", 
                            "10:30 PM PST", "Crypto.com Arena", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 22))) {
            // Full slate of games
            games.add(new Game("GSW", "PHX", "Golden State Warriors", "Phoenix Suns", 
                            "10:00 PM PST", "Chase Center", "Scheduled", date.toString()));
            games.add(new Game("MIL", "PHI", "Milwaukee Bucks", "Philadelphia 76ers", 
                            "8:00 PM EST", "Fiserv Forum", "Scheduled", date.toString()));
            games.add(new Game("NYK", "BKN", "New York Knicks", "Brooklyn Nets", 
                            "7:30 PM EST", "Madison Square Garden", "Scheduled", date.toString()));
            games.add(new Game("DAL", "LAC", "Dallas Mavericks", "Los Angeles Clippers", 
                            "8:30 PM CST", "American Airlines Center", "Scheduled", date.toString()));
        }
        else if (date.isEqual(LocalDate.of(2025, 10, 23))) {
            games.add(new Game("CHI", "DET", "Chicago Bulls", "Detroit Pistons", 
                            "8:00 PM CST", "United Center", "Scheduled", date.toString()));
            games.add(new Game("ATL", "CHA", "Atlanta Hawks", "Charlotte Hornets", 
                            "7:30 PM EST", "State Farm Arena", "Scheduled", date.toString()));
            games.add(new Game("CLE", "ORL", "Cleveland Cavaliers", "Orlando Magic", 
                            "7:00 PM EST", "Rocket Mortgage FieldHouse", "Scheduled", date.toString()));
            games.add(new Game("IND", "WAS", "Indiana Pacers", "Washington Wizards", 
                            "7:00 PM EST", "Gainbridge Fieldhouse", "Scheduled", date.toString()));
            games.add(new Game("TOR", "MIN", "Toronto Raptors", "Minnesota Timberwolves", 
                            "7:30 PM EST", "Scotiabank Arena", "Scheduled", date.toString()));
        }
        
        // Add more regular season dates as needed...
        // You can add specific dates throughout the season
        
        return games;
    }
    
    /**
     * Clear cache (called by scheduler)
     */
    @Scheduled(fixedRate = 3600000) // Every hour
    public void clearExpiredCache() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(2);
        cacheTimestamps.entrySet().removeIf(entry -> entry.getValue().isBefore(cutoff));
        gamesCache.keySet().removeIf(key -> !cacheTimestamps.containsKey(key));
        logger.info("Cleared expired cache entries");
    }
    
    /**
     * Pre-fetch games for next few days
     */
    @Scheduled(cron = "0 0 6 * * ?") // Daily at 6 AM
    public void prefetchGames() {
        logger.info("Starting daily game prefetch");
        
        for (int i = 0; i < 7; i++) { // Next 7 days
            LocalDate date = LocalDate.now().plusDays(i);
            getGamesForDate(date);
        }
        
        logger.info("Completed daily game prefetch");
    }
}
