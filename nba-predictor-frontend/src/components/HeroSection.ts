export class HeroSection {
  render(): string {
    return `
      <section class="text-center mb-24">
        <h2 class="text-6xl font-extrabold mb-8" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;">
          Today's NBA Games
        </h2>
        <p class="text-xl text-gray-300 mb-16 max-w-3xl mx-auto leading-relaxed">
          Select any game below to see AI-powered predictions
        </p>
      </section>
    `;
  }
}
