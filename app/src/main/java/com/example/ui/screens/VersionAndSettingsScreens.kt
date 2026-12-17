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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState

@Composable
fun ToolsHubScreen(
    state: RzUiState,
    onOpenDpiCenter: () -> Unit,
    onOpenGameBooster: () -> Unit,
    onOpenVersions: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "System & Game Tools",
                subtitle = "DPI intelligence, safe optimization, version profiles & privacy"
            )
        }

        item {
            TacticalCard(onClick = onOpenDpiCenter, highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.DisplaySettings, contentDescription = null, tint = rzColors.telemetryCyan, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DPI Intelligence Center", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Active: ${state.userDpi}dp • Tablet & Phone safe adjustment guide", style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                    }
                    StatusBadge(text = "${state.userDpi} DP", color = rzColors.telemetryCyan)
                }
            }
        }

        item {
            TacticalCard(onClick = onOpenGameBooster) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = rzColors.verifiedGreen, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Safe Game Booster", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("FPS, graphics, RAM/storage & thermal checklist", style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                    }
                    StatusBadge(text = "SAFE", color = rzColors.verifiedGreen)
                }
            }
        }

        item {
            TacticalCard(onClick = onOpenVersions) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.Update, contentDescription = null, tint = primary, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Free Fire Version Profiles", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Active: ${state.activeVersion.label} (0-${state.activeVersion.maxScale} scale)", style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                    }
                    StatusBadge(
                        text = state.activeVersion.versionCode,
                        color = if (state.activeVersion.verified) rzColors.verifiedGreen else rzColors.cautionAmber
                    )
                }
            }
        }

        item {
            TacticalCard(onClick = onOpenSettings) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Filled.Help, contentDescription = null, tint = rzColors.subtleText, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Settings, Help, About & Privacy", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Theme, offline storage controls, FAQ, and policy transparency", style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                    }
                }
            }
        }
    }
}

@Composable
fun VersionManagerScreen(
    state: RzUiState,
    onSelectVersion: (String) -> Unit,
    onAddVersion: (code: String, label: String, maxScale: Int, multiplier: Double, verified: Boolean, notes: String) -> Unit,
    onDeleteVersion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary
    var showAddDialog by remember { mutableStateOf(false) }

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
                    title = "Free Fire Version Profiles",
                    subtitle = "OB56 baseline + configurable future update rules",
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_version_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = primary)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        items(state.gameVersions, key = { it.id }) { version ->
            val isActive = version.id == state.activeVersion.id
            TacticalCard(highlighted = isActive, onClick = { onSelectVersion(version.id) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(version.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "Code: ${version.versionCode} • Scale 0-${version.maxScale} • Factor x${version.scaleMultiplier}",
                            style = MaterialTheme.typography.labelMedium,
                            color = rzColors.subtleText
                        )
                    }
                    StatusBadge(
                        text = if (version.verified) "VERIFIED" else "UNVERIFIED",
                        color = if (version.verified) rzColors.verifiedGreen else rzColors.cautionAmber
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(version.notes, style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isActive) {
                        StatusBadge(text = "ACTIVE PROFILE", color = primary, icon = Icons.Filled.Check)
                    } else {
                        OutlinedButton(onClick = { onSelectVersion(version.id) }, modifier = Modifier.height(48.dp)) {
                            Text("Activate")
                        }
                    }
                    if (version.id != "ob56") {
                        IconButton(onClick = { onDeleteVersion(version.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete custom version", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddVersionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { code, label, maxScale, mult, notes ->
                onAddVersion(code, label, maxScale, mult, false, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddVersionDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, Double, String) -> Unit
) {
    var code by remember { mutableStateOf("OB57") }
    var label by remember { mutableStateOf("Free Fire OB57 (Custom)") }
    var maxScale by remember { mutableStateOf("200") }
    var multiplier by remember { mutableStateOf("1.0") }
    var notes by remember { mutableStateOf("Unverified patch profile created by user; adjust multiplier if patch alters camera curve.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Future Version Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Version Code (e.g. OB57)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Display Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxScale,
                        onValueChange = { maxScale = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Scale") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = multiplier,
                        onValueChange = { multiplier = it },
                        label = { Text("Multiplier") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Compatibility Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = code.isNotBlank(),
                onClick = {
                    onAdd(
                        code,
                        label,
                        maxScale.toIntOrNull() ?: 200,
                        multiplier.toDoubleOrNull() ?: 1.0,
                        notes
                    )
                }
            ) {
                Text("Add Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SettingsInfoScreen(
    state: RzUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onClearOfflineData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    var showConfirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings, Help & Privacy",
                subtitle = "RZ Sensi V3 • 100% Offline & Account-Free"
            )
        }

        // Settings
        item {
            TacticalCard {
                Text("PREFERENCES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tactical Dark Theme", style = MaterialTheme.typography.titleSmall)
                        Text("Charcoal & neon crimson default optimized for low-glare play.", style = MaterialTheme.typography.bodySmall, color = rzColors.subtleText)
                    }
                    Switch(checked = state.darkThemeEnabled, onCheckedChange = onToggleDarkTheme)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showConfirmReset = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Clear Offline Profiles, Custom Devices & Logs")
                }
            }
        }

        // Help & FAQ
        item {
            TacticalCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Help, contentDescription = null, tint = rzColors.telemetryCyan)
                    Text("Help & Calibration Guide", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• How do I find my best sensitivity?\nSelect your exact phone or tablet in Devices, enter your Developer Options 'Smallest width' (if modified) in DPI Center, run 1-2 Drag Headshot drills in Aim Calibration, and generate a tailored baseline.\n\n" +
                        "• Why does RZ Sensi V3 never guarantee 100% headshots?\nRecoil control, crosshairs, frame pacing, and finger speed vary per player. The engine computes an ergonomic starting point—you refine muscle memory.",
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }

        // Privacy
        item {
            TacticalCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = rzColors.verifiedGreen)
                    Text("Privacy & Security Guarantee", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Zero Account Required: All sensitivity profiles, custom devices, calibration drills, and booster checklists are stored strictly on your device using Android Room & DataStore.\n" +
                        "• Zero Invasive Permissions: RZ Sensi V3 does not request location, camera, microphone, storage, or overlay permissions.\n" +
                        "• Fair Play Compliant: Never injects scripts, modifies game binaries/OBB files, or bypasses Android security.",
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }

        // About
        item {
            TacticalCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("About RZ Sensi V3", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Version 3.0.0 (Native Android Edition)\nEngine Baseline: Free Fire OB56 (0–200 Scale)\nEngineered for low-RAM entry phones, flagship handsets, and Android tablets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }
    }

    if (showConfirmReset) {
        AlertDialog(
            onDismissRequest = { showConfirmReset = false },
            title = { Text("Reset Local Storage?") },
            text = { Text("This removes all saved sensitivity profiles, custom devices, and calibration logs from your device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearOfflineData()
                        showConfirmReset = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReset = false }) { Text("Cancel") }
            }
        )
    }
}
