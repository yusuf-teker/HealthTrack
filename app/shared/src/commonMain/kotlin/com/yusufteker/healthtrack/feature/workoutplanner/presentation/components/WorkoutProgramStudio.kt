package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.ReadyProgramCategory
import com.yusufteker.healthtrack.core.model.ReadyWorkoutCatalog
import com.yusufteker.healthtrack.core.model.ReadyWorkoutTemplate
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerIntent
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutPlannerState
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.WorkoutStudioTab
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap

/**
 * World-Class Program Studio Hub:
 * 3 effortless paths in one sleek segmented experience:
 * 1) Curated Ready-Made Programs (1-tap start & rich day-by-day preview)
 * 2) Express Smart Builder (instant 1-tap generation or deep customization)
 * 3) Quick Manual Builder (pick days & jump straight into multi-add exercise picker)
 */
@Composable
fun WorkoutProgramStudioHub(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap()
    ) {
        // Glassmorphic 3-Path Segmented Switcher
        StudioModeSegmentedBar(
            selectedTab = state.studioTab,
            onSelectTab = { onIntent(WorkoutPlannerIntent.OnSelectStudioTab(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        AnimatedContent(
            targetState = state.studioTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "studioTabContent",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { tab ->
            when (tab) {
                WorkoutStudioTab.READY_PROGRAMS -> ReadyProgramsStudioContent(
                    state = state,
                    onIntent = onIntent
                )
                WorkoutStudioTab.SMART_EXPRESS -> ExpressSmartBuilderContent(
                    state = state,
                    onIntent = onIntent
                )
                WorkoutStudioTab.MANUAL_CUSTOM -> QuickManualBuilderContent(
                    state = state,
                    onIntent = onIntent
                )
            }
        }
    }

    // Ready-Made Program Full Interactive Preview Sheet
    val previewTemplate = state.previewingReadyTemplate
    if (previewTemplate != null) {
        ReadyProgramPreviewSheet(
            template = previewTemplate,
            selectedDuration = state.previewReadyDuration,
            onDurationSelected = { onIntent(WorkoutPlannerIntent.OnPreviewReadyDurationSelected(it)) },
            onStart = {
                onIntent(
                    WorkoutPlannerIntent.OnStartReadyTemplate(
                        templateId = previewTemplate.id,
                        duration = state.previewReadyDuration
                    )
                )
            },
            onSaveToLibrary = {
                onIntent(
                    WorkoutPlannerIntent.OnSaveReadyTemplateToLibrary(
                        templateId = previewTemplate.id,
                        duration = state.previewReadyDuration
                    )
                )
            },
            onDismiss = { onIntent(WorkoutPlannerIntent.OnPreviewReadyTemplate(null)) }
        )
    }
}

@Composable
private fun StudioModeSegmentedBar(
    selectedTab: WorkoutStudioTab,
    onSelectTab: (WorkoutStudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val items: List<Triple<WorkoutStudioTab, String, ImageVector>> = listOf(
        Triple(WorkoutStudioTab.READY_PROGRAMS, str("Hazırlar", "Templates"), Icons.Default.Explore),
        Triple(WorkoutStudioTab.SMART_EXPRESS, str("Akıllı Kur", "Smart AI"), Icons.Default.AutoAwesome),
        Triple(WorkoutStudioTab.MANUAL_CUSTOM, str("Kendin Kur", "Custom"), Icons.Default.EditNote)
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) Color(0xFF141B2D) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDark) Color.White.copy(alpha = 0.08f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { (tab, label, icon) ->
                val selected = tab == selectedTab
                val bgBrush = if (selected) {
                    Brush.horizontalGradient(HealthColors.currentAccent.gradient)
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
                val contentColor by animateColorAsState(
                    if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "studioTabColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgBrush)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// TAB 1: CURATED READY-MADE PROGRAMS LIBRARY
// ═══════════════════════════════════════════════════════════════════════════

@Composable
private fun ReadyProgramsStudioContent(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val templates = state.filteredReadyTemplates

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Luxury Editorial Hero Header
        item(key = "ready_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (isDark) {
                                listOf(
                                    HealthColors.Primary.copy(alpha = 0.24f),
                                    Color(0xFF141B2D),
                                    Color(0xFF8B5CF6).copy(alpha = 0.16f)
                                )
                            } else {
                                listOf(
                                    HealthColors.Primary.copy(alpha = 0.14f),
                                    Color(0xFFF8FAFC),
                                    Color(0xFF8B5CF6).copy(alpha = 0.10f)
                                )
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                HealthColors.Primary.copy(alpha = 0.45f),
                                Color.White.copy(alpha = if (isDark) 0.08f else 0.4f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = HealthColors.Primary.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, HealthColors.Primary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = strFmt("✨ {0} Uzman Program", "✨ {0} Pro Programs", ReadyWorkoutCatalog.all.size),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = HealthColors.Primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (state.savedPrograms.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnSetSavedProgramsSheetOpen(true)) },
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = HealthColors.Primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = strFmt("Kayıtlılarım ({0})", "Saved ({0})", state.savedPrograms.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = str("Tek Dokunuşla Spora Başla", "Start Training in One Tap"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = str(
                            "Hedefine uygun hazır programı seç, ağırlıkların vücut verilerine göre otomatik ayarlansın.",
                            "Pick a proven program — weights auto-scale to your profile and every exercise has live form animations."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Compact Search Bar
        item(key = "ready_search") {
            OutlinedTextField(
                value = state.readyProgramSearchQuery,
                onValueChange = { onIntent(WorkoutPlannerIntent.OnReadySearchQueryChanged(it)) },
                placeholder = {
                    Text(
                        text = str("Program ara (PPL, Evde, Dambıl, Kalça...)", "Search (PPL, Home, Dumbbell, Glutes...)"),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = if (state.readyProgramSearchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onIntent(WorkoutPlannerIntent.OnReadySearchQueryChanged("")) }) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HealthColors.Primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Category Filter Pills
        item(key = "ready_categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReadyProgramCategory.entries.forEach { cat ->
                    val selected = state.readyProgramCategory == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { onIntent(WorkoutPlannerIntent.OnReadyCategorySelected(cat)) },
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) {
                            HealthColors.Primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                        )
                    ) {
                        Text(
                            text = cat.localizedLabel(language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (templates.isEmpty()) {
            item(key = "ready_empty") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🔍", fontSize = 32.sp)
                        Text(
                            text = str("Eşleşen hazır program bulunamadı", "No matching programs found"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = {
                                onIntent(WorkoutPlannerIntent.OnReadySearchQueryChanged(""))
                                onIntent(WorkoutPlannerIntent.OnReadyCategorySelected(ReadyProgramCategory.ALL))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(str("Filtreleri Temizle", "Reset Filters"))
                        }
                    }
                }
            }
        } else {
            items(templates, key = { it.id }) { template ->
                ReadyProgramCard(
                    template = template,
                    language = language,
                    onPreview = { onIntent(WorkoutPlannerIntent.OnPreviewReadyTemplate(template.id)) },
                    onQuickStart = {
                        onIntent(
                            WorkoutPlannerIntent.OnStartReadyTemplate(
                                templateId = template.id,
                                duration = WorkoutProgramDuration.WEEKLY
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ReadyProgramCard(
    template: ReadyWorkoutTemplate,
    language: AppLanguage,
    onPreview: () -> Unit,
    onQuickStart: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val accent = Color(template.accentHex)
    val accent2 = Color(template.secondaryAccentHex)
    val shortDays = if (language == AppLanguage.TR) {
        listOf("P", "S", "Ç", "P", "C", "C", "P")
    } else {
        listOf("M", "T", "W", "T", "F", "S", "S")
    }
    val activeDayIndices = remember(template.id) { template.trainingDays.map { it.dayIndex }.toSet() }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview),
        shape = RoundedCornerShape(22.dp),
        borderGradient = listOf(
            accent.copy(alpha = if (isDark) 0.55f else 0.45f),
            accent2.copy(alpha = if (isDark) 0.22f else 0.18f)
        ),
        borderWidth = 1.2.dp,
        elevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent,
                            accent2.copy(alpha = if (isDark) 0.08f else 0.04f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Top Tag Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = template.localizedBadge(language),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "${template.environment.emoji} ${template.environment.localizedLabel(language)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = template.level.localizedLabel(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Title & Tagline
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = template.localizedTitle(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = template.localizedTagline(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Telemetry Stat Strip + 7-Day Rhythm Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isDark) Color.Black.copy(alpha = 0.28f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strFmt("{0} Gün", "{0} Days", template.daysPerWeek),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                            Text(
                                text = str("Haftalık", "Weekly"),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        )
                        Column {
                            Text(
                                text = "~${template.sessionMinutes} ${str("dk", "m")}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = str("Seans", "Session"),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 7-Day Mini Schedule Dots
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (0..6).forEach { idx ->
                            val isActive = idx in activeDayIndices
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) accent.copy(alpha = 0.24f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    )
                                    .border(
                                        width = if (isActive) 1.dp else 0.dp,
                                        color = if (isActive) accent.copy(alpha = 0.7f) else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortDays[idx],
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isActive) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }

                // Muscle Icons + Dual Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        template.focusMuscles.take(4).forEach { muscle ->
                            val mColor = Color(muscle.accentHex)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(mColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                MuscleCategoryIcon(
                                    muscle = muscle,
                                    tint = mColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onPreview,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = str("İncele", "Preview"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(accent, accent2)))
                                .bounceClick()
                                .clickable(onClick = onQuickStart)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = str("Başla", "Start"),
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
}

// ═══════════════════════════════════════════════════════════════════════════
// READY-MADE PROGRAM FULL INTERACTIVE PREVIEW SHEET
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadyProgramPreviewSheet(
    template: ReadyWorkoutTemplate,
    selectedDuration: WorkoutProgramDuration,
    onDurationSelected: (WorkoutProgramDuration) -> Unit,
    onStart: () -> Unit,
    onSaveToLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        ReadyProgramPreviewSheetContent(
            template = template,
            selectedDuration = selectedDuration,
            onDurationSelected = onDurationSelected,
            onStart = onStart,
            onSaveToLibrary = onSaveToLibrary,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun ReadyProgramPreviewSheetContent(
    template: ReadyWorkoutTemplate,
    selectedDuration: WorkoutProgramDuration,
    onDurationSelected: (WorkoutProgramDuration) -> Unit,
    onStart: () -> Unit,
    onSaveToLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current
    val accent = Color(template.accentHex)
    val accent2 = Color(template.secondaryAccentHex)
    val shortDays = if (language == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
    var selectedDayPos by remember(template.id) { mutableIntStateOf(0) }
    val activeDay = template.trainingDays.getOrNull(selectedDayPos) ?: template.trainingDays.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Signature Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = if (isDark) 0.28f else 0.16f),
                            accent2.copy(alpha = if (isDark) 0.16f else 0.08f)
                        )
                    )
                )
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "${template.localizedBadge(language)} • ${template.environment.localizedLabel(language)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = template.localizedTitle(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = template.localizedDescription(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )
            }
        }

        // Duration Toggle (1 Week vs 4-Week Progressive Overload)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkoutProgramDuration.entries.forEach { dur ->
                val selected = selectedDuration == dur
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDurationSelected(dur) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dur.localizedLabel(language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (dur == WorkoutProgramDuration.MONTHLY) {
                                str("Otomatik ağırlık artışı", "Auto progressive overload")
                            } else {
                                str("Hızlı haftalık başlangıç", "Fast weekly schedule")
                            },
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Day Selector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            template.trainingDays.forEachIndexed { idx, day ->
                val selected = idx == selectedDayPos
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { selectedDayPos = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = shortDays.getOrElse(day.dayIndex) { "G${idx + 1}" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = day.localizedTitle(language),
                            fontSize = 10.sp,
                            color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Selected Day Exercises Preview List
        if (activeDay != null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeDay.exercises, key = { "${activeDay.dayIndex}_${it.exerciseId}" }) { spec ->
                    val def = ExerciseCatalog.byId(spec.exerciseId)
                    if (def != null) {
                        val mColor = Color(def.primaryMuscle.accentHex)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExerciseAnimationBox(
                                    exercise = def,
                                    modifier = Modifier.size(56.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    showPhaseBadge = false
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = def.localizedName(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = def.primaryMuscle.localizedLabel(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = "${spec.sets ?: def.defaultSets} × ${spec.reps ?: def.defaultReps}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom CTAs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onSaveToLibrary,
                modifier = Modifier.weight(0.75f),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 13.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(str("Kaydet", "Save"), fontWeight = FontWeight.Bold, maxLines = 1)
            }

            Box(
                modifier = Modifier
                    .weight(1.45f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(accent, accent2)))
                    .bounceClick()
                    .clickable(onClick = onStart)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = str("Bu Programı Başlat", "Start This Program"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// TAB 2: EXPRESS SMART BUILDER (1-TAP INSTANT OR DEEP CUSTOMIZE)
// ═══════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpressSmartBuilderContent(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit
) {
    val language = appLang()
    val isDark = LocalIsDarkTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1) Training Environment (3 Visual Bento Tiles)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Nerede Antrenman Yapıyorsun?", "Where Do You Train?"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrainingEnvironment.entries.forEach { env ->
                    val selected = state.inventory.environment == env
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onIntent(WorkoutPlannerIntent.OnEnvironmentSelected(env)) }
                            .bounceClick(),
                        shape = RoundedCornerShape(16.dp),
                        borderGradient = if (selected) {
                            HealthColors.currentAccent.gradient
                        } else null,
                        borderWidth = if (selected) 1.8.dp else 0.9.dp,
                        elevation = if (selected) 6.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (selected) HealthColors.Primary.copy(alpha = if (isDark) 0.16f else 0.10f)
                                    else Color.Transparent
                                )
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = env.emoji, fontSize = 22.sp)
                            Text(
                                text = env.localizedLabel(language),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2) Fitness Goal (2×2 Luxury Bento Grid)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = str("Ana Hedefin", "Primary Goal"),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )
            val goals = FitnessGoal.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                goals.chunked(2).forEach { rowGoals ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowGoals.forEach { goal ->
                            val selected = state.fitnessGoal == goal
                            val goalEmoji = when (goal) {
                                FitnessGoal.LOSE_WEIGHT -> "🔥"
                                FitnessGoal.BODY_RECOMP -> "⚡"
                                FitnessGoal.MAINTAIN -> "🛡️"
                                FitnessGoal.BUILD_MUSCLE -> "💪"
                            }
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onIntent(WorkoutPlannerIntent.OnGoalSelected(goal)) }
                                    .bounceClick(),
                                shape = RoundedCornerShape(16.dp),
                                borderGradient = if (selected) HealthColors.currentAccent.gradient else null,
                                borderWidth = if (selected) 1.6.dp else 0.9.dp,
                                elevation = if (selected) 5.dp else 1.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (selected) HealthColors.Primary.copy(alpha = 0.14f) else Color.Transparent
                                        )
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = goalEmoji, fontSize = 18.sp)
                                    Text(
                                        text = goal.localizedTitle(language),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3) Weekly Cadence & Session Duration Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            elevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Days per week
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str("Haftada Kaç Gün?", "Days Per Week"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strFmt("{0} gün", "{0} days", state.daysPerWeek),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = HealthColors.Primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (2..6).forEach { count ->
                            val selected = state.daysPerWeek == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnDaysPerWeekChanged(count)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                // Level & Session Length
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkoutExperienceLevel.entries.forEach { lvl ->
                        val selected = state.experienceLevel == lvl
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnLevelSelected(lvl)) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) HealthColors.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) HealthColors.Primary else Color.Transparent
                            )
                        ) {
                            Text(
                                text = lvl.localizedLabel(language),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(30, 45, 60).forEach { mins ->
                        val selected = state.sessionMinutes == mins
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnSessionMinutesChanged(mins)) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) HealthColors.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) HealthColors.Primary else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 9.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strFmt("{0} dk", "{0} min", mins),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Program Horizon (1 Week vs 4 Weeks)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorkoutProgramDuration.entries.forEach { dur ->
                        val selected = state.duration == dur
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { onIntent(WorkoutPlannerIntent.OnDurationSelected(dur)) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) HealthColors.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (selected) HealthColors.Primary else Color.Transparent
                            )
                        ) {
                            Text(
                                text = dur.localizedLabel(language),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Optional Favorites Switch (compact)
        if (state.favoriteEquipment.isNotEmpty()) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onIntent(WorkoutPlannerIntent.OnSmartOnlyFavoritesChanged(!state.smartOnlyFavorites))
                    },
                shape = RoundedCornerShape(16.dp),
                elevation = 2.dp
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
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = str("Sadece Favori Ekipmanlarım", "Only My Favorite Gear"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strFmt("{0} yıldızlı ekipmandan plan üret", "Use only your {0} starred equipment", state.favoriteEquipment.size),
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

        // Optional Program Name
        OutlinedTextField(
            value = state.customProgramName,
            onValueChange = { onIntent(WorkoutPlannerIntent.OnProgramNameChanged(it)) },
            label = { Text(str("Program Adı (Opsiyonel)", "Program Name (Optional)")) },
            placeholder = { Text(str("Örn: Yaz Form Programım", "e.g. Summer Hypertrophy")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// TAB 3: QUICK MANUAL BUILDER (CREATE IN 5 SECONDS -> MULTI-ADD EXERCISES)
// ═══════════════════════════════════════════════════════════════════════════

@Composable
private fun QuickManualBuilderContent(
    state: WorkoutPlannerState,
    onIntent: (WorkoutPlannerIntent) -> Unit
) {
    val language = appLang()
    val shortDays = if (language == AppLanguage.TR) {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clearFocusOnTap()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(HealthColors.Primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = HealthColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = str("Kendi Programını Hızlıca Kur", "Build Your Own Plan Fast"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = str(
                                "Günlerini seç, hemen ardından hareketleri tek dokunuşla art arda ekle.",
                                "Pick your days, then tap to multi-add exercises without leaving the picker."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = state.customProgramName,
                    onValueChange = { onIntent(WorkoutPlannerIntent.OnProgramNameChanged(it)) },
                    label = { Text(str("Program Adı", "Program Name")) },
                    placeholder = { Text(str("Örn: Benim 4 Günlük Planım", "e.g. My 4-Day Split")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                // Environment Quick Pills
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = str("Ortam", "Environment"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TrainingEnvironment.entries.forEach { env ->
                            val selected = state.inventory.environment == env
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onIntent(WorkoutPlannerIntent.OnEnvironmentSelected(env)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) HealthColors.Primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) HealthColors.Primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                )
                            ) {
                                Text(
                                    text = "${env.emoji} ${env.localizedLabel(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) HealthColors.Primary else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 7-Day Interactive Selector
                val activeCount = (0..6).count { !state.inventory.isRestDay(it) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = str("Antrenman Günlerin", "Your Training Days"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strFmt("{0} aktif gün", "{0} active days", activeCount),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = HealthColors.Primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        (0..6).forEach { dayIdx ->
                            val isRest = state.inventory.isRestDay(dayIdx)
                            val isHybrid = state.inventory.environment == TrainingEnvironment.HYBRID
                            val dayEnv = state.inventory.dayEnvironments[dayIdx] ?: TrainingEnvironment.GYM
                            val isGym = !isRest && (dayEnv == TrainingEnvironment.GYM || state.inventory.environment == TrainingEnvironment.GYM)

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (isHybrid) {
                                            onIntent(WorkoutPlannerIntent.OnToggleHybridDayEnvironment(dayIdx))
                                        } else {
                                            onIntent(WorkoutPlannerIntent.OnToggleTrainingDay(dayIdx))
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isRest) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                } else {
                                    HealthColors.Primary.copy(alpha = 0.2f)
                                },
                                border = BorderStroke(
                                    width = if (isRest) 0.8.dp else 1.5.dp,
                                    color = if (isRest) MaterialTheme.colorScheme.outline.copy(alpha = 0.2f) else HealthColors.Primary
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 9.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = shortDays[dayIdx],
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isRest) MaterialTheme.colorScheme.onSurfaceVariant else HealthColors.Primary
                                    )
                                    Text(
                                        text = when {
                                            isRest -> "😴"
                                            isGym -> "🏋️"
                                            else -> "🏠"
                                        },
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pro Tip Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = HealthColors.Primary.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = HealthColors.Primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = str(
                        "İpucu: Bir günü oluşturduktan sonra 'Günü Kopyala' ile diğer günlere tek dokunuşla çoğaltabilirsin.",
                        "Tip: After building one day, use 'Copy Day' to duplicate it to other days in one tap."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
