package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DetectedDeviceTelemetry
import com.example.domain.model.DeviceSpec
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard

@Composable
fun OnboardingScreen(
    detectedTelemetry: DetectedDeviceTelemetry?,
    activeDevice: DeviceSpec,
    onContinue: () -> Unit
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = "RZ SENSI V3 • OFFLINE ENGINE", color = primary)
                    TextButton(
                        onClick = onContinue,
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text("Skip", color = rzColors.subtleText)
                    }
                }

                Text(
                    text = "PRECISION SENSITIVITY.\nCALIBRATED TO YOUR HARDWARE.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Built for worldwide phones and tablets—from entry-level 4GB devices to 144Hz gaming tablets. No accounts, no game-file tampering, and 100% offline profile storage.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = rzColors.subtleText
                )

                TacticalCard(highlighted = true) {
                    Text(
                        text = "DETECTED HARDWARE SNAPSHOT",
                        style = MaterialTheme.typography.labelSmall,
                        color = primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = detectedTelemetry?.let { "${it.manufacturer} ${it.model}" } ?: activeDevice.displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = detectedTelemetry?.matchConfidenceNote
                            ?: "Matched ${activeDevice.displayTitle} (${activeDevice.resolutionLabel}, ${activeDevice.refreshRateHz}Hz).",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }

                OnboardingPillarRow(
                    icon = Icons.Filled.Devices,
                    title = "Global Phone & Tablet Database",
                    desc = "Verified specs across 22+ brands with custom device entry and clear unverified labels."
                )
                OnboardingPillarRow(
                    icon = Icons.Filled.Tune,
                    title = "Universal Sensitivity Generator",
                    desc = "Computes 0-200 sliders & Fire Button size from PPI, aspect ratio, refresh rate, and DPI."
                )
                OnboardingPillarRow(
                    icon = Icons.Filled.CenterFocusStrong,
                    title = "Interactive Aim Calibration",
                    desc = "Drag headshot, tracking, and reaction drills that refine your future recommendations."
                )
                OnboardingPillarRow(
                    icon = Icons.Filled.Shield,
                    title = "Safe DPI & Booster Guidance",
                    desc = "Transparent Developer Options DPI guidance and safe thermal/RAM checklists."
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_start_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text(
                    text = "Launch RZ Sensi V3",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.size(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun OnboardingPillarRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    val rzColors = LocalRzColors.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, rzColors.metallicBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }
    }
}
