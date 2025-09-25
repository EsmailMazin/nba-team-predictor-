export class Header {
  constructor() {
    // No longer need to store callbacks since we use global window methods
  }

  private getCurrentDate(): string {
    const now = new Date();
    return now.getDate().toString();
  }

  render(): string {
    return `
      <header style="background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255, 255, 255, 0.1); padding: 2rem 0; margin-bottom: 4rem;">
        <div class="container mx-auto px-6">
          <div class="flex items-center justify-between">
            <!-- Logo and Title Section -->
            <div class="flex items-center gap-6">
              <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 1.8rem; box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);">🏀</div>
              <div>
                <h1 class="text-5xl font-extrabold" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; margin: 0;">NBA Predictor</h1>
                <p class="text-gray-300 text-base font-medium mt-1">AI-Powered Game Predictions</p>
              </div>
            </div>
            
            <!-- Navigation Buttons -->
            <div class="flex gap-4">
              <button class="btn btn-secondary" onclick="window.nbaApp.showTeamSearch()" style="background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.2); padding: 0.75rem 1.5rem; min-width: 140px; display: flex; align-items: center; justify-content: center; gap: 0.5rem; border-radius: 12px; transition: all 0.3s ease; font-weight: 500;">
                <span style="font-size: 1.1rem;">🔍</span>
                Search Teams
              </button>
              <button class="btn btn-secondary" onclick="window.nbaApp.loadTodaysGames()" style="background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2)); border: 1px solid rgba(102, 126, 234, 0.3); padding: 0.75rem 1.5rem; min-width: 140px; display: flex; align-items: center; justify-content: center; gap: 0.5rem; border-radius: 12px; transition: all 0.3s ease; font-weight: 500;">
                <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" style="width: 1.1rem; height: 1.1rem; color: white;">
                  <path stroke-linecap="round" stroke-linejoin="round" d="M6.75 3v2.25M17.25 3v2.25M3 18.75V7.5a2.25 2.25 0 0 1 2.25-2.25h13.5A2.25 2.25 0 0 1 21 7.5v11.25m-18 0A2.25 2.25 0 0 0 5.25 21h13.5A2.25 2.25 0 0 0 21 18.75m-18 0v-7.5A2.25 2.25 0 0 1 5.25 9h13.5A2.25 2.25 0 0 1 21 11.25v7.5" />
                </svg>
                <span style="font-size: 0.85rem; font-weight: 600;">${this.getCurrentDate()}</span>
                Refresh Games
              </button>
            </div>
          </div>
        </div>
      </header>
    `;
  }

}
