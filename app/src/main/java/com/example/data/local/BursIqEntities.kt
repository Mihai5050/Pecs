package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.SimulationRun
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyLeaderboardEntry

@Entity(
    tableName = "accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class AccountEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAtMillis: Long
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val avatarIndex: Int,
    val leagueCode: String,
    val xp: Long,
    val coins: Long,
    val streakDays: Long,
    val lastActiveDate: String,
    val dailyChallengeDate: String,
    val completedVideoIdsCsv: String,
    val unlockedBadgesCsv: String,
    val completedDailyIdsCsv: String,
    val simulationsCompleted: Long,
    val mistakesCorrected: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "simulation_runs",
    indices = [Index(value = ["userId"])]
)
data class SimulationRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val scenarioId: String,
    val scenarioTitle: String,
    val finalPortfolioValue: Double,
    val returnPercent: Double,
    val disciplineScore: Long,
    val mistakesCount: Long,
    val xpEarned: Long,
    val feedbackSummary: String,
    val createdAtMillis: Long
)

@Entity(
    tableName = "weekly_leaderboard",
    indices = [Index(value = ["weekKey"])]
)
data class WeeklyLeaderboardEntity(
    @PrimaryKey val entryId: String,
    val userId: String,
    val weekKey: String,
    val displayName: String,
    val avatarIndex: Int,
    val leagueCode: String,
    val weeklyXp: Long,
    val bestReturnPercent: Double,
    val disciplineScore: Long,
    val updatedAtMillis: Long
)

internal fun String.csvToList(): List<String> =
    if (isBlank()) emptyList() else split(",").map { it.trim() }.filter { it.isNotEmpty() }

internal fun List<String>.listToCsv(): String =
    distinct().joinToString(",")

fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
    id = userId,
    userId = userId,
    displayName = displayName,
    avatarIndex = avatarIndex,
    leagueCode = leagueCode,
    xp = xp,
    coins = coins,
    streakDays = streakDays,
    lastActiveDate = lastActiveDate,
    dailyChallengeDate = dailyChallengeDate,
    completedVideoIds = completedVideoIdsCsv.csvToList(),
    unlockedBadges = unlockedBadgesCsv.csvToList(),
    completedDailyIds = completedDailyIdsCsv.csvToList(),
    simulationsCompleted = simulationsCompleted,
    mistakesCorrected = mistakesCorrected,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun SimulationRunEntity.toDomain(): SimulationRun = SimulationRun(
    id = id.toString(),
    userId = userId,
    scenarioId = scenarioId,
    scenarioTitle = scenarioTitle,
    finalPortfolioValue = finalPortfolioValue,
    returnPercent = returnPercent,
    disciplineScore = disciplineScore,
    mistakesCount = mistakesCount,
    xpEarned = xpEarned,
    feedbackSummary = feedbackSummary,
    createdAtMillis = createdAtMillis
)

fun WeeklyLeaderboardEntity.toDomain(): WeeklyLeaderboardEntry = WeeklyLeaderboardEntry(
    id = entryId,
    userId = userId,
    weekKey = weekKey,
    displayName = displayName,
    avatarIndex = avatarIndex,
    leagueCode = leagueCode,
    weeklyXp = weeklyXp,
    bestReturnPercent = bestReturnPercent,
    disciplineScore = disciplineScore,
    updatedAtMillis = updatedAtMillis
)
