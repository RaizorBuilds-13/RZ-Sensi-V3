package com.example

import com.example.data.device.DeviceCatalog
import com.example.data.local.SensiRepository
import com.example.domain.engine.SensitivityGenerator
import com.example.domain.model.CalibrationAdjustment
import com.example.domain.model.FingerGrip
import com.example.domain.model.GameVersionRule
import com.example.domain.model.PlaystyleProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitivityGeneratorTest {

    private val ob56 = SensiRepository.defaultOb56Rule()

    @Test
    fun `mandatory devices produce distinct tailored sensitivity curves`() {
        val tabA9 = DeviceCatalog.devices.first { it.id == "samsung_tab_a9_plus_5g" }
        val honorX5b = DeviceCatalog.devices.first { it.id == "honor_x5b" }
        val spark30 = DeviceCatalog.devices.first { it.id == "tecno_spark_30" }
        val oppoA53 = DeviceCatalog.devices.first { it.id == "oppo_a53" }

        val tabSensi = SensitivityGenerator.generate(tabA9, tabA9.defaultMinWidthDp, PlaystyleProfile.DRAG_HEADSHOT, FingerGrip.FOUR_FINGER_CLAW, ob56)
        val honorSensi = SensitivityGenerator.generate(honorX5b, honorX5b.defaultMinWidthDp, PlaystyleProfile.DRAG_HEADSHOT, FingerGrip.TWO_THUMB, ob56)
        val sparkSensi = SensitivityGenerator.generate(spark30, spark30.defaultMinWidthDp, PlaystyleProfile.DRAG_HEADSHOT, FingerGrip.TWO_THUMB, ob56)
        val oppoSensi = SensitivityGenerator.generate(oppoA53, oppoA53.defaultMinWidthDp, PlaystyleProfile.DRAG_HEADSHOT, FingerGrip.TWO_THUMB, ob56)

        assertNotEquals(tabSensi.values, honorSensi.values)
        assertNotEquals(honorSensi.values, sparkSensi.values)
        assertNotEquals(sparkSensi.values, oppoSensi.values)
        assertTrue("Tablet should have lower General than 6.5\" phone", tabSensi.values.general < oppoSensi.values.general)
    }

    @Test
    fun `increasing DPI scales down sensitivity to prevent overspin`() {
        val spark30 = DeviceCatalog.devices.first { it.id == "tecno_spark_30" }
        val stockDpi = SensitivityGenerator.generate(spark30, 360, PlaystyleProfile.BALANCED, FingerGrip.TWO_THUMB, ob56)
        val highDpi = SensitivityGenerator.generate(spark30, 600, PlaystyleProfile.BALANCED, FingerGrip.TWO_THUMB, ob56)

        assertTrue(highDpi.values.general < stockDpi.values.general)
        assertTrue(highDpi.values.redDot < stockDpi.values.redDot)
        assertTrue(highDpi.explanations.deviceSummaryNote.contains("above baseline"))
    }

    @Test
    fun `drag headshot has higher drag velocity and smaller fire button than precision`() {
        val oppoA53 = DeviceCatalog.devices.first { it.id == "oppo_a53" }
        val drag = SensitivityGenerator.generate(oppoA53, 360, PlaystyleProfile.DRAG_HEADSHOT, FingerGrip.TWO_THUMB, ob56)
        val precision = SensitivityGenerator.generate(oppoA53, 360, PlaystyleProfile.PRECISION, FingerGrip.TWO_THUMB, ob56)

        assertTrue(drag.values.general > precision.values.general)
        assertTrue(drag.values.redDot > precision.values.redDot)
        assertTrue(drag.values.fireButtonSize < precision.values.fireButtonSize)
    }

    @Test
    fun `calibration bias and custom version rules scale within bounds`() {
        val honorX5b = DeviceCatalog.devices.first { it.id == "honor_x5b" }
        val baseline = SensitivityGenerator.generate(honorX5b, 360, PlaystyleProfile.BALANCED, FingerGrip.TWO_THUMB, ob56)
        val boosted = SensitivityGenerator.generate(
            honorX5b,
            360,
            PlaystyleProfile.BALANCED,
            FingerGrip.TWO_THUMB,
            ob56,
            calibration = CalibrationAdjustment(dragBiasOffset = 8, scopeStabilityOffset = -4)
        )

        assertTrue(boosted.values.general > baseline.values.general)
        assertTrue(boosted.calibrationApplied)

        val legacyScale = GameVersionRule("legacy", "CUSTOM", "Legacy 100", maxScale = 100, scaleMultiplier = 0.55, verified = false, notes = "Test")
        val scaled = SensitivityGenerator.generate(honorX5b, 360, PlaystyleProfile.AGGRESSIVE, FingerGrip.TWO_THUMB, legacyScale)
        assertTrue(scaled.values.general <= 100)
        assertTrue(scaled.values.redDot <= 100)
        assertEquals("CUSTOM", scaled.versionCode)
    }
}
