package com.example.domain.model

enum class PlaystyleProfile(
    val label: String,
    val summary: String
) {
    BALANCED(
        label = "Balanced",
        summary = "Versatile all-range control for ranked BR & Clash Squad."
    ),
    DRAG_HEADSHOT(
        label = "Drag Headshot",
        summary = "Fast upward drag velocity with compact fire button travel."
    ),
    PRECISION(
        label = "Precision",
        summary = "Steady micro-tracking and controlled scope recoil."
    ),
    CLOSE_RANGE(
        label = "Close Range",
        summary = "High-turn General & Free Look for SMG/shotgun rushes."
    ),
    LONG_RANGE(
        label = "Long Range",
        summary = "Stabilized 2x, 4x, and Sniper aim for distant picks."
    ),
    AGGRESSIVE(
        label = "Aggressive",
        summary = "Snap-flick tuning for fast gloo-wall & rush mechanics."
    ),
    CUSTOM(
        label = "Custom",
        summary = "Tailored starting baseline ready for your manual tweaks."
    )
}

enum class FingerGrip(val label: String, val shortLabel: String) {
    TWO_THUMB("2-Thumb Layout", "2-Thumb"),
    THREE_FINGER_CLAW("3-Finger Claw", "3-Finger"),
    FOUR_FINGER_CLAW("4-Finger Claw", "4-Finger")
}

data class SensitivityValues(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val fireButtonSize: Int
)

data class SensitivityExplanations(
    val deviceSummaryNote: String,
    val generalReason: String,
    val redDotReason: String,
    val scope2xReason: String,
    val scope4xReason: String,
    val sniperReason: String,
    val freeLookReason: String,
    val fireButtonReason: String
)

data class CalibrationAdjustment(
    val dragBiasOffset: Int = 0,
    val scopeStabilityOffset: Int = 0,
    val avgReactionMs: Int? = null,
    val trackingAccuracyPct: Int? = null,
    val note: String = "No calibration bias applied yet."
)

data class GameVersionRule(
    val id: String,
    val versionCode: String,
    val label: String,
    val maxScale: Int = 200,
    val scaleMultiplier: Double = 1.0,
    val verified: Boolean = true,
    val notes: String
)

data class SensitivityRecommendation(
    val values: SensitivityValues,
    val explanations: SensitivityExplanations,
    val deviceTitle: String,
    val effectiveDpi: Int,
    val playstyle: PlaystyleProfile,
    val grip: FingerGrip,
    val versionCode: String,
    val calibrationApplied: Boolean
)
