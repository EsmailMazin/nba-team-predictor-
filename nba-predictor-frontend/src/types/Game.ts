export interface Game {
  homeTeam: string;
  awayTeam: string;
  homeTeamName: string;
  awayTeamName: string;
  gameTime: string;
  venue: string;
  gameStatus: string;
  gameDate: string;
  predictedWinner?: string;
  confidence?: string;
}

export interface TeamInfo {
  name: string;
  colors: string[];
}

export interface PredictionResponse {
  homeTeam: string;
  awayTeam: string;
  predictedWinner: string;
  confidence: string;
  homeWinProbability?: number;
  individualPredictions?: Record<string, number>;
  injuryImpact?: InjuryImpact;
  lastUpdated?: string;
}

export interface PlayerInjury {
  playerId: string;
  playerName: string;
  team: string;
  injuryType: string;
  injurySeverity: 'OUT' | 'QUESTIONABLE' | 'PROBABLE' | 'DOUBTFUL';
  injuryDescription: string;
  reportedTime: string;
  estimatedImpact: number; // 0-1 scale of how much this affects team performance
}

export interface InjuryImpact {
  homeTeamInjuries: PlayerInjury[];
  awayTeamInjuries: PlayerInjury[];
  homeTeamImpact: number; // Overall impact on home team (0-1)
  awayTeamImpact: number; // Overall impact on away team (0-1)
  predictionAdjustment: {
    originalConfidence: string;
    adjustedConfidence: string;
    confidenceChange: string;
    winnerChanged: boolean;
  };
}