package com.example.data.model

enum class VideoSceneType {
    STOCK_OWNERSHIP,
    PONZI_FRAUD_TRAP,
    COMPOUND_INTEREST,
    INFLATION_VS_INVESTING,
    DIVERSIFICATION,
    PSYCHOLOGY_FOMO,
    PE_VALUATION,
    DIVIDENDS_AND_BONDS,
    RISK_STOP_LOSS
}

data class VideoCaption(
    val startProgress: Float,
    val endProgress: Float,
    val headline: String,
    val subtitle: String
)

data class LessonSection(
    val title: String,
    val content: String,
    val realExample: String
)

data class VideoQuiz(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class VideoLesson(
    val id: String,
    val title: String,
    val durationSeconds: Int,
    val category: String,
    val xpReward: Long,
    val sceneType: VideoSceneType,
    val accentHexLabel: String,
    val keyFormula: String,
    val captions: List<VideoCaption>,
    val detailedSections: List<LessonSection>,
    val practicalChecklist: List<String>,
    val quizzes: List<VideoQuiz>
)

data class StockAsset(
    val symbol: String,
    val name: String,
    val sector: String,
    val currency: String,
    val peRatio: Double,
    val riskLabel: String,
    val shortFact: String,
    val currentPrice: Double,
    val changePercent: Double,
    val priceHistory: List<Double>,
    val isLiveMarketData: Boolean = false
)

data class ScenarioDayQuote(
    val dayNumber: Int,
    val dateLabel: String,
    val headline: String,
    val pricesBySymbol: Map<String, Double>
)

data class MarketScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val realBasisNote: String,
    val initialCash: Double,
    val symbols: List<String>,
    val days: List<ScenarioDayQuote>
)

enum class FeedbackSeverity {
    MISTAKE,
    GOOD_MOVE,
    MENTOR_TIP
}

data class SimulationFeedbackEvent(
    val id: String,
    val dayNumber: Int,
    val severity: FeedbackSeverity,
    val title: String,
    val explanation: String,
    val ruleLabel: String,
    val disciplineDelta: Int
)

data class HoldingPosition(
    val symbol: String,
    val shares: Double,
    val avgBuyPrice: Double
)

data class TradeRecord(
    val dayNumber: Int,
    val symbol: String,
    val isBuy: Boolean,
    val shares: Double,
    val price: Double
)

data class DueDiligenceCase(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val sourceInfo: String,
    val returnPromise: String,
    val transparencyAndLiquidity: String,
    val isCredible: Boolean,
    val verdictTitle: String,
    val explanation: String,
    val xpReward: Long
)
