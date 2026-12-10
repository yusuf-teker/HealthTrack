package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.yusufteker.healthtrack.core.model.BreathingPattern
import com.yusufteker.healthtrack.core.model.ExerciseDefinition
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutMediaConfig
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymMachineAnimations
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val BreathAccentColor = Color(0xFF38BDF8)

data class RepBreathState(
    val cycleProgress: Float,
    val frameIndex: Int,
    val frameCount: Int,
    val breathFill: Float,
    val isInhaling: Boolean,
    val activePhaseDurationMs: Int = 2400,
    val motionProgress: Float = 0f
)

fun computeRepBreathState(
    cycleProgress: Float,
    pattern: BreathingPattern,
    inhaleDurationMs: Int = 2500,
    exhaleDurationMs: Int = 1900,
    isThreeFrame: Boolean = true
): RepBreathState {
    val p = cycleProgress.coerceIn(0f, 1f)
    val safeInhale = inhaleDurationMs.coerceAtLeast(800)
    val safeExhale = exhaleDurationMs.coerceAtLeast(800)
    val totalMs = (safeInhale + safeExhale).toFloat()

    val firstPhaseFraction = when (pattern) {
        BreathingPattern.INHALE_TO_PEAK_EXHALE_RETURN,
        BreathingPattern.STEADY_RHYTHMIC -> safeInhale / totalMs
        BreathingPattern.EXHALE_TO_PEAK_INHALE_RETURN -> safeExhale / totalMs
    }.coerceIn(0.2f, 0.8f)

    val inFirstPhase = p <= firstPhaseFraction
    val phaseProgress = if (inFirstPhase) {
        (p / firstPhaseFraction).coerceIn(0f, 1f)
    } else {
        ((p - firstPhaseFraction) / (1f - firstPhaseFraction)).coerceIn(0f, 1f)
    }

    val frameCount = if (isThreeFrame) 3 else 2
    val frameIndex = if (isThreeFrame) {
        if (inFirstPhase) {
            when {
                phaseProgress < 0.34f -> 0
                phaseProgress < 0.68f -> 1
                else -> 2
            }
        } else {
            when {
                phaseProgress < 0.32f -> 2
                phaseProgress < 0.66f -> 1
                else -> 0
            }
        }
    } else {
        if (inFirstPhase) 0 else 1
    }

    val (isInhaling, breathFill) = when (pattern) {
        BreathingPattern.INHALE_TO_PEAK_EXHALE_RETURN -> {
            if (inFirstPhase) {
                true to phaseProgress
            } else {
                false to (1f - phaseProgress)
            }
        }
        BreathingPattern.EXHALE_TO_PEAK_INHALE_RETURN -> {
            if (inFirstPhase) {
                false to (1f - phaseProgress)
            } else {
                true to phaseProgress
            }
        }
        BreathingPattern.STEADY_RHYTHMIC -> {
            if (inFirstPhase) {
                true to (0.18f + phaseProgress * 0.82f)
            } else {
                false to (0.18f + (1f - phaseProgress) * 0.82f)
            }
        }
    }

    val rawMotion = if (inFirstPhase) phaseProgress else (1f - phaseProgress)
    val easedMotion = KinematicsEngine.easeInOutSine(rawMotion)

    return RepBreathState(
        cycleProgress = p,
        frameIndex = frameIndex,
        frameCount = frameCount,
        breathFill = breathFill.coerceIn(0f, 1f),
        isInhaling = isInhaling,
        activePhaseDurationMs = if (isInhaling) safeInhale else safeExhale,
        motionProgress = easedMotion
    )
}

/**
 * Loads a Cloudflare R2 384x384 dark-studio equipment WebP via Coil 3,
 * falling back cleanly to a dark obsidian bio-telemetry studio badge when offline
 * or before assets are uploaded to R2.
 */
@Composable
fun EquipmentArtwork(
    equipment: WorkoutEquipment,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp)
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val accent = Color(equipment.accentHex)
    val remoteUrl = remember(equipment.imagePath, WorkoutMediaConfig.mediaVersion) {
        WorkoutMediaConfig.resolveMediaUrl(equipment.imagePath)
    }
    var imageLoaded by remember(remoteUrl) { mutableStateOf(false) }

    val backdropBrush = if (isDark) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFF475569).copy(alpha = 0.58f),
                Color(0xFF1E293B).copy(alpha = 0.92f),
                Color(0xFF0F172A)
            )
        )
    } else {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                Color(0xFFF1F5F9),
                Color(0xFFE2E8F0)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backdropBrush),
        contentAlignment = Alignment.Center
    ) {
        if (!imageLoaded) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = equipment.emoji,
                    fontSize = 30.sp
                )
            }
        }
        if (remoteUrl != null) {
            AsyncImage(
                model = remoteUrl,
                contentDescription = equipment.localizedLabel(language),
                contentScale = ContentScale.Fit,
                onSuccess = { imageLoaded = true },
                onError = { imageLoaded = false },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
    }
}

/**
 * Renders standardized 3-frame (960x320) ping-pong or 2-frame (640x320) horizontal WebP
 * exercise sprites from R2 with a synchronized live breathing indicator bar.
 *
 * Uses a single Coil painter per exercise so bandwidth & disk cache stay minimal (~45-70 KB).
 * Tapping toggles play/pause.
 */
@Composable
fun ExerciseAnimationBox(
    exercise: ExerciseDefinition,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    showPhaseBadge: Boolean = true,
    showPlayPauseControl: Boolean = false,
    showCompactBreathingBar: Boolean = true,
    initiallyPlaying: Boolean = true,
    forcedMotionProgress: Float? = null,
    onClick: (() -> Unit)? = null,
    onRepCycleUpdate: ((RepBreathState) -> Unit)? = null
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val accent = Color(exercise.primaryMuscle.accentHex)
    val hasKinematic = remember(exercise.id) { GymMachineAnimations.isSupported(exercise.id) }
    val remoteUrl = remember(exercise.spritePath, WorkoutMediaConfig.mediaVersion, hasKinematic) {
        if (hasKinematic) null else WorkoutMediaConfig.resolveMediaUrl(exercise.spritePath)
    }

    var isPlaying by remember(exercise.id) { mutableStateOf(initiallyPlaying && forcedMotionProgress == null) }
    var cycleProgress by remember(exercise.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, exercise.id, exercise.repCycleDurationMs, hasKinematic, forcedMotionProgress) {
        if (!isPlaying || forcedMotionProgress != null) return@LaunchedEffect
        val cycleMs = exercise.repCycleDurationMs.coerceAtLeast(1600).toFloat()
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val dtMs = ((frameNanos - lastFrameNanos) / 1_000_000f).coerceIn(0f, 100f)
                    cycleProgress = (cycleProgress + dtMs / cycleMs) % 1f
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val painter = rememberAsyncImagePainter(model = remoteUrl)
    val painterState by painter.state.collectAsState()
    val isLoaded = !hasKinematic && painterState is AsyncImagePainter.State.Success
    val intrinsic = painter.intrinsicSize
    val isThreeFrame = if (isLoaded && intrinsic.width > 0f && intrinsic.height > 0f) {
        (intrinsic.width / intrinsic.height) >= 2.5f
    } else {
        true
    }

    val baseRepState = computeRepBreathState(
        cycleProgress = cycleProgress,
        pattern = exercise.breathingPattern,
        inhaleDurationMs = exercise.inhaleDurationMs,
        exhaleDurationMs = exercise.exhaleDurationMs,
        isThreeFrame = isThreeFrame
    )
    val repState = if (forcedMotionProgress != null) {
        val fp = forcedMotionProgress.coerceIn(0f, 1f)
        val forcedIdx = when {
            fp < 0.28f -> 0
            fp < 0.72f -> 1
            else -> 2
        }
        baseRepState.copy(
            frameIndex = forcedIdx,
            motionProgress = fp,
            breathFill = 1f - fp
        )
    } else {
        baseRepState
    }

    LaunchedEffect(repState) {
        onRepCycleUpdate?.invoke(repState)
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF0A0F1A), Color(0xFF131B2E), accent.copy(alpha = 0.16f))
                    } else {
                        listOf(Color(0xFF0F172A), Color(0xFF182238), accent.copy(alpha = 0.18f))
                    }
                )
            )
            .border(
                width = 1.dp,
                color = accent.copy(alpha = 0.30f),
                shape = shape
            )
            .clickable {
                if (onClick != null) {
                    onClick()
                } else {
                    isPlaying = !isPlaying
                }
            }
    ) {
        val boxW = maxWidth
        val boxH = maxHeight

        if (hasKinematic) {
            val reserveRatio = when {
                showPhaseBadge && boxH < 130.dp -> 0.22f
                showPhaseBadge -> 0.12f
                else -> 0.03f
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                with(GymMachineAnimations) {
                    drawExercise(
                        exerciseId = exercise.id,
                        motionProgress = repState.motionProgress,
                        accent = accent,
                        breathFill = repState.breathFill,
                        bottomReserveRatio = reserveRatio
                    )
                }
            }
        } else if (isLoaded) {
            val totalFrames = repState.frameCount
            Crossfade(
                targetState = repState.frameIndex,
                animationSpec = tween(durationMillis = 240),
                modifier = Modifier.fillMaxSize()
            ) { idx ->
                Box(
                    modifier = Modifier.fillMaxSize().clip(shape),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Image(
                        painter = painter,
                        contentDescription = exercise.localizedName(language),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.CenterStart,
                        modifier = Modifier
                            .requiredWidth(boxW * totalFrames)
                            .requiredHeight(boxH)
                            .graphicsLayer {
                                translationX = -(idx * (size.width / totalFrames))
                            }
                    )
                }
            }
        } else {
            // Crisp dark-studio placeholder while loading or before R2 sprite upload
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (boxW >= 140.dp) 64.dp else 36.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f))
                        .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = exercise.primaryMuscle.emoji,
                        fontSize = if (boxW >= 140.dp) 28.sp else 17.sp
                    )
                }
            }
        }

        if (showPlayPauseControl) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xB30B0F19))
                    .border(0.8.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (showPhaseBadge) {
            val phaseLabel = when (repState.frameIndex) {
                0 -> exercise.localizedStartPose(language)
                1 -> if (repState.frameCount == 3) exercise.localizedMidPose(language) else exercise.localizedPeakPose(language)
                else -> exercise.localizedPeakPose(language)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xCC080C16))
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = phaseLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(repState.frameCount) { dotIdx ->
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (repState.frameIndex == dotIdx) accent
                                        else Color.White.copy(alpha = 0.32f)
                                    )
                            )
                        }
                    }
                }
                if (showCompactBreathingBar) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(Color(0xFF0B0F19))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(repState.breathFill.coerceIn(0.04f, 1f))
                                .background(BreathAccentColor)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full synchronized breathing indicator bar paired beneath the expanded animation player.
 * Uses a single calm accent color with dynamic fill/drain synced to each exercise's inhale & exhale tempo.
 */
@Composable
fun ExerciseBreathingCoachBar(
    exercise: ExerciseDefinition,
    repState: RepBreathState,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val barColor = BreathAccentColor
    val percent = (repState.breathFill * 100f).roundToInt().coerceIn(0, 100)
    val tenths = (repState.activePhaseDurationMs / 100f).roundToInt()
    val secNumber = if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
    val durationText = strFmt("{0} sn", "{0}s", secNumber)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = barColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, barColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Air,
                        contentDescription = null,
                        tint = barColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (repState.isInhaling) {
                            str("Nefes Al ↑", "Inhale ↑")
                        } else {
                            str("Nefes Ver ↓", "Exhale ↓")
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = barColor
                    )
                }
                Text(
                    text = "$durationText · $percent%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }

            // Smooth fill/drain breathing gauge bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0B0F19).copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(repState.breathFill.coerceIn(0.03f, 1f))
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(barColor.copy(alpha = 0.75f), barColor)
                            )
                        )
                )
            }

            Text(
                text = exercise.breathingPattern.localizedGuide(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
