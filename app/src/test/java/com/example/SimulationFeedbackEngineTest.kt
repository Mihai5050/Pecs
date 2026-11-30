package com.example

import com.example.data.model.FeedbackSeverity
import com.example.data.model.HoldingPosition
import com.example.data.model.ScenarioDayQuote
import com.example.data.model.TradeRecord
import com.example.data.model.calculateInvestorRank
import com.example.data.simulation.MarketCatalog
import com.example.data.simulation.SimulationFeedbackEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationFeedbackEngineTest {

    private val sampleDays = listOf(
        ScenarioDayQuote(1, "Ziua 1", "Start", mapOf("NVDA" to 100.0, "SPY" to 500.0, "ALFA" to 100.0)),
        ScenarioDayQuote(2, "Ziua 2", "Surge", mapOf("NVDA" to 110.0, "SPY" to 502.0, "ALFA" to 115.0)),
        ScenarioDayQuote(3, "Ziua 3", "Drop 1", mapOf("NVDA" to 92.0, "SPY" to 498.0, "ALFA" to 130.0)),
        ScenarioDayQuote(4, "Ziua 4", "Drop 2", mapOf("NVDA" to 85.0, "SPY" to 496.0, "ALFA" to 40.0)),
        ScenarioDayQuote(5, "Ziua 5", "Collapse", mapOf("NVDA" to 89.0, "SPY" to 501.0, "ALFA" to 30.0))
    )

    @Test
    fun detectsFomoBuyAfterSharpJump() {
        val holdings = mapOf(
            "SPY" to HoldingPosition("SPY", 10.0, 500.0),
            "NVDA" to HoldingPosition("NVDA", 25.0, 110.0)
        )
        val event = SimulationFeedbackEngine.evaluateBuy(
            dayIndex = 1,
            days = sampleDays,
            symbol = "NVDA",
            buyValue = 2750.0,
            cashAfterBuy = 2250.0,
            totalPortfolioValue = 10000.0,
            holdingsAfterBuy = holdings,
            tradeHistory = listOf(TradeRecord(2, "NVDA", true, 25.0, 110.0))
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("FOMO"))
    }

    @Test
    fun detectsPonziTrapOnAlfa() {
        val holdings = mapOf("ALFA" to HoldingPosition("ALFA", 10.0, 100.0))
        val event = SimulationFeedbackEngine.evaluateBuy(
            dayIndex = 0,
            days = sampleDays,
            symbol = "ALFA",
            buyValue = 1000.0,
            cashAfterBuy = 9000.0,
            totalPortfolioValue = 10000.0,
            holdingsAfterBuy = holdings,
            tradeHistory = listOf(TradeRecord(1, "ALFA", true, 10.0, 100.0))
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Verifică Sursa"))
    }

    @Test
    fun detectsFallingKnifeOnConsecutiveDrops() {
        val holdings = mapOf(
            "SPY" to HoldingPosition("SPY", 10.0, 500.0),
            "NVDA" to HoldingPosition("NVDA", 30.0, 85.0)
        )
        val event = SimulationFeedbackEngine.evaluateBuy(
            dayIndex = 3,
            days = sampleDays,
            symbol = "NVDA",
            buyValue = 2550.0,
            cashAfterBuy = 2450.0,
            totalPortfolioValue = 10000.0,
            holdingsAfterBuy = holdings,
            tradeHistory = listOf(TradeRecord(4, "NVDA", true, 30.0, 85.0))
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Falling Knife"))
    }

    @Test
    fun detectsPanicSellAfterDip() {
        val event = SimulationFeedbackEngine.evaluateSell(
            dayIndex = 2,
            days = sampleDays,
            symbol = "NVDA",
            sellPrice = 92.0,
            avgBuyPrice = 110.0,
            tradeHistory = listOf(
                TradeRecord(1, "NVDA", true, 10.0, 110.0),
                TradeRecord(3, "NVDA", false, 10.0, 92.0)
            )
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Panic"))
    }

    @Test
    fun detectsDispositionEffectOnEarlyWinnerSale() {
        val event = SimulationFeedbackEngine.evaluateSell(
            dayIndex = 2,
            days = sampleDays,
            symbol = "SPY",
            sellPrice = 507.0,
            avgBuyPrice = 500.0,
            tradeHistory = listOf(
                TradeRecord(1, "SPY", true, 5.0, 500.0),
                TradeRecord(3, "SPY", false, 5.0, 507.0)
            )
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Dispoziție"))
    }

    @Test
    fun detectsCashParalysisOnDayAdvance() {
        val event = SimulationFeedbackEngine.evaluateDayAdvance(
            dayIndex = 2,
            days = sampleDays,
            cash = 10000.0,
            totalPortfolioValue = 10000.0,
            holdings = emptyMap(),
            alreadyTriggeredRules = emptySet()
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.MISTAKE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Inflației"))
    }

    @Test
    fun rewardsAvoidingAlfaTrapByDayFive() {
        val holdings = mapOf("SPY" to HoldingPosition("SPY", 10.0, 500.0))
        val event = SimulationFeedbackEngine.evaluateDayAdvance(
            dayIndex = 4,
            days = sampleDays,
            cash = 5000.0,
            totalPortfolioValue = 10000.0,
            holdings = holdings,
            alreadyTriggeredRules = emptySet(),
            tradeHistory = listOf(TradeRecord(1, "SPY", true, 10.0, 500.0))
        )
        assertNotNull(event)
        assertEquals(FeedbackSeverity.GOOD_MOVE, event!!.severity)
        assertTrue(event.ruleLabel.contains("Spirit Critic"))
        assertTrue(event.disciplineDelta > 0)
    }

    @Test
    fun catalogHasDetailedLessonsEmergencyFundAndDueDiligenceCases() {
        assertTrue(MarketCatalog.videoLessons.size >= 9)
        assertTrue(MarketCatalog.videoLessons.any { it.id == "vid_fni_caritas" })
        assertTrue(MarketCatalog.videoLessons.all { it.quizzes.size >= 4 && it.detailedSections.size >= 2 })
        assertTrue(MarketCatalog.scenarios.size >= 6)

        val firstLesson = MarketCatalog.videoLessons.first { it.id == "vid_actions" }
        val lessonText = (firstLesson.detailedSections.map { it.title + " " + it.content } +
            firstLesson.captions.map { it.headline + " " + it.subtitle }).joinToString(" ").lowercase()
        assertTrue(lessonText.contains("fondul de urgență") || lessonText.contains("fond de urgență"))

        assertTrue(MarketCatalog.dueDiligenceCases.size >= 6)
        assertTrue(MarketCatalog.dueDiligenceCases.any { it.isCredible })
        assertTrue(MarketCatalog.dueDiligenceCases.any { !it.isCredible })
        assertEquals(1, MarketCatalog.dueDiligenceCases.map { it.xpReward }.distinct().size)
        assertEquals(30L, MarketCatalog.dueDiligenceCases.first().xpReward)

        assertTrue(MarketCatalog.videoLessons.all { lesson ->
            lesson.quizzes.map { it.correctIndex }.distinct().size >= 2
        })
        assertTrue(MarketCatalog.videoLessons.flatMap { it.quizzes }.any { it.correctIndex == 2 })

        val fraudScenario = MarketCatalog.scenarios.first { it.id == "fomo_hype_bubble" }
        assertTrue(!fraudScenario.title.lowercase().contains("piața reală"))
        val earlyClues = fraudScenario.days.take(4).joinToString(" ") { it.headline }.lowercase()
        assertTrue(!earlyClues.contains("fraudă") && !earlyClues.contains("ponzi") && !earlyClues.contains("fni"))
    }

    @Test
    fun calculatesInvestorRankProgression() {
        val rank1 = calculateInvestorRank(50L)
        val rank3 = calculateInvestorRank(450L)
        assertEquals(1, rank1.level)
        assertEquals(3, rank3.level)
    }
}
