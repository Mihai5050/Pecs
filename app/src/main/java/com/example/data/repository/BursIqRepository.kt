package com.example.data.repository

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AccountEntity
import com.example.data.local.BursIqDao
import com.example.data.local.BursIqDatabase
import com.example.data.local.SimulationRunEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeeklyLeaderboardEntity
import com.example.data.local.listToCsv
import com.example.data.local.toDomain
import com.example.data.model.SimulationRun
import com.example.data.model.StockAsset
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyLeaderboardEntry
import com.example.data.network.YahooFinanceApi
import com.example.data.simulation.MarketCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "bursiq_session")

class BursIqRepository(
    private val context: Context,
    private val dao: BursIqDao = BursIqDatabase.getInstance(context).bursIqDao(),
    private val yahooApi: YahooFinanceApi = YahooFinanceApi.create()
) {
    private val activeUidKey = stringPreferencesKey("active_user_uid")

    val activeUserIdFlow: Flow<String?> = context.applicationContext.authDataStore.data
        .map { prefs -> prefs[activeUidKey]?.takeIf { it.isNotBlank() } }

    fun currentDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentWeekKey(): String {
        val cal = Calendar.getInstance(Locale.US)
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        return String.format(Locale.US, "%04d-W%02d", year, week)
    }

    suspend fun registerAccount(
        displayName: String,
        email: String,
        password: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanName = displayName.trim().ifBlank { "Investitor Pecunia" }.take(40)
            val cleanEmail = email.trim().lowercase(Locale.US)
            val existing = dao.getAccountByEmail(cleanEmail)
            if (existing != null) {
                return@withContext Result.failure(
                    IllegalStateException("Există deja un cont cu acest email. Folosește tab-ul «Intră în cont».")
                )
            }

            val uid = UUID.randomUUID().toString()
            val salt = generateSaltBase64()
            val hash = hashPassword(password, salt)
            val now = System.currentTimeMillis()

            dao.insertAccount(
                AccountEntity(
                    uid = uid,
                    email = cleanEmail,
                    displayName = cleanName,
                    passwordSalt = salt,
                    passwordHash = hash,
                    createdAtMillis = now
                )
            )

            ensureUserProfileInitialized(uid, cleanName)
            setActiveUserId(uid)
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInAccount(
        email: String,
        password: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase(Locale.US)
            val account = dao.getAccountByEmail(cleanEmail)
                ?: return@withContext Result.failure(
                    IllegalStateException("Nu există niciun cont cu acest email. Creează unul din tab-ul «Creează cont».")
                )

            val attemptedHash = hashPassword(password, account.passwordSalt)
            if (!MessageDigest.isEqual(attemptedHash.toByteArray(), account.passwordHash.toByteArray())) {
                return@withContext Result.failure(
                    IllegalStateException("Parola introdusă este incorectă.")
                )
            }

            ensureUserProfileInitialized(account.uid, account.displayName)
            setActiveUserId(account.uid)
            Result.success(account.uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs.remove(activeUidKey)
        }
    }

    private suspend fun setActiveUserId(uid: String) {
        context.applicationContext.authDataStore.edit { prefs ->
            prefs[activeUidKey] = uid
        }
    }

    suspend fun ensureUserProfileInitialized(
        uid: String,
        accountDisplayName: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val today = currentDateKey()
            val now = System.currentTimeMillis()
            val cleanName = (accountDisplayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Investitor Pecunia")
                .take(40)
            val existing = dao.getUserProfile(uid)

            if (existing == null) {
                val initialProfile = UserProfileEntity(
                    userId = uid,
                    displayName = cleanName,
                    avatarIndex = 0,
                    leagueCode = "BURSA1",
                    xp = 50L,
                    coins = 100L,
                    streakDays = 1L,
                    lastActiveDate = today,
                    dailyChallengeDate = today,
                    completedVideoIdsCsv = "",
                    unlockedBadgesCsv = "",
                    completedDailyIdsCsv = "",
                    simulationsCompleted = 0L,
                    mistakesCorrected = 0L,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                dao.upsertUserProfile(initialProfile)
                syncLeaderboardInternal(
                    uid = uid,
                    displayName = cleanName,
                    avatarIndex = 0,
                    leagueCode = "BURSA1",
                    weeklyXpDelta = 50L,
                    bestReturnPercent = 0.0,
                    disciplineScore = 100L
                )
            } else {
                var updated = existing
                var changed = false
                if (existing.lastActiveDate != today) {
                    val newStreak = computeNextStreak(existing.lastActiveDate, today, existing.streakDays)
                    val badges = existing.unlockedBadgesCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                    if (newStreak >= 3 && !badges.contains("streak_3")) {
                        badges.add("streak_3")
                    }
                    updated = updated.copy(
                        lastActiveDate = today,
                        streakDays = newStreak,
                        unlockedBadgesCsv = badges.listToCsv(),
                        updatedAtMillis = now
                    )
                    changed = true
                }
                if (existing.dailyChallengeDate != today) {
                    updated = updated.copy(
                        dailyChallengeDate = today,
                        completedDailyIdsCsv = "",
                        updatedAtMillis = now
                    )
                    changed = true
                }
                if (changed) {
                    dao.upsertUserProfile(updated)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun computeNextStreak(lastDate: String, today: String, currentStreak: Long): Long {
        if (lastDate.isBlank()) return 1L
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val prev = fmt.parse(lastDate) ?: return 1L
            val now = fmt.parse(today) ?: return 1L
            val diffDays = ((now.time - prev.time) / (1000L * 60L * 60L * 24L)).toInt()
            when {
                diffDays == 1 -> currentStreak + 1L
                diffDays <= 0 -> currentStreak.coerceAtLeast(1L)
                else -> 1L
            }
        } catch (_: Exception) {
            1L
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        dao.observeUserProfile(uid).map { it?.toDomain() }

    fun observeSimulationHistory(uid: String): Flow<List<SimulationRun>> =
        dao.observeSimulationRuns(uid).map { list -> list.map { it.toDomain() } }

    fun observeWeeklyLeaderboard(weekKey: String): Flow<List<WeeklyLeaderboardEntry>> =
        dao.observeWeeklyLeaderboard(weekKey).map { list -> list.map { it.toDomain() } }

    suspend fun completeVideoLesson(
        uid: String,
        profile: UserProfile,
        videoId: String,
        xpReward: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = dao.getUserProfile(uid) ?: return@withContext Result.failure(IllegalStateException("Profil inexistent"))
            val alreadyCompleted = profile.completedVideoIds.contains(videoId)
            val newVideos = if (alreadyCompleted) profile.completedVideoIds else (profile.completedVideoIds + videoId).distinct()
            val today = currentDateKey()
            val dailyList = if (profile.dailyChallengeDate == today) profile.completedDailyIds else emptyList()
            val newDaily = if (dailyList.contains("daily_video")) dailyList else (dailyList + "daily_video").distinct()

            val newBadges = profile.unlockedBadges.toMutableList()
            if (newVideos.size >= 3 && !newBadges.contains("video_scholar")) {
                newBadges.add("video_scholar")
            }

            val earnedXp = if (alreadyCompleted) 10L else xpReward
            val earnedCoins = if (alreadyCompleted) 5L else 30L

            dao.upsertUserProfile(
                entity.copy(
                    completedVideoIdsCsv = newVideos.listToCsv(),
                    completedDailyIdsCsv = newDaily.listToCsv(),
                    dailyChallengeDate = today,
                    unlockedBadgesCsv = newBadges.listToCsv(),
                    xp = entity.xp + earnedXp,
                    coins = entity.coins + earnedCoins,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )

            syncLeaderboardInternal(
                uid = uid,
                displayName = profile.displayName,
                avatarIndex = profile.avatarIndex,
                leagueCode = profile.leagueCode,
                weeklyXpDelta = earnedXp,
                bestReturnPercent = null,
                disciplineScore = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordSimulationRun(
        uid: String,
        profile: UserProfile,
        scenarioId: String,
        scenarioTitle: String,
        finalPortfolioValue: Double,
        returnPercent: Double,
        disciplineScore: Int,
        mistakesCount: Int,
        distinctAssetsCount: Int,
        xpEarned: Long,
        feedbackSummary: String
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            dao.insertSimulationRun(
                SimulationRunEntity(
                    userId = uid,
                    scenarioId = scenarioId,
                    scenarioTitle = scenarioTitle,
                    finalPortfolioValue = finalPortfolioValue,
                    returnPercent = returnPercent,
                    disciplineScore = disciplineScore.toLong(),
                    mistakesCount = mistakesCount.toLong(),
                    xpEarned = xpEarned,
                    feedbackSummary = feedbackSummary,
                    createdAtMillis = now
                )
            )

            val entity = dao.getUserProfile(uid) ?: return@withContext Result.success(emptyList())
            val newlyUnlocked = mutableListOf<String>()
            val badges = profile.unlockedBadges.toMutableList()
            fun unlock(badgeId: String) {
                if (!badges.contains(badgeId)) {
                    badges.add(badgeId)
                    newlyUnlocked.add(badgeId)
                }
            }
            unlock("first_step")
            if (mistakesCount == 0 && disciplineScore >= 85) unlock("no_panic")
            if (distinctAssetsCount >= 3) unlock("diversifier_pro")
            if (returnPercent >= 5.0) unlock("sniper_bvb")
            if (profile.mistakesCorrected + mistakesCount >= 3) unlock("mistake_learner")

            val today = currentDateKey()
            val dailyList = if (profile.dailyChallengeDate == today) profile.completedDailyIds else emptyList()
            val newDaily = if (dailyList.contains("daily_sim")) dailyList else (dailyList + "daily_sim").distinct()
            val coinsEarned = 35L + (disciplineScore / 5).toLong()

            dao.upsertUserProfile(
                entity.copy(
                    simulationsCompleted = entity.simulationsCompleted + 1L,
                    mistakesCorrected = entity.mistakesCorrected + mistakesCount.toLong(),
                    completedDailyIdsCsv = newDaily.listToCsv(),
                    dailyChallengeDate = today,
                    unlockedBadgesCsv = badges.listToCsv(),
                    xp = entity.xp + xpEarned,
                    coins = entity.coins + coinsEarned,
                    updatedAtMillis = now
                )
            )

            syncLeaderboardInternal(
                uid = uid,
                displayName = profile.displayName,
                avatarIndex = profile.avatarIndex,
                leagueCode = profile.leagueCode,
                weeklyXpDelta = xpEarned,
                bestReturnPercent = returnPercent,
                disciplineScore = disciplineScore.toLong()
            )
            Result.success(newlyUnlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimDailyChallenge(
        uid: String,
        profile: UserProfile,
        challengeId: String,
        xpReward: Long,
        coinReward: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = dao.getUserProfile(uid) ?: return@withContext Result.failure(IllegalStateException("Profil inexistent"))
            val today = currentDateKey()
            val currentDaily = if (profile.dailyChallengeDate == today) profile.completedDailyIds else emptyList()
            if (currentDaily.contains(challengeId)) return@withContext Result.success(Unit)
            val updatedDaily = (currentDaily + challengeId).distinct()

            val badges = profile.unlockedBadges.toMutableList()
            if (challengeId == "daily_arena" && !badges.contains("arena_contender")) {
                badges.add("arena_contender")
            }

            dao.upsertUserProfile(
                entity.copy(
                    dailyChallengeDate = today,
                    completedDailyIdsCsv = updatedDaily.listToCsv(),
                    unlockedBadgesCsv = badges.listToCsv(),
                    xp = entity.xp + xpReward,
                    coins = entity.coins + coinReward,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )

            syncLeaderboardInternal(
                uid = uid,
                displayName = profile.displayName,
                avatarIndex = profile.avatarIndex,
                leagueCode = profile.leagueCode,
                weeklyXpDelta = xpReward,
                bestReturnPercent = null,
                disciplineScore = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun awardStudyProgress(
        uid: String,
        profile: UserProfile,
        xpReward: Long,
        coinReward: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = dao.getUserProfile(uid) ?: return@withContext Result.failure(IllegalStateException("Profil inexistent"))
            dao.upsertUserProfile(
                entity.copy(
                    xp = entity.xp + xpReward,
                    coins = entity.coins + coinReward,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            syncLeaderboardInternal(
                uid = uid,
                displayName = profile.displayName,
                avatarIndex = profile.avatarIndex,
                leagueCode = profile.leagueCode,
                weeklyXpDelta = xpReward,
                bestReturnPercent = null,
                disciplineScore = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfileSettings(
        uid: String,
        profile: UserProfile,
        displayName: String,
        leagueCode: String,
        avatarIndex: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val entity = dao.getUserProfile(uid) ?: return@withContext Result.failure(IllegalStateException("Profil inexistent"))
            val safeName = displayName.trim().ifBlank { "Investitor Pecunia" }.take(40)
            val safeLeague = leagueCode.trim().uppercase(Locale.US)
                .filter { it.isLetterOrDigit() }
                .ifBlank { "BURSA1" }
                .take(12)
            val safeAvatar = avatarIndex.coerceIn(0, 7)

            val badges = profile.unlockedBadges.toMutableList()
            if (!badges.contains("arena_contender")) {
                badges.add("arena_contender")
            }

            dao.upsertUserProfile(
                entity.copy(
                    displayName = safeName,
                    leagueCode = safeLeague,
                    avatarIndex = safeAvatar,
                    unlockedBadgesCsv = badges.listToCsv(),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )

            syncLeaderboardInternal(
                uid = uid,
                displayName = safeName,
                avatarIndex = safeAvatar,
                leagueCode = safeLeague,
                weeklyXpDelta = 0L,
                bestReturnPercent = null,
                disciplineScore = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardInternal(
        uid: String,
        displayName: String,
        avatarIndex: Int,
        leagueCode: String,
        weeklyXpDelta: Long,
        bestReturnPercent: Double?,
        disciplineScore: Long?
    ) {
        val weekKey = currentWeekKey()
        val entryId = "${weekKey}_${uid}"
        val existing = dao.getLeaderboardEntry(entryId)
        val now = System.currentTimeMillis()

        val updated = if (existing == null) {
            WeeklyLeaderboardEntity(
                entryId = entryId,
                userId = uid,
                weekKey = weekKey,
                displayName = displayName.take(50),
                avatarIndex = avatarIndex.coerceIn(0, 7),
                leagueCode = leagueCode.take(16),
                weeklyXp = weeklyXpDelta.coerceAtLeast(0L),
                bestReturnPercent = bestReturnPercent ?: 0.0,
                disciplineScore = disciplineScore ?: 100L,
                updatedAtMillis = now
            )
        } else {
            existing.copy(
                displayName = displayName.take(50),
                avatarIndex = avatarIndex.coerceIn(0, 7),
                leagueCode = leagueCode.take(16),
                weeklyXp = existing.weeklyXp + weeklyXpDelta.coerceAtLeast(0L),
                bestReturnPercent = if (bestReturnPercent != null && bestReturnPercent > existing.bestReturnPercent) {
                    bestReturnPercent
                } else {
                    existing.bestReturnPercent
                },
                disciplineScore = disciplineScore ?: existing.disciplineScore,
                updatedAtMillis = now
            )
        }
        dao.upsertLeaderboardEntry(updated)
    }

    suspend fun fetchRealMarketAssets(): List<StockAsset> = withContext(Dispatchers.IO) {
        val base = MarketCatalog.defaultAssets
        coroutineScope {
            base.map { fallback ->
                async {
                    try {
                        val response = yahooApi.getChart(fallback.symbol, range = "1mo", interval = "1d")
                        val result = response.chart?.result?.firstOrNull()
                        val meta = result?.meta
                        val closes = result?.indicators?.quote?.firstOrNull()?.close
                            ?.filterNotNull()
                            ?.takeLast(16)
                            .orEmpty()
                        val price = meta?.regularMarketPrice ?: closes.lastOrNull()
                        val prevClose = meta?.chartPreviousClose
                            ?: closes.dropLast(1).lastOrNull()
                            ?: price
                        if (price != null && price > 0.0 && closes.size >= 3) {
                            val pct = if (prevClose != null && prevClose > 0.0) {
                                ((price - prevClose) / prevClose) * 100.0
                            } else {
                                fallback.changePercent
                            }
                            fallback.copy(
                                currency = meta?.currency ?: fallback.currency,
                                currentPrice = price,
                                changePercent = pct,
                                priceHistory = closes,
                                isLiveMarketData = true
                            )
                        } else {
                            fallback
                        }
                    } catch (_: Exception) {
                        fallback
                    }
                }
            }.awaitAll()
        }
    }

    private fun generateSaltBase64(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, saltBase64: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        var current = (saltBase64 + ":" + password).toByteArray(Charsets.UTF_8)
        repeat(1000) {
            current = digest.digest(current)
        }
        return Base64.encodeToString(current, Base64.NO_WRAP)
    }
}
