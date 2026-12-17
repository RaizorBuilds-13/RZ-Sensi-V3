package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensitivity_profiles")
data class SavedProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val deviceId: String,
    val deviceTitle: String,
    val playstyle: String,
    val grip: String,
    val dpiUsed: Int,
    val versionCode: String,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val fireButtonSize: Int,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_devices")
data class CustomDeviceEntity(
    @PrimaryKey val id: String,
    val brand: String,
    val modelName: String,
    val modelCode: String,
    val formFactor: String,
    val chipset: String,
    val chipsetTier: String,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val displaySizeInches: Double,
    val refreshRateHz: Int,
    val touchSamplingHz: Int?,
    val ramGb: Int,
    val storageGb: Int,
    val defaultMinWidthDp: Int,
    val verification: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calibration_sessions")
data class CalibrationSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drillType: String,
    val deviceId: String,
    val score: Int,
    val accuracyPercent: Int,
    val avgReactionMs: Int,
    val dragOvershootRatio: Float,
    val userFeedback: String,
    val recommendedBiasDelta: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_versions")
data class GameVersionEntity(
    @PrimaryKey val id: String,
    val versionCode: String,
    val label: String,
    val maxScale: Int,
    val scaleMultiplier: Double,
    val verified: Boolean,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val title: String,
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)
