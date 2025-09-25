# NBA Predictor 🏀

An AI-powered NBA game prediction application that provides real-time predictions, team statistics, and injury impact analysis.

## Features

- 🤖 **AI-Powered Predictions** - Advanced machine learning algorithms for accurate game predictions
- 📊 **Real-time Data** - Live NBA statistics and team performance metrics
- ⚡ **Instant Results** - Lightning-fast prediction generation
- 🏥 **Injury Impact** - Real-time injury updates affecting predictions
- 📱 **Modern UI** - Beautiful, responsive web interface
- 🔄 **Auto-refresh** - Dynamic updates and live data

## Tech Stack

### Frontend
- **TypeScript** - Type-safe development
- **HTML5/CSS3** - Modern web standards
- **Responsive Design** - Mobile-friendly interface

### Backend
- **Java Spring Boot** - Robust server framework
- **Python** - Machine learning models
- **H2 Database** - In-memory data storage
- **RESTful APIs** - Clean API architecture

### Machine Learning
- **XGBoost** - Gradient boosting for predictions
- **Random Forest** - Ensemble learning
- **Neural Networks** - Deep learning models
- **SVM** - Support Vector Machines
- **Logistic Regression** - Statistical modeling

## Getting Started

### Prerequisites
- Java 17+
- Node.js 16+
- Python 3.8+
- Maven 3.6+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/EsmailMazin/nba-predictor.git
   cd nba-predictor
   ```

2. **Backend Setup**
   ```bash
   cd nba-predictor-backend
   mvn clean install
   mvn spring-boot:run
   ```

3. **Frontend Setup**
   ```bash
   cd nba-predictor-frontend
   npm install
   npm run dev
   ```

4. **Access the application**
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8080

## Usage

1. **View Today's Games** - See all scheduled NBA games
2. **Get Predictions** - Click any game for AI-powered predictions
3. **Search Teams** - Use the search feature for custom matchups
4. **Real-time Updates** - Predictions update automatically

## API Endpoints

- `GET /api/games/today` - Get today's games
- `GET /api/games/{homeTeam}/{awayTeam}/predict` - Get prediction
- `GET /api/injuries/recent` - Get recent injuries

## Project Structure

```
nba-predictor/
├── nba-predictor-frontend/     # TypeScript frontend
├── nba-predictor-backend/      # Java Spring Boot backend
├── models/                     # ML model files
├── data/                       # Training data
└── ultra_accurate_predictor.py # Python ML script
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Author

**EsmailMazin** - [GitHub](https://github.com/EsmailMazin)

## Acknowledgments

- NBA API for game data
- ESPN API for live statistics
- Machine learning community for algorithms
