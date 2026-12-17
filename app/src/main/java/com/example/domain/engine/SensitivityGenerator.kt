package com.example.domain.engine

import com.example.domain.model.CalibrationAdjustment
import com.example.domain.model.ChipsetTier
import com.example.domain.model.DeviceSpec
import com.example.domain.model.FingerGrip
import com.example.domain.model.FormFactor
import com.example.domain.model.GameVersionRule
import com.example.domain.model.PlaystyleProfile
import com.example.domain.model.SensitivityExplanations
import com.example.domain.model.SensitivityRecommendation
import com.example.domain.model.SensitivityValues
import com.example.domain.model.SpecVerification
import kotlin.math.pow
import kotlin.math.roundToInt

object SensitivityGenerator {

    fun generate(
        device: DeviceSpec,
        userDpi: Int,
        playstyle: PlaystyleProfile,
        grip: FingerGrip,
        versionRule: GameVersionRule,
        calibration: CalibrationAdjustment? = null,
        customBiasPercent: Int = 0
    ): SensitivityRecommendation {
        val safeDpi = userDpi.coerceIn(280, 1200)
        val baseDpi = device.defaultMinWidthDp.coerceIn(320, 960)
        val dpiRatio = safeDpi.toDouble() / baseDpi.toDouble()

        // Raising Android smallest-width DP increases touch speed; gently compensate so aim stays controllable
        val dpiCompensation = (1.0 / dpiRatio).pow(0.28).coerceIn(0.80, 1.18)

        // Larger screens (tablets) need lower angular multiplier or different wrist scaling
        val screenSizeFactor = when {
            device.formFactor == FormFactor.TABLET || device.displaySizeInches >= 8.5 -> {
                0.91 - ((device.displaySizeInches - 8.5).coerceAtLeast(0.0) * 0.015)
            }
            device.displaySizeInches <= 6.2 -> 1.03
            else -> 1.0 - ((device.displaySizeInches - 6.5) * 0.025)
        }.coerceIn(0.84, 1.05)

        // PPI & resolution scaling: HD+ (720p) displays have lower pixel density than QHD+/FHD+
        val ppi = device.ppi
        val ppiFactor = when {
            ppi < 285 -> 1.045
            ppi < 350 -> 1.015
            ppi > 470 -> 0.975
            else -> 1.0
        }

        // Aspect ratio adjustment (narrow tall screens vs 16:10 tablets)
        val aspectDelta = ((device.aspectRatio - 2.0) * 0.025).coerceIn(-0.04, 0.04)

        // Refresh rate & verified touch sampling smoothness
        val refreshFactor = when {
            device.refreshRateHz >= 144 -> 0.985
            device.refreshRateHz >= 120 -> 0.995
            device.refreshRateHz >= 90 -> 1.01
            else -> 1.03
        }
        val touchFactor = when (val ts = device.touchSamplingHz) {
            null -> 0.99 // Conservative margin when touch polling is unverified
            in 0..140 -> 1.02
            in 141..260 -> 1.0
            else -> 0.985
        }

        // Chipset responsiveness factor for entry-level SoCs (prevents sluggish drag on 60/90Hz budget panels)
        val chipsetOffset = when (device.chipsetTier) {
            ChipsetTier.ENTRY -> 5.0
            ChipsetTier.MIDRANGE -> 2.0
            ChipsetTier.UPPER_MIDRANGE -> 0.0
            ChipsetTier.FLAGSHIP -> -2.0
        }

        // Playstyle baseline curves on 0..200 scale
        val (baseGen, baseRed, base2x, base4x, baseSniper, baseFree, baseFire) = when (playstyle) {
            PlaystyleProfile.BALANCED -> Curve(166.0, 158.0, 144.0, 128.0, 96.0, 148.0, 52)
            PlaystyleProfile.DRAG_HEADSHOT -> Curve(182.0, 174.0, 154.0, 134.0, 98.0, 156.0, 46)
            PlaystyleProfile.PRECISION -> Curve(152.0, 146.0, 136.0, 118.0, 86.0, 138.0, 55)
            PlaystyleProfile.CLOSE_RANGE -> Curve(188.0, 178.0, 152.0, 124.0, 92.0, 176.0, 49)
            PlaystyleProfile.LONG_RANGE -> Curve(158.0, 150.0, 142.0, 122.0, 88.0, 136.0, 54)
            PlaystyleProfile.AGGRESSIVE -> Curve(185.0, 176.0, 158.0, 136.0, 102.0, 168.0, 45)
            PlaystyleProfile.CUSTOM -> {
                val shift = customBiasPercent.coerceIn(-25, 25) * 0.8
                Curve(
                    166.0 + shift,
                    158.0 + shift,
                    144.0 + shift * 0.8,
                    128.0 + shift * 0.7,
                    96.0 + shift * 0.5,
                    148.0 + shift,
                    50
                )
            }
        }

        val gripGeneralDelta = when (grip) {
            FingerGrip.TWO_THUMB -> 4.0
            FingerGrip.THREE_FINGER_CLAW -> 1.0
            FingerGrip.FOUR_FINGER_CLAW -> -2.0
        }
        val gripFireDelta = when (grip) {
            FingerGrip.TWO_THUMB -> 3
            FingerGrip.THREE_FINGER_CLAW -> 0
            FingerGrip.FOUR_FINGER_CLAW -> -4
        }
        val gripFreeLookDelta = when (grip) {
            FingerGrip.TWO_THUMB -> 0.0
            FingerGrip.THREE_FINGER_CLAW -> 4.0
            FingerGrip.FOUR_FINGER_CLAW -> 8.0
        }

        val tabletFireDelta = if (device.formFactor == FormFactor.TABLET) 4 else 0

        val compositeMultiplier =
            dpiCompensation * screenSizeFactor * ppiFactor * refreshFactor * touchFactor *
                (1.0 + aspectDelta) * versionRule.scaleMultiplier

        val dragBias = calibration?.dragBiasOffset ?: 0
        val scopeBias = calibration?.scopeStabilityOffset ?: 0
        val maxVal = versionRule.maxScale.coerceIn(100, 200)

        val general = ((baseGen * compositeMultiplier) + chipsetOffset + gripGeneralDelta + dragBias)
            .roundToInt()
            .coerceIn(45, maxVal)
        val redDot = ((baseRed * compositeMultiplier) + (chipsetOffset * 0.8) + (dragBias * 0.8))
            .roundToInt()
            .coerceIn(40, maxVal)
        val scope2x = ((base2x * compositeMultiplier) + (chipsetOffset * 0.5) + scopeBias)
            .roundToInt()
            .coerceIn(35, maxVal)
        val scope4x = ((base4x * (0.98 + (compositeMultiplier - 1.0) * 0.75)) + scopeBias)
            .roundToInt()
            .coerceIn(30, maxVal)
        val sniper = ((baseSniper * (0.97 + (compositeMultiplier - 1.0) * 0.55)) + (scopeBias * 0.6))
            .roundToInt()
            .coerceIn(20, maxVal)
        val freeLook = ((baseFree * compositeMultiplier) + gripFreeLookDelta)
            .roundToInt()
            .coerceIn(40, maxVal)
        val fireSize = (baseFire + gripFireDelta + tabletFireDelta)
            .coerceIn(38, 72)

        val values = SensitivityValues(
            general = general,
            redDot = redDot,
            scope2x = scope2x,
            scope4x = scope4x,
            sniperScope = sniper,
            freeLook = freeLook,
            fireButtonSize = fireSize
        )

        val dpiDiffPct = ((dpiRatio - 1.0) * 100.0).roundToInt()
        val dpiDirectionNote = when {
            dpiDiffPct > 4 -> "Your ${safeDpi}dp width is +$dpiDiffPct% above baseline (${baseDpi}dp), so values are scaled down to prevent camera overspin."
            dpiDiffPct < -4 -> "Your ${safeDpi}dp width is ${dpiDiffPct}% below baseline (${baseDpi}dp), so velocity is boosted to keep drags responsive."
            else -> "Running near native ${baseDpi}dp minimum width for predictable 1:1 swipe scaling."
        }

        val touchNote = if (device.touchSamplingHz != null) {
            "Verified ${device.touchSamplingHz} Hz touch sampling allows cleaner flick dampening."
        } else {
            "Touch polling rate is unverified for this model; a conservative stability curve is applied."
        }

        val specFlag = if (device.verification != SpecVerification.VERIFIED) {
            " (${device.verification.label} specs)"
        } else {
            ""
        }

        val explanations = SensitivityExplanations(
            deviceSummaryNote = "${device.displayTitle}$specFlag • ${device.displaySizeInches}\" ${device.refreshRateHz}Hz • ${device.resolutionLabel}. $dpiDirectionNote $touchNote",
            generalReason = "General ($general): Tuned for ${device.displaySizeInches}\" screen travel (${device.chipsetTier.label}) and ${playstyle.label} camera sweeps.",
            redDotReason = "Red Dot ($redDot): Matched to ${ppi.roundToInt()} PPI pixel density so short upward drags stay locked near head height.",
            scope2xReason = "2x Scope ($scope2x): Moderated mid-range tracking speed for AR bursts without horizontal jitter.",
            scope4xReason = "4x Scope ($scope4x): Stabilized angular step to keep distant taps controllable on ${device.refreshRateHz}Hz refresh.",
            sniperReason = "Sniper Scope ($sniper): Deliberate low-noise precision for quick-scope flicks and AWM/M82B hold.",
            freeLookReason = "Free Look ($freeLook): Adapted for ${grip.shortLabel} peripheral checks while sprinting or rotating.",
            fireButtonReason = "Fire Button ($fireSize%): Sized for ${grip.label} on ${device.formFactor.label.lowercase()} ergonomics to preserve upward drag clearance."
        )

        return SensitivityRecommendation(
            values = values,
            explanations = explanations,
            deviceTitle = device.displayTitle,
            effectiveDpi = safeDpi,
            playstyle = playstyle,
            grip = grip,
            versionCode = versionRule.versionCode,
            calibrationApplied = calibration != null && (calibration.dragBiasOffset != 0 || calibration.scopeStabilityOffset != 0)
        )
    }

    fun formatForClipboard(
        profileName: String,
        rec: SensitivityRecommendation
    ): String {
        val v = rec.values
        return buildString {
            appendLine("RZ SENSI V3 — $profileName")
            appendLine("Device: ${rec.deviceTitle}")
            appendLine("FF Version: ${rec.versionCode} | Playstyle: ${rec.playstyle.label} | Grip: ${rec.grip.shortLabel} | DPI: ${rec.effectiveDpi}dp")
            appendLine("--------------------------------")
            appendLine("General: ${v.general}")
            appendLine("Red Dot: ${v.redDot}")
            appendLine("2x Scope: ${v.scope2x}")
            appendLine("4x Scope: ${v.scope4x}")
            appendLine("Sniper Scope: ${v.sniperScope}")
            appendLine("Free Look: ${v.freeLook}")
            appendLine("Fire Button Size: ${v.fireButtonSize}%")
        }.trim()
    }

    private data class Curve(
        val general: Double,
        val redDot: Double,
        val scope2x: Double,
        val scope4x: Double,
        val sniper: Double,
        val freeLook: Double,
        val fireSize: Int
    )
}
