package com.example.domain.model

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

enum class FormFactor(val label: String) {
    PHONE("Phone"),
    TABLET("Tablet")
}

enum class ChipsetTier(val label: String) {
    ENTRY("Entry / Low-End"),
    MIDRANGE("Midrange"),
    UPPER_MIDRANGE("Upper Midrange"),
    FLAGSHIP("Flagship")
}

enum class SpecVerification(val label: String) {
    VERIFIED("Verified"),
    ESTIMATED("Estimated"),
    UNKNOWN("User / Unverified")
}

data class DeviceSpec(
    val id: String,
    val brand: String,
    val modelName: String,
    val modelCode: String,
    val formFactor: FormFactor,
    val chipset: String,
    val chipsetTier: ChipsetTier,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val displaySizeInches: Double,
    val refreshRateHz: Int,
    val touchSamplingHz: Int?,
    val ramVariantsGb: List<Int>,
    val storageVariantsGb: List<Int>,
    val defaultMinWidthDp: Int,
    val regionalNotes: String = "Global",
    val verification: SpecVerification = SpecVerification.VERIFIED,
    val isCustom: Boolean = false
) {
    val displayTitle: String
        get() = if (modelCode.isNotBlank() && !modelName.contains(modelCode, ignoreCase = true)) {
            "$brand $modelName ($modelCode)"
        } else {
            "$brand $modelName"
        }

    val longSidePx: Int get() = max(screenWidthPx, screenHeightPx)
    val shortSidePx: Int get() = min(screenWidthPx, screenHeightPx)

    val aspectRatio: Double
        get() = if (shortSidePx > 0) longSidePx.toDouble() / shortSidePx.toDouble() else 2.0

    val ppi: Double
        get() {
            if (displaySizeInches <= 0.0 || screenWidthPx <= 0 || screenHeightPx <= 0) return 320.0
            val diagPx = sqrt(
                screenWidthPx.toDouble() * screenWidthPx +
                    screenHeightPx.toDouble() * screenHeightPx
            )
            return diagPx / displaySizeInches
        }

    val resolutionLabel: String
        get() = if (screenWidthPx > 0 && screenHeightPx > 0) {
            "${longSidePx} x $shortSidePx"
        } else {
            "Unknown Resolution"
        }

    val touchSamplingLabel: String
        get() = touchSamplingHz?.let { "$it Hz (Verified)" } ?: "Unverified (OS Restricted)"

    val ramStorageLabel: String
        get() {
            val ram = if (ramVariantsGb.isEmpty()) "Unknown RAM" else ramVariantsGb.joinToString("/") + " GB"
            val storage = if (storageVariantsGb.isEmpty()) "Unknown Storage" else storageVariantsGb.joinToString("/") + " GB"
            return "$ram • $storage"
        }
}

data class DetectedDeviceTelemetry(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceCodename: String,
    val hardwarePlatform: String,
    val androidVersion: String,
    val sdkInt: Int,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val smallestWidthDp: Int,
    val refreshRateHz: Int,
    val totalRamMb: Long,
    val availableRamMb: Long,
    val totalStorageGb: Double,
    val freeStorageGb: Double,
    val batteryPercent: Int,
    val batteryTempCelsius: Float,
    val isCharging: Boolean,
    val matchedDevice: DeviceSpec?,
    val matchConfidenceNote: String
)
