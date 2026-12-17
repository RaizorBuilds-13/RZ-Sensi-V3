package com.example.data.local

import com.example.data.device.DeviceCatalog
import com.example.data.device.DeviceDetector
import com.example.domain.model.CalibrationAdjustment
import com.example.domain.model.ChipsetTier
import com.example.domain.model.DetectedDeviceTelemetry
import com.example.domain.model.DeviceSpec
import com.example.domain.model.FormFactor
import com.example.domain.model.GameVersionRule
import com.example.domain.model.SpecVerification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class SensiRepository(
    private val db: AppDatabase,
    val preferences: UserPreferencesRepository,
    private val detector: DeviceDetector
) {
    private val savedProfileDao = db.savedProfileDao()
    private val customDeviceDao = db.customDeviceDao()
    private val calibrationDao = db.calibrationDao()
    private val gameVersionDao = db.gameVersionDao()
    private val activityLogDao = db.activityLogDao()

    val savedProfiles: Flow<List<SavedProfileEntity>> = savedProfileDao.observeAllProfiles()

    val customDevices: Flow<List<DeviceSpec>> = customDeviceDao.observeCustomDevices().map { list ->
        list.map { it.toDomain() }
    }

    val allDevices: Flow<List<DeviceSpec>> = customDevices.map { custom ->
        custom + DeviceCatalog.devices
    }

    val calibrationSessions: Flow<List<CalibrationSessionEntity>> = calibrationDao.observeSessions()

    val gameVersions: Flow<List<GameVersionRule>> = gameVersionDao.observeVersions().map { list ->
        if (list.isEmpty()) listOf(defaultOb56Rule()) else list.map { it.toDomain() }
    }

    val recentActivity: Flow<List<ActivityLogEntity>> = activityLogDao.observeRecentActivity()

    suspend fun ensureSeededDefaults() {
        if (gameVersionDao.count() == 0) {
            gameVersionDao.upsertVersion(
                GameVersionEntity(
                    id = "ob56",
                    versionCode = "OB56",
                    label = "Free Fire OB56",
                    maxScale = 200,
                    scaleMultiplier = 1.0,
                    verified = true,
                    notes = "Official 0-200 sensitivity slider scale baseline. Adjustable if future patches alter curve feel."
                )
            )
            logActivity(
                category = "SYSTEM",
                title = "OB56 Engine Initialized",
                detail = "Verified 0-200 scale baseline active offline."
            )
        }
    }

    fun detectCurrentHardware(availableDevices: List<DeviceSpec>): DetectedDeviceTelemetry {
        return detector.detect(availableDevices)
    }

    fun buildFallbackSpec(telemetry: DetectedDeviceTelemetry): DeviceSpec {
        return detector.buildFallbackSpecFromTelemetry(telemetry)
    }

    suspend fun saveProfile(profile: SavedProfileEntity): Long {
        val id = savedProfileDao.insertProfile(profile)
        logActivity(
            category = "SENSI",
            title = "Saved '${profile.name}'",
            detail = "${profile.deviceTitle} • ${profile.playstyle} (${profile.dpiUsed}dp)"
        )
        return id
    }

    suspend fun updateProfile(profile: SavedProfileEntity) {
        savedProfileDao.updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
        logActivity(
            category = "SENSI",
            title = "Updated '${profile.name}'",
            detail = "Gen ${profile.general} / Red ${profile.redDot} / Fire ${profile.fireButtonSize}%"
        )
    }

    suspend fun deleteProfile(id: Long) {
        savedProfileDao.deleteProfileById(id)
    }

    suspend fun addCustomDevice(spec: DeviceSpec) {
        customDeviceDao.upsertDevice(spec.toEntity())
        logActivity(
            category = "DEVICE",
            title = "Added Custom Device",
            detail = "${spec.displayTitle} • ${spec.displaySizeInches}\" ${spec.refreshRateHz}Hz"
        )
    }

    suspend fun deleteCustomDevice(id: String) {
        customDeviceDao.deleteById(id)
    }

    suspend fun saveCalibrationSession(session: CalibrationSessionEntity) {
        calibrationDao.insertSession(session)
        logActivity(
            category = "CALIBRATION",
            title = "${session.drillType} Calibration (${session.accuracyPercent}%)",
            detail = "Feedback: ${session.userFeedback} • Bias ${if (session.recommendedBiasDelta >= 0) "+" else ""}${session.recommendedBiasDelta}"
        )
    }

    suspend fun addGameVersion(rule: GameVersionRule) {
        gameVersionDao.upsertVersion(
            GameVersionEntity(
                id = rule.id,
                versionCode = rule.versionCode,
                label = rule.label,
                maxScale = rule.maxScale,
                scaleMultiplier = rule.scaleMultiplier,
                verified = rule.verified,
                notes = rule.notes
            )
        )
        logActivity(
            category = "VERSION",
            title = "Added ${rule.versionCode} Profile",
            detail = if (rule.verified) "Verified compatibility" else "Unverified custom compatibility"
        )
    }

    suspend fun deleteCustomVersion(id: String) {
        gameVersionDao.deleteCustomVersion(id)
    }

    suspend fun logActivity(category: String, title: String, detail: String) {
        activityLogDao.insertLog(
            ActivityLogEntity(
                category = category,
                title = title,
                detail = detail
            )
        )
    }

    suspend fun clearAllLocalData() {
        savedProfileDao.clearAll()
        customDeviceDao.clearAll()
        calibrationDao.clearAll()
        activityLogDao.clearAll()
        preferences.resetAllPreferences()
        ensureSeededDefaults()
    }

    fun computeCalibrationAdjustment(sessions: List<CalibrationSessionEntity>): CalibrationAdjustment {
        if (sessions.isEmpty()) return CalibrationAdjustment()
        val recent = sessions.take(5)
        val avgBias = recent.map { it.recommendedBiasDelta }.average().roundToInt().coerceIn(-14, 14)
        val avgAcc = recent.map { it.accuracyPercent }.average().roundToInt()
        val reactions = recent.mapNotNull { it.avgReactionMs.takeIf { ms -> ms > 0 } }
        val avgReact = if (reactions.isNotEmpty()) reactions.average().roundToInt() else null

        val scopeOffset = when {
            avgAcc < 60 -> -4
            avgAcc > 85 -> 2
            else -> 0
        }

        val note = buildString {
            append("Derived from last ${recent.size} drill(s): ")
            append("Avg accuracy $avgAcc%")
            if (avgReact != null) append(", reaction ${avgReact}ms")
            append(". Drag offset ${if (avgBias >= 0) "+" else ""}$avgBias.")
        }

        return CalibrationAdjustment(
            dragBiasOffset = avgBias,
            scopeStabilityOffset = scopeOffset,
            avgReactionMs = avgReact,
            trackingAccuracyPct = avgAcc,
            note = note
        )
    }

    companion object {
        fun defaultOb56Rule() = GameVersionRule(
            id = "ob56",
            versionCode = "OB56",
            label = "Free Fire OB56",
            maxScale = 200,
            scaleMultiplier = 1.0,
            verified = true,
            notes = "Verified 0-200 sensitivity scale baseline."
        )
    }
}

private fun CustomDeviceEntity.toDomain(): DeviceSpec {
    return DeviceSpec(
        id = id,
        brand = brand,
        modelName = modelName,
        modelCode = modelCode,
        formFactor = runCatching { FormFactor.valueOf(formFactor) }.getOrDefault(FormFactor.PHONE),
        chipset = chipset,
        chipsetTier = runCatching { ChipsetTier.valueOf(chipsetTier) }.getOrDefault(ChipsetTier.MIDRANGE),
        screenWidthPx = screenWidthPx,
        screenHeightPx = screenHeightPx,
        displaySizeInches = displaySizeInches,
        refreshRateHz = refreshRateHz,
        touchSamplingHz = touchSamplingHz,
        ramVariantsGb = listOf(ramGb),
        storageVariantsGb = listOf(storageGb),
        defaultMinWidthDp = defaultMinWidthDp,
        regionalNotes = "User Added Custom Device",
        verification = runCatching { SpecVerification.valueOf(verification) }.getOrDefault(SpecVerification.UNKNOWN),
        isCustom = true
    )
}

private fun DeviceSpec.toEntity(): CustomDeviceEntity {
    return CustomDeviceEntity(
        id = id,
        brand = brand,
        modelName = modelName,
        modelCode = modelCode,
        formFactor = formFactor.name,
        chipset = chipset,
        chipsetTier = chipsetTier.name,
        screenWidthPx = screenWidthPx,
        screenHeightPx = screenHeightPx,
        displaySizeInches = displaySizeInches,
        refreshRateHz = refreshRateHz,
        touchSamplingHz = touchSamplingHz,
        ramGb = ramVariantsGb.firstOrNull() ?: 4,
        storageGb = storageVariantsGb.firstOrNull() ?: 64,
        defaultMinWidthDp = defaultMinWidthDp,
        verification = verification.name
    )
}

private fun GameVersionEntity.toDomain(): GameVersionRule {
    return GameVersionRule(
        id = id,
        versionCode = versionCode,
        label = label,
        maxScale = maxScale,
        scaleMultiplier = scaleMultiplier,
        verified = verified,
        notes = notes
    )
}
