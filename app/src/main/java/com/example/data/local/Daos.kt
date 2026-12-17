package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedProfileDao {
    @Query("SELECT * FROM sensitivity_profiles ORDER BY updatedAt DESC")
    fun observeAllProfiles(): Flow<List<SavedProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SavedProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: SavedProfileEntity)

    @Query("DELETE FROM sensitivity_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("DELETE FROM sensitivity_profiles")
    suspend fun clearAll()
}

@Dao
interface CustomDeviceDao {
    @Query("SELECT * FROM custom_devices ORDER BY createdAt DESC")
    fun observeCustomDevices(): Flow<List<CustomDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDevice(device: CustomDeviceEntity)

    @Query("DELETE FROM custom_devices WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM custom_devices")
    suspend fun clearAll()
}

@Dao
interface CalibrationDao {
    @Query("SELECT * FROM calibration_sessions ORDER BY timestamp DESC")
    fun observeSessions(): Flow<List<CalibrationSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CalibrationSessionEntity): Long

    @Query("DELETE FROM calibration_sessions")
    suspend fun clearAll()
}

@Dao
interface GameVersionDao {
    @Query("SELECT * FROM game_versions ORDER BY createdAt ASC")
    fun observeVersions(): Flow<List<GameVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVersion(version: GameVersionEntity)

    @Query("DELETE FROM game_versions WHERE id = :id AND id != 'ob56'")
    suspend fun deleteCustomVersion(id: String)

    @Query("SELECT COUNT(*) FROM game_versions")
    suspend fun count(): Int
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 25")
    fun observeRecentActivity(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAll()
}
