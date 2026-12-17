package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ChipsetTier
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SpecMetricPill
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState
import kotlin.math.roundToInt

private data class BoosterChecklistItem(val title: String, val detail: String)

private val preMatchChecklist = listOf(
    BoosterChecklistItem("Close heavy background apps", "Free RAM before launching Free Fire (especially on 4GB devices like Honor X5b or Oppo A53)."),
    BoosterChecklistItem("Keep at least 3 GB free storage", "Low flash storage slows shader caching and increases lobby stutter."),
    BoosterChecklistItem("Disable Power Saving mode", "Battery Saver caps CPU clocks and drops screen refresh to 60Hz."),
    BoosterChecklistItem("Unplug fast charging during ranked", "Charging + gaming elevates battery temperature and triggers thermal throttling."),
    BoosterChecklistItem("Enable Do Not Disturb", "Prevents floating notification banners from interrupting drag swipes.")
)

@Composable
fun GameBoosterScreen(
    state: RzUiState,
    onToggleChecklistBit: (Int) -> Unit,
    onRefreshTelemetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary
    val device = state.activeDevice
    val t = state.telemetry

    val (recommendedGraphics, recommendedFps, recommendedShadow) = when (device.chipsetTier) {
        ChipsetTier.ENTRY -> Triple("Smooth", "Normal / High (Test heat)", "OFF")
        ChipsetTier.MIDRANGE -> Triple("Standard", "High FPS", "OFF")
        ChipsetTier.UPPER_MIDRANGE -> Triple("Ultra (No Shadows)", "High FPS", "OFF")
        ChipsetTier.FLAGSHIP -> Triple("Ultra / Max", "High FPS", "Optional")
    }

    val thermalStatus = when {
        t == null -> "Unknown"
        t.batteryTempCelsius >= 41f -> "Hot (${t.batteryTempCelsius}°C)"
        t.batteryTempCelsius >= 36f -> "Warm (${t.batteryTempCelsius}°C)"
        t.batteryTempCelsius > 0f -> "Cool (${t.batteryTempCelsius}°C)"
        else -> "Not Reported"
    }
    val thermalColor = when {
        t != null && t.batteryTempCelsius >= 41f -> primary
        t != null && t.batteryTempCelsius >= 36f -> rzColors.cautionAmber
        else -> rzColors.verifiedGreen
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Safe Game Booster",
                    subtitle = "Hardware-aware optimization guidance for ${device.modelName}",
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefreshTelemetry) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh live telemetry", tint = primary)
                }
            }
        }

        // Live Device Health Telemetry
        item {
            TacticalCard(highlighted = true) {
                Text(
                    text = "LIVE DEVICE TELEMETRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Available RAM",
                        value = t?.let { "${it.availableRamMb} / ${it.totalRamMb} MB" } ?: "Unavailable",
                        accent = rzColors.telemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Free Storage",
                        value = t?.let { "${it.freeStorageGb.roundToInt()} / ${it.totalStorageGb.roundToInt()} GB" } ?: "Unavailable",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Battery",
                        value = t?.takeIf { it.batteryPercent >= 0 }?.let { "${it.batteryPercent}%${if (it.isCharging) " (Charging)" else ""}" } ?: "Unavailable",
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Thermal",
                        value = thermalStatus,
                        accent = thermalColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recommended Free Fire In-Game Settings
        item {
            TacticalCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = rzColors.verifiedGreen)
                    Text(
                        text = "RECOMMENDED FREE FIRE DISPLAY SETTINGS",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Graphics",
                        value = recommendedGraphics,
                        accent = primary,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "High FPS",
                        value = recommendedFps,
                        accent = rzColors.verifiedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Shadows",
                        value = recommendedShadow,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (device.chipsetTier == ChipsetTier.ENTRY) {
                        "Low-End Optimization Profile (${device.chipset}): Prioritize 'Smooth' graphics to stabilize frame pacing during close-range gloo-wall fights and avoid thermal frame drops."
                    } else {
                        "Matched to ${device.chipset} (${device.chipsetTier.label}): Keeping Shadows OFF reduces GPU heat by ~15-20% in long Clash Squad sessions while maintaining crisp visibility."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }

        // Touch & Background Management Guidance
        item {
            TacticalCard {
                Text(
                    text = "TOUCH, RAM & THERMAL BEST PRACTICES",
                    style = MaterialTheme.typography.labelSmall,
                    color = rzColors.telemetryCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                GuidanceBullet(Icons.Filled.Memory, "RAM Awareness", "Avoid third-party 'RAM Cleaner' apps that aggressively kill and respawn services—manually swipe away heavy social/video apps instead.")
                Spacer(modifier = Modifier.height(8.dp))
                GuidanceBullet(Icons.Filled.Storage, "Storage Headroom", "Keep 15%+ internal storage free so Android TRIM and game asset streaming run cleanly.")
                Spacer(modifier = Modifier.height(8.dp))
                GuidanceBullet(Icons.Filled.Thermostat, "Touch & Heat", "Wipe screen oils before ranked play, disable 3-finger screenshot gestures, and pause if battery exceeds 41°C.")
                Spacer(modifier = Modifier.height(8.dp))
                GuidanceBullet(Icons.Filled.BatteryChargingFull, "Display Refresh Lock", "On 90Hz/120Hz devices, confirm Refresh Rate is set to High/Adaptive in Android Display settings (Battery Saver forces 60Hz).")
            }
        }

        // Interactive Safe Pre-Match Checklist
        item {
            val completedCount = (0 until preMatchChecklist.size).count { (state.boosterChecklistMask and (1 shl it)) != 0 }
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PRE-MATCH CHECKLIST",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    StatusBadge(
                        text = "$completedCount / ${preMatchChecklist.size}",
                        color = if (completedCount == preMatchChecklist.size) rzColors.verifiedGreen else primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                preMatchChecklist.forEachIndexed { index, item ->
                    val checked = (state.boosterChecklistMask and (1 shl index)) != 0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleChecklistBit(index) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = rzColors.subtleText
                            )
                        }
                    }
                }
            }
        }

        // Integrity Policy Note
        item {
            TacticalCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = rzColors.verifiedGreen, modifier = Modifier.size(20.dp))
                    Text(
                        text = stringResource(R.string.disclaimer_booster),
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun GuidanceBullet(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    text: String
) {
    val rzColors = LocalRzColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = rzColors.subtleText, modifier = Modifier.size(18.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = text, style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
        }
    }
}
