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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.yusufteker.healthtrack.core.i18n.trEn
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
        // Quick Start from Saved Programs (if user has any saved weekly templates)
        if (state.savedPrograms.isNotEmpty()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.2.dp, HealthColors.Primary.copy(alpha = 0.45f)),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(true)) }
                    .bounceClick(),
                shape = RoundedCornerShape(16.dp),
                elevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HealthColors.Primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str(
                                "Kayıtlı Programlarım (${state.savedPrograms.size})",
                                "My Saved Programs (${state.savedPrograms.size})"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = str(
                                "Yeni oluşturmak yerine kayıtlı antrenmanını tek dokunuşla bu hafta başlat",
                                "Start a saved workout for this week with one tap instead of rebuilding"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = HealthColors.Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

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

        // Smart Builder: Only My Favorites toggle
        if (state.creationMode == ProgramCreationMode.AI_SMART) {
            val favCount = state.favoriteEquipment.size
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            width = if (state.smartOnlyFavorites) 1.5.dp else 1.dp,
                            color = if (state.smartOnlyFavorites) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        onIntent(WorkoutPlannerIntent.OnSmartOnlyFavoritesChanged(!state.smartOnlyFavorites))
                    },
                shape = RoundedCornerShape(16.dp),
                elevation = if (state.smartOnlyFavorites) 4.dp else 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (state.smartOnlyFavorites) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (state.smartOnlyFavorites) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Sadece Favorilerimden Oluştur", "Use Only My Favorites"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (favCount > 0) {
                                str(
                                    "$favCount favori ekipmanından akıllı program oluşturur",
                                    "Builds smart plan exclusively from your $favCount favorite gear"
                                )
                            } else {
                                str(
                                    "Ekipman adımında ⭐ ile favori seçtiğinde sadece onları kullanır",
                                    "Uses only equipment you star (⭐) in the equipment step"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.smartOnlyFavorites,
                        onCheckedChange = { onIntent(WorkoutPlannerIntent.OnSmartOnlyFavoritesChanged(it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFFF59E0B)
                        )
                    )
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

        // Goal: 4 adjacent connected rectangles (zero excess padding)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Hedefin", "Your Goal"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                        RoundedCornerShape(14.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            ) {
                val goals = FitnessGoal.entries
                goals.forEachIndexed { index, goalOption ->
                    val selected = state.fitnessGoal == goalOption
                    val bgColor by animateColorAsState(
                        if (selected) HealthColors.Primary.copy(alpha = 0.22f) else Color.Transparent
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(bgColor)
                            .clickable { onIntent(WorkoutPlannerIntent.OnGoalSelected(goalOption)) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = goalOption.localizedTitle(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (index < goals.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                        )
                    }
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

        // Quick day-count presets (3 / 4 / 5 days) above the 7-day selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = str("Hızlı Seçim:", "Quick Pick:"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf(3, 4, 5).forEach { count ->
                val selected = state.daysPerWeek == count
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onIntent(WorkoutPlannerIntent.OnDaysPerWeekChanged(count)) },
                    color = if (selected) HealthColors.Primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = str("$count Gün", "$count Days"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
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
                                "Hangi Günler Spora Gideceksin? 📅",
                                "Which Days Will You Train? 📅"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = str(
                                "$gymCount Salon · $homeCount Ev · $restCount Dinlenme  •  Dokun: Salon → Ev → Dinlen",
                                "$gymCount Gym · $homeCount Home · $restCount Rest  •  Tap: Gym → Home → Rest"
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
        } else {
            val isGymEnv = state.inventory.environment == TrainingEnvironment.GYM
            val activeCount = (0..6).count { idx -> !state.inventory.isRestDay(idx) }
            val restCount = 7 - activeCount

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
                                "Hangi Günler Spora Gideceksin? 📅",
                                "Which Days Will You Train? 📅"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = str(
                                "$activeCount Gün Antrenman · $restCount Gün Dinlenme  •  Günlere dokunarak seç",
                                "$activeCount Training Days · $restCount Rest Days  •  Tap days to toggle"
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
                            val containerColor = if (isRest) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            } else {
                                HealthColors.Primary.copy(alpha = 0.18f)
                            }
                            val borderColor = if (isRest) {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            } else {
                                HealthColors.Primary.copy(alpha = 0.65f)
                            }
                            val labelColor = if (isRest) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                            } else {
                                HealthColors.Primary
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnToggleTrainingDay(dayIdx)) },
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
                                        text = if (isRest) "😴" else if (isGymEnv) "🏋️" else "🏠",
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = if (isRest) str("Dinlen", "Rest") else str("Spor", "Train"),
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
fun WorkoutWizardDayFocusStep(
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
    val fullDays = if (language == AppLanguage.TR) {
        listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    } else {
        listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    }

    val activeDays = (0..6).filterNot { state.inventory.isRestDay(it) }
    val focusedDay = if (state.wizardFocusedDayIndex in activeDays) {
        state.wizardFocusedDayIndex
    } else {
        activeDays.firstOrNull() ?: 0
    }
    val focusedMuscles = state.inventory.dayMuscleFocus[focusedDay].orEmpty()
    val allDaysAuto = activeDays.all { state.inventory.dayMuscleFocus[it].orEmpty().isEmpty() }
    val allDaysFullBody = activeDays.isNotEmpty() && activeDays.all {
        MuscleCategory.FULL_BODY in state.inventory.dayMuscleFocus[it].orEmpty()
    }
    val selectableMuscles = MuscleCategory.entries.filter { it != MuscleCategory.FULL_BODY }

    fun focusSummaryForDay(dayIdx: Int): String {
        val muscles = state.inventory.dayMuscleFocus[dayIdx].orEmpty()
        return when {
            muscles.isEmpty() -> trEn("Otomatik", "Auto", language)
            MuscleCategory.FULL_BODY in muscles -> trEn("Tümü", "Full Body", language)
            muscles.size == 1 -> muscles.first().localizedLabel(language)
            else -> trEn("${muscles.size} Bölge", "${muscles.size} Areas", language)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = str("Günlere Göre Bölgeler", "Focus by Day"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = str(
                    "İstersen her gün için özel bölge seç, istersen otomatik bırak.",
                    "Pick specific areas for any day, or leave it on Auto."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1-Tap Quick-Apply Row for All Active Days (Auto vs Full Body)
        val fbAccent = Color(MuscleCategory.FULL_BODY.accentHex)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onIntent(WorkoutPlannerIntent.OnResetAllWizardDayFocus) },
                color = if (allDaysAuto) {
                    HealthColors.Primary.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
                border = BorderStroke(
                    1.dp,
                    if (allDaysAuto) HealthColors.Primary else Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = str("Tüm Günler: Otomatik", "All Days: Auto"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (allDaysAuto) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onIntent(WorkoutPlannerIntent.OnSetAllWizardDaysFullBody) },
                color = if (allDaysFullBody) {
                    fbAccent.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                },
                border = BorderStroke(
                    1.dp,
                    if (allDaysFullBody) fbAccent else Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MuscleCategoryIcon(
                        muscle = MuscleCategory.FULL_BODY,
                        tint = if (allDaysFullBody) fbAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = str("Tüm Günler: Full Body", "All Days: Full Body"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (allDaysFullBody) fbAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        // Active training day pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activeDays.forEach { dayIdx ->
                val isSelected = dayIdx == focusedDay
                val dayMuscles = state.inventory.dayMuscleFocus[dayIdx].orEmpty()
                val isCustom = dayMuscles.isNotEmpty()
                val dayEnv = if (state.inventory.environment == TrainingEnvironment.HYBRID) {
                    state.inventory.dayEnvironments[dayIdx] ?: TrainingEnvironment.GYM
                } else {
                    null
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onIntent(WorkoutPlannerIntent.OnSelectWizardFocusDay(dayIdx)) },
                    color = if (isSelected) {
                        HealthColors.Primary.copy(alpha = 0.20f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = shortDays[dayIdx],
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (dayEnv != null) {
                                Text(
                                    text = if (dayEnv == TrainingEnvironment.GYM) "🏋️" else "🏠",
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Text(
                            text = focusSummaryForDay(dayIdx),
                            fontSize = 10.sp,
                            fontWeight = if (isCustom) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCustom) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Active Day Muscle Selector Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            elevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = str(
                        "${fullDays[focusedDay]} ne çalışmak istersin?",
                        "What do you want to train on ${fullDays[focusedDay]}?"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                // Quick row: Auto vs Full Body ("Tümü")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isAuto = focusedMuscles.isEmpty()
                    FilterChip(
                        selected = isAuto,
                        onClick = { onIntent(WorkoutPlannerIntent.OnClearWizardDayFocus(focusedDay)) },
                        label = {
                            Text(
                                text = str("Otomatik", "Auto"),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = HealthColors.Primary.copy(alpha = 0.2f),
                            selectedLabelColor = HealthColors.Primary
                        )
                    )

                    val isFullBody = MuscleCategory.FULL_BODY in focusedMuscles
                    val fbAccent = Color(MuscleCategory.FULL_BODY.accentHex)
                    FilterChip(
                        selected = isFullBody,
                        onClick = {
                            onIntent(
                                WorkoutPlannerIntent.OnToggleWizardDayMuscle(
                                    focusedDay,
                                    MuscleCategory.FULL_BODY
                                )
                            )
                        },
                        leadingIcon = {
                            MuscleCategoryIcon(
                                muscle = MuscleCategory.FULL_BODY,
                                tint = if (isFullBody) fbAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = str("Tümü (Tüm Vücut)", "All (Full Body)"),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = fbAccent.copy(alpha = 0.2f),
                            selectedLabelColor = fbAccent
                        )
                    )
                }

                // Multi-select muscle chips with anatomical icons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableMuscles.forEach { muscle ->
                        val isSelected = muscle in focusedMuscles
                        val accent = Color(muscle.accentHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onIntent(
                                    WorkoutPlannerIntent.OnToggleWizardDayMuscle(focusedDay, muscle)
                                )
                            },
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
                                selectedContainerColor = accent.copy(alpha = 0.2f),
                                selectedLabelColor = accent
                            )
                        )
                    }
                }
            }
        }

        // Compact Weekly Summary
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = str("Haftalık Özet", "Weekly Summary"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                activeDays.forEach { dayIdx ->
                    val dayMuscles = state.inventory.dayMuscleFocus[dayIdx].orEmpty()
                    val desc = when {
                        dayMuscles.isEmpty() -> str("Otomatik dengeli dağılım", "Auto balanced split")
                        MuscleCategory.FULL_BODY in dayMuscles -> str("Tüm Vücut", "Full Body")
                        else -> MuscleCategory.entries
                            .filter { it in dayMuscles }
                            .joinToString(" • ") { it.localizedLabel(language) }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnSelectWizardFocusDay(dayIdx)) }
                            .padding(vertical = 3.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = fullDays[dayIdx],
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (dayIdx == focusedDay) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (dayMuscles.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (dayMuscles.isNotEmpty()) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
            Spacer(modifier = Modifier.width(8.dp))
            // 3x3 vs 2x2 grid density toggle
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        RoundedCornerShape(10.dp)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                listOf(3 to "3×3", 2 to "2×2").forEach { (cols, label) ->
                    val active = state.equipmentGridColumns == cols
                    Box(
                        modifier = Modifier
                            .background(if (active) HealthColors.Primary.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { onIntent(WorkoutPlannerIntent.OnSetEquipmentGridColumns(cols)) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (active) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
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
                    leadingIcon = {
                        MuscleCategoryIcon(
                            muscle = muscle,
                            tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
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
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        val gridCols = state.equipmentGridColumns.coerceIn(2, 3)
        val isCompact3 = gridCols == 3
        val gridSpacing = if (isCompact3) 8.dp else 12.dp
        val tileCorner = if (isCompact3) 14.dp else 20.dp

        LazyVerticalGrid(
            columns = GridCells.Fixed(gridCols),
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gridSpacing),
            verticalArrangement = Arrangement.spacedBy(gridSpacing),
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
                        .clip(RoundedCornerShape(tileCorner))
                        .border(
                            BorderStroke(if (isSelected) 2.2.dp else 1.dp, borderColor),
                            RoundedCornerShape(tileCorner)
                        )
                        .clickable { onIntent(WorkoutPlannerIntent.OnToggleEquipment(eq)) }
                        .bounceClick()
                ) {
                    EquipmentArtwork(
                        equipment = eq,
                        shape = RoundedCornerShape(tileCorner),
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
                            .padding(if (isCompact3) 5.dp else 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xBD0B0F19)
                        ) {
                            Text(
                                text = topMuscle.localizedLabel(language),
                                fontSize = if (isCompact3) 8.sp else 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(topMuscle.accentHex),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(
                                    horizontal = if (isCompact3) 4.dp else 6.dp,
                                    vertical = if (isCompact3) 2.dp else 3.dp
                                )
                            )
                        }
                        if (savedKg != null) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xCC0B0F19)
                            ) {
                                val kgLabel = if (savedKg % 1.0 == 0.0) "${savedKg.toInt()} kg" else "$savedKg kg"
                                Text(
                                    text = kgLabel,
                                    fontSize = if (isCompact3) 8.sp else 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier.padding(
                                        horizontal = if (isCompact3) 4.dp else 6.dp,
                                        vertical = 2.dp
                                    )
                                )
                            }
                        }
                    }

                    // Top-end favorite star + selected check
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(if (isCompact3) 5.dp else 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompact3) 22.dp else 28.dp)
                                .clip(CircleShape)
                                .background(Color(0xB80B0F19))
                                .clickable { onIntent(WorkoutPlannerIntent.OnToggleFavoriteEquipment(eq)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = str("Favori", "Favorite"),
                                tint = if (isFavorite) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(if (isCompact3) 13.dp else 16.dp)
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompact3) 20.dp else 26.dp)
                                    .clip(CircleShape)
                                    .background(HealthColors.Primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isCompact3) 12.dp else 15.dp)
                                )
                            }
                        }
                    }

                    // Bottom centered title
                    Text(
                        text = eq.localizedLabel(language),
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = if (isCompact3) 10.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        lineHeight = if (isCompact3) 12.sp else 14.sp,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = if (isCompact3) 5.dp else 7.dp)
                    )
                }
            }

            if (hasHomeWeightsGear) {
                item(span = { GridItemSpan(maxLineSpan) }) {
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
