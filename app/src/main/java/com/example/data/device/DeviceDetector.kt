package com.example.data.device

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.Display
import com.example.domain.model.ChipsetTier
import com.example.domain.model.DetectedDeviceTelemetry
import com.example.domain.model.DeviceSpec
import com.example.domain.model.FormFactor
import com.example.domain.model.SpecVerification
import kotlin.math.roundToInt
import kotlin.math.sqrt

class DeviceDetector(private val context: Context) {

    fun detect(catalogDevices: List<DeviceSpec> = DeviceCatalog.devices): DetectedDeviceTelemetry {
        val resources = context.resources
        val displayMetrics = resources.displayMetrics
        val configuration = resources.configuration

        val widthPx = displayMetrics.widthPixels
        val heightPx = displayMetrics.heightPixels
        val densityDpi = displayMetrics.densityDpi
        val smallestWidthDp = configuration.smallestScreenWidthDp.takeIf { it > 0 } ?: 360

        val refreshRateHz = resolveRefreshRateHz()
        val (totalRamMb, availableRamMb) = resolveMemoryInfo()
        val (totalStorageGb, freeStorageGb) = resolveStorageInfo()
        val (batteryPercent, batteryTempC, isCharging) = resolveBatteryInfo()

        val manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Unknown" }
        val brand = Build.BRAND.orEmpty().ifBlank { manufacturer }
        val model = Build.MODEL.orEmpty().ifBlank { "Unknown" }

        val (matched, note) = DeviceCatalog.matchDetectedDevice(
            allDevices = catalogDevices,
            manufacturer = manufacturer,
            brand = brand,
            model = model
        )

        return DetectedDeviceTelemetry(
            manufacturer = manufacturer.replaceFirstChar { it.uppercase() },
            brand = brand.replaceFirstChar { it.uppercase() },
            model = model,
            deviceCodename = Build.DEVICE.orEmpty().ifBlank { "Unknown" },
            hardwarePlatform = Build.HARDWARE.orEmpty().ifBlank { "Unknown" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            sdkInt = Build.VERSION.SDK_INT,
            widthPx = widthPx,
            heightPx = heightPx,
            densityDpi = densityDpi,
            smallestWidthDp = smallestWidthDp,
            refreshRateHz = refreshRateHz,
            totalRamMb = totalRamMb,
            availableRamMb = availableRamMb,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            batteryPercent = batteryPercent,
            batteryTempCelsius = batteryTempC,
            isCharging = isCharging,
            matchedDevice = matched,
            matchConfidenceNote = note
        )
    }

    fun buildFallbackSpecFromTelemetry(telemetry: DetectedDeviceTelemetry): DeviceSpec {
        val xdpi = context.resources.displayMetrics.xdpi.takeIf { it > 50f } ?: 320f
        val ydpi = context.resources.displayMetrics.ydpi.takeIf { it > 50f } ?: 320f
        val widthInches = telemetry.widthPx / xdpi
        val heightInches = telemetry.heightPx / ydpi
        val estimatedInches = sqrt(widthInches * widthInches + heightInches * heightInches)
            .toDouble()
            .coerceIn(4.5, 14.5)
        val roundedInches = (estimatedInches * 10.0).roundToInt() / 10.0

        val isTablet = telemetry.smallestWidthDp >= 600 || roundedInches >= 8.0
        val ramGb = ((telemetry.totalRamMb + 512) / 1024).toInt().coerceAtLeast(2)
        val chipsetTier = when {
            ramGb >= 12 && telemetry.refreshRateHz >= 120 -> ChipsetTier.FLAGSHIP
            ramGb >= 8 && telemetry.refreshRateHz >= 90 -> ChipsetTier.MIDRANGE
            ramGb <= 4 -> ChipsetTier.ENTRY
            else -> ChipsetTier.MIDRANGE
        }

        return DeviceSpec(
            id = "detected_${telemetry.manufacturer.lowercase()}_${telemetry.model.lowercase().replace(" ", "_")}",
            brand = telemetry.manufacturer,
            modelName = telemetry.model,
            modelCode = telemetry.deviceCodename,
            formFactor = if (isTablet) FormFactor.TABLET else FormFactor.PHONE,
            chipset = "${telemetry.hardwarePlatform} (Reported by OS)",
            chipsetTier = chipsetTier,
            screenWidthPx = minOf(telemetry.widthPx, telemetry.heightPx),
            screenHeightPx = maxOf(telemetry.widthPx, telemetry.heightPx),
            displaySizeInches = roundedInches,
            refreshRateHz = telemetry.refreshRateHz,
            touchSamplingHz = null,
            ramVariantsGb = listOf(ramGb),
            storageVariantsGb = listOf(telemetry.totalStorageGb.roundToInt().coerceAtLeast(16)),
            defaultMinWidthDp = telemetry.smallestWidthDp,
            regionalNotes = "Auto-detected live device metrics",
            verification = SpecVerification.ESTIMATED,
            isCustom = false
        )
    }

    private fun resolveRefreshRateHz(): Int {
        return try {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            (display?.refreshRate ?: 60f).roundToInt().coerceIn(60, 240)
        } catch (_: Exception) {
            60
        }
    }

    private fun resolveMemoryInfo(): Pair<Long, Long> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am?.getMemoryInfo(memInfo)
            val totalMb = memInfo.totalMem / (1024L * 1024L)
            val availMb = memInfo.availMem / (1024L * 1024L)
            totalMb to availMb
        } catch (_: Exception) {
            0L to 0L
        }
    }

    private fun resolveStorageInfo(): Pair<Double, Double> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val bytesPerGb = 1024.0 * 1024.0 * 1024.0
            val totalGb = stat.totalBytes / bytesPerGb
            val freeGb = stat.availableBytes / bytesPerGb
            totalGb to freeGb
        } catch (_: Exception) {
            0.0 to 0.0
        }
    }

    private fun resolveBatteryInfo(): Triple<Int, Float, Boolean> {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
            val rawTemp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            val tempC = rawTemp / 10f
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            Triple(pct, tempC, charging)
        } catch (_: Exception) {
            Triple(-1, 0f, false)
        }
    }
}
