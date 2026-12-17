package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityLogEntity
import com.example.data.local.SavedProfileEntity
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SpecMetricPill
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalHeroBanner
import com.example.ui.viewmodel.RzUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: RzUiState,
    onOpenGenerator: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenCalibration: () -> Unit,
    onOpenDpiCenter: () -> Unit,
    onOpenGameBooster: () -> Unit,
    onOpenVersionManager: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshDetection: () -> Unit,
    onLoadSavedProfile: (SavedProfileEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary
    val device = state.activeDevice

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RZ SENSI V3",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tactical Sensitivity & Device Intelligence",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = state.activeVersion.versionCode,
                        color = if (state.activeVersion.verified) rzColors.verifiedGreen else rzColors.cautionAmber,
                        icon = Icons.Filled.Verified
                    )
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("dashboard_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings and Help",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        item {
            TacticalHeroBanner(
                title = device.displayTitle,
                subtitle = "${device.chipset} • ${device.displaySizeInches}\" ${device.refreshRateHz}Hz • ${device.resolutionLabel}",
                chipLabel = if (state.telemetry?.matchedDevice?.id == device.id) "AUTO-DETECTED MATCH" else "ACTIVE PROFILE DEVICE",
                trailingContent = {
                    IconButton(
                        onClick = onRefreshDetection,
                        modifier = Modifier.testTag("dashboard_refresh_detection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Re-scan device hardware",
                            tint = primary
                        )
                    }
                }
            )
        }

        // Device Summary & Compatibility Card
        item {
            TacticalCard {
                SectionHeader(
                    title = "Device Summary",
                    subtitle = state.telemetry?.matchConfidenceNote ?: "Offline device database active",
                    badge = device.verification.label.uppercase()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "DPI Width",
                        value = "${state.userDpi} dp",
                        accent = primary,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Refresh",
                        value = "${device.refreshRateHz} Hz",
                        accent = rzColors.telemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Form",
                        value = device.formFactor.label,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Touch Polling",
                        value = device.touchSamplingLabel,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Compatibility",
                        value = "${state.activeVersion.versionCode} Ready",
                        accent = rzColors.verifiedGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenGenerator,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_generate_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Sensi")
                    }
                    OutlinedButton(
                        onClick = onOpenDevices,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_switch_device_button")
                    ) {
                        Icon(Icons.Filled.Devices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Switch Device")
                    }
                }
            }
        }

        // Core Modules Grid (2x2 clean cards)
        item {
            SectionHeader(
                title = "Command Modules",
                subtitle = "All tools operate offline with local storage"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "Generate Sensi",
                        subtitle = "${state.playstyle.label} • Gen ${state.recommendation.values.general}",
                        icon = Icons.Filled.Tune,
                        accent = primary,
                        onClick = onOpenGenerator,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_generate_sensi")
                    )
                    DashboardModuleTile(
                        title = "DPI Center",
                        subtitle = "Active ${state.userDpi}dp (Base ${device.defaultMinWidthDp}dp)",
                        icon = Icons.Filled.DisplaySettings,
                        accent = rzColors.telemetryCyan,
                        onClick = onOpenDpiCenter,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_dpi_center")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "Aim Calibration",
                        subtitle = if (state.calibrationSessions.isEmpty()) "3 interactive drills" else "${state.calibrationSessions.size} drill(s) logged",
                        icon = Icons.Filled.CenterFocusStrong,
                        accent = rzColors.cautionAmber,
                        onClick = onOpenCalibration,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_aim_calibration")
                    )
                    DashboardModuleTile(
                        title = "Game Booster",
                        subtitle = state.telemetry?.let { "${it.availableRamMb} MB free RAM" } ?: "Safe optimization",
                        icon = Icons.Filled.Bolt,
                        accent = rzColors.verifiedGreen,
                        onClick = onOpenGameBooster,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tile_game_booster")
                    )
                }
            }
        }

        // FF Version Management & Compatibility Strip
        item {
            TacticalCard(
                onClick = onOpenVersionManager,
                modifier = Modifier.testTag("dashboard_version_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FREE FIRE VERSION PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${state.activeVersion.label} (0-${state.activeVersion.maxScale} Scale)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = state.activeVersion.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = rzColors.subtleText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    StatusBadge(
                        text = if (state.activeVersion.verified) "VERIFIED" else "UNVERIFIED",
                        color = if (state.activeVersion.verified) rzColors.verifiedGreen else rzColors.cautionAmber,
                        icon = Icons.Filled.CheckCircle
                    )
                }
            }
        }

        // Saved Profiles Preview
        item {
            SectionHeader(
                title = "Saved Profiles",
                subtitle = "${state.savedProfiles.size} stored offline on device",
                badge = if (state.savedProfiles.isNotEmpty()) "${state.savedProfiles.size} SAVED" else null
            )
        }

        if (state.savedProfiles.isEmpty()) {
            item {
                TacticalCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            tint = rzColors.subtleText
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No saved sensitivity profiles yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Generate a profile tailored to ${device.modelName} and tap Save to keep it offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = rzColors.subtleText
                            )
                        }
                    }
                }
            }
        } else {
            items(state.savedProfiles.take(3), key = { it.id }) { profile ->
                TacticalCard(onClick = {
                    onLoadSavedProfile(profile)
                    onOpenGenerator()
                }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${profile.deviceTitle} • ${profile.playstyle} • ${profile.dpiUsed}dp • ${profile.versionCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = rzColors.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(text = "GEN ${profile.general}", color = primary)
                    }
                }
            }
        }

        // Recent Activity Feed
        item {
            SectionHeader(
                title = "Recent Activity",
                subtitle = "Local diagnostic & calibration log"
            )
        }

        if (state.recentActivity.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "Your calibration runs, device switches, and saved configs will appear here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        } else {
            items(state.recentActivity.take(4), key = { it.id }) { log ->
                ActivityRowCard(log = log)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DashboardModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TacticalCard(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = LocalRzColors.current.subtleText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivityRowCard(log: ActivityLogEntity) {
    val rzColors = LocalRzColors.current
    val timeText = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(log.timestamp))
    TacticalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = log.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                color = rzColors.subtleText
            )
        }
    }
}
