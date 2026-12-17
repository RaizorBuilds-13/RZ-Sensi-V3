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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import com.example.domain.model.FormFactor
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SpecMetricPill
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState
import kotlin.math.roundToInt

@Composable
fun DpiCenterScreen(
    state: RzUiState,
    onUpdateDpi: (Int) -> Unit,
    onApplyAndOpenGenerator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary
    val device = state.activeDevice
    val baseDp = device.defaultMinWidthDp
    var dpiInput by remember(state.userDpi) { mutableStateOf(state.userDpi.toString()) }

    val safeMin = if (device.formFactor == FormFactor.TABLET) baseDp else 360
    val safeMax = if (device.formFactor == FormFactor.TABLET) (baseDp + 220).coerceAtMost(960) else 620
    val recommendedStart = if (device.formFactor == FormFactor.TABLET) baseDp else (baseDp + 60).coerceAtMost(480)
    val recommendedEnd = if (device.formFactor == FormFactor.TABLET) baseDp + 120 else (baseDp + 180).coerceAtMost(560)
    val shiftPercent = (((state.userDpi.toDouble() / baseDp.toDouble()) - 1.0) * 100.0).roundToInt()

    val isAggressive = state.userDpi > safeMax || state.userDpi < 320

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "DPI Intelligence Center",
                subtitle = "Android Smallest Width (dp) guidance for ${device.displayTitle}",
                badge = "${state.userDpi} DP"
            )
        }

        item {
            TacticalCard(highlighted = true) {
                Text(
                    text = "ACTIVE MINIMUM WIDTH INPUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = dpiInput,
                        onValueChange = { raw ->
                            dpiInput = raw.filter { it.isDigit() }.take(4)
                            dpiInput.toIntOrNull()?.let { parsed ->
                                if (parsed in 280..1200) onUpdateDpi(parsed)
                            }
                        },
                        label = { Text("Smallest Width (dp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dpi_center_input")
                    )
                    OutlinedButton(
                        onClick = {
                            dpiInput = baseDp.toString()
                            onUpdateDpi(baseDp)
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset $baseDp")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = state.userDpi.toFloat().coerceIn(300f, 960f),
                    onValueChange = {
                        val rounded = it.roundToInt()
                        dpiInput = rounded.toString()
                        onUpdateDpi(rounded)
                    },
                    valueRange = 300f..960f,
                    colors = SliderDefaults.colors(thumbColor = primary, activeTrackColor = primary)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Stock Base",
                        value = "$baseDp dp",
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Safe Window",
                        value = "$recommendedStart–$recommendedEnd dp",
                        accent = rzColors.verifiedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Pointer Shift",
                        value = "${if (shiftPercent >= 0) "+" else ""}$shiftPercent%",
                        accent = if (isAggressive) rzColors.cautionAmber else rzColors.telemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isAggressive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusBadge(
                        text = "CAUTION: Extreme dp values can shrink system UI or cause boot/layout glitches on some OEM skins.",
                        color = rzColors.cautionAmber,
                        icon = Icons.Filled.Warning
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onApplyAndOpenGenerator,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primary)
                ) {
                    Text("View Updated Sensitivity for ${state.userDpi}dp")
                }
            }
        }

        if (device.formFactor == FormFactor.TABLET) {
            item {
                TacticalCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.TabletAndroid, contentDescription = null, tint = rzColors.telemetryCyan)
                        Text(
                            text = "Tablet-Specific DPI Guidance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tablets such as ${device.displayTitle} already ship at ${baseDp}dp+ minimum width. Raising DPI aggressively on 11-inch panels often triggers cramped HUD icons without improving drag control. Staying between $recommendedStart–$recommendedEnd dp preserves comfortable claw HUD spacing while RZ Sensi V3 tunes in-game speed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        }

        item {
            TacticalCard {
                Text(
                    text = "HOW DPI / SMALLEST WIDTH WORKS",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "In Android Developer Options, 'Smallest width' (dp) controls UI density scaling. Increasing this number makes touch sweeps cover slightly more virtual display pixels, which feels like higher touch sensitivity in Free Fire—while our generator automatically balances slider speed so your aim stays controllable.",
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Safe Manual Adjustment & Reset Steps",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "1. Open Android Settings > About Phone > tap Build Number 7 times (if Developer Options is hidden).\n" +
                        "2. Go to System > Developer Options > Smallest width.\n" +
                        "3. Note your stock value ($baseDp dp) before changing it so you can reset cleanly anytime.\n" +
                        "4. Increase gradually in +20 to +40 dp steps—never jump straight above 800dp on a phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }

        item {
            TacticalCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = rzColors.cautionAmber, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Android Security Boundary: Standard apps cannot modify system 'Smallest width' directly without protected system/ADB permissions. RZ Sensi V3 never alters system settings silently—you remain in full control.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
