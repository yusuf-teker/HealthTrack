package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerIntent
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlinx.coroutines.delay

/**
 * Luxury Obsidian Bio-Telemetry Program Header with animated weekly completion ring
 * and 1-tap studio/library/equipment/share shortcuts.
 */
@Composable
fun ProgramOverviewHeroBanner(
    program: WorkoutProgram,
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val completedDays = state.weeklyCompletedDaysCount
    val totalDays = state.weeklyTotalTrainingDaysCount.coerceAtLeast(1)
    val progress = (completedDays.toFloat() / totalDays.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(650),
        label = "weeklyRingProgress"
    )
    val ringAccent = if (progress >= 1f) Color(0xFF10B981) else HealthColors.Primary
    val ringGlow = if (progress >= 1f) Color(0xFF34D399) else HealthColors.PrimaryGlow

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        borderGradient = listOf(
            ringAccent.copy(alpha = if (isDark) 0.42f else 0.32f),
            Color.White.copy(alpha = if (isDark) 0.06f else 0.25f)
        ),
        borderWidth = 1.dp,
        elevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ringAccent.copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Animated Circular Weekly Telemetry Ring
                    Box(
                        modifier = Modifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val trackColor = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f)
                        Canvas(modifier = Modifier.size(56.dp)) {
                            val stroke = 5.5.dp.toPx()
                            val inset = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            val sweep = (animatedProgress * 360f).coerceAtLeast(if (completedDays > 0) 14f else 0f)
                            if (sweep > 0f) {
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(ringAccent, ringGlow, ringAccent)),
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$completedDays/$totalDays",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (completedDays > 0) ringAccent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = str("gün", "days"),
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = program.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = HealthColors.Primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${program.inventory.environment.emoji} ${program.inventory.environment.localizedLabel(language)}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "${program.level.localizedLabel(language)} • ${program.goal.localizedTitle(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 1-Tap Quick Action Pill Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    QuickHeroPill(
                        icon = Icons.Default.Explore,
                        label = str("Hazır Programlar", "Templates"),
                        accent = HealthColors.Primary,
                        highlighted = true,
                        onClick = { onIntent(WorkoutPlannerIntent.OnOpenReadyTemplates) }
                    )
                    QuickHeroPill(
                        icon = Icons.Default.Bookmarks,
                        label = if (state.savedPrograms.isNotEmpty()) {
                            strFmt("Kayıtlı ({0})", "Saved ({0})", state.savedPrograms.size)
                        } else {
                            str("Kayıtlılar", "Saved")
                        },
                        accent = Color(0xFF8B5CF6),
                        onClick = { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(true)) }
                    )
                    QuickHeroPill(
                        icon = Icons.Default.Tune,
                        label = str("Ekipman", "Gear"),
                        accent = Color(0xFF0EA5E9),
                        onClick = { onIntent(WorkoutPlannerIntent.OnOpenEditEquipment) }
                    )
                    if (!state.isGuest) {
                        QuickHeroPill(
                            icon = Icons.Default.Share,
                            label = str("Paylaş", "Share"),
                            accent = Color(0xFF10B981),
                            onClick = { onIntent(WorkoutPlannerIntent.OnOpenShareProgramSheet(program)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHeroPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .bounceClick()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (highlighted) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 0.9.dp,
            color = if (highlighted) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Proportional horizontal muscle distribution bar showing which muscle groups the selected day hits.
 */
@Composable
fun DayMuscleBreakdownBar(
    day: PlannedWorkoutDay,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val breakdown = remember(day.exercises) {
        val counts = linkedMapOf<MuscleCategory, Int>()
        day.exercises.forEach { ex ->
            val muscle = ExerciseCatalog.byId(ex.exerciseId)?.primaryMuscle ?: return@forEach
            counts[muscle] = (counts[muscle] ?: 0) + ex.sets.coerceAtLeast(1)
        }
        val total = counts.values.sum().coerceAtLeast(1)
        counts.entries
            .sortedByDescending { it.value }
            .map { (muscle, sets) -> muscle to (sets.toFloat() / total.toFloat()) }
    }
    if (breakdown.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            breakdown.forEach { (muscle, fraction) ->
                Box(
                    modifier = Modifier
                        .weight(fraction.coerceAtLeast(0.06f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color(muscle.accentHex))
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            breakdown.forEach { (muscle, fraction) ->
                val accent = Color(muscle.accentHex)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${muscle.localizedLabel(language)} ${(fraction * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Live Guided Workout Telemetry Banner with pulsing LIVE dot, real-time elapsed clock,
 * set completion progress bar, and live estimated calories.
 */
@Composable
fun LiveWorkoutSessionBanner(
    sessionStartEpochMs: Long?,
    completedSets: Int,
    totalSets: Int,
    liveEstimatedCalories: Int,
    onCancelSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val emerald = Color(0xFF10B981)
    var nowMs by remember(sessionStartEpochMs) { mutableLongStateOf(currentTimeMillis()) }

    LaunchedEffect(sessionStartEpochMs) {
        if (sessionStartEpochMs == null) return@LaunchedEffect
        while (true) {
            nowMs = currentTimeMillis()
            delay(1000L)
        }
    }

    val elapsedSec = if (sessionStartEpochMs != null) {
        ((nowMs - sessionStartEpochMs).coerceAtLeast(0L) / 1000L).toInt()
    } else {
        0
    }
    val mins = elapsedSec / 60
    val secs = elapsedSec % 60
    val clockText = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    val progress = if (totalSets > 0) (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(progress, tween(350), label = "liveSetProgress")

    val pulse = rememberInfiniteTransition(label = "liveDotPulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "liveDotAlpha"
    )

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderGradient = listOf(emerald.copy(alpha = 0.65f), Color(0xFF34D399).copy(alpha = 0.25f)),
        borderWidth = 1.4.dp,
        elevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            emerald.copy(alpha = if (isDark) 0.18f else 0.11f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(emerald)
                    )
                    Text(
                        text = str("CANLI ANTRENMAN", "LIVE WORKOUT"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = emerald,
                        letterSpacing = 0.8.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = emerald.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCancelSession),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = str("İptal", "Cancel"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strFmt("{0} / {1} set tamamlandı", "{0} / {1} sets completed", completedSets, totalSets),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFF97316),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "~$liveEstimatedCalories kcal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF97316)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = emerald,
                    trackColor = emerald.copy(alpha = 0.16f)
                )
            }
        }
    }
}

/**
 * Automatic Interactive Rest Timer Card shown when a set is checked off.
 */
@Composable
fun RestTimerCountdownCard(
    isVisible: Boolean,
    remainingSec: Int,
    totalSec: Int,
    exerciseName: String?,
    onAdjustSeconds: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(0xFF38BDF8)
    AnimatedVisibility(
        visible = isVisible && remainingSec > 0,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        val mins = remainingSec / 60
        val secs = remainingSec % 60
        val formatted = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
        val fraction = if (totalSec > 0) (remainingSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f) else 0f
        val animatedFraction by animateFloatAsState(fraction, tween(300), label = "restTimerFrac")

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            borderGradient = listOf(accent.copy(alpha = 0.65f), Color(0xFF6366F1).copy(alpha = 0.35f)),
            borderWidth = 1.2.dp,
            elevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.10f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = str("Dinlenme Sayacı", "Rest Timer"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            if (!exerciseName.isNullOrBlank()) {
                                Text(
                                    text = exerciseName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.18f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(-15 to "-15s", 15 to "+15s").forEach { (delta, lbl) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAdjustSeconds(delta) },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 7.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSkip),
                        shape = RoundedCornerShape(10.dp),
                        color = accent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.FastForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = str("Atla", "Skip"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Copy Selected Day's Workout to Other Days in 1 Tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CopyDayBottomSheet(
    sourceDayIndex: Int,
    sourceDayTitle: String,
    exerciseCount: Int,
    onConfirmCopy: (Set<Int>) -> Unit,
    onDismiss: () -> Unit
) {
    val language = appLang()
    val fullDays = if (language == AppLanguage.TR) {
        listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    } else {
        listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    }
    var selectedTargets by remember(sourceDayIndex) { mutableStateOf(emptySet<Int>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str("Günü Başka Günlere Kopyala", "Copy Day to Other Days"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = strFmt(
                            "{0} ({1} hareket) hangi günlere kopyalansın?",
                            "Copy {0} ({1} exercises) to which days?",
                            sourceDayTitle,
                            exerciseCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = null)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..6).filter { it != sourceDayIndex }.forEach { dayIdx ->
                    val picked = dayIdx in selectedTargets
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedTargets = if (picked) selectedTargets - dayIdx else selectedTargets + dayIdx
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) HealthColors.Primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (picked) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = fullDays[dayIdx],
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (picked) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (picked) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (picked) HealthColors.Primary else Color.Transparent)
                                    .border(
                                        1.2.dp,
                                        if (picked) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (picked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(str("İptal", "Cancel"))
                }
                Button(
                    onClick = { onConfirmCopy(selectedTargets) },
                    enabled = selectedTargets.isNotEmpty(),
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strFmt("Kopyala ({0})", "Copy ({0})", selectedTargets.size),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
