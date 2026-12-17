package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedProfileEntity
import com.example.domain.engine.SensitivityGenerator
import com.example.domain.model.FingerGrip
import com.example.domain.model.PlaystyleProfile
import com.example.domain.model.SensitivityValues
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState
import kotlin.math.roundToInt

@Composable
fun GeneratorScreen(
    state: RzUiState,
    onSelectPlaystyle: (PlaystyleProfile) -> Unit,
    onSelectGrip: (FingerGrip) -> Unit,
    onUpdateDpi: (Int) -> Unit,
    onUpdateCustomBias: (Int) -> Unit,
    onToggleCalibrationFeedback: (Boolean) -> Unit,
    onUpdateValues: (SensitivityValues) -> Unit,
    onResetValues: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onLoadProfile: (SavedProfileEntity) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onSetCompareProfiles: (Long?, Long?) -> Unit,
    onOpenDevicePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    var showExplanations by remember { mutableStateOf(true) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var dpiText by remember(state.userDpi) { mutableStateOf(state.userDpi.toString()) }

    val values = state.editableValues
    val maxScale = state.activeVersion.maxScale

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Universal Sensitivity Generator",
                subtitle = "Tailored to ${state.activeDevice.displayTitle} • ${state.activeVersion.versionCode}",
                badge = if (state.isManuallyEdited) "EDITED" else "AUTO-COMPUTED"
            )
        }

        // Device, DPI & Calibration Inputs Card
        item {
            TacticalCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.activeDevice.displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${state.activeDevice.displaySizeInches}\" • ${state.activeDevice.resolutionLabel} • ${state.activeDevice.refreshRateHz}Hz",
                            style = MaterialTheme.typography.bodySmall,
                            color = rzColors.subtleText
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenDevicePicker,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Change")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = rzColors.metallicBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = dpiText,
                        onValueChange = { input ->
                            dpiText = input.filter { it.isDigit() }.take(4)
                            dpiText.toIntOrNull()?.let { parsed ->
                                if (parsed in 280..1200) onUpdateDpi(parsed)
                            }
                        },
                        label = { Text("DPI / Min Width (dp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("generator_dpi_input")
                    )
                    OutlinedButton(
                        onClick = {
                            val base = state.activeDevice.defaultMinWidthDp
                            dpiText = base.toString()
                            onUpdateDpi(base)
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Default (${state.activeDevice.defaultMinWidthDp})")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Playstyle Profile",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlaystyleProfile.entries.forEach { profile ->
                        FilterChip(
                            selected = state.playstyle == profile,
                            onClick = { onSelectPlaystyle(profile) },
                            label = { Text(profile.label) },
                            modifier = Modifier.testTag("playstyle_chip_${profile.name.lowercase()}")
                        )
                    }
                }
                Text(
                    text = state.playstyle.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )

                if (state.playstyle == PlaystyleProfile.CUSTOM) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Custom Curve Bias: ${if (state.customBiasPercent >= 0) "+" else ""}${state.customBiasPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary
                    )
                    Slider(
                        value = state.customBiasPercent.toFloat(),
                        onValueChange = { onUpdateCustomBias(it.roundToInt()) },
                        valueRange = -25f..25f
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Finger Control Layout",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FingerGrip.entries.forEach { grip ->
                        FilterChip(
                            selected = state.grip == grip,
                            onClick = { onSelectGrip(grip) },
                            label = { Text(grip.shortLabel) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Apply Aim Calibration Feedback",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = state.calibrationAdjustment.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = rzColors.subtleText
                        )
                    }
                    Switch(
                        checked = state.applyCalibrationFeedback,
                        onCheckedChange = onToggleCalibrationFeedback
                    )
                }
            }
        }

        // Computed Sensitivity Sliders Card
        item {
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CALIBRATED OUTPUT (0–$maxScale)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showExplanations = !showExplanations }) {
                        Icon(
                            imageVector = if (showExplanations) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle explanations"
                        )
                    }
                }

                Text(
                    text = state.recommendation.explanations.deviceSummaryNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )

                Spacer(modifier = Modifier.height(12.dp))

                SensitivitySliderRow(
                    label = "General",
                    value = values.general,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.generalReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(general = it)) }
                )
                SensitivitySliderRow(
                    label = "Red Dot",
                    value = values.redDot,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.redDotReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(redDot = it)) }
                )
                SensitivitySliderRow(
                    label = "2x Scope",
                    value = values.scope2x,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.scope2xReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(scope2x = it)) }
                )
                SensitivitySliderRow(
                    label = "4x Scope",
                    value = values.scope4x,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.scope4xReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(scope4x = it)) }
                )
                SensitivitySliderRow(
                    label = "Sniper Scope",
                    value = values.sniperScope,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.sniperReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(sniperScope = it)) }
                )
                SensitivitySliderRow(
                    label = "Free Look",
                    value = values.freeLook,
                    range = 0f..maxScale.toFloat(),
                    explanation = state.recommendation.explanations.freeLookReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(freeLook = it)) }
                )
                SensitivitySliderRow(
                    label = "Fire Button Size (%)",
                    value = values.fireButtonSize,
                    range = 30f..80f,
                    unitSuffix = "%",
                    explanation = state.recommendation.explanations.fireButtonReason,
                    showExplanation = showExplanations,
                    onValueChange = { onUpdateValues(values.copy(fireButtonSize = it)) }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("generator_save_profile_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save")
                    }
                    OutlinedButton(
                        onClick = {
                            val formatted = SensitivityGenerator.formatForClipboard(
                                profileName = "${state.activeDevice.modelName} ${state.playstyle.label}",
                                rec = state.recommendation.copy(values = values)
                            )
                            copyToClipboard(context, formatted)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("generator_copy_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy")
                    }
                    IconButton(
                        onClick = onResetValues,
                        modifier = Modifier.testTag("generator_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset to computed baseline"
                        )
                    }
                }
            }
        }

        // Honest Calibration Disclaimer
        item {
            TacticalCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = rzColors.cautionAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.disclaimer_sensitivity),
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        }

        // Saved Profiles & Compare Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(
                    title = "Offline Saved Profiles",
                    subtitle = "Stored locally in Room SQLite",
                    modifier = Modifier.weight(1f)
                )
                if (state.savedProfiles.size >= 2) {
                    OutlinedButton(
                        onClick = { showCompareDialog = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("generator_compare_button")
                    ) {
                        Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Compare")
                    }
                }
            }
        }

        if (state.savedProfiles.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "No offline profiles saved yet. Tap 'Save' above to store configurations for different weapons, DPIs, or devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        } else {
            items(state.savedProfiles, key = { it.id }) { profile ->
                SavedProfileCard(
                    profile = profile,
                    onLoad = { onLoadProfile(profile) },
                    onCopy = {
                        val text = """
                            RZ SENSI V3 — ${profile.name}
                            Device: ${profile.deviceTitle} (${profile.dpiUsed}dp) | ${profile.versionCode}
                            General: ${profile.general} | Red Dot: ${profile.redDot}
                            2x: ${profile.scope2x} | 4x: ${profile.scope4x} | Sniper: ${profile.sniperScope}
                            Free Look: ${profile.freeLook} | Fire Button: ${profile.fireButtonSize}%
                        """.trimIndent()
                        copyToClipboard(context, text)
                    },
                    onDelete = { onDeleteProfile(profile.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showSaveDialog) {
        SaveProfileDialog(
            defaultName = "${state.activeDevice.modelName} • ${state.playstyle.label}",
            onDismiss = { showSaveDialog = false },
            onConfirm = { name, notes ->
                onSaveProfile(name, notes)
                showSaveDialog = false
            }
        )
    }

    if (showCompareDialog && state.savedProfiles.size >= 2) {
        CompareProfilesDialog(
            profiles = state.savedProfiles,
            selectedAId = state.compareProfileAId,
            selectedBId = state.compareProfileBId,
            onSelect = onSetCompareProfiles,
            onDismiss = { showCompareDialog = false }
        )
    }
}

@Composable
private fun SensitivitySliderRow(
    label: String,
    value: Int,
    range: FloatRangeCompat,
    unitSuffix: String = "",
    explanation: String,
    showExplanation: Boolean,
    onValueChange: (Int) -> Unit
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            StatusBadge(
                text = "$value$unitSuffix",
                color = primary
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = primary,
                activeTrackColor = primary,
                inactiveTrackColor = rzColors.metallicBorder
            )
        )
        AnimatedVisibility(visible = showExplanation) {
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = rzColors.subtleText,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

private typealias FloatRangeCompat = ClosedFloatingPointRange<Float>

@Composable
private fun SavedProfileCard(
    profile: SavedProfileEntity,
    onLoad: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val rzColors = LocalRzColors.current
    TacticalCard {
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
                    color = rzColors.subtleText
                )
            }
            Row {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy saved profile")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete saved profile",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Gen ${profile.general} • Red ${profile.redDot} • 2x ${profile.scope2x} • 4x ${profile.scope4x} • Sniper ${profile.sniperScope} • Free ${profile.freeLook} • Fire ${profile.fireButtonSize}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (profile.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = profile.notes,
                style = MaterialTheme.typography.bodySmall,
                color = rzColors.subtleText
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onLoad,
            modifier = Modifier.height(48.dp)
        ) {
            Text("Load into Editor")
        }
    }
}

@Composable
private fun SaveProfileDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Sensitivity Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Optional Notes (e.g. MP40 / M1887)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, notes) }) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CompareProfilesDialog(
    profiles: List<SavedProfileEntity>,
    selectedAId: Long?,
    selectedBId: Long?,
    onSelect: (Long?, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val a = profiles.firstOrNull { it.id == selectedAId } ?: profiles.first()
    val b = profiles.firstOrNull { it.id == selectedBId } ?: profiles.last()
    val rzColors = LocalRzColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compare Profiles") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Profile A:", style = MaterialTheme.typography.labelSmall, color = rzColors.subtleText)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profiles.forEach { p ->
                        FilterChip(selected = p.id == a.id, onClick = { onSelect(p.id, b.id) }, label = { Text(p.name) })
                    }
                }
                Text("Profile B:", style = MaterialTheme.typography.labelSmall, color = rzColors.subtleText)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    profiles.forEach { p ->
                        FilterChip(selected = p.id == b.id, onClick = { onSelect(a.id, p.id) }, label = { Text(p.name) })
                    }
                }
                HorizontalDivider(color = rzColors.metallicBorder)
                CompareRow("General", a.general, b.general)
                CompareRow("Red Dot", a.redDot, b.redDot)
                CompareRow("2x Scope", a.scope2x, b.scope2x)
                CompareRow("4x Scope", a.scope4x, b.scope4x)
                CompareRow("Sniper", a.sniperScope, b.sniperScope)
                CompareRow("Free Look", a.freeLook, b.freeLook)
                CompareRow("Fire Size %", a.fireButtonSize, b.fireButtonSize)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun CompareRow(label: String, valA: Int, valB: Int) {
    val diff = valB - valA
    val diffText = when {
        diff > 0 -> "+$diff"
        diff < 0 -> "$diff"
        else -> "0"
    }
    val diffColor = when {
        diff > 0 -> LocalRzColors.current.verifiedGreen
        diff < 0 -> MaterialTheme.colorScheme.primary
        else -> LocalRzColors.current.subtleText
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
        Text("$valA", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.7f))
        Text("$valB", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(0.7f))
        Text(diffText, style = MaterialTheme.typography.labelMedium, color = diffColor, fontWeight = FontWeight.Bold)
    }
}

private fun copyToClipboard(context: Context, content: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("RZ Sensi V3 Config", content))
    Toast.makeText(context, "Sensitivity copied to clipboard", Toast.LENGTH_SHORT).show()
}
