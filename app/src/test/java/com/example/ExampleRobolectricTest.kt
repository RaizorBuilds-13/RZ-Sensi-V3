package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.CalibrationSessionEntity
import com.example.data.local.CustomDeviceEntity
import com.example.data.local.GameVersionEntity
import com.example.data.local.SavedProfileEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RZ Sensi V3", appName)
    }

    @Test
    fun `offline room storage persists profiles custom devices calibrations and ob56`() = runTest {
        db.savedProfileDao().insertProfile(
            SavedProfileEntity(
                name = "Tab A9+ Drag",
                deviceId = "samsung_tab_a9_plus_5g",
                deviceTitle = "Samsung Galaxy Tab A9+ 5G (SM-X216B)",
                playstyle = "Drag Headshot",
                grip = "4-Finger",
                dpiUsed = 600,
                versionCode = "OB56",
                general = 165,
                redDot = 158,
                scope2x = 142,
                scope4x = 126,
                sniperScope = 92,
                freeLook = 152,
                fireButtonSize = 46
            )
        )
        val profiles = db.savedProfileDao().observeAllProfiles().first()
        assertEquals(1, profiles.size)
        assertEquals(165, profiles.first().general)

        db.customDeviceDao().upsertDevice(
            CustomDeviceEntity(
                id = "custom_test_1",
                brand = "TestBrand",
                modelName = "X100",
                modelCode = "TB100",
                formFactor = "PHONE",
                chipset = "Unknown SoC",
                chipsetTier = "MIDRANGE",
                screenWidthPx = 1080,
                screenHeightPx = 2400,
                displaySizeInches = 6.6,
                refreshRateHz = 90,
                touchSamplingHz = null,
                ramGb = 8,
                storageGb = 128,
                defaultMinWidthDp = 360,
                verification = "UNKNOWN"
            )
        )
        val devices = db.customDeviceDao().observeCustomDevices().first()
        assertEquals(1, devices.size)

        db.calibrationDao().insertSession(
            CalibrationSessionEntity(
                drillType = "Drag Headshot",
                deviceId = "oppo_a53",
                score = 80,
                accuracyPercent = 80,
                avgReactionMs = 0,
                dragOvershootRatio = -0.1f,
                userFeedback = "Felt Too Slow",
                recommendedBiasDelta = 6
            )
        )
        val sessions = db.calibrationDao().observeSessions().first()
        assertEquals(1, sessions.size)
        assertEquals(6, sessions.first().recommendedBiasDelta)

        db.gameVersionDao().upsertVersion(
            GameVersionEntity("ob56", "OB56", "Free Fire OB56", 200, 1.0, true, "Baseline")
        )
        val versions = db.gameVersionDao().observeVersions().first()
        assertTrue(versions.any { it.versionCode == "OB56" })
    }
}
