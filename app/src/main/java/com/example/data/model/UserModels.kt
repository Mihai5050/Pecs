package com.example.data.model

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Investitor Pecunia",
    val avatarIndex: Int = 0,
    val leagueCode: String = "BURSA1",
    val xp: Long = 0L,
    val coins: Long = 100L,
    val streakDays: Long = 1L,
    val lastActiveDate: String = "",
    val dailyChallengeDate: String = "",
    val completedVideoIds: List<String> = emptyList(),
    val unlockedBadges: List<String> = emptyList(),
    val completedDailyIds: List<String> = emptyList(),
    val simulationsCompleted: Long = 0L,
    val mistakesCorrected: Long = 0L,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class SimulationRun(
    val id: String = "",
    val userId: String = "",
    val scenarioId: String = "",
    val scenarioTitle: String = "",
    val finalPortfolioValue: Double = 0.0,
    val returnPercent: Double = 0.0,
    val disciplineScore: Long = 0L,
    val mistakesCount: Long = 0L,
    val xpEarned: Long = 0L,
    val feedbackSummary: String = "",
    val createdAtMillis: Long = 0L
)

data class WeeklyLeaderboardEntry(
    val id: String = "",
    val userId: String = "",
    val weekKey: String = "",
    val displayName: String = "",
    val avatarIndex: Int = 0,
    val leagueCode: String = "BURSA1",
    val weeklyXp: Long = 0L,
    val bestReturnPercent: Double = 0.0,
    val disciplineScore: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val requirementLabel: String,
    val category: String
)

data class DailyChallengeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Long,
    val coinReward: Long,
    val targetMode: AppMode
)

enum class AppMode {
    HOME,
    VIDEOS,
    SIMULATOR,
    ARENA
}

data class InvestorRank(
    val level: Int,
    val title: String,
    val currentLevelMinXp: Long,
    val nextLevelXp: Long
) {
    val progress: Float
        get() {
            val span = (nextLevelXp - currentLevelMinXp).coerceAtLeast(1L)
            return ((currentXpInLevel).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    var currentXpInLevel: Long = 0L
}

fun calculateInvestorRank(xp: Long): InvestorRank {
    val thresholds = listOf(
        0L to "Începător Bursier",
        150L to "Explorator Piață",
        400L to "Analist Junior",
        800L to "Strateg ETF",
        1400L to "Trader Disciplinat",
        2200L to "Guru Pecunia"
    )
    var levelIdx = 0
    for (i in thresholds.indices) {
        if (xp >= thresholds[i].first) levelIdx = i
    }
    val currentMin = thresholds[levelIdx].first
    val nextMin = if (levelIdx + 1 < thresholds.size) thresholds[levelIdx + 1].first else currentMin + 1000L
    return InvestorRank(
        level = levelIdx + 1,
        title = thresholds[levelIdx].second,
        currentLevelMinXp = currentMin,
        nextLevelXp = nextMin
    ).apply {
        currentXpInLevel = (xp - currentMin).coerceAtLeast(0L)
    }
}
