import type { PredictionResponse, PlayerInjury, InjuryImpact } from '../types/Game';

export class PredictionModal {
  private currentHomeTeam: string = '';
  private currentAwayTeam: string = '';
  private updateInterval: number | null = null;
  private isClosing: boolean = false;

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

  private getInjurySeverityColor(severity: string): string {
    switch (severity) {
      case 'OUT': return '#ef4444';
      case 'DOUBTFUL': return '#f59e0b';
      case 'QUESTIONABLE': return '#eab308';
      case 'PROBABLE': return '#22c55e';
      default: return '#6b7280';
    }
  }

  private getInjurySeverityIcon(severity: string): string {
    switch (severity) {
      case 'OUT': return '❌';
      case 'DOUBTFUL': return '⚠️';
      case 'QUESTIONABLE': return '❓';
      case 'PROBABLE': return '✅';
      default: return '🏥';
    }
  }

  private formatInjuryList(injuries: PlayerInjury[]): string {
    if (!injuries || injuries.length === 0) {
      return '<div class="text-gray-400 text-sm">No injuries reported</div>';
    }

    return injuries.map(injury => `
      <div class="flex items-center justify-between p-2 rounded-lg" style="background: rgba(255,255,255,0.05); margin-bottom: 0.5rem;">
        <div class="flex items-center gap-2">
          <span style="color: ${this.getInjurySeverityColor(injury.injurySeverity)};">${this.getInjurySeverityIcon(injury.injurySeverity)}</span>
          <span class="text-white font-medium text-sm">${injury.playerName}</span>
        </div>
        <div class="text-right">
          <span class="text-xs font-medium" style="color: ${this.getInjurySeverityColor(injury.injurySeverity)};">${injury.injurySeverity}</span>
          <div class="text-gray-400 text-xs">${injury.injuryType}</div>
        </div>
      </div>
    `).join('');
  }

  private async fetchUpdatedPrediction(): Promise<void> {
    if (!this.currentHomeTeam || !this.currentAwayTeam) return;

    try {
      const response = await fetch(`http://localhost:8080/api/games/${this.currentHomeTeam}/${this.currentAwayTeam}/predict`);
      if (response.ok) {
        const updatedPrediction: PredictionResponse = await response.json();
        this.updateModalContent(updatedPrediction);
      }
    } catch (error) {
      console.error('Failed to fetch updated prediction:', error);
    }
  }

  private updateModalContent(prediction: PredictionResponse): void {
    const modal = document.querySelector('.modal-overlay');
    if (!modal) return;

    // Update prediction result section
    const predictionSection = modal.querySelector('.prediction-result');
    if (predictionSection && this.currentHomeTeam && this.currentAwayTeam) {
      const homeTeamInfo = this.getTeamInfo(this.currentHomeTeam);
      const awayTeamInfo = this.getTeamInfo(this.currentAwayTeam);
      const winnerName = prediction.predictedWinner === this.currentHomeTeam ? homeTeamInfo.name : awayTeamInfo.name;
      
      predictionSection.innerHTML = `
        <div class="card mb-6" style="padding: 2rem 2rem; background: rgba(34, 197, 94, 0.08); border: 1px solid rgba(34, 197, 94, 0.3); border-radius: 20px;">
          <div style="display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; gap: 1rem;">
            <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #22c55e, #16a34a); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 1.75rem; box-shadow: 0 8px 32px rgba(34, 197, 94, 0.4);">🏆</div>
            <div class="text-gray-300 text-sm font-medium uppercase tracking-wider">Predicted Winner</div>
            <div class="text-xl font-bold" style="color: #ffffff; line-height: 1.3; text-align: center; word-wrap: break-word; hyphens: auto; max-width: 100%;">${winnerName}</div>
          </div>
        </div>
      `;
    }

    // Update confidence section
    const confidenceSection = modal.querySelector('.confidence-section');
    if (confidenceSection) {
      const confidence = prediction.confidence || '0%';
      const confidenceNum = parseInt(confidence.replace('%', ''));
      const confidenceColor = confidenceNum >= 80 ? '#22c55e' : confidenceNum >= 60 ? '#f59e0b' : '#ef4444';
      
      confidenceSection.innerHTML = `
        <div class="mb-6" style="max-width: 100%; box-sizing: border-box;">
          <div class="flex justify-between items-center mb-3">
            <span class="text-gray-200 font-semibold text-base">Confidence</span>
            <span class="text-2xl font-bold" style="color: ${confidenceColor}">${confidence}</span>
          </div>
          <div style="width: 100%; max-width: 100%; height: 1rem; background: rgba(255, 255, 255, 0.1); border-radius: 10px; overflow: hidden; margin-bottom: 0.75rem; box-sizing: border-box;">
            <div style="width: ${confidence}; height: 100%; background: linear-gradient(90deg, ${confidenceColor}, ${confidenceColor}dd); border-radius: 10px;"></div>
          </div>
          <div class="text-left">
            <span class="text-gray-300 text-sm font-medium">${confidenceNum >= 80 ? 'Very High' : confidenceNum >= 60 ? 'High' : 'Moderate'} Confidence</span>
          </div>
        </div>
      `;
    }

    // Update injury section if present
    const injurySection = modal.querySelector('.injury-section');
    if (injurySection && prediction.injuryImpact) {
      injurySection.innerHTML = this.renderInjurySection(prediction.injuryImpact);
    }

    // Update last updated time
    const lastUpdatedElement = modal.querySelector('.last-updated');
    if (lastUpdatedElement && prediction.lastUpdated) {
      lastUpdatedElement.textContent = `Last updated: ${new Date(prediction.lastUpdated).toLocaleTimeString()}`;
    }
  }

  private renderInjurySection(injuryImpact: InjuryImpact): string {
    return `
      <div class="card mb-4 injury-section" style="padding: 1.5rem; background: rgba(239, 68, 68, 0.05); border: 1px solid rgba(239, 68, 68, 0.2);">
        <div class="flex items-center gap-2 mb-4">
          <span style="font-size: 1.5rem;">🏥</span>
          <h3 class="text-lg font-bold text-red-400">Injury Report</h3>
        </div>
        
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
          <!-- Home Team Injuries -->
          <div>
            <h4 class="text-sm font-semibold text-gray-300 mb-2">${this.currentHomeTeam} Injuries</h4>
            ${this.formatInjuryList(injuryImpact.homeTeamInjuries)}
          </div>
          
          <!-- Away Team Injuries -->
          <div>
            <h4 class="text-sm font-semibold text-gray-300 mb-2">${this.currentAwayTeam} Injuries</h4>
            ${this.formatInjuryList(injuryImpact.awayTeamInjuries)}
          </div>
        </div>
        
        <!-- Impact Summary -->
        <div class="mt-4 p-3 rounded-lg" style="background: rgba(255,255,255,0.05);">
          <div class="flex justify-between items-center mb-2">
            <span class="text-sm font-medium text-gray-300">Impact on Prediction:</span>
            <span class="text-sm font-bold text-yellow-400">${injuryImpact.predictionAdjustment.confidenceChange}</span>
          </div>
          ${injuryImpact.predictionAdjustment.winnerChanged ? 
            '<div class="text-sm text-red-400 font-medium">⚠️ Prediction changed due to injuries</div>' : 
            '<div class="text-sm text-green-400 font-medium">✅ Prediction unchanged</div>'
          }
        </div>
      </div>
    `;
  }

  show(homeTeam: string, awayTeam: string, prediction: PredictionResponse): void {
    // Store current prediction data
    this.currentHomeTeam = homeTeam;
    this.currentAwayTeam = awayTeam;

    const homeTeamInfo = this.getTeamInfo(homeTeam);
    const awayTeamInfo = this.getTeamInfo(awayTeam);
    
    const confidence = prediction.confidence || '0%';
    const confidenceNum = parseInt(confidence.replace('%', ''));
    const confidenceColor = confidenceNum >= 80 ? '#22c55e' : confidenceNum >= 60 ? '#f59e0b' : '#ef4444';
    const winnerName = prediction.predictedWinner === homeTeam ? homeTeamInfo.name : awayTeamInfo.name;

    const modalHTML = `
      <div class="modal-overlay">
        <div class="modal relative" style="width: 600px; max-width: 600px; min-width: 600px; max-height: 80vh; overflow-y: auto; margin: 0 auto;">
          <!-- Close Button -->
          <button id="modal-close-btn" class="absolute top-6 right-6 text-white hover:text-red-400 transition-colors z-10" style="width: 2.5rem; height: 2.5rem; border-radius: 50%; background: rgba(255,255,255,0.15); display: flex; align-items: center; justify-content: center; font-size: 1.5rem; font-weight: bold; border: 1px solid rgba(255,255,255,0.2);">✕</button>
          <div class="p-8">
            <!-- Header -->
            <div class="text-center mb-6">
              <h2 class="text-4xl font-extrabold mb-1" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; line-height: 1.2;">AI Prediction</h2>
            </div>
            
            <!-- Teams Matchup -->
            <div class="card mb-6" style="padding: 2rem 1.5rem; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 16px;">
              <div style="display: flex; align-items: center; justify-content: center; gap: 3rem;">
                <div class="text-center" style="width: 120px; min-height: 80px; display: flex; flex-direction: column; align-items: center; justify-content: flex-start;">
                  <div style="width: 4rem; height: 4rem; background: ${homeTeamInfo.colors[0]}; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 1rem; font-size: 1.25rem; font-weight: 700; color: white; border: 2px solid rgba(255,255,255,0.1); box-shadow: 0 6px 20px rgba(0,0,0,0.3);">
                    ${this.getTeamLogo(homeTeam)}
                  </div>
                  <h3 class="text-lg font-bold mb-1" style="color: #ffffff; line-height: 1.3; text-align: center; word-wrap: break-word; hyphens: auto;">${homeTeamInfo.name}</h3>
                </div>
                
                <div style="display: flex; align-items: center; justify-content: center;">
                  <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 1.125rem; font-weight: 800; color: white; box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);">
                    VS
                  </div>
                </div>
                
                <div class="text-center" style="width: 120px; min-height: 80px; display: flex; flex-direction: column; align-items: center; justify-content: flex-start;">
                  <div style="width: 4rem; height: 4rem; background: ${awayTeamInfo.colors[0]}; border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 1rem; font-size: 1.25rem; font-weight: 700; color: white; border: 2px solid rgba(255,255,255,0.1); box-shadow: 0 6px 20px rgba(0,0,0,0.3);">
                    ${this.getTeamLogo(awayTeam)}
                  </div>
                  <h3 class="text-lg font-bold mb-1" style="color: #ffffff; line-height: 1.3; text-align: center; word-wrap: break-word; hyphens: auto;">${awayTeamInfo.name}</h3>
                </div>
              </div>
            </div>
            
            <!-- Prediction Result -->
            <div class="card mb-6 prediction-result" style="padding: 2rem 2rem; background: rgba(34, 197, 94, 0.08); border: 1px solid rgba(34, 197, 94, 0.3); border-radius: 20px;">
              <div style="display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; gap: 1rem;">
                <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #22c55e, #16a34a); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 1.75rem; box-shadow: 0 8px 32px rgba(34, 197, 94, 0.4);">🏆</div>
                <div class="text-gray-300 text-sm font-medium uppercase tracking-wider">Predicted Winner</div>
                <div class="text-xl font-bold" style="color: #ffffff; line-height: 1.3; text-align: center; word-wrap: break-word; hyphens: auto; max-width: 100%;">${winnerName}</div>
              </div>
            </div>
            
            <!-- Confidence -->
            <div class="mb-6 confidence-section" style="max-width: 100%; box-sizing: border-box;">
              <div class="flex justify-between items-center mb-3">
                <span class="text-gray-200 font-semibold text-base">Confidence</span>
                <span class="text-2xl font-bold" style="color: ${confidenceColor}">${confidence}</span>
              </div>
              <div style="width: 100%; max-width: 100%; height: 1rem; background: rgba(255, 255, 255, 0.1); border-radius: 10px; overflow: hidden; margin-bottom: 0.75rem; box-sizing: border-box;">
                <div style="width: ${confidence}; height: 100%; background: linear-gradient(90deg, ${confidenceColor}, ${confidenceColor}dd); border-radius: 10px;"></div>
              </div>
              <div class="text-left">
                <span class="text-gray-300 text-sm font-medium">${confidenceNum >= 80 ? 'Very High' : confidenceNum >= 60 ? 'High' : 'Moderate'} Confidence</span>
              </div>
            </div>
            
            <!-- Injury Report Section -->
            ${prediction.injuryImpact ? this.renderInjurySection(prediction.injuryImpact) : ''}
            
            <!-- Last Updated & Refresh Controls -->
            <div class="flex justify-between items-center mb-4">
              <div class="last-updated text-gray-300 text-sm">
                ${prediction.lastUpdated ? `Last updated: ${new Date(prediction.lastUpdated).toLocaleTimeString()}` : 'Last updated: Just now'}
              </div>
              <button onclick="window.predictionModal.refreshPrediction()" class="flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200 hover:scale-105" style="background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2)); border: 1px solid rgba(102, 126, 234, 0.3); color: #ffffff;">
                <span style="font-size: 1rem;">🔄</span>
                Refresh
              </button>
            </div>
            
            <!-- AI Badge -->
            <div class="text-center">
              <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full" style="background: rgba(102, 126, 234, 0.1); border: 1px solid rgba(102, 126, 234, 0.2);">
                <span style="font-size: 0.875rem;">🤖</span>
                <span class="text-xs text-gray-300">AI Powered</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    `;

    document.body.insertAdjacentHTML('beforeend', modalHTML);
    
    // Add event listener for close button
    const closeBtn = document.getElementById('modal-close-btn');
    if (closeBtn) {
      closeBtn.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        console.log('Close button clicked via event listener');
        this.close();
      });
    }
    
    // Add event listener for overlay click (click outside to close)
    const overlay = document.querySelector('.modal-overlay');
    if (overlay) {
      overlay.addEventListener('click', (e) => {
        if (e.target === overlay) {
          console.log('Overlay clicked, closing modal');
          this.close();
        }
      });
    }
    
    // Start auto-refresh every 2 minutes
    this.startAutoRefresh();
  }

  public refreshPrediction(): void {
    this.fetchUpdatedPrediction();
  }

  private startAutoRefresh(): void {
    // Clear any existing interval
    if (this.updateInterval) {
      clearInterval(this.updateInterval);
    }
    
    // Set up auto-refresh every 2 minutes (120000ms)
    this.updateInterval = setInterval(() => {
      this.fetchUpdatedPrediction();
    }, 120000);
  }

  private stopAutoRefresh(): void {
    if (this.updateInterval) {
      clearInterval(this.updateInterval);
      this.updateInterval = null;
    }
  }

  close(): void {
    if (this.isClosing) {
      console.log('Already closing, ignoring duplicate call');
      return;
    }
    
    this.isClosing = true;
    console.log('Close method called'); // Debug log
    
    // Stop auto-refresh
    this.stopAutoRefresh();
    
    const modal = document.querySelector('.modal-overlay');
    if (modal) {
      console.log('Modal found, removing...'); // Debug log
      modal.remove();
    } else {
      console.log('Modal not found'); // Debug log
    }
    
    // Clear current prediction data
    this.currentHomeTeam = '';
    this.currentAwayTeam = '';
    this.isClosing = false; // Reset the flag
    
    // Restore the games list after closing the modal
    if ((window as any).nbaApp) {
      (window as any).nbaApp.restoreGamesDisplay();
    }
  }
}
