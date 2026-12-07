package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutWizardModeAndGoalStep(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Creation Mode (Akıllı vs Manual)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProgramCreationMode.entries.forEach { modeOption ->
                val selected = state.creationMode == modeOption
                val borderColor by animateColorAsState(
                    if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .border(BorderStroke(if (selected) 2.dp else 1.dp, borderColor), RoundedCornerShape(18.dp))
                        .clickable { onIntent(WorkoutPlannerIntent.OnCreationModeSelected(modeOption)) }
                        .bounceClick(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = if (selected) 6.dp else 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        Row {
                            Text(
                                text = modeOption.localizedLabel(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (modeOption == ProgramCreationMode.AI_SMART) Icons.Default.AutoAwesome else Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Text(
                            text = modeOption.localizedSubtitle(language),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Duration (Weekly vs 4-Week Monthly)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Program Süresi", "Program Horizon"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkoutProgramDuration.entries.forEach { dur ->
                    val selected = state.duration == dur
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnDurationSelected(dur)) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) HealthColors.Primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = dur.localizedLabel(language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // Goal
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Hedefin", "Your Goal"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FitnessGoal.entries.forEach { goalOption ->
                    val selected = state.fitnessGoal == goalOption
                    FilterChip(
                        selected = selected,
                        onClick = { onIntent(WorkoutPlannerIntent.OnGoalSelected(goalOption)) },
                        label = { Text(goalOption.localizedTitle(language), fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HealthColors.Primary.copy(alpha = 0.2f),
                            selectedLabelColor = HealthColors.Primary
                        )
                    )
                }
            }
        }

        // Level
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Seviyen", "Experience Level"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkoutExperienceLevel.entries.forEach { levelOption ->
                    val selected = state.experienceLevel == levelOption
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnLevelSelected(levelOption)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) HealthColors.Primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    ) {
                        Text(
                            text = levelOption.localizedLabel(language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Days per Week & Session Duration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = str("Haftalık Gün", "Days / Week"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 3, 4, 5, 6).forEach { d ->
                        val selected = state.daysPerWeek == d
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnDaysPerWeekChanged(d)) },
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$d",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = str("Ortalama Seans Süresi", "Session Length"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(30, 45, 60).forEach { mins ->
                    val selected = state.sessionMinutes == mins
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnSessionMinutesChanged(mins)) },
                        color = if (selected) HealthColors.Primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = str("$mins dk", "$mins min"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.customProgramName,
            onValueChange = { onIntent(WorkoutPlannerIntent.OnProgramNameChanged(it)) },
            label = { Text(str("Program Adı (Opsiyonel)", "Program Name (Optional)")) },
            placeholder = { Text(str("Örn: Yaz Form Programım", "e.g. Summer Hypertrophy")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun WorkoutWizardEnvironmentStep(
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = str("Nerede Spor Yapıyorsun? 📍", "Where Do You Train? 📍"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = str(
                    "Spor salonu, ev veya her ikisini karıştıran hibrit bir düzen seç.",
                    "Pick Gym, Home, or a Hybrid split mixing both across the week."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TrainingEnvironment.entries.forEach { env ->
            val selected = state.inventory.environment == env
            val borderColor by animateColorAsState(
                if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            )
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(if (selected) 2.dp else 1.dp, borderColor), RoundedCornerShape(18.dp))
                    .clickable { onIntent(WorkoutPlannerIntent.OnEnvironmentSelected(env)) }
                    .bounceClick(),
                shape = RoundedCornerShape(18.dp),
                elevation = if (selected) 6.dp else 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) HealthColors.Primary.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = env.emoji, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = env.localizedLabel(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = env.localizedSubtitle(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(HealthColors.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        if (state.inventory.environment == TrainingEnvironment.HYBRID) {
            val gymCount = (0..6).count { idx ->
                !state.inventory.isRestDay(idx) &&
                    (state.inventory.dayEnvironments[idx] ?: TrainingEnvironment.GYM) == TrainingEnvironment.GYM
            }
            val homeCount = (0..6).count { idx ->
                !state.inventory.isRestDay(idx) &&
                    state.inventory.dayEnvironments[idx] == TrainingEnvironment.HOME
            }
            val restCount = (0..6).count { idx -> state.inventory.isRestDay(idx) }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = str(
                                "Haftalık Gün Dağılımın (Dokun & Değiştir)",
                                "Weekly Day Plan (Tap to Cycle)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = str(
                                "$gymCount Salon · $homeCount Ev · $restCount Dinlenme  •  Salon → Ev → Dinlen",
                                "$gymCount Gym · $homeCount Home · $restCount Rest  •  Gym → Home → Rest"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        (0..6).forEach { dayIdx ->
                            val isRest = state.inventory.isRestDay(dayIdx)
                            val dayEnv = state.inventory.dayEnvironments[dayIdx] ?: TrainingEnvironment.GYM
                            val isGym = !isRest && dayEnv == TrainingEnvironment.GYM

                            val containerColor = when {
                                isRest -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                isGym -> Color(0xFF3B82F6).copy(alpha = 0.18f)
                                else -> HealthColors.Primary.copy(alpha = 0.18f)
                            }
                            val borderColor = when {
                                isRest -> MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                                isGym -> Color(0xFF3B82F6).copy(alpha = 0.6f)
                                else -> HealthColors.Primary.copy(alpha = 0.6f)
                            }
                            val labelColor = when {
                                isRest -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                                isGym -> Color(0xFF60A5FA)
                                else -> HealthColors.Primary
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnToggleHybridDayEnvironment(dayIdx)) },
                                color = containerColor,
                                border = BorderStroke(1.dp, borderColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = shortDays[dayIdx],
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRest) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            isRest -> "😴"
                                            isGym -> "🏋️"
                                            else -> "🏠"
                                        },
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = when {
                                            isRest -> str("Dinlen", "Rest")
                                            isGym -> str("Salon", "Gym")
                                            else -> str("Ev", "Home")
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = labelColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutWizardEquipmentStep(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = appLang()
    val env = state.inventory.environment
    val activeEnv = if (env == TrainingEnvironment.HYBRID) state.activeEquipmentTab else env
    val baseEquipment = WorkoutEquipment.forEnvironment(activeEnv)
    val filteredEquipment = baseEquipment.filter { eq ->
        if (state.showOnlyFavoriteEquipment) {
            eq in state.favoriteEquipment
        } else {
            val filter = state.equipmentMuscleFilter
            filter == null || filter in eq.targetMuscles
        }
    }
    val activeSelectedSet = when (activeEnv) {
        TrainingEnvironment.HOME -> state.inventory.homeEquipment
        TrainingEnvironment.GYM, TrainingEnvironment.HYBRID -> state.inventory.gymEquipment
    }
    val hasHomeWeightsGear = activeEnv == TrainingEnvironment.HOME &&
        (WorkoutEquipment.DUMBBELL in state.inventory.homeEquipment || WorkoutEquipment.KETTLEBELL in state.inventory.homeEquipment)

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = when (env) {
                    TrainingEnvironment.HOME -> str("Evinde Neler Var? 🏠", "What's at Your Home? 🏠")
                    TrainingEnvironment.GYM -> str("Salonunda Neler Var? 🏋️", "What's at Your Gym? 🏋️")
                    TrainingEnvironment.HYBRID -> str("Ev & Salon Ekipmanların ⚡", "Your Home & Gym Gear ⚡")
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (env == TrainingEnvironment.HYBRID) {
                    str(
                        "Ev ve salon ekipmanlarını aşağıdaki sekmelerden ayrı ayrı seç.",
                        "Pick your Home and Gym equipment separately using the tabs below."
                    )
                } else {
                    str(
                        "Bölgeye göre filtrele, elindeki aletleri ve ağırlıkları seç.",
                        "Filter by muscle category and pick your available gear."
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Separate Home vs Gym tabs when Hybrid mode is active
        if (env == TrainingEnvironment.HYBRID) {
            val homeCount = state.inventory.homeEquipment.size
            val gymCount = state.inventory.gymEquipment.size
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple(TrainingEnvironment.HOME, str("🏠 Ev ($homeCount)", "🏠 Home ($homeCount)"), HealthColors.Primary),
                    Triple(TrainingEnvironment.GYM, str("🏋️ Salon ($gymCount)", "🏋️ Gym ($gymCount)"), Color(0xFF3B82F6))
                ).forEach { (tabEnv, tabLabel, tabAccent) ->
                    val isTabSelected = activeEnv == tabEnv
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnSelectEquipmentTab(tabEnv)) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isTabSelected) tabAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            width = if (isTabSelected) 1.8.dp else 1.dp,
                            color = if (isTabSelected) tabAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                        )
                    ) {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (isTabSelected) tabAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
        }

        // Quick Preset Strip tailored to active tab (Gym vs Home)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (activeEnv == TrainingEnvironment.GYM) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onIntent(WorkoutPlannerIntent.OnApplyEquipmentPreset(WorkoutEquipment.fullGymEquipment))
                        },
                    color = HealthColors.Primary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("🏋️ Tam Salon (Tüm Makineler)", "🏋️ Full Gym (All Machines)"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onIntent(WorkoutPlannerIntent.OnApplyEquipmentPreset(WorkoutEquipment.basicGymEquipment))
                        },
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("⚡ Temel Salon", "⚡ Essential Gym"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            } else {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onIntent(WorkoutPlannerIntent.OnApplyEquipmentPreset(WorkoutEquipment.defaultHomeEquipment))
                        },
                    color = HealthColors.Primary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = str("🏠 Temel Ev Seti", "🏠 Essential Home"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onIntent(WorkoutPlannerIntent.OnApplyEquipmentPreset(emptySet()))
                    },
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = str("🧹 Temizle", "Clear"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }

        // Muscle Category & Favorites Filter Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.equipmentMuscleFilter == null && !state.showOnlyFavoriteEquipment,
                onClick = { onIntent(WorkoutPlannerIntent.OnEquipmentMuscleFilterSelected(null)) },
                label = { Text(str("Tümü", "All"), fontWeight = FontWeight.SemiBold) }
            )
            FilterChip(
                selected = state.showOnlyFavoriteEquipment,
                onClick = {
                    onIntent(WorkoutPlannerIntent.OnSetEquipmentFavoriteFilter(!state.showOnlyFavoriteEquipment))
                },
                label = {
                    Text(
                        text = str("⭐ Favorilerim (${state.favoriteEquipment.size})", "⭐ Favorites (${state.favoriteEquipment.size})"),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFF59E0B).copy(alpha = 0.22f),
                    selectedLabelColor = Color(0xFFF59E0B)
                )
            )
            MuscleCategory.entries.forEach { muscle ->
                val active = state.equipmentMuscleFilter == muscle
                val accent = Color(muscle.accentHex)
                FilterChip(
                    selected = active,
                    onClick = {
                        onIntent(
                            WorkoutPlannerIntent.OnEquipmentMuscleFilterSelected(
                                if (active) null else muscle
                            )
                        )
                    },
                    label = {
                        Text(
                            text = "${muscle.emoji} ${muscle.localizedLabel(language)}",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        // Spacious 2-column dark-studio square equipment grid for crisp larger visuals
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredEquipment, key = { it.id }) { eq ->
                val isSelected = eq in activeSelectedSet
                val isFavorite = eq in state.favoriteEquipment
                val savedKg = state.equipmentWeightsKg[eq.id]
                val borderColor by animateColorAsState(
                    if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .border(
                            BorderStroke(if (isSelected) 2.2.dp else 1.dp, borderColor),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onIntent(WorkoutPlannerIntent.OnToggleEquipment(eq)) }
                        .bounceClick()
                ) {
                    EquipmentArtwork(
                        equipment = eq,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bottom dark obsidian scrim matching WizardAppliancesStep
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.50f to Color.Transparent,
                                    1.0f to Color(0xE60B0F19)
                                )
                            )
                    )

                    // Top-start muscle category tag (+ saved kg if available)
                    val topMuscle = state.equipmentMuscleFilter ?: eq.primaryTargetMuscle()
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xBD0B0F19)
                        ) {
                            Text(
                                text = topMuscle.localizedLabel(language),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(topMuscle.accentHex),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        if (savedKg != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xCC0B0F19)
                            ) {
                                val kgLabel = if (savedKg % 1.0 == 0.0) "${savedKg.toInt()} kg" else "$savedKg kg"
                                Text(
                                    text = kgLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Top-end favorite star + selected check
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xB80B0F19))
                                .clickable { onIntent(WorkoutPlannerIntent.OnToggleFavoriteEquipment(eq)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = str("Favori", "Favorite"),
                                tint = if (isFavorite) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(HealthColors.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    // Bottom centered title
                    Text(
                        text = eq.localizedLabel(language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        lineHeight = 14.sp,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 7.dp)
                    )
                }
            }

            if (hasHomeWeightsGear) {
                item(span = { GridItemSpan(3) }) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = str(
                                    "Evdeki Dambıl Ağırlıkların (kg)",
                                    "Your Home Dumbbell Weights (kg)"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            val presets = listOf(2.5, 5.0, 7.5, 10.0, 12.5, 15.0, 17.5, 20.0, 25.0)
                            val allChips = (presets + state.inventory.homeDumbbellWeightsKg).distinct().sorted()
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                allChips.forEach { kg ->
                                    val selected = state.inventory.homeDumbbellWeightsKg.any { abs(it - kg) < 0.05 }
                                    val label = if (abs(kg - kg.toInt()) < 0.05) "${kg.toInt()} kg" else "$kg kg"
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onIntent(WorkoutPlannerIntent.OnToggleHomeDumbbellWeight(kg)) },
                                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = HealthColors.Primary.copy(alpha = 0.22f),
                                            selectedLabelColor = HealthColors.Primary
                                        )
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = state.newHomeWeightInput,
                                    onValueChange = { onIntent(WorkoutPlannerIntent.OnNewHomeWeightInputChanged(it)) },
                                    placeholder = { Text(str("Özel kg (örn. 14)", "Custom kg (e.g. 14)")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { onIntent(WorkoutPlannerIntent.OnAddCustomHomeWeight) }
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onIntent(WorkoutPlannerIntent.OnAddCustomHomeWeight) },
                                    color = HealthColors.Primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = str("Ekle", "Add"),
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
