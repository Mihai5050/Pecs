package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BursIqDao {
    @Query("SELECT * FROM accounts WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getAccountByEmail(email: String): AccountEntity?

    @Query("SELECT * FROM accounts WHERE uid = :uid LIMIT 1")
    suspend fun getAccountByUid(uid: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: AccountEntity)

    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    fun observeUserProfile(uid: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    suspend fun getUserProfile(uid: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM simulation_runs WHERE userId = :uid ORDER BY createdAtMillis DESC LIMIT 20")
    fun observeSimulationRuns(uid: String): Flow<List<SimulationRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulationRun(run: SimulationRunEntity)

    @Query("SELECT * FROM weekly_leaderboard WHERE weekKey = :weekKey ORDER BY weeklyXp DESC")
    fun observeWeeklyLeaderboard(weekKey: String): Flow<List<WeeklyLeaderboardEntity>>

    @Query("SELECT * FROM weekly_leaderboard WHERE entryId = :entryId LIMIT 1")
    suspend fun getLeaderboardEntry(entryId: String): WeeklyLeaderboardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: WeeklyLeaderboardEntity)
}
