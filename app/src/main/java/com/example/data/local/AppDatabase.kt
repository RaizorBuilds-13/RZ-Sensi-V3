package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavedProfileEntity::class,
        CustomDeviceEntity::class,
        CalibrationSessionEntity::class,
        GameVersionEntity::class,
        ActivityLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedProfileDao(): SavedProfileDao
    abstract fun customDeviceDao(): CustomDeviceDao
    abstract fun calibrationDao(): CalibrationDao
    abstract fun gameVersionDao(): GameVersionDao
    abstract fun activityLogDao(): ActivityLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rz_sensi_v3.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
