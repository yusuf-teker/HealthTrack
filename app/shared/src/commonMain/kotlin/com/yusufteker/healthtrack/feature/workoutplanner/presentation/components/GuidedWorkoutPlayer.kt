package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.BreathingPattern
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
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
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlinx.coroutines.delay

/**
 * Full-screen step-by-step guided workout player launched when the user taps "Antrenmana Başla".
 * Features a large hero exercise animation, live breathing coach, set-by-set progression,
 * automatic rest timer, exercise stepper, and one-tap completion/log actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuidedWorkoutPlayer(
    day: PlannedWorkoutDay,
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val exercises = day.exercises
    if (exercises.isEmpty()) return

    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val emerald = Color(0xFF10B981)
    val currentIndex = state.activeWorkoutExerciseIndex.coerceIn(0, exercises.lastIndex)
    val planned = exercises[currentIndex]
    val definition = remember(planned.exerciseId) { ExerciseCatalog.byId(planned.exerciseId) }

    val completedSetsForCurrent = state.completedSetsByExercise[planned.id].orEmpty()
    val isCurrentExerciseDone = planned.id in state.completedExerciseIds ||
        completedSetsForCurrent.size >= planned.sets
    val nextUncompletedSet = (1..planned.sets).firstOrNull { it !in completedSetsForCurrent }

    val totalSetsInDay = state.totalPlannedSetsInDay
    val completedSetsInDay = state.totalCompletedSetsInDay
    val completedExercisesCount = exercises.count { ex ->
        ex.id in state.completedExerciseIds ||
            state.completedSetsByExercise[ex.id].orEmpty().size >= ex.sets
    }
    val allDayDone = completedExercisesCount >= exercises.size

    val liveCheckedExercises = remember(day, state.completedExerciseIds, state.completedSetsByExercise) {
        exercises.filter { ex ->
            ex.id in state.completedExerciseIds || state.completedSetsByExercise[ex.id].orEmpty().isNotEmpty()
        }
    }
    val liveEstimatedCalories = remember(day, liveCheckedExercises, state.userWeightKg, state.userBiometrics) {
        if (liveCheckedExercises.isEmpty()) 0
        else day.copy(exercises = liveCheckedExercises).estimatedCalories(
            userWeightKg = state.userWeightKg,
            biometrics = state.userBiometrics
        )
    }

    var nowMs by remember(state.sessionStartEpochMs) { mutableLongStateOf(currentTimeMillis()) }
    LaunchedEffect(state.sessionStartEpochMs) {
        if (state.sessionStartEpochMs == null) return@LaunchedEffect
        while (true) {
            nowMs = currentTimeMillis()
            delay(1000L)
        }
    }
    val elapsedSec = if (state.sessionStartEpochMs != null) {
        ((nowMs - state.sessionStartEpochMs).coerceAtLeast(0L) / 1000L).toInt()
    } else {
        0
    }
    val clockText = "${(elapsedSec / 60).toString().padStart(2, '0')}:${(elapsedSec % 60).toString().padStart(2, '0')}"

    val pulse = rememberInfiniteTransition(label = "guidedLiveDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "guidedLiveDotAlpha"
    )

    val overallProgress = if (totalSetsInDay > 0) {
        (completedSetsInDay.toFloat() / totalSetsInDay.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(overallProgress, tween(350), label = "guidedOverallProgress")

    val stepperListState = rememberLazyListState()
    LaunchedEffect(currentIndex) {
        stepperListState.animateScrollToItem((currentIndex - 1).coerceAtLeast(0))
    }

    var currentRepState by remember(planned.id) {
        mutableStateOf(
            computeRepBreathState(
                cycleProgress = 0f,
                pattern = definition?.breathingPattern ?: BreathingPattern.INHALE_TO_PEAK_EXHALE_RETURN
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clearFocusOnTap()
    ) {
        // 1. Full-Screen Top Command Bar
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.85f else 0.96f),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onIntent(WorkoutPlannerIntent.OnSetFullScreenWorkoutPlayerOpen(false)) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = str("Küçült", "Minimize"),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .alpha(dotAlpha)
                                .clip(CircleShape)
                                .background(emerald)
                        )
                        Text(
                            text = clockText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = emerald
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HealthColors.Primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = strFmt("Hareket {0}/{1}", "Exercise {0}/{1}", currentIndex + 1, exercises.size),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnCancelWorkoutSession) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = str("İptal", "Cancel"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Overall workout progress bar
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = emerald,
                    trackColor = emerald.copy(alpha = 0.16f)
                )

                // Step-by-Step Exercise Stepper Pills
                LazyRow(
                    state = stepperListState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    itemsIndexed(exercises, key = { _, ex -> ex.id }) { idx, ex ->
                        val exDone = ex.id in state.completedExerciseIds ||
                            state.completedSetsByExercise[ex.id].orEmpty().size >= ex.sets
                        val isSelected = idx == currentIndex
                        val exDef = ExerciseCatalog.byId(ex.exerciseId)
                        val pillBg = when {
                            isSelected -> HealthColors.Primary
                            exDone -> emerald.copy(alpha = 0.18f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        val pillBorder = when {
                            isSelected -> HealthColors.Primary
                            exDone -> emerald.copy(alpha = 0.6f)
                            else -> Color.Transparent
                        }
                        val pillText = when {
                            isSelected -> Color.White
                            exDone -> emerald
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnSelectWorkoutExerciseIndex(idx)) },
                            shape = RoundedCornerShape(10.dp),
                            color = pillBg,
                            border = BorderStroke(1.dp, pillBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (exDone && !isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = emerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${idx + 1}.",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = pillText
                                    )
                                }
                                Text(
                                    text = exDef?.localizedName(language) ?: ex.exerciseId,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = pillText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Scrollable Hero Animation + Set & Exercise Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Rest Timer Card (when resting between sets)
            AnimatedVisibility(
                visible = state.isRestTimerRunning,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                RestTimerCountdownCard(
                    isVisible = state.isRestTimerRunning,
                    remainingSec = state.restTimerRemainingSec,
                    totalSec = state.restTimerTotalSec,
                    exerciseName = state.restTimerExerciseName,
                    onAdjustSeconds = { onIntent(WorkoutPlannerIntent.OnAdjustRestTimer(it)) },
                    onSkip = { onIntent(WorkoutPlannerIntent.OnSkipRestTimer) }
                )
            }

            AnimatedContent(
                targetState = planned,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "guidedExerciseContent"
            ) { activePlanned ->
                val activeDef = ExerciseCatalog.byId(activePlanned.exerciseId)
                val accent = activeDef?.let { Color(it.primaryMuscle.accentHex) } ?: HealthColors.Primary
                val supportsWeight = activeDef?.requiredEquipment?.any { it.supportsWeightKg } == true

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Exercise Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            if (activeDef != null) {
                                Surface(
                                    color = accent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(7.dp)
                                ) {
                                    Text(
                                        text = activeDef.primaryMuscle.localizedLabel(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = activeDef?.localizedName(language) ?: activePlanned.exerciseId,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isCurrentExerciseDone) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = emerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, emerald.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = str("Tamamlandı", "Done"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = emerald
                                    )
                                }
                            }
                        }
                    }

                    // Large Hero Exercise Animation (larger than detail sheet's 250.dp)
                    if (activeDef != null) {
                        ExerciseAnimationBox(
                            exercise = activeDef,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            shape = RoundedCornerShape(24.dp),
                            showPhaseBadge = true,
                            showPlayPauseControl = true,
                            showCompactBreathingBar = false,
                            onRepCycleUpdate = { currentRepState = it }
                        )

                        ExerciseBreathingCoachBar(
                            exercise = activeDef,
                            repState = currentRepState
                        )
                    }

                    // Target Sets / Reps / Weight Card
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = HealthColors.Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strFmt(
                                            "{0} Set × {1} Tekrar",
                                            "{0} Sets × {1} Reps",
                                            activePlanned.sets,
                                            activePlanned.reps
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Text(
                                    text = strFmt("{0}s dinlenme", "{0}s rest", activePlanned.restSeconds),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (supportsWeight) {
                                val weightText = activePlanned.weightKg?.let { w ->
                                    if (w % 1.0 == 0.0) "${w.toInt()} kg" else "$w kg"
                                } ?: str("Ağırlık Ekle", "Add Weight")

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = str("Çalışma Ağırlığı", "Working Weight"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .bounceClick()
                                                .clickable {
                                                    onIntent(
                                                        WorkoutPlannerIntent.OnQuickAdjustExerciseWeight(
                                                            activePlanned.id,
                                                            -2.5
                                                        )
                                                    )
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "-2.5 kg",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = weightText,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = HealthColors.Primary
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .bounceClick()
                                                .clickable {
                                                    onIntent(
                                                        WorkoutPlannerIntent.OnQuickAdjustExerciseWeight(
                                                            activePlanned.id,
                                                            2.5
                                                        )
                                                    )
                                                },
                                            shape = CircleShape,
                                            color = HealthColors.Primary.copy(alpha = 0.16f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "+2.5 kg",
                                                    tint = HealthColors.Primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Interactive Set Chips
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (setIdx in 1..activePlanned.sets) {
                                    val isSetDone = setIdx in completedSetsForCurrent
                                    val isNextSet = setIdx == nextUncompletedSet
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .bounceClick()
                                            .clickable {
                                                onIntent(
                                                    WorkoutPlannerIntent.OnToggleSetCompleted(
                                                        activePlanned.id,
                                                        setIdx
                                                    )
                                                )
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isSetDone -> emerald.copy(alpha = 0.20f)
                                            isNextSet -> HealthColors.Primary.copy(alpha = 0.14f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                        },
                                        border = BorderStroke(
                                            width = if (isNextSet || isSetDone) 1.5.dp else 1.dp,
                                            color = when {
                                                isSetDone -> emerald
                                                isNextSet -> HealthColors.Primary
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                                            }
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            if (isSetDone) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = emerald,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            Text(
                                                text = strFmt("Set {0}", "Set {0}", setIdx),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isSetDone -> emerald
                                                    isNextSet -> HealthColors.Primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                        }
                    }

                    // Form Cue Card
                    if (activeDef != null) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            elevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = str("Doğru Form İpucu", "Form Cue"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = HealthColors.Primary
                                )
                                Text(
                                    text = activeDef.localizedFormCue(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Sticky Bottom Action & Finish Dock (Always Visible Without Scrolling)
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            tonalElevation = 10.dp,
            shadowElevation = 16.dp,
            border = BorderStroke(
                1.dp,
                if (allDayDone) emerald.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            ),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Always-visible Set & Exercise Progression Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onIntent(WorkoutPlannerIntent.OnSelectWorkoutExerciseIndex(currentIndex - 1))
                        },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = str("Önceki Hareket", "Previous Exercise"),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    if (nextUncompletedSet != null) {
                        Button(
                            onClick = {
                                onIntent(
                                    WorkoutPlannerIntent.OnToggleSetCompleted(
                                        planned.id,
                                        nextUncompletedSet
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .bounceClick(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HealthColors.Primary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strFmt(
                                    "Set {0}/{1}",
                                    "Set {0}/{1}",
                                    nextUncompletedSet,
                                    planned.sets
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!isCurrentExerciseDone) {
                                onIntent(WorkoutPlannerIntent.OnCompleteExerciseAndAdvance(planned.id))
                            } else if (currentIndex < exercises.lastIndex) {
                                onIntent(WorkoutPlannerIntent.OnSelectWorkoutExerciseIndex(currentIndex + 1))
                            } else {
                                onIntent(WorkoutPlannerIntent.OnToggleExerciseCompleted(planned.id))
                            }
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp)
                            .bounceClick(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCurrentExerciseDone) {
                                emerald.copy(alpha = 0.18f)
                            } else {
                                emerald
                            },
                            contentColor = if (isCurrentExerciseDone) emerald else Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCurrentExerciseDone && currentIndex < exercises.lastIndex) {
                                Icons.Default.SkipNext
                            } else {
                                Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when {
                                !isCurrentExerciseDone && currentIndex < exercises.lastIndex ->
                                    str("Tamamla & İlerle", "Done & Next")
                                !isCurrentExerciseDone ->
                                    str("Tamamlandı", "Mark Done")
                                currentIndex < exercises.lastIndex ->
                                    str("Sonraki Hareket", "Next Exercise")
                                else ->
                                    str("Tamamlandı ✓", "Completed ✓")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onIntent(WorkoutPlannerIntent.OnSelectWorkoutExerciseIndex(currentIndex + 1))
                        },
                        enabled = currentIndex < exercises.lastIndex,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = str("Sonraki Hareket", "Next Exercise"),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Session Summary & Finish & Log Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strFmt(
                                "{0}/{1} hareket • {2}/{3} set",
                                "{0}/{1} exercises • {2}/{3} sets",
                                completedExercisesCount,
                                exercises.size,
                                completedSetsInDay,
                                totalSetsInDay
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allDayDone) emerald else MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFF97316),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (liveEstimatedCalories > 0) {
                                    strFmt("~{0} kcal yakıldı", "~{0} kcal burned", liveEstimatedCalories)
                                } else {
                                    str("Set veya hareket tamamla", "Complete a set or exercise")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { onIntent(WorkoutPlannerIntent.OnFinishAndLogWorkoutSession) },
                        enabled = completedSetsInDay > 0 || state.completedExerciseIds.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = emerald,
                            disabledContainerColor = emerald.copy(alpha = 0.32f)
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        modifier = Modifier.bounceClick()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = str("Bitir & Kaydet", "Finish & Log"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
