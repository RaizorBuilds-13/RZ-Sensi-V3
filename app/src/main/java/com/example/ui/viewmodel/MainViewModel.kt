package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.device.DeviceCatalog
import com.example.data.device.DeviceDetector
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CalibrationSessionEntity
import com.example.data.local.SavedProfileEntity
import com.example.data.local.SensiRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPreferencesState
import com.example.domain.engine.SensitivityGenerator
import com.example.domain.model.CalibrationAdjustment
import com.example.domain.model.ChipsetTier
import com.example.domain.model.DetectedDeviceTelemetry
import com.example.domain.model.DeviceSpec
import com.example.domain.model.FingerGrip
import com.example.domain.model.FormFactor
import com.example.domain.model.GameVersionRule
import com.example.domain.model.PlaystyleProfile
import com.example.domain.model.SensitivityRecommendation
import com.example.domain.model.SensitivityValues
import com.example.domain.model.SpecVerification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RzUiState(
    val isReady: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val telemetry: DetectedDeviceTelemetry? = null,
    val allDevices: List<DeviceSpec> = DeviceCatalog.devices,
    val activeDevice: DeviceSpec = DeviceCatalog.devices.first(),
    val userDpi: Int = 360,
    val playstyle: PlaystyleProfile = PlaystyleProfile.DRAG_HEADSHOT,
    val grip: FingerGrip = FingerGrip.TWO_THUMB,
    val customBiasPercent: Int = 0,
    val applyCalibrationFeedback: Boolean = true,
    val calibrationAdjustment: CalibrationAdjustment = CalibrationAdjustment(),
    val gameVersions: List<GameVersionRule> = listOf(SensiRepository.defaultOb56Rule()),
    val activeVersion: GameVersionRule = SensiRepository.defaultOb56Rule(),
    val recommendation: SensitivityRecommendation = SensitivityGenerator.generate(
        device = DeviceCatalog.devices.first(),
        userDpi = DeviceCatalog.devices.first().defaultMinWidthDp,
        playstyle = PlaystyleProfile.DRAG_HEADSHOT,
        grip = FingerGrip.TWO_THUMB,
        versionRule = SensiRepository.defaultOb56Rule()
    ),
    val editableValues: SensitivityValues = recommendation.values,
    val isManuallyEdited: Boolean = false,
    val savedProfiles: List<SavedProfileEntity> = emptyList(),
    val calibrationSessions: List<CalibrationSessionEntity> = emptyList(),
    val recentActivity: List<ActivityLogEntity> = emptyList(),
    val boosterChecklistMask: Int = 0,
    val compareProfileAId: Long? = null,
    val compareProfileBId: Long? = null
)

private data class LocalGeneratorOverrides(
    val customBiasPercent: Int = 0,
    val applyCalibration: Boolean = true,
    val manualValues: SensitivityValues? = null,
    val compareProfileAId: Long? = null,
    val compareProfileBId: Long? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SensiRepository = SensiRepository(
        db = AppDatabase.getInstance(application),
        preferences = UserPreferencesRepository(application),
        detector = DeviceDetector(application)
    )

    private val telemetryState = MutableStateFlow<DetectedDeviceTelemetry?>(null)
    private val overrides = MutableStateFlow(LocalGeneratorOverrides())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeededDefaults()
            val detected = repository.detectCurrentHardware(DeviceCatalog.devices)
            telemetryState.value = detected
        }
    }

    private val coreDataFlow = combine(
        repository.preferences.preferencesFlow,
        repository.allDevices,
        repository.gameVersions,
        repository.calibrationSessions,
        telemetryState
    ) { prefs, devices, versions, sessions, telemetry ->
        CoreBundle(prefs, devices, versions, sessions, telemetry)
    }

    val uiState: StateFlow<RzUiState> = combine(
        coreDataFlow,
        repository.savedProfiles,
        repository.recentActivity,
        overrides
    ) { core, profiles, activity, local ->
        val fallbackSpec = core.telemetry?.let { repository.buildFallbackSpec(it) }
        val combinedDevices = if (fallbackSpec != null && core.telemetry.matchedDevice == null) {
            listOf(fallbackSpec) + core.devices
        } else {
            core.devices
        }

        val activeDevice = combinedDevices.firstOrNull { it.id == core.prefs.selectedDeviceId }
            ?: core.telemetry?.matchedDevice
            ?: fallbackSpec
            ?: combinedDevices.first()

        val activeVersion = core.versions.firstOrNull { it.id == core.prefs.activeVersionId }
            ?: core.versions.first()

        val playstyle = runCatching { PlaystyleProfile.valueOf(core.prefs.playstyleName) }
            .getOrDefault(PlaystyleProfile.DRAG_HEADSHOT)
        val grip = runCatching { FingerGrip.valueOf(core.prefs.gripName) }
            .getOrDefault(FingerGrip.TWO_THUMB)

        val effectiveDpi = core.prefs.customUserDpi ?: activeDevice.defaultMinWidthDp
        val calAdjustment = repository.computeCalibrationAdjustment(core.sessions)
        val appliedCalibration = if (local.applyCalibration && core.sessions.isNotEmpty()) calAdjustment else null

        val recommendation = SensitivityGenerator.generate(
            device = activeDevice,
            userDpi = effectiveDpi,
            playstyle = playstyle,
            grip = grip,
            versionRule = activeVersion,
            calibration = appliedCalibration,
            customBiasPercent = local.customBiasPercent
        )

        val currentValues = local.manualValues ?: recommendation.values

        RzUiState(
            isReady = true,
            onboardingCompleted = core.prefs.onboardingCompleted,
            darkThemeEnabled = core.prefs.darkThemeEnabled,
            telemetry = core.telemetry,
            allDevices = combinedDevices,
            activeDevice = activeDevice,
            userDpi = effectiveDpi,
            playstyle = playstyle,
            grip = grip,
            customBiasPercent = local.customBiasPercent,
            applyCalibrationFeedback = local.applyCalibration,
            calibrationAdjustment = calAdjustment,
            gameVersions = core.versions,
            activeVersion = activeVersion,
            recommendation = recommendation,
            editableValues = currentValues,
            isManuallyEdited = local.manualValues != null,
            savedProfiles = profiles,
            calibrationSessions = core.sessions,
            recentActivity = activity,
            boosterChecklistMask = core.prefs.boosterChecklistMask,
            compareProfileAId = local.compareProfileAId ?: profiles.getOrNull(0)?.id,
            compareProfileBId = local.compareProfileBId ?: profiles.getOrNull(1)?.id
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RzUiState()
    )

    fun refreshHardwareTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            val devices = uiState.value.allDevices
            telemetryState.value = repository.detectCurrentHardware(devices)
        }
    }

    fun selectDevice(device: DeviceSpec, resetDpiToDeviceDefault: Boolean = true) {
        viewModelScope.launch {
            overrides.update { it.copy(manualValues = null) }
            repository.preferences.setSelectedDevice(
                deviceId = device.id,
                defaultDpi = if (resetDpiToDeviceDefault) device.defaultMinWidthDp else null
            )
            repository.logActivity(
                category = "DEVICE",
                title = "Selected ${device.brand} ${device.modelName}",
                detail = "${device.displaySizeInches}\" • ${device.refreshRateHz}Hz • ${device.resolutionLabel}"
            )
        }
    }

    fun updateUserDpi(dpi: Int) {
        viewModelScope.launch {
            overrides.update { it.copy(manualValues = null) }
            repository.preferences.setCustomUserDpi(dpi)
        }
    }

    fun selectPlaystyle(profile: PlaystyleProfile) {
        viewModelScope.launch {
            overrides.update { it.copy(manualValues = null) }
            repository.preferences.setPlaystyle(profile.name)
        }
    }

    fun selectGrip(grip: FingerGrip) {
        viewModelScope.launch {
            overrides.update { it.copy(manualValues = null) }
            repository.preferences.setGrip(grip.name)
        }
    }

    fun updateCustomBias(biasPercent: Int) {
        overrides.update { it.copy(customBiasPercent = biasPercent.coerceIn(-25, 25), manualValues = null) }
    }

    fun toggleCalibrationFeedback(enabled: Boolean) {
        overrides.update { it.copy(applyCalibration = enabled, manualValues = null) }
    }

    fun updateEditableValues(newValues: SensitivityValues) {
        overrides.update { it.copy(manualValues = newValues) }
    }

    fun resetToGenerated() {
        overrides.update { it.copy(manualValues = null) }
    }

    fun saveCurrentProfile(name: String, notes: String = "") {
        val state = uiState.value
        val v = state.editableValues
        viewModelScope.launch {
            repository.saveProfile(
                SavedProfileEntity(
                    name = name.ifBlank { "${state.activeDevice.modelName} ${state.playstyle.label}" },
                    deviceId = state.activeDevice.id,
                    deviceTitle = state.activeDevice.displayTitle,
                    playstyle = state.playstyle.label,
                    grip = state.grip.shortLabel,
                    dpiUsed = state.userDpi,
                    versionCode = state.activeVersion.versionCode,
                    general = v.general,
                    redDot = v.redDot,
                    scope2x = v.scope2x,
                    scope4x = v.scope4x,
                    sniperScope = v.sniperScope,
                    freeLook = v.freeLook,
                    fireButtonSize = v.fireButtonSize,
                    notes = notes
                )
            )
        }
    }

    fun loadSavedProfile(profile: SavedProfileEntity) {
        overrides.update {
            it.copy(
                manualValues = SensitivityValues(
                    general = profile.general,
                    redDot = profile.redDot,
                    scope2x = profile.scope2x,
                    scope4x = profile.scope4x,
                    sniperScope = profile.sniperScope,
                    freeLook = profile.freeLook,
                    fireButtonSize = profile.fireButtonSize
                )
            )
        }
    }

    fun deleteSavedProfile(id: Long) {
        viewModelScope.launch { repository.deleteProfile(id) }
    }

    fun setCompareProfiles(idA: Long?, idB: Long?) {
        overrides.update { it.copy(compareProfileAId = idA, compareProfileBId = idB) }
    }

    fun addCustomDevice(
        brand: String,
        modelName: String,
        modelCode: String,
        formFactor: FormFactor,
        chipset: String,
        chipsetTier: ChipsetTier,
        widthPx: Int,
        heightPx: Int,
        displayInches: Double,
        refreshHz: Int,
        touchSamplingHz: Int?,
        ramGb: Int,
        storageGb: Int,
        defaultMinWidthDp: Int,
        isVerified: Boolean
    ) {
        val spec = DeviceSpec(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            brand = brand.trim(),
            modelName = modelName.trim(),
            modelCode = modelCode.trim(),
            formFactor = formFactor,
            chipset = chipset.trim().ifBlank { "Unknown SoC" },
            chipsetTier = chipsetTier,
            screenWidthPx = widthPx.coerceIn(480, 4096),
            screenHeightPx = heightPx.coerceIn(640, 4096),
            displaySizeInches = displayInches.coerceIn(4.0, 15.0),
            refreshRateHz = refreshHz.coerceIn(60, 240),
            touchSamplingHz = touchSamplingHz?.coerceIn(60, 1000),
            ramVariantsGb = listOf(ramGb.coerceIn(2, 24)),
            storageVariantsGb = listOf(storageGb.coerceIn(16, 2048)),
            defaultMinWidthDp = defaultMinWidthDp.coerceIn(300, 1000),
            regionalNotes = "User Added Device",
            verification = if (isVerified) SpecVerification.ESTIMATED else SpecVerification.UNKNOWN,
            isCustom = true
        )
        viewModelScope.launch {
            repository.addCustomDevice(spec)
            repository.preferences.setSelectedDevice(spec.id, spec.defaultMinWidthDp)
        }
    }

    fun deleteCustomDevice(id: String) {
        viewModelScope.launch { repository.deleteCustomDevice(id) }
    }

    fun recordCalibrationSession(
        drillType: String,
        score: Int,
        accuracyPercent: Int,
        avgReactionMs: Int,
        overshootRatio: Float,
        userFeedback: String,
        recommendedBiasDelta: Int
    ) {
        val deviceId = uiState.value.activeDevice.id
        viewModelScope.launch {
            repository.saveCalibrationSession(
                CalibrationSessionEntity(
                    drillType = drillType,
                    deviceId = deviceId,
                    score = score,
                    accuracyPercent = accuracyPercent.coerceIn(0, 100),
                    avgReactionMs = avgReactionMs.coerceAtLeast(0),
                    dragOvershootRatio = overshootRatio,
                    userFeedback = userFeedback,
                    recommendedBiasDelta = recommendedBiasDelta.coerceIn(-12, 12)
                )
            )
        }
    }

    fun selectGameVersion(versionId: String) {
        viewModelScope.launch {
            overrides.update { it.copy(manualValues = null) }
            repository.preferences.setActiveVersionId(versionId)
        }
    }

    fun addCustomGameVersion(
        versionCode: String,
        label: String,
        maxScale: Int,
        scaleMultiplier: Double,
        verified: Boolean,
        notes: String
    ) {
        val cleanCode = versionCode.trim().uppercase().ifBlank { "CUSTOM" }
        val id = cleanCode.lowercase().replace(" ", "_") + "_" + UUID.randomUUID().toString().take(4)
        viewModelScope.launch {
            repository.addGameVersion(
                GameVersionRule(
                    id = id,
                    versionCode = cleanCode,
                    label = label.trim().ifBlank { "Free Fire $cleanCode" },
                    maxScale = maxScale.coerceIn(100, 200),
                    scaleMultiplier = scaleMultiplier.coerceIn(0.75, 1.25),
                    verified = verified,
                    notes = notes.trim().ifBlank { "User-configured version rule." }
                )
            )
            repository.preferences.setActiveVersionId(id)
        }
    }

    fun deleteCustomGameVersion(id: String) {
        viewModelScope.launch {
            repository.deleteCustomVersion(id)
            if (uiState.value.activeVersion.id == id) {
                repository.preferences.setActiveVersionId("ob56")
            }
        }
    }

    fun toggleBoosterChecklistBit(bitIndex: Int) {
        viewModelScope.launch { repository.preferences.toggleBoosterChecklistBit(bitIndex) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.preferences.setOnboardingCompleted(true) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDarkThemeEnabled(enabled) }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            overrides.value = LocalGeneratorOverrides()
            repository.clearAllLocalData()
        }
    }

    private data class CoreBundle(
        val prefs: UserPreferencesState,
        val devices: List<DeviceSpec>,
        val versions: List<GameVersionRule>,
        val sessions: List<CalibrationSessionEntity>,
        val telemetry: DetectedDeviceTelemetry?
    )
}
