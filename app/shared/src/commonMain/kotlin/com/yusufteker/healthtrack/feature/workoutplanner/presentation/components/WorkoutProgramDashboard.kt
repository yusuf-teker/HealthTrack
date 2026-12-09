package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.ExerciseDefinition
import com.yusufteker.healthtrack.core.model.ExerciseWeightMode
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerIntent
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import kotlin.math.abs
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutProgramDashboard(
    program: WorkoutProgram,
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val shortDays = if (language == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    val currentWeek = state.currentWeek ?: program.weeks.firstOrNull()
    val currentDay = state.currentDay ?: currentWeek?.days?.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Save, Saved Weekly Programs, Share & Shared Inbox Bar
        item(key = "saved_programs_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnSetSaveProgramDialogOpen(true)) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkAdd,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = str("Programı Kaydet", "Save Program"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(true)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.savedPrograms.isNotEmpty()) {
                            HealthColors.Primary.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (state.savedPrograms.isNotEmpty()) {
                                HealthColors.Primary.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmarks,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.savedPrograms.isNotEmpty()) {
                                    str("Kayıtlılar (${state.savedPrograms.size})", "Saved (${state.savedPrograms.size})")
                                } else {
                                    str("Kayıtlılar", "Saved")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (state.savedPrograms.isNotEmpty()) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Row 2: In-App Weekly Program Sharing & Incoming Programs Inbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable { onIntent(WorkoutPlannerIntent.OnOpenShareProgramSheet(program)) },
                        shape = RoundedCornerShape(12.dp),
                        color = HealthColors.Primary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.42f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = str("Arkadaşla Paylaş", "Share Program"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val hasPending = state.pendingSharedCount > 0
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick()
                            .clickable { onIntent(WorkoutPlannerIntent.OnSetSharedInboxSheetOpen(true)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasPending) {
                            Color(0xFF10B981).copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (hasPending) Color(0xFF10B981).copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inbox,
                                contentDescription = null,
                                tint = if (hasPending) Color(0xFF10B981) else HealthColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasPending) {
                                    str("Gelenler (${state.pendingSharedCount})", "Inbox (${state.pendingSharedCount})")
                                } else {
                                    str("Paylaşılanlar", "Shared")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (hasPending) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Compact Monthly Week 1..4 Selector (only shown for 4-week plans)
        if (program.duration == WorkoutProgramDuration.MONTHLY && program.weeks.size > 1) {
            item(key = "monthly_weeks") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        program.weeks.forEach { w ->
                            val selected = w.weekNumber == state.selectedWeekNumber
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnSelectWeek(w.weekNumber)) },
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = str("H${w.weekNumber}", "W${w.weekNumber}"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 7.dp)
                                )
                            }
                        }
                    }
                    currentWeek?.let {
                        Text(
                            text = it.localizedFocusLabel(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthColors.Primary
                        )
                    }
                }
            }
        }

        // 7-Day Strip
        if (currentWeek != null) {
            item(key = "day_strip") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    currentWeek.days.forEach { day ->
                        val selected = day.dayIndex == state.selectedDayIndex
                        val loggedToday = day.loggedDatesIso.contains(state.todayIso)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnSelectDay(day.dayIndex)) },
                            color = when {
                                selected -> HealthColors.Primary.copy(alpha = 0.22f)
                                day.isRestDay -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 0.8.dp,
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = shortDays.getOrElse(day.dayIndex) { "D" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        loggedToday -> "✓"
                                        day.isRestDay -> "—"
                                        else -> "${day.exercises.size}"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        loggedToday -> Color(0xFF10B981)
                                        selected -> HealthColors.Primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected Day Hero Card + One-Tap Log CTA
        if (currentDay != null) {
            item(key = "day_hero_${currentDay.dayIndex}") {
                val estMinutes = currentDay.estimatedDurationMinutes()
                val estCalories = currentDay.estimatedCalories(
                    userWeightKg = state.userWeightKg,
                    biometrics = state.userBiometrics
                )

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentDay.displayTitle(
                                        dayMuscleFocus = program.inventory.dayMuscleFocus[currentDay.dayIndex],
                                        language = language
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentDay.environment.localizedLabel(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HealthColors.Primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!currentDay.isRestDay && currentDay.exercises.isNotEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Default.Schedule, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(
                                                text = "~$estMinutes ${str("dk", "min")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Default.LocalFireDepartment, null, Modifier.size(13.dp), tint = Color(0xFFF97316))
                                            Text(
                                                text = "~$estCalories kcal",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFF97316),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onIntent(WorkoutPlannerIntent.OnSetDayFocusSheetOpen(true)) },
                                    color = HealthColors.Primary.copy(alpha = 0.14f),
                                    border = BorderStroke(0.8.dp, HealthColors.Primary.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = HealthColors.Primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = str("Bölge Seç", "Focus"),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = HealthColors.Primary
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onIntent(WorkoutPlannerIntent.OnToggleDayRest(currentDay.dayIndex)) },
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (currentDay.isRestDay) str("Aktif Yap", "Active") else str("Dinlen", "Rest"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (!currentDay.isRestDay && currentDay.exercises.isNotEmpty()) {
                            val doneCount = currentDay.exercises.count { it.id in state.completedExerciseIds }
                            val totalCount = currentDay.exercises.size
                            val checkedExercises = currentDay.exercises.filter { it.id in state.completedExerciseIds }
                            val checkedCalories = if (checkedExercises.isNotEmpty()) {
                                currentDay.copy(exercises = checkedExercises).estimatedCalories(
                                    userWeightKg = state.userWeightKg,
                                    biometrics = state.userBiometrics
                                )
                            } else {
                                0
                            }

                            if (doneCount > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onIntent(WorkoutPlannerIntent.OnCancelWorkoutSession) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(0.65f)
                                    ) {
                                        Text(str("Temizle", "Clear"), fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    }
                                    Button(
                                        onClick = { onIntent(WorkoutPlannerIntent.OnFinishAndLogWorkoutSession) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        modifier = Modifier.weight(1.55f).bounceClick()
                                    ) {
                                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = str(
                                                "Seçilenleri Kaydet ($doneCount/$totalCount • ~$checkedCalories kcal)",
                                                "Log Selected ($doneCount/$totalCount • ~$checkedCalories kcal)"
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { onIntent(WorkoutPlannerIntent.OnQuickLogSelectedDay) },
                                    modifier = Modifier.fillMaxWidth().bounceClick(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = str(
                                            "Tüm Günü Kaydet (~$estCalories kcal)",
                                            "Log Full Day (~$estCalories kcal)"
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (currentDay.isRestDay) {
                item(key = "rest_card") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🛌", fontSize = 38.sp)
                            Text(
                                text = str("Aktif Dinlenme Günü", "Active Recovery Day"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = str(
                                    "Kasların büyümesi ve toparlanması için dinlenme şart. İstersen yine de hareket ekleyebilirsin.",
                                    "Recovery fuels muscle growth. You can still add exercises manually below if you wish."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(currentDay.exercises, key = { it.id }) { planned ->
                    val def = ExerciseCatalog.byId(planned.exerciseId)
                    if (def != null) {
                        PlannedExerciseCard(
                            planned = planned,
                            definition = def,
                            isSessionActive = state.isWorkoutSessionActive,
                            isSessionChecked = planned.id in state.completedExerciseIds,
                            isLoggedToday = planned.id in state.loggedExerciseIdsToday,
                            onToggleSessionCheck = { onIntent(WorkoutPlannerIntent.OnToggleExerciseCompleted(planned.id)) },
                            onLogSingle = { onIntent(WorkoutPlannerIntent.OnLogSingleExercise(planned.id)) },
                            onOpenAnimation = { onIntent(WorkoutPlannerIntent.OnOpenExerciseDetail(def.id)) },
                            onEdit = { onIntent(WorkoutPlannerIntent.OnOpenEditPlannedExercise(planned.id)) },
                            onSwap = { onIntent(WorkoutPlannerIntent.OnOpenSwapExercise(planned.id)) },
                            onRemove = { onIntent(WorkoutPlannerIntent.OnRemovePlannedExercise(planned.id)) }
                        )
                    }
                }
            }

            item(key = "add_exercise_btn") {
                OutlinedButton(
                    onClick = { onIntent(WorkoutPlannerIntent.OnSetAddExerciseSheetOpen(true)) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, HealthColors.Primary.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.Add, null, tint = HealthColors.Primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = str("Güne Hareket Ekle", "Add Exercise to Day"),
                        color = HealthColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // 1) Exercise Animation & Form Detail BottomSheet
    val detailDef = state.detailExerciseId?.let { ExerciseCatalog.byId(it) }
    if (detailDef != null) {
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnOpenExerciseDetail(null)) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            ExerciseDetailSheetContent(
                definition = detailDef,
                onClose = { onIntent(WorkoutPlannerIntent.OnOpenExerciseDetail(null)) }
            )
        }
    }

    // 2) Set / Rep / Weight Editor BottomSheet
    val editingPlanned = state.editingPlannedExerciseId?.let { id ->
        currentDay?.exercises?.firstOrNull { it.id == id }
    }
    val editingDef = editingPlanned?.let { ExerciseCatalog.byId(it.exerciseId) }
    if (editingPlanned != null && editingDef != null && currentDay != null) {
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnOpenEditPlannedExercise(null)) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            EditPlannedExerciseSheetContent(
                planned = editingPlanned,
                definition = editingDef,
                dayEnvironment = currentDay.environment,
                homeDumbbellWeights = program.inventory.homeDumbbellWeightsKg,
                onSave = { sets, reps, weightKg, restSec ->
                    onIntent(
                        WorkoutPlannerIntent.OnUpdatePlannedExercise(
                            plannedExerciseId = editingPlanned.id,
                            sets = sets,
                            reps = reps,
                            weightKg = weightKg,
                            restSeconds = restSec
                        )
                    )
                },
                onCancel = { onIntent(WorkoutPlannerIntent.OnOpenEditPlannedExercise(null)) }
            )
        }
    }

    // 3) Swap Exercise Alternatives Sheet
    val swappingPlanned = state.swappingPlannedExerciseId?.let { id ->
        currentDay?.exercises?.firstOrNull { it.id == id }
    }
    if (swappingPlanned != null && currentDay != null) {
        val (dayEnv, dayGear) = program.inventory.equipmentForDay(currentDay.dayIndex)
        val alternatives = ExerciseCatalog.alternativesFor(
            exerciseId = swappingPlanned.exerciseId,
            availableEquipment = dayGear,
            environment = dayEnv
        )
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnOpenSwapExercise(null)) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            SwapExerciseSheetContent(
                alternatives = alternatives,
                onPick = { newId ->
                    onIntent(WorkoutPlannerIntent.OnSwapPlannedExercise(swappingPlanned.id, newId))
                }
            )
        }
    }

    // 4) Categorized Add-Exercise Catalog Sheet
    if (state.isAddExerciseSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnSetAddExerciseSheetOpen(false)) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CategorizedExercisePickerSheetContent(
                state = state,
                onIntent = onIntent
            )
        }
    }

    // 5) Optional Per-Day Muscle Focus & Auto-Regenerate Sheet
    if (state.isDayFocusSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = { onIntent(WorkoutPlannerIntent.OnSetDayFocusSheetOpen(false)) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            DayFocusRegenerateSheetContent(
                dayLabel = shortDays.getOrElse(state.selectedDayIndex) { "" },
                selectedMuscles = state.selectedDayFocusMuscles,
                onToggleMuscle = { onIntent(WorkoutPlannerIntent.OnToggleDayFocusMuscle(it)) },
                onApplyPreset = { onIntent(WorkoutPlannerIntent.OnApplyDayFocusPreset(it)) },
                onConfirm = { onIntent(WorkoutPlannerIntent.OnConfirmRegenerateSelectedDay) },
                onClose = { onIntent(WorkoutPlannerIntent.OnSetDayFocusSheetOpen(false)) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayFocusRegenerateSheetContent(
    dayLabel: String,
    selectedMuscles: Set<MuscleCategory>,
    onToggleMuscle: (MuscleCategory) -> Unit,
    onApplyPreset: (Set<MuscleCategory>) -> Unit,
    onConfirm: () -> Unit,
    onClose: () -> Unit
) {
    val language = appLang()
    val presets: List<Pair<String, Set<MuscleCategory>>> = listOf(
        str("🦵 Sadece Bacak", "🦵 Legs Only") to setOf(MuscleCategory.LEGS),
        str("💪 Sadece Göğüs", "💪 Chest Only") to setOf(MuscleCategory.CHEST),
        str("🔥 Göğüs & Arka Kol", "🔥 Chest & Triceps") to setOf(MuscleCategory.CHEST, MuscleCategory.TRICEPS),
        str("🦅 Sırt & Ön Kol", "🦅 Back & Biceps") to setOf(MuscleCategory.BACK, MuscleCategory.BICEPS),
        str("🛡️ Omuz & Karın", "🛡️ Shoulders & Core") to setOf(MuscleCategory.SHOULDERS, MuscleCategory.CORE),
        str("🍑 Bacak & Kalça", "🍑 Legs & Glutes") to setOf(MuscleCategory.LEGS, MuscleCategory.GLUTES),
        str("⚡ Tüm Vücut", "⚡ Full Body") to setOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS, MuscleCategory.SHOULDERS, MuscleCategory.CORE)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = str("$dayLabel Bölge Seç & Yenile 🎯", "Customize $dayLabel Focus 🎯"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = str(
                        "İstediğin 1 veya birkaç kas grubunu seç; bu günün hareketleri ekipmanına göre otomatik yenilensin.",
                        "Pick 1 or more muscle groups and we'll automatically regenerate this day's workout for your gear."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = null)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Hızlı Seçimler", "Quick Presets"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (label, presetMuscles) ->
                    val isSelected = selectedMuscles == presetMuscles
                    FilterChip(
                        selected = isSelected,
                        onClick = { onApplyPreset(presetMuscles) },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HealthColors.Primary.copy(alpha = 0.2f),
                            selectedLabelColor = HealthColors.Primary
                        )
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Kas Grupları (Tekli veya Çoklu)", "Muscle Groups (Single or Multi)"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MuscleCategory.entries.forEach { muscle ->
                    val isSelected = muscle in selectedMuscles
                    val accent = Color(muscle.accentHex)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleMuscle(muscle) },
                        leadingIcon = {
                            MuscleCategoryIcon(
                                muscle = muscle,
                                tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = muscle.localizedLabel(language),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        )
                    )
                }
            }
        }

        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth().bounceClick(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedMuscles.isEmpty()) {
                    str("Günü Otomatik Yenile", "Auto-Regenerate Day")
                } else {
                    str("Seçilen Bölgeye Göre Yenile", "Regenerate for Selected Focus")
                },
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun PlannedExerciseCard(
    planned: PlannedExercise,
    definition: ExerciseDefinition,
    isSessionActive: Boolean,
    isSessionChecked: Boolean,
    isLoggedToday: Boolean,
    onToggleSessionCheck: () -> Unit,
    onLogSingle: () -> Unit,
    onOpenAnimation: () -> Unit,
    onEdit: () -> Unit,
    onSwap: () -> Unit,
    onRemove: () -> Unit
) {
    val language = appLang()
    val muscleAccent = Color(definition.primaryMuscle.accentHex)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 128.dp)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated 2-frame sprite thumbnail (tap to inspect large animation & form)
            ExerciseAnimationBox(
                exercise = definition,
                modifier = Modifier.size(104.dp),
                shape = RoundedCornerShape(16.dp),
                showPhaseBadge = true,
                showPlayPauseControl = false,
                onClick = onOpenAnimation
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = muscleAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = definition.primaryMuscle.localizedLabel(language),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = muscleAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = definition.weightMode.localizedLabel(language),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = definition.localizedName(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onOpenAnimation)
                )

                // Set × Rep × Weight pill (tap to edit)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onEdit)
                ) {
                    val unitLabel = when {
                        definition.id in setOf("plank", "side_plank", "wall_sit") -> str("sn", "s")
                        definition.id in setOf(
                            "incline_treadmill_walk",
                            "elliptical_trainer",
                            "rowing_machine",
                            "stationary_bike",
                            "jump_rope"
                        ) -> str("dk", "m")
                        else -> ""
                    }
                    Surface(
                        color = HealthColors.Primary.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, HealthColors.Primary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${planned.sets} × ${planned.reps}$unitLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = HealthColors.Primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    planned.formattedWeight(language)?.let { wText ->
                        Surface(
                            color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = wText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = str("Düzenle", "Edit"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleSessionCheck),
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isSessionChecked -> Color(0xFF10B981)
                        isLoggedToday -> Color(0xFF10B981).copy(alpha = 0.16f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isSessionChecked || isLoggedToday -> Color(0xFF10B981)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSessionChecked || isLoggedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = when {
                                isSessionChecked -> Color.White
                                isLoggedToday -> Color(0xFF10B981)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                isSessionChecked -> str("Yapıldı", "Done")
                                isLoggedToday -> str("Eklendi", "Logged")
                                else -> str("Seç", "Select")
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSessionChecked -> Color.White
                                isLoggedToday -> Color(0xFF10B981)
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onSwap, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = str("Değiştir", "Swap"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = str("Kaldır", "Remove"),
                            tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseDetailSheetContent(
    definition: ExerciseDefinition,
    onClose: () -> Unit
) {
    val language = appLang()
    val accent = Color(definition.primaryMuscle.accentHex)
    var currentRepState by remember(definition.id) {
        mutableStateOf(
            computeRepBreathState(
                cycleProgress = 0f,
                pattern = definition.breathingPattern,
                inhaleDurationMs = definition.inhaleDurationMs,
                exhaleDurationMs = definition.exhaleDurationMs,
                isThreeFrame = true
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = definition.primaryMuscle.localizedLabel(language),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = definition.localizedName(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = null)
            }
        }

        // Large Interactive 3-Frame Animation Box (tappable play/pause)
        ExerciseAnimationBox(
            exercise = definition,
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            shape = RoundedCornerShape(22.dp),
            showPhaseBadge = true,
            showPlayPauseControl = true,
            showCompactBreathingBar = false,
            onRepCycleUpdate = { currentRepState = it }
        )

        // Synchronized Live Breathing Gauge Bar (Inhale ↑ / Exhale ↓)
        ExerciseBreathingCoachBar(
            exercise = definition,
            repState = currentRepState
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = str("Doğru Form İpucu", "Form Cue"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthColors.Primary
                )
                Text(
                    text = definition.localizedFormCue(language),
                    style = MaterialTheme.typography.bodyMedium
                )
                val eqLabels = definition.requiredEquipment.joinToString(" • ") { it.localizedLabel(language) }
                Text(
                    text = "${str("Ekipman:", "Equipment:")} $eqLabels",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditPlannedExerciseSheetContent(
    planned: PlannedExercise,
    definition: ExerciseDefinition,
    dayEnvironment: TrainingEnvironment,
    homeDumbbellWeights: List<Double>,
    onSave: (sets: Int, reps: Int, weightKg: Double?, restSec: Int) -> Unit,
    onCancel: () -> Unit
) {
    val language = appLang()
    var sets by remember(planned.id) { mutableIntStateOf(planned.sets) }
    var reps by remember(planned.id) { mutableIntStateOf(planned.reps) }
    var restSec by remember(planned.id) { mutableIntStateOf(planned.restSeconds) }
    var weightText by remember(planned.id) {
        mutableStateOf(
            planned.weightKg?.let { w ->
                if (abs(w - w.toInt()) < 0.05) w.toInt().toString() else w.toString()
            }.orEmpty()
        )
    }

    val supportsWeight = definition.weightMode in setOf(
        ExerciseWeightMode.MACHINE_STACK,
        ExerciseWeightMode.DUMBBELL_EACH,
        ExerciseWeightMode.BARBELL_TOTAL
    )
    val showHomeWeightChips = supportsWeight &&
        dayEnvironment == TrainingEnvironment.HOME &&
        definition.weightMode == ExerciseWeightMode.DUMBBELL_EACH &&
        homeDumbbellWeights.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = definition.localizedName(language),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )

        // Sets & Reps Steppers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StepperBox(
                label = str("Set", "Sets"),
                valueText = "$sets",
                onMinus = { if (sets > 1) sets-- },
                onPlus = { if (sets < 10) sets++ },
                modifier = Modifier.weight(1f)
            )
            StepperBox(
                label = str("Tekrar / Süre", "Reps / Sec"),
                valueText = "$reps",
                onMinus = { if (reps > 1) reps-- },
                onPlus = { if (reps < 120) reps++ },
                modifier = Modifier.weight(1f)
            )
        }

        if (supportsWeight) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${str("Ağırlık", "Weight")} (${definition.weightMode.localizedLabel(language)})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                if (showHomeWeightChips) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        homeDumbbellWeights.sorted().forEach { kg ->
                            val currentVal = weightText.replace(',', '.').toDoubleOrNull()
                            val selected = currentVal != null && abs(currentVal - kg) < 0.05
                            val txt = if (abs(kg - kg.toInt()) < 0.05) kg.toInt().toString() else kg.toString()
                            FilterChip(
                                selected = selected,
                                onClick = { weightText = txt },
                                label = { Text("$txt kg", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = HealthColors.Primary.copy(alpha = 0.2f),
                                    selectedLabelColor = HealthColors.Primary
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(-5.0, -2.5).forEach { delta ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val cur = weightText.replace(',', '.').toDoubleOrNull() ?: 10.0
                                    val next = (round((cur + delta).coerceAtLeast(1.0) * 2.0) / 2.0)
                                    weightText = if (abs(next - next.toInt()) < 0.05) next.toInt().toString() else next.toString()
                                },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${delta.let { if (abs(it - it.toInt()) < 0.05) it.toInt() else it }}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("kg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    listOf(2.5, 5.0).forEach { delta ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    val cur = weightText.replace(',', '.').toDoubleOrNull() ?: 10.0
                                    val next = (round((cur + delta).coerceAtMost(400.0) * 2.0) / 2.0)
                                    weightText = if (abs(next - next.toInt()) < 0.05) next.toInt().toString() else next.toString()
                                },
                            color = HealthColors.Primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "+${if (abs(delta - delta.toInt()) < 0.05) delta.toInt() else delta}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        StepperBox(
            label = str("Dinlenme (sn)", "Rest (sec)"),
            valueText = "$restSec s",
            onMinus = { if (restSec > 20) restSec -= 15 },
            onPlus = { if (restSec < 210) restSec += 15 },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(str("İptal", "Cancel"))
            }
            Button(
                onClick = {
                    val parsedW = if (supportsWeight) {
                        weightText.trim().replace(',', '.').toDoubleOrNull()
                    } else null
                    onSave(sets, reps, parsedW, restSec)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HealthColors.Primary)
            ) {
                Text(str("Kaydet", "Save"), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun StepperBox(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onMinus),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("−", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPlus),
                    color = HealthColors.Primary.copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HealthColors.Primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwapExerciseSheetContent(
    alternatives: List<ExerciseDefinition>,
    onPick: (String) -> Unit
) {
    val language = appLang()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = str("Ekipmanına Uygun Alternatifler", "Compatible Alternatives"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
        if (alternatives.isEmpty()) {
            Text(
                text = str("Mevcut ekipmanların için başka alternatif bulunamadı.", "No other compatible alternatives found for your gear."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 20.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(alternatives, key = { it.id }) { def ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(def.id) },
                        shape = RoundedCornerShape(14.dp),
                        elevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 96.dp)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExerciseAnimationBox(
                                exercise = def,
                                modifier = Modifier.size(78.dp),
                                shape = RoundedCornerShape(14.dp),
                                showPhaseBadge = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = def.localizedName(language),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${def.primaryMuscle.localizedLabel(language)} • ${def.defaultSets}×${def.defaultReps}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Default.SwapHoriz, null, tint = HealthColors.Primary)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun CategorizedExercisePickerSheetContent(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit
) {
    val language = appLang()
    val exercises = state.filteredCatalogExercises

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusOnTap()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = str("Kategoriye Göre Hareket Seç", "Pick Exercise by Category"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )

        OutlinedTextField(
            value = state.catalogSearchQuery,
            onValueChange = { onIntent(WorkoutPlannerIntent.OnCatalogSearchQueryChanged(it)) },
            placeholder = { Text(str("Hareket veya kas grubu ara...", "Search exercise or muscle...")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = state.catalogMuscleFilter == null && !state.catalogOnlyFavorites,
                onClick = {
                    onIntent(WorkoutPlannerIntent.OnCatalogOnlyFavoritesChanged(false))
                    onIntent(WorkoutPlannerIntent.OnCatalogMuscleFilterSelected(null))
                },
                label = { Text(str("Tümü", "All")) }
            )
            FilterChip(
                selected = state.catalogOnlyFavorites,
                onClick = {
                    onIntent(WorkoutPlannerIntent.OnCatalogOnlyFavoritesChanged(!state.catalogOnlyFavorites))
                },
                label = {
                    Text(
                        text = str("⭐ Favori Aletlerim (${state.favoriteEquipment.size})", "⭐ Favorite Gear (${state.favoriteEquipment.size})"),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFF59E0B).copy(alpha = 0.22f),
                    selectedLabelColor = Color(0xFFF59E0B)
                )
            )
            MuscleCategory.entries.forEach { m ->
                val active = state.catalogMuscleFilter == m
                val accent = Color(m.accentHex)
                FilterChip(
                    selected = active,
                    onClick = {
                        onIntent(
                            WorkoutPlannerIntent.OnCatalogMuscleFilterSelected(if (active) null else m)
                        )
                    },
                    leadingIcon = {
                        MuscleCategoryIcon(
                            muscle = m,
                            tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(m.localizedLabel(language), fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = str("Sadece seçili aletlerime uygun olanlar", "Only compatible with my gear"),
                style = MaterialTheme.typography.labelMedium
            )
            Switch(
                checked = state.catalogOnlyCompatible,
                onCheckedChange = { onIntent(WorkoutPlannerIntent.OnCatalogOnlyCompatibleChanged(it)) }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(exercises, key = { it.id }) { def ->
                val accent = Color(def.primaryMuscle.accentHex)
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onIntent(WorkoutPlannerIntent.OnAddExerciseToSelectedDay(def.id)) },
                    shape = RoundedCornerShape(14.dp),
                    elevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 96.dp)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseAnimationBox(
                            exercise = def,
                            modifier = Modifier.size(78.dp),
                            shape = RoundedCornerShape(14.dp),
                            showPhaseBadge = false
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = def.localizedName(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val savedWeightKg = state.lastWeightsKg[def.id]
                                ?: def.requiredEquipment.firstOrNull { it.supportsWeightKg }?.let { state.equipmentWeightsKg[it.id] }
                            val weightSuffix = savedWeightKg?.let { " • ${if (it % 1.0 == 0.0) it.toInt() else it} kg" } ?: ""
                            Text(
                                text = "${def.primaryMuscle.localizedLabel(language)} • ${def.defaultSets}×${def.defaultReps}$weightSuffix",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = str("Ekle", "Add"),
                            tint = HealthColors.Primary
                        )
                    }
                }
            }
        }
    }
}
