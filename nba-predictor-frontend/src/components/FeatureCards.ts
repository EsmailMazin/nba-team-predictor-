export class FeatureCards {
  render(): string {
    return `
      <div class="flex justify-center items-center mb-24" style="max-width: 1600px; margin: 0 auto; gap: 3rem;">
        <div class="card" style="padding: 2rem 2.5rem; display: flex; align-items: center; gap: 1.5rem; flex: 1; max-width: 400px; border: 1px solid rgba(255, 107, 107, 0.2); background: rgba(255, 107, 107, 0.05);">
          <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #ff6b6b, #ff8e53); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 2rem;">📈</div>
          <div>
            <h3 class="font-semibold text-2xl text-white">ML-Powered</h3>
            <p class="text-gray-300 text-lg">Advanced algorithms</p>
          </div>
        </div>
        <div class="card" style="padding: 2rem 2.5rem; display: flex; align-items: center; gap: 1.5rem; flex: 1; max-width: 400px; border: 1px solid rgba(78, 205, 196, 0.2); background: rgba(78, 205, 196, 0.05);">
          <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #4ecdc4, #44a08d); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 2rem;">🏀</div>
          <div>
            <h3 class="font-semibold text-2xl text-white">Real-time Data</h3>
            <p class="text-gray-300 text-lg">Live NBA statistics</p>
          </div>
        </div>
        <div class="card" style="padding: 2rem 2.5rem; display: flex; align-items: center; gap: 1.5rem; flex: 1; max-width: 400px; border: 1px solid rgba(69, 183, 209, 0.2); background: rgba(69, 183, 209, 0.05);">
          <div style="width: 4rem; height: 4rem; background: linear-gradient(135deg, #45b7d1, #96ceb4); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 2rem;">⚡</div>
          <div>
            <h3 class="font-semibold text-2xl text-white">Instant Results</h3>
            <p class="text-gray-300 text-lg">Lightning fast predictions</p>
          </div>
        </div>
      </div>
    `;
  }
}
