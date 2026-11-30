package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        UserProfileEntity::class,
        SimulationRunEntity::class,
        WeeklyLeaderboardEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BursIqDatabase : RoomDatabase() {
    abstract fun bursIqDao(): BursIqDao

    companion object {
        @Volatile
        private var INSTANCE: BursIqDatabase? = null

        fun getInstance(context: Context): BursIqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BursIqDatabase::class.java,
                    "bursiq_app.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
