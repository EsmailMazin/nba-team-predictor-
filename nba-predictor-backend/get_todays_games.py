#!/usr/bin/env python3
"""
Simple script to get today's NBA games using NBA API
Called by Java backend to fetch today's scheduled games
"""

import sys
from datetime import datetime
from nba_api.stats.endpoints import scoreboardv2
from nba_api.stats.static import teams

def get_todays_games():
    """Get today's NBA games and return formatted output"""
    try:
        # Get today's scoreboard
        today = datetime.now().strftime('%m/%d/%Y')
        scoreboard = scoreboardv2.ScoreboardV2(game_date=today)
        games_df = scoreboard.get_data_frames()[0]
        
        if games_df.empty:
            print("No games scheduled for today")
            return
        
        # Get team mapping
        teams_dict = {team['id']: team['abbreviation'] for team in teams.get_teams()}
        
        # Print each game (NO predictions)
        for _, game in games_df.iterrows():
            home_team_id = game['HOME_TEAM_ID']
            away_team_id = game['VISITOR_TEAM_ID']
            
            home_team = teams_dict.get(home_team_id, 'UNK')
            away_team = teams_dict.get(away_team_id, 'UNK')
            
            game_time = game.get('GAME_STATUS_TEXT', 'TBD')
            venue = game.get('ARENA_NAME', 'TBD')
            
            print(f"Game: {home_team} vs {away_team} - {game_time} - {venue}")
            
    except Exception as e:
        print(f"Error getting today's games: {e}")
        # Return no games to trigger fallback to comprehensive default list
        print("No games scheduled for today")

if __name__ == "__main__":
    get_todays_games()
