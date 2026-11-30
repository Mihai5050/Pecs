package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppMode
import com.example.data.model.FeedbackSeverity
import com.example.data.model.HoldingPosition
import com.example.data.model.MarketScenario
import com.example.data.model.SimulationFeedbackEvent
import com.example.data.model.SimulationRun
import com.example.data.model.StockAsset
import com.example.data.model.TradeRecord
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyLeaderboardEntry
import com.example.data.repository.BursIqRepository
import com.example.data.simulation.MarketCatalog
import com.example.data.simulation.SimulationFeedbackEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActiveSimulationState(
    val scenario: MarketScenario,
    val dayIndex: Int = 0,
    val cash: Double = scenario.initialCash,
    val holdings: Map<String, HoldingPosition> = emptyMap(),
    val tradeHistory: List<TradeRecord> = emptyList(),
    val feedbackLog: List<SimulationFeedbackEvent> = emptyList(),
    val latestPopupFeedback: SimulationFeedbackEvent? = null,
    val disciplineScore: Int = 100,
    val isCompleted: Boolean = false,
    val isSavingResult: Boolean = false,
    val newlyUnlockedBadges: List<String> = emptyList(),
    val earnedXpOnCompletion: Long = 0L,
    val finalSummary: String = ""
) {
    val currentDayQuote get() = scenario.days[dayIndex.coerceIn(0, scenario.days.lastIndex)]

    fun totalPortfolioValue(): Double {
        val prices = currentDayQuote.pricesBySymbol
        val holdingsValue = holdings.values.sumOf { pos ->
            pos.shares * (prices[pos.symbol] ?: pos.avgBuyPrice)
        }
        return cash + holdingsValue
    }

    fun returnPercent(): Double {
        val total = totalPortfolioValue()
        return ((total - scenario.initialCash) / scenario.initialCash) * 100.0
    }
}

class MainViewModel(
    private val repository: BursIqRepository,
    private val currentUserId: String,
    accountDisplayName: String?
) : ViewModel() {

    val currentWeekKey: String = repository.currentWeekKey()
    val todayDateKey: String = repository.currentDateKey()

    val userProfileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", error)
            emit(UiState.Error(error.message ?: "Eroare la încărcarea profilului"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val simulationHistoryState: StateFlow<List<SimulationRun>> = repository.observeSimulationHistory(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing simulation history", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val leaderboardState: StateFlow<UiState<List<WeeklyLeaderboardEntry>>> = repository
        .observeWeeklyLeaderboard(currentWeekKey)
        .map<List<WeeklyLeaderboardEntry>, UiState<List<WeeklyLeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing weekly leaderboard", error)
            emit(UiState.Error(error.message ?: "Nu s-a putut încărca clasamentul"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _liveAssets = MutableStateFlow(MarketCatalog.defaultAssets)
    val liveAssets: StateFlow<List<StockAsset>> = _liveAssets.asStateFlow()

    private val _isRefreshingMarket = MutableStateFlow(false)
    val isRefreshingMarket: StateFlow<Boolean> = _isRefreshingMarket.asStateFlow()

    private val _activeSimulation = MutableStateFlow(
        ActiveSimulationState(scenario = MarketCatalog.scenarios.first())
    )
    val activeSimulation: StateFlow<ActiveSimulationState> = _activeSimulation.asStateFlow()

    private val _rewardToast = MutableStateFlow<String?>(null)
    val rewardToast: StateFlow<String?> = _rewardToast.asStateFlow()

    private val _selectedMode = MutableStateFlow(AppMode.HOME)
    val selectedMode: StateFlow<AppMode> = _selectedMode.asStateFlow()

    private val _dueDiligenceResults = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val dueDiligenceResults: StateFlow<Map<String, Boolean>> = _dueDiligenceResults.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized(currentUserId, accountDisplayName)
        }
        refreshLiveMarket()
    }

    fun selectMode(mode: AppMode) {
        _selectedMode.value = mode
    }

    fun dismissToast() {
        _rewardToast.value = null
    }

    fun refreshLiveMarket() {
        viewModelScope.launch {
            _isRefreshingMarket.value = true
            try {
                _liveAssets.value = repository.fetchRealMarketAssets()
            } finally {
                _isRefreshingMarket.value = false
            }
        }
    }

    fun completeVideoQuiz(videoId: String, xpReward: Long) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.completeVideoLesson(currentUserId, profile, videoId, xpReward)
            if (res.isSuccess) {
                val alreadyDone = profile.completedVideoIds.contains(videoId)
                _rewardToast.value = if (alreadyDone) {
                    "Recapitulare finalizată: +10 XP & +5 Monede!"
                } else {
                    "Lecție video finalizată! +$xpReward XP & +30 Monede!"
                }
            } else {
                _rewardToast.value = "Nu am putut salva progresul. Încearcă din nou."
            }
        }
    }

    fun claimDailyChallenge(challengeId: String, xpReward: Long, coinReward: Long) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.claimDailyChallenge(currentUserId, profile, challengeId, xpReward, coinReward)
            if (res.isSuccess) {
                _rewardToast.value = "Provocare zilnică completă! +$xpReward XP & +$coinReward Monede"
            }
        }
    }

    fun evaluateDueDiligenceCase(caseId: String, userSaysCredible: Boolean) {
        val target = MarketCatalog.dueDiligenceCases.firstOrNull { it.id == caseId } ?: return
        val alreadyEvaluated = _dueDiligenceResults.value.containsKey(caseId)
        val isCorrect = (userSaysCredible == target.isCredible)
        _dueDiligenceResults.update { it + (caseId to isCorrect) }

        if (!alreadyEvaluated) {
            val profile = (userProfileState.value as? UiState.Success)?.data ?: return
            val xp = if (isCorrect) target.xpReward else 10L
            val coins = if (isCorrect) 20L else 5L
            viewModelScope.launch {
                val res = repository.awardStudyProgress(currentUserId, profile, xp, coins)
                if (res.isSuccess) {
                    _rewardToast.value = if (isCorrect) {
                        "Analiză corectă! +$xp XP & +$coins Monede"
                    } else {
                        "Ai învățat din analiză: +$xp XP & +$coins Monede"
                    }
                }
            }
        }
    }

    fun updateProfileSettings(displayName: String, leagueCode: String, avatarIndex: Int) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.updateProfileSettings(currentUserId, profile, displayName, leagueCode, avatarIndex)
            if (res.isSuccess) {
                _rewardToast.value = "Profil și ligă actualizate în Arenă!"
            } else {
                _rewardToast.value = "Eroare la actualizarea profilului."
            }
        }
    }

    fun startScenario(scenario: MarketScenario) {
        _activeSimulation.value = ActiveSimulationState(scenario = scenario)
    }

    fun dismissFeedbackPopup() {
        _activeSimulation.update { it.copy(latestPopupFeedback = null) }
    }

    fun buyAssetInSimulation(symbol: String, budgetAmountRon: Double) {
        _activeSimulation.update { sim ->
            if (sim.isCompleted || budgetAmountRon <= 0.0) return@update sim
            val spend = budgetAmountRon.coerceAtMost(sim.cash)
            if (spend < 10.0) return@update sim

            val price = sim.currentDayQuote.pricesBySymbol[symbol] ?: return@update sim
            if (price <= 0.0) return@update sim

            val boughtShares = spend / price
            val newCash = (sim.cash - spend).coerceAtLeast(0.0)
            val prevPos = sim.holdings[symbol]
            val newPos = if (prevPos == null) {
                HoldingPosition(symbol = symbol, shares = boughtShares, avgBuyPrice = price)
            } else {
                val totalShares = prevPos.shares + boughtShares
                val weightedAvg = ((prevPos.shares * prevPos.avgBuyPrice) + spend) / totalShares
                HoldingPosition(symbol = symbol, shares = totalShares, avgBuyPrice = weightedAvg)
            }
            val updatedHoldings = sim.holdings.toMutableMap().apply { put(symbol, newPos) }
            val updatedTrades = sim.tradeHistory + TradeRecord(
                dayNumber = sim.currentDayQuote.dayNumber,
                symbol = symbol,
                isBuy = true,
                shares = boughtShares,
                price = price
            )

            val totalVal = newCash + updatedHoldings.values.sumOf {
                it.shares * (sim.currentDayQuote.pricesBySymbol[it.symbol] ?: it.avgBuyPrice)
            }

            val feedback = SimulationFeedbackEngine.evaluateBuy(
                dayIndex = sim.dayIndex,
                days = sim.scenario.days,
                symbol = symbol,
                buyValue = spend,
                cashAfterBuy = newCash,
                totalPortfolioValue = totalVal,
                holdingsAfterBuy = updatedHoldings,
                tradeHistory = updatedTrades
            )

            val nextDiscipline = (sim.disciplineScore + (feedback?.disciplineDelta ?: 0)).coerceIn(0, 100)
            val nextLog = if (feedback != null) listOf(feedback) + sim.feedbackLog else sim.feedbackLog

            sim.copy(
                cash = newCash,
                holdings = updatedHoldings,
                tradeHistory = updatedTrades,
                feedbackLog = nextLog,
                latestPopupFeedback = feedback,
                disciplineScore = nextDiscipline
            )
        }
    }

    fun sellAssetInSimulation(symbol: String, fraction: Double) {
        _activeSimulation.update { sim ->
            if (sim.isCompleted) return@update sim
            val pos = sim.holdings[symbol] ?: return@update sim
            val price = sim.currentDayQuote.pricesBySymbol[symbol] ?: return@update sim
            val sharesToSell = (pos.shares * fraction.coerceIn(0.1, 1.0))
            if (sharesToSell <= 0.0) return@update sim

            val proceeds = sharesToSell * price
            val newCash = sim.cash + proceeds
            val remainingShares = pos.shares - sharesToSell
            val updatedHoldings = sim.holdings.toMutableMap()
            if (remainingShares <= 0.0001) {
                updatedHoldings.remove(symbol)
            } else {
                updatedHoldings[symbol] = pos.copy(shares = remainingShares)
            }

            val updatedTrades = sim.tradeHistory + TradeRecord(
                dayNumber = sim.currentDayQuote.dayNumber,
                symbol = symbol,
                isBuy = false,
                shares = sharesToSell,
                price = price
            )

            val feedback = SimulationFeedbackEngine.evaluateSell(
                dayIndex = sim.dayIndex,
                days = sim.scenario.days,
                symbol = symbol,
                sellPrice = price,
                avgBuyPrice = pos.avgBuyPrice,
                tradeHistory = updatedTrades
            )

            val nextDiscipline = (sim.disciplineScore + (feedback?.disciplineDelta ?: 0)).coerceIn(0, 100)
            val nextLog = if (feedback != null) listOf(feedback) + sim.feedbackLog else sim.feedbackLog

            sim.copy(
                cash = newCash,
                holdings = updatedHoldings,
                tradeHistory = updatedTrades,
                feedbackLog = nextLog,
                latestPopupFeedback = feedback,
                disciplineScore = nextDiscipline
            )
        }
    }

    fun advanceSimulationDay() {
        val current = _activeSimulation.value
        if (current.isCompleted) return

        val totalVal = current.totalPortfolioValue()
        val alreadyRules = current.feedbackLog.map { it.ruleLabel }.toSet()
        val dayAdvanceFeedback = SimulationFeedbackEngine.evaluateDayAdvance(
            dayIndex = current.dayIndex,
            days = current.scenario.days,
            cash = current.cash,
            totalPortfolioValue = totalVal,
            holdings = current.holdings,
            alreadyTriggeredRules = alreadyRules,
            tradeHistory = current.tradeHistory
        )

        val updatedScore = (current.disciplineScore + (dayAdvanceFeedback?.disciplineDelta ?: 0)).coerceIn(0, 100)
        val updatedLog = if (dayAdvanceFeedback != null) listOf(dayAdvanceFeedback) + current.feedbackLog else current.feedbackLog

        val nextDay = current.dayIndex + 1
        if (nextDay < current.scenario.days.size) {
            _activeSimulation.update {
                it.copy(
                    dayIndex = nextDay,
                    feedbackLog = updatedLog,
                    latestPopupFeedback = dayAdvanceFeedback,
                    disciplineScore = updatedScore
                )
            }
        } else {
            _activeSimulation.update {
                it.copy(
                    feedbackLog = updatedLog,
                    latestPopupFeedback = null,
                    disciplineScore = updatedScore
                )
            }
            finalizeSimulation()
        }
    }

    private fun finalizeSimulation() {
        val sim = _activeSimulation.value
        if (sim.isCompleted) return
        val finalVal = sim.totalPortfolioValue()
        val retPct = sim.returnPercent()
        val mistakes = sim.feedbackLog.filter { it.severity == FeedbackSeverity.MISTAKE }
        val distinctBought = sim.tradeHistory.filter { it.isBuy }.map { it.symbol }.distinct().size
        val bonusForDiversification = if (distinctBought >= 3) 20L else 0L
        val xpEarned = (60L + (sim.disciplineScore / 2).toLong() + bonusForDiversification + if (retPct > 0) 25L else 0L)
        val summary = SimulationFeedbackEngine.buildFinalSummary(
            returnPercent = retPct,
            disciplineScore = sim.disciplineScore,
            mistakes = mistakes,
            distinctAssetsBought = distinctBought
        )

        _activeSimulation.update {
            it.copy(
                isCompleted = true,
                isSavingResult = true,
                earnedXpOnCompletion = xpEarned,
                finalSummary = summary
            )
        }

        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = repository.recordSimulationRun(
                uid = currentUserId,
                profile = profile,
                scenarioId = sim.scenario.id,
                scenarioTitle = sim.scenario.title,
                finalPortfolioValue = finalVal,
                returnPercent = retPct,
                disciplineScore = sim.disciplineScore,
                mistakesCount = mistakes.size,
                distinctAssetsCount = distinctBought,
                xpEarned = xpEarned,
                feedbackSummary = summary
            )
            _activeSimulation.update {
                it.copy(
                    isSavingResult = false,
                    newlyUnlockedBadges = res.getOrDefault(emptyList())
                )
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
