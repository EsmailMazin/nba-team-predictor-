import type { Game } from '../types/Game';

export class GameCard {
  private getTeamInfo(teamCode: string) {
    const teamMap: Record<string, { name: string; colors: string[] }> = {
      'ATL': { name: 'Atlanta Hawks', colors: ['#E03A3E', '#C1D32F'] },
      'BOS': { name: 'Boston Celtics', colors: ['#007A33', '#BA9653'] },
      'BKN': { name: 'Brooklyn Nets', colors: ['#000000', '#FFFFFF'] },
      'CHA': { name: 'Charlotte Hornets', colors: ['#1D1160', '#00788C'] },
      'CHI': { name: 'Chicago Bulls', colors: ['#CE1141', '#000000'] },
      'CLE': { name: 'Cleveland Cavaliers', colors: ['#860038', '#FDBB30'] },
      'DAL': { name: 'Dallas Mavericks', colors: ['#00538C', '#002B5E'] },
      'DEN': { name: 'Denver Nuggets', colors: ['#0E2240', '#FEC524'] },
      'DET': { name: 'Detroit Pistons', colors: ['#C8102E', '#1D42BA'] },
      'GSW': { name: 'Golden State Warriors', colors: ['#1D428A', '#FFC72C'] },
      'HOU': { name: 'Houston Rockets', colors: ['#CE1141', '#000000'] },
      'IND': { name: 'Indiana Pacers', colors: ['#002D62', '#FDBB30'] },
      'LAC': { name: 'Los Angeles Clippers', colors: ['#C8102E', '#1D428A'] },
      'LAL': { name: 'Los Angeles Lakers', colors: ['#552583', '#FDB927'] },
      'MEM': { name: 'Memphis Grizzlies', colors: ['#5D76A9', '#12173F'] },
      'MIA': { name: 'Miami Heat', colors: ['#98002E', '#F9A01B'] },
      'MIL': { name: 'Milwaukee Bucks', colors: ['#00471B', '#EEE1C6'] },
      'MIN': { name: 'Minnesota Timberwolves', colors: ['#0C2340', '#236192'] },
      'NOP': { name: 'New Orleans Pelicans', colors: ['#0C2340', '#C8102E'] },
      'NYK': { name: 'New York Knicks', colors: ['#006BB6', '#F58426'] },
      'OKC': { name: 'Oklahoma City Thunder', colors: ['#007AC1', '#EF3B24'] },
      'ORL': { name: 'Orlando Magic', colors: ['#0077C0', '#C4CED4'] },
      'PHI': { name: 'Philadelphia 76ers', colors: ['#006BB6', '#ED174C'] },
      'PHX': { name: 'Phoenix Suns', colors: ['#1D1160', '#E56020'] },
      'POR': { name: 'Portland Trail Blazers', colors: ['#E03A3E', '#000000'] },
      'SAC': { name: 'Sacramento Kings', colors: ['#5A2D81', '#63727A'] },
      'SAS': { name: 'San Antonio Spurs', colors: ['#C4CED4', '#000000'] },
      'TOR': { name: 'Toronto Raptors', colors: ['#CE1141', '#000000'] },
      'UTA': { name: 'Utah Jazz', colors: ['#002B5C', '#F9A01B'] },
      'WAS': { name: 'Washington Wizards', colors: ['#002B5C', '#E31837'] }
    };
    return teamMap[teamCode] || { name: teamCode, colors: ['#666666', '#999999'] };
  }

  private getTeamLogo(teamCode: string): string {
    return teamCode;
  }

  render(game: Game): string {
    const homeTeamInfo = this.getTeamInfo(game.homeTeam);
    const awayTeamInfo = this.getTeamInfo(game.awayTeam);
    
    return `
      <div class="card" onclick="window.nbaApp.showPrediction('${game.homeTeam}', '${game.awayTeam}')" style="cursor: pointer; position: relative; overflow: hidden; height: 320px; width: 100%; border: 1px solid rgba(255, 255, 255, 0.1); padding: 1.5rem; display: flex; flex-direction: column; justify-content: space-between;">
        <!-- Header with Status and Time -->
        <div class="flex justify-between items-center">
          <span style="padding: 0.375rem 0.875rem; border-radius: 16px; font-size: 0.75rem; font-weight: 600; text-transform: uppercase; background: linear-gradient(135deg, #22c55e, #16a34a); color: white;">
            ${game.gameStatus}
          </span>
          <span style="font-size: 0.875rem; color: rgba(255,255,255,0.8); font-weight: 500;">${game.gameTime}</span>
        </div>
        
        <!-- Team Matchup -->
        <div class="flex items-center justify-between" style="flex: 1; align-items: center;">
          <!-- Home Team -->
          <div class="text-center flex-1">
            <div style="width: 4rem; height: 4rem; background: ${homeTeamInfo.colors[0]}; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 0.75rem; font-size: 1.125rem; font-weight: 700; color: white; border: 2px solid rgba(255,255,255,0.2);">
              ${this.getTeamLogo(game.homeTeam)}
            </div>
            <h4 class="text-lg font-bold mb-1 text-white" style="line-height: 1.2;">${game.homeTeamName}</h4>
            <span class="text-gray-300 font-medium text-sm">${game.homeTeam}</span>
          </div>
          
          <!-- VS Section -->
          <div class="text-center mx-6">
            <div style="width: 3rem; height: 3rem; background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto; font-size: 1rem; font-weight: 800; color: white; border: 2px solid rgba(255,255,255,0.2);">
              VS
            </div>
          </div>
          
          <!-- Away Team -->
          <div class="text-center flex-1">
            <div style="width: 4rem; height: 4rem; background: ${awayTeamInfo.colors[0]}; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 0.75rem; font-size: 1.125rem; font-weight: 700; color: white; border: 2px solid rgba(255,255,255,0.2);">
              ${this.getTeamLogo(game.awayTeam)}
            </div>
            <h4 class="text-lg font-bold mb-1 text-white" style="line-height: 1.2;">${game.awayTeamName}</h4>
            <span class="text-gray-300 font-medium text-sm">${game.awayTeam}</span>
          </div>
        </div>
        
        <!-- Game Details -->
        <div class="flex justify-between items-center" style="padding-top: 1rem; border-top: 1px solid rgba(255, 255, 255, 0.1);">
          <div class="flex items-center gap-2">
            <div style="width: 1.25rem; height: 1.25rem; background: rgba(255,255,255,0.1); border-radius: 4px; display: flex; align-items: center; justify-content: center; font-size: 0.75rem; color: rgba(255,255,255,0.7);">📍</div>
            <span class="text-sm text-gray-300 font-medium">${game.venue}</span>
          </div>
          <button class="btn btn-primary btn-compact" style="background: linear-gradient(135deg, #667eea, #764ba2); border: none; color: white; padding: 0.5rem 1rem; font-size: 0.875rem;">
            See Prediction
          </button>
        </div>
      </div>
    `;
  }

}
