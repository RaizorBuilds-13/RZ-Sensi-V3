package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.local.CalibrationSessionEntity
import com.example.ui.theme.LocalRzColors
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.SpecMetricPill
import com.example.ui.theme.StatusBadge
import com.example.ui.theme.TacticalCard
import com.example.ui.viewmodel.RzUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

enum class CalibrationDrill(val title: String, val instruction: String) {
    DRAG_HEADSHOT(
        title = "Drag Headshot",
        instruction = "Touch the bottom fire reticle and drag upward smoothly into the red head zone across 5 flicks."
    ),
    TARGET_TRACKING(
        title = "Target Tracking",
        instruction = "Hold and keep your finger inside the moving cyan target ring during the 8-second sweep."
    ),
    REACTION_SNAP(
        title = "Reaction Snap",
        instruction = "Tap 5 neon targets as fast as possible as they spawn across the arena."
    )
}

@Composable
fun AimCalibrationScreen(
    state: RzUiState,
    onSaveCalibration: (
        drillType: String,
        score: Int,
        accuracyPercent: Int,
        avgReactionMs: Int,
        overshootRatio: Float,
        userFeedback: String,
        recommendedBiasDelta: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val rzColors = LocalRzColors.current
    val primary = MaterialTheme.colorScheme.primary

    var selectedDrill by remember { mutableStateOf(CalibrationDrill.DRAG_HEADSHOT) }
    var isRunning by remember { mutableStateOf(false) }
    var lastAccuracy by remember { mutableStateOf<Int?>(null) }
    var lastReactionMs by remember { mutableStateOf<Int?>(null) }
    var lastOvershootRatio by remember { mutableStateOf(0f) }
    var lastFeedbackPending by remember { mutableStateOf(false) }
    var sessionMessage by remember { mutableStateOf("Choose a drill and press Start to calibrate your finger drag & reaction baseline.") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Aim Calibration Studio",
                subtitle = "Interactive drills that adapt sensitivity to your real finger mechanics",
                badge = "${state.calibrationSessions.size} LOGGED"
            )
        }

        // Drill Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalibrationDrill.entries.forEach { drill ->
                    FilterChip(
                        selected = selectedDrill == drill,
                        onClick = {
                            selectedDrill = drill
                            isRunning = false
                            lastFeedbackPending = false
                            sessionMessage = drill.instruction
                        },
                        label = { Text(drill.title) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("drill_chip_${drill.name.lowercase()}")
                    )
                }
            }
        }

        // Interactive Arena
        item {
            TacticalCard(highlighted = isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedDrill.title.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = {
                            isRunning = !isRunning
                            lastFeedbackPending = false
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("calibration_start_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = primary)
                    ) {
                        Text(if (isRunning) "Reset" else "Start Drill")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = sessionMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
                Spacer(modifier = Modifier.height(10.dp))

                when (selectedDrill) {
                    CalibrationDrill.DRAG_HEADSHOT -> DragHeadshotArena(
                        isRunning = isRunning,
                        primaryColor = primary,
                        gridColor = rzColors.metallicBorder,
                        accentCyan = rzColors.telemetryCyan,
                        onCompleted = { acc, overshoot ->
                            isRunning = false
                            lastAccuracy = acc
                            lastReactionMs = null
                            lastOvershootRatio = overshoot
                            lastFeedbackPending = true
                            val trend = when {
                                overshoot > 0.15f -> "Overshot above head"
                                overshoot < -0.15f -> "Undershot chest level"
                                else -> "On head zone"
                            }
                            sessionMessage = "Drag drill complete: $acc% accuracy ($trend). Confirm how it felt below."
                        }
                    )

                    CalibrationDrill.TARGET_TRACKING -> TargetTrackingArena(
                        isRunning = isRunning,
                        primaryColor = primary,
                        gridColor = rzColors.metallicBorder,
                        accentCyan = rzColors.telemetryCyan,
                        onCompleted = { acc ->
                            isRunning = false
                            lastAccuracy = acc
                            lastReactionMs = null
                            lastOvershootRatio = 0f
                            lastFeedbackPending = true
                            sessionMessage = "Tracking complete: $acc% time-on-target. Submit your feel feedback below."
                        }
                    )

                    CalibrationDrill.REACTION_SNAP -> ReactionSnapArena(
                        isRunning = isRunning,
                        primaryColor = primary,
                        gridColor = rzColors.metallicBorder,
                        onCompleted = { acc, avgMs ->
                            isRunning = false
                            lastAccuracy = acc
                            lastReactionMs = avgMs
                            lastOvershootRatio = 0f
                            lastFeedbackPending = true
                            sessionMessage = "Reaction Snap complete: ${avgMs}ms average ($acc% hit rate). Log your feedback below."
                        }
                    )
                }

                if (lastFeedbackPending && lastAccuracy != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "How did your drag/aim feel on ${state.activeDevice.modelName}?",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSaveCalibration(
                                    selectedDrill.title,
                                    lastAccuracy ?: 0,
                                    lastAccuracy ?: 0,
                                    lastReactionMs ?: 0,
                                    lastOvershootRatio,
                                    "Felt Too Slow",
                                    6
                                )
                                lastFeedbackPending = false
                                sessionMessage = "Saved! Generator will apply a +6 drag boost when calibration is enabled."
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Too Slow")
                        }
                        Button(
                            onClick = {
                                val delta = when {
                                    lastOvershootRatio > 0.18f -> -3
                                    lastOvershootRatio < -0.18f -> 3
                                    else -> 0
                                }
                                onSaveCalibration(
                                    selectedDrill.title,
                                    lastAccuracy ?: 0,
                                    lastAccuracy ?: 0,
                                    lastReactionMs ?: 0,
                                    lastOvershootRatio,
                                    "Just Right",
                                    delta
                                )
                                lastFeedbackPending = false
                                sessionMessage = "Saved calibrated baseline! History updated offline."
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = rzColors.verifiedGreen)
                        ) {
                            Text("Just Right")
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveCalibration(
                                    selectedDrill.title,
                                    lastAccuracy ?: 0,
                                    lastAccuracy ?: 0,
                                    lastReactionMs ?: 0,
                                    lastOvershootRatio,
                                    "Overshot",
                                    -6
                                )
                                lastFeedbackPending = false
                                sessionMessage = "Saved! Generator will dampen by -6 to curb head overshoot."
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Overshot")
                        }
                    }
                }
            }
        }

        // Calibration Summary
        item {
            TacticalCard {
                Text(
                    text = "ACTIVE CALIBRATION IMPACT",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecMetricPill(
                        label = "Drag Offset",
                        value = "${if (state.calibrationAdjustment.dragBiasOffset >= 0) "+" else ""}${state.calibrationAdjustment.dragBiasOffset}",
                        accent = primary,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Avg Accuracy",
                        value = state.calibrationAdjustment.trackingAccuracyPct?.let { "$it%" } ?: "—",
                        accent = rzColors.verifiedGreen,
                        modifier = Modifier.weight(1f)
                    )
                    SpecMetricPill(
                        label = "Avg Reaction",
                        value = state.calibrationAdjustment.avgReactionMs?.let { "${it} ms" } ?: "—",
                        accent = rzColors.telemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.calibrationAdjustment.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = rzColors.subtleText
                )
            }
        }

        item {
            SectionHeader(
                title = "Calibration History",
                subtitle = "Progress tracked locally across drills"
            )
        }

        if (state.calibrationSessions.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "Complete any drill above to log accuracy, reaction speed, and sensitivity adjustment history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = rzColors.subtleText
                    )
                }
            }
        } else {
            items(state.calibrationSessions, key = { it.id }) { session ->
                CalibrationHistoryCard(session)
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DragHeadshotArena(
    isRunning: Boolean,
    primaryColor: Color,
    gridColor: Color,
    accentCyan: Color,
    onCompleted: (accuracyPct: Int, avgOvershootRatio: Float) -> Unit
) {
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }
    var round by remember(isRunning) { mutableIntStateOf(0) }
    var hits by remember(isRunning) { mutableIntStateOf(0) }
    var cumulativeOvershoot by remember(isRunning) { mutableFloatStateOf(0f) }
    var targetXFraction by remember(isRunning, round) { mutableFloatStateOf(0.5f) }
    val trailPoints = remember { mutableListOf<Offset>() }
    var dragHeadY by remember { mutableFloatStateOf(0f) }
    var dragTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning, round) {
        if (isRunning && round in 0..4) {
            targetXFraction = 0.25f + Random.nextFloat() * 0.5f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, gridColor, MaterialTheme.shapes.medium)
            .onSizeChanged { arenaSize = it }
            .pointerInput(isRunning, round) {
                if (!isRunning) return@pointerInput
                detectDragGestures(
                    onDragStart = { start ->
                        trailPoints.clear()
                        trailPoints.add(start)
                        dragHeadY = start.y
                        dragTick++
                    },
                    onDrag = { change, _ ->
                        trailPoints.add(change.position)
                        dragHeadY = change.position.y
                        dragTick++
                    },
                    onDragEnd = {
                        val w = arenaSize.width.toFloat().coerceAtLeast(1f)
                        val h = arenaSize.height.toFloat().coerceAtLeast(1f)
                        val headCenter = Offset(w * targetXFraction, h * 0.26f)
                        val headRadius = 32f
                        val endPoint = trailPoints.lastOrNull() ?: Offset.Zero
                        val dist = hypot(endPoint.x - headCenter.x, endPoint.y - headCenter.y)
                        if (dist <= headRadius * 1.9f) {
                            hits++
                        }
                        // Negative = stopped below head (too slow), positive = overshot above head
                        val verticalOvershoot = (headCenter.y - endPoint.y) / (h * 0.5f)
                        cumulativeOvershoot += verticalOvershoot

                        val nextRound = round + 1
                        if (nextRound >= 5) {
                            val acc = ((hits / 5f) * 100f).roundToInt()
                            onCompleted(acc, cumulativeOvershoot / 5f)
                        } else {
                            round = nextRound
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dummy = dragTick // subscribe to trail redraw
            val headCenter = Offset(size.width * targetXFraction, size.height * 0.26f)
            val chestCenter = Offset(size.width * targetXFraction, size.height * 0.43f)
            val fireOrigin = Offset(size.width * 0.5f, size.height * 0.84f)

            // Body & head target silhouette
            drawCircle(
                color = gridColor.copy(alpha = 0.7f),
                radius = 34.dp.toPx(),
                center = chestCenter,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = primaryColor.copy(alpha = 0.24f),
                radius = 22.dp.toPx(),
                center = headCenter
            )
            drawCircle(
                color = primaryColor,
                radius = 22.dp.toPx(),
                center = headCenter,
                style = Stroke(width = 4f)
            )

            // Fire start button
            drawCircle(
                color = accentCyan.copy(alpha = 0.2f),
                radius = 28.dp.toPx(),
                center = fireOrigin
            )
            drawCircle(
                color = accentCyan,
                radius = 28.dp.toPx(),
                center = fireOrigin,
                style = Stroke(width = 3f)
            )

            // Drag path
            if (trailPoints.size > 1 && dummy >= 0) {
                val path = Path().apply {
                    moveTo(trailPoints.first().x, trailPoints.first().y)
                    for (i in 1 until trailPoints.size) {
                        lineTo(trailPoints[i].x, trailPoints[i].y)
                    }
                }
                drawPath(path, color = primaryColor, style = Stroke(width = 5f))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge(text = if (isRunning) "FLICK ${round + 1}/5" else "READY", color = primaryColor)
            StatusBadge(text = "HITS $hits", color = accentCyan)
        }
    }
}

@Composable
private fun TargetTrackingArena(
    isRunning: Boolean,
    primaryColor: Color,
    gridColor: Color,
    accentCyan: Color,
    onCompleted: (accuracyPct: Int) -> Unit
) {
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }
    var elapsedTicks by remember(isRunning) { mutableIntStateOf(0) }
    var onTargetTicks by remember(isRunning) { mutableIntStateOf(0) }
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.5f) }
    var fingerPos by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        val totalTicks = 80 // 8 seconds @ 100ms
        for (tick in 1..totalTicks) {
            delay(100)
            elapsedTicks = tick
            val phase = tick * 0.14
            targetX = (0.5 + 0.34 * kotlin.math.sin(phase)).toFloat()
            targetY = (0.5 + 0.25 * kotlin.math.cos(phase * 1.35)).toFloat()
            val pos = fingerPos
            if (pos != null && arenaSize.width > 0) {
                val tx = arenaSize.width * targetX
                val ty = arenaSize.height * targetY
                if (hypot(pos.x - tx, pos.y - ty) <= 85f) {
                    onTargetTicks++
                }
            }
        }
        val acc = ((onTargetTicks / totalTicks.toFloat()) * 100f).roundToInt()
        onCompleted(acc)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, gridColor, MaterialTheme.shapes.medium)
            .onSizeChanged { arenaSize = it }
            .pointerInput(isRunning) {
                if (!isRunning) return@pointerInput
                detectDragGestures(
                    onDragStart = { fingerPos = it },
                    onDrag = { change, _ -> fingerPos = change.position },
                    onDragEnd = { fingerPos = null }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * targetX, size.height * targetY)
            drawCircle(accentCyan.copy(alpha = 0.22f), radius = 30.dp.toPx(), center = center)
            drawCircle(accentCyan, radius = 30.dp.toPx(), center = center, style = Stroke(width = 4f))
            fingerPos?.let { p ->
                drawCircle(primaryColor, radius = 10.dp.toPx(), center = p)
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val pct = if (elapsedTicks > 0) ((onTargetTicks * 100f) / elapsedTicks).roundToInt() else 0
            StatusBadge(text = if (isRunning) "${(80 - elapsedTicks) / 10}s LEFT" else "8s TRACKING", color = accentCyan)
            StatusBadge(text = "LOCK $pct%", color = primaryColor)
        }
    }
}

@Composable
private fun ReactionSnapArena(
    isRunning: Boolean,
    primaryColor: Color,
    gridColor: Color,
    onCompleted: (accuracyPct: Int, avgReactionMs: Int) -> Unit
) {
    var arenaSize by remember { mutableStateOf(IntSize.Zero) }
    var round by remember(isRunning) { mutableIntStateOf(0) }
    var hits by remember(isRunning) { mutableIntStateOf(0) }
    var attempts by remember(isRunning) { mutableIntStateOf(0) }
    var totalReactionMs by remember(isRunning) { mutableLongStateOf(0L) }
    var spawnTimeMs by remember(isRunning, round) { mutableLongStateOf(System.currentTimeMillis()) }
    var targetX by remember(isRunning, round) { mutableFloatStateOf(0.5f) }
    var targetY by remember(isRunning, round) { mutableFloatStateOf(0.5f) }

    LaunchedEffect(isRunning, round) {
        if (isRunning) {
            targetX = 0.18f + Random.nextFloat() * 0.64f
            targetY = 0.22f + Random.nextFloat() * 0.56f
            spawnTimeMs = System.currentTimeMillis()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, gridColor, MaterialTheme.shapes.medium)
            .onSizeChanged { arenaSize = it }
            .pointerInput(isRunning, round) {
                if (!isRunning) return@pointerInput
                detectTapGestures { tap ->
                    attempts++
                    val tx = arenaSize.width * targetX
                    val ty = arenaSize.height * targetY
                    if (hypot(tap.x - tx, tap.y - ty) <= 95f) {
                        hits++
                        totalReactionMs += (System.currentTimeMillis() - spawnTimeMs).coerceIn(80L, 2500L)
                        val next = round + 1
                        if (next >= 5) {
                            val acc = ((hits / attempts.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
                            val avgMs = (totalReactionMs / 5L).toInt()
                            onCompleted(acc, avgMs)
                        } else {
                            round = next
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * targetX, size.height * targetY)
            drawCircle(primaryColor.copy(alpha = 0.25f), radius = 26.dp.toPx(), center = center)
            drawCircle(primaryColor, radius = 26.dp.toPx(), center = center, style = Stroke(width = 4f))
            drawCircle(Color.White, radius = 5.dp.toPx(), center = center)
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge(text = if (isRunning) "TARGET ${round + 1}/5" else "TAP TARGETS", color = primaryColor)
        }
    }
}

@Composable
private fun CalibrationHistoryCard(session: CalibrationSessionEntity) {
    val rzColors = LocalRzColors.current
    val timeText = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(session.timestamp))
    TacticalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${session.drillType} • ${session.accuracyPercent}% Accuracy",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = buildString {
                        append("Feedback: ${session.userFeedback}")
                        if (session.avgReactionMs > 0) append(" • ${session.avgReactionMs}ms")
                        append(" • Bias ${if (session.recommendedBiasDelta >= 0) "+" else ""}${session.recommendedBiasDelta}")
                    },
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
