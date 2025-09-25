package com.nba.predictor.controller;

import com.nba.predictor.dto.Game;
import com.nba.predictor.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameService gameService;

    @GetMapping("/today")
    public ResponseEntity<List<Game>> getTodaysGames() {
        try {
            List<Game> games = gameService.getTodaysGames();
            return ResponseEntity.ok(games);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{homeTeam}/{awayTeam}/predict")
    public ResponseEntity<Game> getGamePrediction(@PathVariable String homeTeam, @PathVariable String awayTeam) {
        Game game = gameService.getGamePrediction(homeTeam, awayTeam);
        return ResponseEntity.ok(game);
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Games API is running!");
    }

    @GetMapping("/test-date/{date}")
    public ResponseEntity<List<Game>> getGamesForDate(@PathVariable String date) {
        try {
            // Parse date in format YYYY-MM-DD
            String[] dateParts = date.split("-");
            int year = Integer.parseInt(dateParts[0]);
            int month = Integer.parseInt(dateParts[1]);
            int day = Integer.parseInt(dateParts[2]);
            
            List<Game> games = gameService.getGamesForDate(LocalDate.of(year, month, day));
            return ResponseEntity.ok(games);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
