import type { Game, PredictionResponse } from './types/Game';
import { Header } from './components/Header';
import { HeroSection } from './components/HeroSection';
import { FeatureCards } from './components/FeatureCards';
import { GamesList } from './components/GamesList';
import { PredictionModal } from './components/PredictionModal';
// @ts-ignore
import './styles/globals.css';

class NBAPredictorApp {
  private header: Header;
  private heroSection: HeroSection;
  private featureCards: FeatureCards;
  private gamesList: GamesList;
  private predictionModal: PredictionModal;

  constructor() {
    this.header = new Header();
    this.heroSection = new HeroSection();
    this.featureCards = new FeatureCards();
    this.gamesList = new GamesList();
    this.predictionModal = new PredictionModal();

    // Make prediction modal available globally for onclick handlers
    (window as any).predictionModal = this.predictionModal;
  }

  async init(): Promise<void> {
    this.render();
    await this.loadTodaysGames();
  }

  private render(): void {
    document.body.innerHTML = `
      <div class="container">
        ${this.header.render()}
        ${this.heroSection.render()}
        ${this.featureCards.render()}
        ${this.gamesList.renderLoading()}
      </div>
    `;
  }

  public async loadTodaysGames(): Promise<void> {
    try {
      const response = await fetch('http://localhost:8080/api/games/today');
      if (!response.ok) {
        throw new Error('Failed to fetch games');
      }
      
      const games: Game[] = await response.json();
      this.gamesList.setGames(games);
      this.updateGamesDisplay();
    } catch (error) {
      console.error('Error loading games:', error);
      this.showError('Failed to load today\'s games. Please try again.');
    }
  }

  private updateGamesDisplay(): void {
    const container = document.getElementById('games-container');
    if (container) {
      container.outerHTML = this.gamesList.render();
    }
  }

  public async showPrediction(homeTeam: string, awayTeam: string): Promise<void> {
    try {
      console.log(`Getting prediction for ${homeTeam} vs ${awayTeam}`);
      
      // Show loading state immediately
      this.showPredictionLoading(homeTeam, awayTeam);
      
      const response = await fetch(`http://localhost:8080/api/games/${homeTeam}/${awayTeam}/predict`);
      
      if (!response.ok) {
        const errorText = await response.text();
        console.error(`API Error: ${response.status} - ${errorText}`);
        throw new Error(`API Error: ${response.status} - ${response.statusText}`);
      }
      
      const prediction: PredictionResponse = await response.json();
      console.log('Prediction received:', prediction);
      
      // Show the prediction modal
      this.predictionModal.show(homeTeam, awayTeam, prediction);
      
    } catch (error) {
      console.error('Error getting prediction:', error);
      this.showError(`Failed to get prediction for ${homeTeam} vs ${awayTeam}. Please check if the backend is running and try again.`);
    }
  }

  private showPredictionLoading(homeTeam: string, awayTeam: string): void {
    const modalHTML = `
      <div class="modal-overlay" onclick="window.predictionModal.close()">
        <div class="modal" onclick="event.stopPropagation()" style="max-width: 500px; max-height: 60vh;">
          <div class="p-6">
            <div class="text-center">
              <!-- Loading Spinner -->
              <div class="spinner" style="width: 4rem; height: 4rem; margin: 0 auto 2rem; border: 4px solid rgba(255, 255, 255, 0.1); border-top: 4px solid #667eea; border-radius: 50%; animation: spin 1s linear infinite;"></div>
              
              <!-- Loading Text -->
              <h2 class="text-3xl font-extrabold mb-4" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;">
                Generating AI Prediction
              </h2>
              
              <p class="text-gray-300 mb-6 text-lg">
                Analyzing ${homeTeam} vs ${awayTeam} matchup...
              </p>
              
              <!-- Progress Steps -->
              <div class="space-y-3">
                <div class="flex items-center gap-3 text-gray-400">
                  <div style="width: 1.5rem; height: 1.5rem; background: #22c55e; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 0.75rem; color: white;">✓</div>
                  <span>Fetching team statistics</span>
                </div>
                <div class="flex items-center gap-3 text-gray-400">
                  <div style="width: 1.5rem; height: 1.5rem; background: #22c55e; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 0.75rem; color: white;">✓</div>
                  <span>Processing historical data</span>
                </div>
                <div class="flex items-center gap-3 text-gray-400">
                  <div class="spinner" style="width: 1.5rem; height: 1.5rem; border: 2px solid rgba(255, 255, 255, 0.1); border-top: 2px solid #667eea; border-radius: 50%; animation: spin 1s linear infinite;"></div>
                  <span>Running AI algorithms</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    `;
    
    document.body.insertAdjacentHTML('beforeend', modalHTML);
  }

  public showTeamSearch(): void {
    this.showTeamSearchModal();
  }

  private showTeamSearchModal(): void {
    const modalHTML = `
      <div class="modal-overlay" onclick="window.nbaApp.closeTeamSearch()">
        <div class="modal" onclick="event.stopPropagation()">
          <div class="p-8">
            <div class="text-center mb-8">
              <h2 class="text-4xl font-extrabold mb-6" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;">Search NBA Teams</h2>
              <p class="text-gray-300 mb-6">Enter team names to get predictions for any matchup</p>
            </div>
            
            <div class="mb-8">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div>
                  <select id="homeTeamSelect" class="w-full p-3 bg-gray-800 border border-gray-600 rounded-lg text-white focus:outline-none focus:border-blue-500" style="color: white;">
                    <option value="" style="color: white; background: #1f2937;">Select Home Team</option>
                    <option value="ATL" style="color: white; background: #1f2937;">Atlanta Hawks</option>
                    <option value="BOS" style="color: white; background: #1f2937;">Boston Celtics</option>
                    <option value="BKN" style="color: white; background: #1f2937;">Brooklyn Nets</option>
                    <option value="CHA" style="color: white; background: #1f2937;">Charlotte Hornets</option>
                    <option value="CHI" style="color: white; background: #1f2937;">Chicago Bulls</option>
                    <option value="CLE" style="color: white; background: #1f2937;">Cleveland Cavaliers</option>
                    <option value="DAL" style="color: white; background: #1f2937;">Dallas Mavericks</option>
                    <option value="DEN" style="color: white; background: #1f2937;">Denver Nuggets</option>
                    <option value="DET" style="color: white; background: #1f2937;">Detroit Pistons</option>
                    <option value="GSW" style="color: white; background: #1f2937;">Golden State Warriors</option>
                    <option value="HOU" style="color: white; background: #1f2937;">Houston Rockets</option>
                    <option value="IND" style="color: white; background: #1f2937;">Indiana Pacers</option>
                    <option value="LAC" style="color: white; background: #1f2937;">Los Angeles Clippers</option>
                    <option value="LAL" style="color: white; background: #1f2937;">Los Angeles Lakers</option>
                    <option value="MEM" style="color: white; background: #1f2937;">Memphis Grizzlies</option>
                    <option value="MIA" style="color: white; background: #1f2937;">Miami Heat</option>
                    <option value="MIL" style="color: white; background: #1f2937;">Milwaukee Bucks</option>
                    <option value="MIN" style="color: white; background: #1f2937;">Minnesota Timberwolves</option>
                    <option value="NOP" style="color: white; background: #1f2937;">New Orleans Pelicans</option>
                    <option value="NYK" style="color: white; background: #1f2937;">New York Knicks</option>
                    <option value="OKC" style="color: white; background: #1f2937;">Oklahoma City Thunder</option>
                    <option value="ORL" style="color: white; background: #1f2937;">Orlando Magic</option>
                    <option value="PHI" style="color: white; background: #1f2937;">Philadelphia 76ers</option>
                    <option value="PHX" style="color: white; background: #1f2937;">Phoenix Suns</option>
                    <option value="POR" style="color: white; background: #1f2937;">Portland Trail Blazers</option>
                    <option value="SAC" style="color: white; background: #1f2937;">Sacramento Kings</option>
                    <option value="SAS" style="color: white; background: #1f2937;">San Antonio Spurs</option>
                    <option value="TOR" style="color: white; background: #1f2937;">Toronto Raptors</option>
                    <option value="UTA" style="color: white; background: #1f2937;">Utah Jazz</option>
                    <option value="WAS" style="color: white; background: #1f2937;">Washington Wizards</option>
                  </select>
                </div>
  <div>
                  <select id="awayTeamSelect" class="w-full p-3 bg-gray-800 border border-gray-600 rounded-lg text-white focus:outline-none focus:border-blue-500" style="color: white;">
                    <option value="" style="color: white; background: #1f2937;">Select Away Team</option>
                    <option value="ATL" style="color: white; background: #1f2937;">Atlanta Hawks</option>
                    <option value="BOS" style="color: white; background: #1f2937;">Boston Celtics</option>
                    <option value="BKN" style="color: white; background: #1f2937;">Brooklyn Nets</option>
                    <option value="CHA" style="color: white; background: #1f2937;">Charlotte Hornets</option>
                    <option value="CHI" style="color: white; background: #1f2937;">Chicago Bulls</option>
                    <option value="CLE" style="color: white; background: #1f2937;">Cleveland Cavaliers</option>
                    <option value="DAL" style="color: white; background: #1f2937;">Dallas Mavericks</option>
                    <option value="DEN" style="color: white; background: #1f2937;">Denver Nuggets</option>
                    <option value="DET" style="color: white; background: #1f2937;">Detroit Pistons</option>
                    <option value="GSW" style="color: white; background: #1f2937;">Golden State Warriors</option>
                    <option value="HOU" style="color: white; background: #1f2937;">Houston Rockets</option>
                    <option value="IND" style="color: white; background: #1f2937;">Indiana Pacers</option>
                    <option value="LAC" style="color: white; background: #1f2937;">Los Angeles Clippers</option>
                    <option value="LAL" style="color: white; background: #1f2937;">Los Angeles Lakers</option>
                    <option value="MEM" style="color: white; background: #1f2937;">Memphis Grizzlies</option>
                    <option value="MIA" style="color: white; background: #1f2937;">Miami Heat</option>
                    <option value="MIL" style="color: white; background: #1f2937;">Milwaukee Bucks</option>
                    <option value="MIN" style="color: white; background: #1f2937;">Minnesota Timberwolves</option>
                    <option value="NOP" style="color: white; background: #1f2937;">New Orleans Pelicans</option>
                    <option value="NYK" style="color: white; background: #1f2937;">New York Knicks</option>
                    <option value="OKC" style="color: white; background: #1f2937;">Oklahoma City Thunder</option>
                    <option value="ORL" style="color: white; background: #1f2937;">Orlando Magic</option>
                    <option value="PHI" style="color: white; background: #1f2937;">Philadelphia 76ers</option>
                    <option value="PHX" style="color: white; background: #1f2937;">Phoenix Suns</option>
                    <option value="POR" style="color: white; background: #1f2937;">Portland Trail Blazers</option>
                    <option value="SAC" style="color: white; background: #1f2937;">Sacramento Kings</option>
                    <option value="SAS" style="color: white; background: #1f2937;">San Antonio Spurs</option>
                    <option value="TOR" style="color: white; background: #1f2937;">Toronto Raptors</option>
                    <option value="UTA" style="color: white; background: #1f2937;">Utah Jazz</option>
                    <option value="WAS" style="color: white; background: #1f2937;">Washington Wizards</option>
                  </select>
                </div>
              </div>
            </div>
            
            <div class="text-center">
              <button class="btn btn-primary mr-4" onclick="window.nbaApp.getCustomPrediction()">
                Get AI Prediction
              </button>
              <button class="btn btn-secondary" onclick="window.nbaApp.closeTeamSearch()">
                Cancel
              </button>
            </div>
          </div>
    </div>
  </div>
    `;
    
    document.body.insertAdjacentHTML('beforeend', modalHTML);
  }

  public closeTeamSearch(): void {
    const modal = document.querySelector('.modal-overlay');
    if (modal) {
      modal.remove();
    }
  }

  public getCustomPrediction(): void {
    const homeTeamSelect = document.getElementById('homeTeamSelect') as HTMLSelectElement;
    const awayTeamSelect = document.getElementById('awayTeamSelect') as HTMLSelectElement;
    
    if (!homeTeamSelect || !awayTeamSelect) {
      console.error('Team select elements not found');
      alert('Error: Team selection elements not found. Please refresh the page.');
      return;
    }
    
    const homeTeam = homeTeamSelect.value.trim();
    const awayTeam = awayTeamSelect.value.trim();
    
    if (!homeTeam || !awayTeam) {
      alert('Please select both teams!');
      return;
    }
    
    if (homeTeam === awayTeam) {
      alert('Please select different teams!');
      return;
    }
    
    // Close the modal first
    this.closeTeamSearch();
    
    // Show loading state
    this.showLoadingState();
    
    // Get the prediction
    this.showPrediction(homeTeam, awayTeam);
  }

  private showLoadingState(): void {
    const container = document.getElementById('games-container');
    if (container) {
      container.innerHTML = `
        <div class="text-center p-6">
          <div class="spinner" style="margin: 0 auto 1rem;"></div>
          <h3 class="text-2xl font-bold mb-4">Getting AI Prediction...</h3>
          <p class="text-gray-300">Analyzing team statistics and generating prediction</p>
        </div>
      `;
    }
  }

  public restoreGamesDisplay(): void {
    // Restore the games list display after closing prediction modal
    this.updateGamesDisplay();
  }

  private showError(message: string): void {
    const container = document.getElementById('games-container');
    if (container) {
      container.innerHTML = `
        <div class="text-center p-6">
          <div style="font-size: 3rem; margin-bottom: 1rem;">⚠️</div>
          <h3 class="text-2xl font-bold mb-4">Error</h3>
          <p class="text-gray-300 mb-4">${message}</p>
          <button class="btn btn-primary" onclick="window.nbaApp.loadTodaysGames()">Try Again</button>
        </div>
      `;
    }
  }
}

// Initialize the app
const app = new NBAPredictorApp();
(window as any).nbaApp = app;

// CSS is now imported at the top of the file

// Start the app
app.init();