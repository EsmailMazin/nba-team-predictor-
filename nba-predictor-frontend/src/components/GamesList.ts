import type { Game } from '../types/Game';
import { GameCard } from './GameCard';

export class GamesList {
  private games: Game[] = [];
  private gameCard: GameCard;

  constructor() {
    this.gameCard = new GameCard();
  }

  setGames(games: Game[]): void {
    this.games = games;
  }

  private getCurrentDate(): string {
    const now = new Date();
    const month = now.toLocaleDateString('en-US', { month: 'short' });
    const day = now.getDate();
    return `${month} ${day}`;
  }

  render(): string {
    if (this.games.length === 0) {
      return `
        <main id="games-container">
          <div class="text-center p-6">
            <div style="display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 0.5rem; margin-bottom: 1.5rem;">
              <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" style="width: 3rem; height: 3rem; color: white;">
                <path stroke-linecap="round" stroke-linejoin="round" d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 0 1 2.25-2.25h13.5A2.25 2.25 0 0 1 21 7.5v11.25m-18 0A2.25 2.25 0 0 0 5.25 21h13.5A2.25 2.25 0 0 0 21 18.75m-18 0v-7.5A2.25 2.25 0 0 1 5.25 9h13.5A2.25 2.25 0 0 1 21 11.25v7.5" />
              </svg>
              <div style="font-size: 1.5rem; font-weight: bold; color: white;">${this.getCurrentDate()}</div>
            </div>
            <h3 class="text-2xl font-bold mb-4">No games scheduled for today</h3>
            <p class="text-gray-300">Check back later or search for specific teams!</p>
          </div>
        </main>
      `;
    }

    return `
      <main id="games-container">
        <div class="mb-12 text-center">
          <h2 class="text-5xl font-extrabold mb-4 text-white">Today's Games (${this.games.length})</h2>
          <p class="text-lg text-gray-300">Click any game to get AI predictions</p>
        </div>
        <div class="games-grid">
          ${this.games.map(game => this.gameCard.render(game)).join('')}
        </div>
      </main>
    `;
  }

  renderLoading(): string {
    return `
      <main id="games-container">
        <div class="loading">
          <div class="spinner"></div>
          <p class="text-lg font-medium">Loading today's games...</p>
          <p class="text-gray-400 text-sm">Fetching latest NBA data</p>
        </div>
      </main>
    `;
  }
}
