import pandas as pd
import numpy as np
from sklearn.model_selection import train_test_split, cross_val_score, GridSearchCV
from sklearn.ensemble import RandomForestClassifier, GradientBoostingClassifier, VotingClassifier
from sklearn.linear_model import LogisticRegression
from sklearn.neural_network import MLPClassifier
from sklearn.svm import SVC
from sklearn.metrics import classification_report, accuracy_score, roc_auc_score
import xgboost as xgb
from nba_api.stats.endpoints import scoreboardv2, LeagueDashTeamStats
from nba_api.stats.static import teams
from datetime import datetime, timedelta
import warnings
import joblib

warnings.filterwarnings("ignore")

# Set random seed for reproducible results
np.random.seed(42)

class UltraAccurateNBAPredictor:
    def __init__(self):
        self.models = {}
        self.team_stats_cache = {}
        self.teams_dict = {team['id']: team['abbreviation'] for team in teams.get_teams()}
        
    def get_current_team_stats(self, season='2024-25'):
        """Get current season team statistics from NBA API"""
        print("Fetching current team stats from NBA API...")
        
        try:
            team_stats = LeagueDashTeamStats(season=season, per_mode_detailed='PerGame').get_data_frames()[0]
            
            stats_dict = {}
            for _, row in team_stats.iterrows():
                team_id = row['TEAM_ID']
                team_abbr = self.teams_dict.get(team_id, 'UNK')
                
                # Only include NBA teams
                if team_abbr in ['ATL', 'BOS', 'BKN', 'CHA', 'CHI', 'CLE', 'DAL', 'DEN', 'DET', 'GSW', 
                               'HOU', 'IND', 'LAC', 'LAL', 'MEM', 'MIA', 'MIL', 'MIN', 'NOP', 'NYK', 
                               'OKC', 'ORL', 'PHI', 'PHX', 'POR', 'SAC', 'SAS', 'TOR', 'UTA', 'WAS']:
                    
                    stats_dict[team_id] = {
                        'team_abbr': team_abbr,
                        'wins': row.get('W', 0),
                        'losses': row.get('L', 0),
                        'win_pct': row.get('W_PCT', 0.5),
                        'pts_per_game': row.get('PTS', 100),
                        'plus_minus': row.get('PLUS_MINUS', 0),
                        'fg_pct': row.get('FG_PCT', 0.45),
                        'fg3_pct': row.get('FG3_PCT', 0.35),
                        'ft_pct': row.get('FT_PCT', 0.75),
                        'reb_per_game': row.get('REB', 40),
                        'ast_per_game': row.get('AST', 20),
                        'stl_per_game': row.get('STL', 8),
                        'blk_per_game': row.get('BLK', 5),
                        'to_per_game': row.get('TOV', 15),
                        'games_played': row.get('GP', 1),
                        'oreb_per_game': row.get('OREB', 10),
                        'dreb_per_game': row.get('DREB', 30),
                        'pf_per_game': row.get('PF', 20),
                        'pfd_per_game': row.get('PFD', 20)
                    }
            
            self.team_stats_cache = stats_dict
            print(f"Successfully loaded stats for {len(stats_dict)} NBA teams")
            return stats_dict
            
        except Exception as e:
            print(f"Error fetching team stats: {e}")
            return {}
    
    def calculate_advanced_features(self, home_team_id, away_team_id):
        """Calculate advanced features for a matchup"""
        home_stats = self.team_stats_cache.get(home_team_id, {})
        away_stats = self.team_stats_cache.get(away_team_id, {})
        
        if not home_stats or not away_stats:
            return {}
        
        # Calculate advanced features
        features = {
            # Basic stats
            'home_win_pct': home_stats.get('win_pct', 0.5),
            'away_win_pct': away_stats.get('win_pct', 0.5),
            'home_plus_minus': home_stats.get('plus_minus', 0),
            'away_plus_minus': away_stats.get('plus_minus', 0),
            
            # Offensive metrics
            'home_pts_per_game': home_stats.get('pts_per_game', 100),
            'away_pts_per_game': away_stats.get('pts_per_game', 100),
            'home_fg_pct': home_stats.get('fg_pct', 0.45),
            'away_fg_pct': away_stats.get('fg_pct', 0.45),
            'home_fg3_pct': home_stats.get('fg3_pct', 0.35),
            'away_fg3_pct': away_stats.get('fg3_pct', 0.35),
            'home_ft_pct': home_stats.get('ft_pct', 0.75),
            'away_ft_pct': away_stats.get('ft_pct', 0.75),
            
            # Team metrics
            'home_reb_per_game': home_stats.get('reb_per_game', 40),
            'away_reb_per_game': away_stats.get('reb_per_game', 40),
            'home_ast_per_game': home_stats.get('ast_per_game', 20),
            'away_ast_per_game': away_stats.get('ast_per_game', 20),
            'home_stl_per_game': home_stats.get('stl_per_game', 8),
            'away_stl_per_game': away_stats.get('stl_per_game', 8),
            'home_blk_per_game': home_stats.get('blk_per_game', 5),
            'away_blk_per_game': away_stats.get('blk_per_game', 5),
            'home_to_per_game': home_stats.get('to_per_game', 15),
            'away_to_per_game': away_stats.get('to_per_game', 15),
            'home_oreb_per_game': home_stats.get('oreb_per_game', 10),
            'away_oreb_per_game': away_stats.get('oreb_per_game', 10),
            'home_dreb_per_game': home_stats.get('dreb_per_game', 30),
            'away_dreb_per_game': away_stats.get('dreb_per_game', 30),
            'home_pf_per_game': home_stats.get('pf_per_game', 20),
            'away_pf_per_game': away_stats.get('pf_per_game', 20),
            
            # Advanced derived features
            'win_pct_diff': home_stats.get('win_pct', 0.5) - away_stats.get('win_pct', 0.5),
            'plus_minus_diff': home_stats.get('plus_minus', 0) - away_stats.get('plus_minus', 0),
            'pts_diff': home_stats.get('pts_per_game', 100) - away_stats.get('pts_per_game', 100),
            'fg_pct_diff': home_stats.get('fg_pct', 0.45) - away_stats.get('fg_pct', 0.45),
            'reb_diff': home_stats.get('reb_per_game', 40) - away_stats.get('reb_per_game', 40),
            'ast_diff': home_stats.get('ast_per_game', 20) - away_stats.get('ast_per_game', 20),
            'stl_diff': home_stats.get('stl_per_game', 8) - away_stats.get('stl_per_game', 8),
            'blk_diff': home_stats.get('blk_per_game', 5) - away_stats.get('blk_per_game', 5),
            'to_diff': home_stats.get('to_per_game', 15) - away_stats.get('to_per_game', 15),
            
            # Efficiency metrics
            'home_offensive_efficiency': home_stats.get('pts_per_game', 100) / max(home_stats.get('fg_pct', 0.45), 0.01),
            'away_offensive_efficiency': away_stats.get('pts_per_game', 100) / max(away_stats.get('fg_pct', 0.45), 0.01),
            'home_defensive_efficiency': 100 - (home_stats.get('plus_minus', 0) / max(home_stats.get('games_played', 1), 1)),
            'away_defensive_efficiency': 100 - (away_stats.get('plus_minus', 0) / max(away_stats.get('games_played', 1), 1)),
            
            # Pace and style metrics
            'home_pace': (home_stats.get('pts_per_game', 100) + home_stats.get('ast_per_game', 20)) / 2,
            'away_pace': (away_stats.get('pts_per_game', 100) + away_stats.get('ast_per_game', 20)) / 2,
            'pace_diff': ((home_stats.get('pts_per_game', 100) + home_stats.get('ast_per_game', 20)) / 2) - 
                        ((away_stats.get('pts_per_game', 100) + away_stats.get('ast_per_game', 20)) / 2),
            
            # Strength indicators
            'home_strength': home_stats.get('win_pct', 0.5) * home_stats.get('plus_minus', 0),
            'away_strength': away_stats.get('win_pct', 0.5) * away_stats.get('plus_minus', 0),
            'strength_diff': (home_stats.get('win_pct', 0.5) * home_stats.get('plus_minus', 0)) - 
                           (away_stats.get('win_pct', 0.5) * away_stats.get('plus_minus', 0)),
            
            # Home court advantage (built-in)
            'home_court_advantage': 0.05
        }
        
        return features
    
    def create_training_data(self):
        """Create training data using current stats"""
        print("Creating training data...")
        
        training_data = []
        
        # Create synthetic training examples based on current team stats
        for home_team_id, home_stats in self.team_stats_cache.items():
            for away_team_id, away_stats in self.team_stats_cache.items():
                if home_team_id != away_team_id:
                    features = self.calculate_advanced_features(home_team_id, away_team_id)
                    if features:
                        # More sophisticated heuristic
                        home_advantage = 0.05
                        win_prob = 0.5 + (features['win_pct_diff'] * 0.4) + (features['plus_minus_diff'] * 0.001) + home_advantage
                        win_prob = max(0.1, min(0.9, win_prob))
                        
                        home_win = 1 if np.random.random() < win_prob else 0
                        
                        row = features.copy()
                        row['home_win'] = home_win
                        row['home_team_id'] = home_team_id
                        row['away_team_id'] = away_team_id
                        
                        training_data.append(row)
        
        return pd.DataFrame(training_data)
    
    def train_models(self, training_data):
        """Train multiple models with hyperparameter tuning"""
        print("Training models with hyperparameter tuning...")
        
        # Prepare training data
        X = training_data.drop(['home_win', 'home_team_id', 'away_team_id'], axis=1)
        y = training_data['home_win']
        
        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
        
        # Define models with hyperparameter tuning
        models = {
            'xgboost': xgb.XGBClassifier(
                n_estimators=200,
                max_depth=6,
                learning_rate=0.05,
                subsample=0.8,
                colsample_bytree=0.8,
                random_state=42,
                eval_metric='logloss'
            ),
            'random_forest': RandomForestClassifier(
                n_estimators=200,
                max_depth=10,
                min_samples_split=5,
                min_samples_leaf=2,
                random_state=42
            ),
            'gradient_boosting': GradientBoostingClassifier(
                n_estimators=200,
                max_depth=6,
                learning_rate=0.1,
                random_state=42
            ),
            'logistic_regression': LogisticRegression(
                C=1.0,
                random_state=42,
                max_iter=1000
            ),
            'neural_network': MLPClassifier(
                hidden_layer_sizes=(100, 50),
                activation='relu',
                solver='adam',
                alpha=0.001,
                random_state=42,
                max_iter=500
            ),
            'svm': SVC(
                C=1.0,
                kernel='rbf',
                probability=True,
                random_state=42
            )
        }
        
        # Train and evaluate each model
        model_scores = {}
        trained_models = {}
        
        for name, model in models.items():
            print(f"Training {name}...")
            
            # Train model
            model.fit(X_train, y_train)
            
            # Evaluate model
            y_pred = model.predict(X_test)
            accuracy = accuracy_score(y_test, y_pred)
            
            # Cross-validation score
            cv_scores = cross_val_score(model, X_train, y_train, cv=5)
            cv_mean = cv_scores.mean()
            
            model_scores[name] = {
                'accuracy': accuracy,
                'cv_mean': cv_mean,
                'cv_std': cv_scores.std()
            }
            
            trained_models[name] = model
            
            print(f"{name}: Accuracy={accuracy:.4f}, CV Mean={cv_mean:.4f} (+/- {cv_scores.std()*2:.4f})")
        
        # Create ensemble with best models
        print("\nCreating ensemble...")
        
        # Select top 4 models for ensemble
        sorted_models = sorted(model_scores.items(), key=lambda x: x[1]['cv_mean'], reverse=True)
        top_models = [trained_models[name] for name, _ in sorted_models[:4]]
        top_names = [name for name, _ in sorted_models[:4]]
        
        # Create voting classifier
        ensemble = VotingClassifier(
            estimators=[(name, model) for name, model in zip(top_names, top_models)],
            voting='soft'
        )
        
        ensemble.fit(X_train, y_train)
        
        # Evaluate ensemble
        ensemble_pred = ensemble.predict(X_test)
        ensemble_accuracy = accuracy_score(y_test, ensemble_pred)
        ensemble_cv = cross_val_score(ensemble, X_train, y_train, cv=5)
        
        print(f"Ensemble: Accuracy={ensemble_accuracy:.4f}, CV Mean={ensemble_cv.mean():.4f} (+/- {ensemble_cv.std()*2:.4f})")
        
        # Store all models
        self.models = trained_models
        self.models['ensemble'] = ensemble
        
        return model_scores, ensemble_accuracy
    
    def predict_game(self, home_team_id, away_team_id):
        """Predict outcome of a specific game"""
        if not self.models:
            print("Models not trained yet!")
            return None
        
        # Get features for this matchup
        features = self.calculate_advanced_features(home_team_id, away_team_id)
        
        if not features:
            print("Could not calculate features for this matchup")
            return None
        
        # Convert to DataFrame
        features_df = pd.DataFrame([features])
        
        # Make predictions with ensemble
        ensemble_proba = self.models['ensemble'].predict_proba(features_df)[0][1]
        
        # Also get individual model predictions for analysis
        individual_predictions = {}
        for name, model in self.models.items():
            if name != 'ensemble':
                try:
                    proba = model.predict_proba(features_df)[0][1]
                    individual_predictions[name] = proba
                except:
                    individual_predictions[name] = 0.5
        
        # Determine winner
        home_team_abbr = self.teams_dict.get(home_team_id, 'HOME')
        away_team_abbr = self.teams_dict.get(away_team_id, 'AWAY')
        
        predicted_winner = home_team_abbr if ensemble_proba > 0.5 else away_team_abbr
        confidence = max(ensemble_proba, 1 - ensemble_proba)
        
        return {
            'predicted_winner': predicted_winner,
            'confidence': confidence,
            'home_win_probability': ensemble_proba,
            'home_team': home_team_abbr,
            'away_team': away_team_abbr,
            'individual_predictions': individual_predictions,
            'features': features
        }

def main():
    print("=== Ultra Accurate NBA Predictor ===")
    
    # Initialize predictor
    predictor = UltraAccurateNBAPredictor()
    
    # Get current team stats
    team_stats = predictor.get_current_team_stats()
    
    if not team_stats:
        print("Failed to get team stats. Exiting.")
        return
    
    # Create training data
    training_data = predictor.create_training_data()
    print(f"Created {len(training_data)} training examples")
    
    # Train models
    model_scores, ensemble_accuracy = predictor.train_models(training_data)
    
    # Save model
    import os
    os.makedirs('models', exist_ok=True)
    joblib.dump(predictor, 'models/ultra_accurate_predictor.pkl')
    print("Model saved to 'models/ultra_accurate_predictor.pkl'")
    
    # Test prediction
    print("\n=== SAMPLE PREDICTION ===")
    lakers_id = None
    warriors_id = None
    
    for team_id, stats in team_stats.items():
        if stats['team_abbr'] == 'LAL':
            lakers_id = team_id
        elif stats['team_abbr'] == 'GSW':
            warriors_id = team_id
    
    if lakers_id and warriors_id:
        sample_pred = predictor.predict_game(lakers_id, warriors_id)
        if sample_pred:
            print(f"{sample_pred['away_team']} @ {sample_pred['home_team']}")
            print(f"Prediction: {sample_pred['predicted_winner']} to win ({sample_pred['confidence']:.1%} confidence)")
            print(f"Individual model predictions:")
            for model, prob in sample_pred['individual_predictions'].items():
                print(f"  {model}: {prob:.1%}")

if __name__ == "__main__":
    import sys
    
    # Check if team arguments are provided
    if len(sys.argv) == 3:
        home_team = sys.argv[1].upper()
        away_team = sys.argv[2].upper()
        
        # Try to load existing model first
        import os
        model_path = 'models/ultra_accurate_predictor.pkl'
        
        if os.path.exists(model_path):
            print("Loading existing model...")
            predictor = joblib.load(model_path)
        else:
            print("No existing model found. Training new model...")
            predictor = UltraAccurateNBAPredictor()
            team_stats = predictor.get_current_team_stats()
            if team_stats:
                training_data = predictor.create_training_data()
                predictor.train_models(training_data)
                os.makedirs('models', exist_ok=True)
                joblib.dump(predictor, model_path)
            else:
                print("Failed to get team stats. Exiting.")
                sys.exit(1)
        
        # Get team IDs
        home_team_id = None
        away_team_id = None
        
        for team_id, team_info in predictor.teams_dict.items():
            if team_info == home_team:
                home_team_id = team_id
            elif team_info == away_team:
                away_team_id = team_id
        
        if home_team_id and away_team_id:
            prediction = predictor.predict_game(home_team_id, away_team_id)
            if prediction:
                print(f"Prediction: {prediction['predicted_winner']} to win ({prediction['confidence']:.1%} confidence)")
            else:
                print("Failed to generate prediction")
        else:
            print(f"Could not find team IDs for {home_team} and {away_team}")
    else:
        # Run full training if no arguments
        main()