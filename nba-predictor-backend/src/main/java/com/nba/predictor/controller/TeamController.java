// Type your TeamController class here

package com.nba.predictor.controller;

import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;

import java.util.*;

@RestController

@RequestMapping("/api/teams")

@CrossOrigin(origins = "*")
public class TeamController {

 private static final List<String> NBA_TEAMS = Arrays.asList(
        "ATL", "BOS", "BKN", "CHA", "CHI", "CLE", "DAL", "DEN", "DET", "GSW",  // First 10 teams
        "HOU", "IND", "LAC", "LAL", "MEM", "MIA", "MIL", "MIN", "NOP", "NYK",  // Next 10 teams
        "OKC", "ORL", "PHI", "PHX", "POR", "SAC", "SAS", "TOR", "UTA", "WAS"   // Last 10 teams
    );

    @GetMapping("/validate/{team}")
    public ResponseEntity<Map<String, Object>> validateTeam(@PathVariable String team) {

        Map<String, Object> response = new HashMap<>();

        response.put("team", team);

        response.put("valid", NBA_TEAMS.contains(team.toUpperCase()));

        return ResponseEntity.ok(response);
    }
}
