package com.yusufteker.healthtrack.feature.workout.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.QuickShortcutMode
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import com.yusufteker.healthtrack.core.sync.QuickShortcutsResolver
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.theme.strFmt
import com.yusufteker.healthtrack.ui.components.SportIcons
import com.yusufteker.healthtrack.ui.components.accentColor
import com.yusufteker.healthtrack.ui.components.bounceClick
import com.yusufteker.healthtrack.ui.components.clearFocusOnTap
import com.yusufteker.healthtrack.ui.components.iconVector

/**
 * Compact 1-tap quick workout strip placed directly under the Workout AI/Manual action row.
 * Mirrors the exact same top 6 shortcuts shown in the Home Screen Widget (2x3).
 */
@Composable
fun WorkoutQuickShortcutsStrip(
    shortcuts: List<QuickWorkoutShortcut>,
    mode: QuickShortcutMode,
    onQuickLog: (QuickWorkoutShortcut) -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (shortcuts.isEmpty()) return
    val accentOrange = MaterialTheme.colorScheme.tertiary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val (headerIcon, headerTitle) = when (mode) {
                QuickShortcutMode.FREQUENT -> Icons.Default.Bolt to str("Sık Yapılanlar", "Frequent Workouts")
                QuickShortcutMode.RECENT -> Icons.Default.History to str("Son Yapılanlar", "Recent Workouts")
                QuickShortcutMode.CUSTOM -> Icons.Default.Star to str("Favori Sporlarım", "My Favorite Workouts")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = headerIcon,
                    contentDescription = null,
                    tint = accentOrange,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = accentOrange.copy(alpha = 0.12f),
                border = BorderStroke(0.8.dp, accentOrange.copy(alpha = 0.3f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onCustomizeClick)
                    .bounceClick()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = str("Düzenle", "Customize"),
                        tint = accentOrange,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = str("Düzenle", "Customize"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = accentOrange
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            shortcuts.forEach { shortcut ->
                val sport = shortcut.resolvedSportType()
                val sportAccent = sport.accentColor()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = sportAccent.copy(alpha = 0.11f),
                    border = BorderStroke(
                        width = 0.9.dp,
                        color = if (shortcut.isPinned) sportAccent.copy(alpha = 0.55f) else sportAccent.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onQuickLog(shortcut) }
                        .bounceClick()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(sportAccent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = sport.iconVector(),
                                contentDescription = shortcut.title,
                                tint = sportAccent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = shortcut.title,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "-${shortcut.caloriesBurned} kcal • ${shortcut.durationMinutes} ${str("dk", "min")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = sportAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeQuickWorkoutsBottomSheet(
    currentConfig: WorkoutQuickShortcutsConfig,
    candidates: List<QuickWorkoutShortcut>,
    onSave: (WorkoutQuickShortcutsConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val lang = appLang()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accentOrange = MaterialTheme.colorScheme.tertiary

    var mode by remember(currentConfig) { mutableStateOf(currentConfig.mode) }
    var pinnedItems by remember(currentConfig) { mutableStateOf(currentConfig.pinnedItems) }
    var durationOverrides by remember(currentConfig, candidates) {
        val initial = LinkedHashMap<String, Int>()
        candidates.forEach { candidate ->
            initial[QuickShortcutsResolver.workoutCategoryKey(candidate)] = candidate.durationMinutes
        }
        currentConfig.pinnedItems.forEach { pinned ->
            initial[QuickShortcutsResolver.workoutCategoryKey(pinned)] = pinned.durationMinutes
        }
        mutableStateOf(initial.toMap())
    }
    var showAddForm by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDuration by remember { mutableStateOf("30") }
    var newCalories by remember { mutableStateOf("220") }
    var newSport by remember { mutableStateOf(SportType.FITNESS) }

    fun referenceKcalPerMin(candidate: QuickWorkoutShortcut): Double {
        val sport = candidate.resolvedSportType()
        return when {
            candidate.durationMinutes > 0 && candidate.caloriesBurned > 0 ->
                candidate.caloriesBurned.toDouble() / candidate.durationMinutes.toDouble()
            sport.defaultDurationMinutes > 0 ->
                sport.defaultCalories.toDouble() / sport.defaultDurationMinutes.toDouble()
            else -> 7.0
        }
    }

    fun adjustedCandidate(candidate: QuickWorkoutShortcut): QuickWorkoutShortcut {
        val categoryKey = QuickShortcutsResolver.workoutCategoryKey(candidate)
        val duration = durationOverrides[categoryKey] ?: candidate.durationMinutes
        return QuickShortcutsResolver.adjustWorkoutShortcutDuration(
            shortcut = candidate,
            newDurationMinutes = duration,
            language = lang,
            referenceCaloriesPerMinute = referenceKcalPerMin(candidate)
        )
    }

    fun updateCandidateDuration(candidate: QuickWorkoutShortcut, direction: Int) {
        val categoryKey = QuickShortcutsResolver.workoutCategoryKey(candidate)
        val currentDuration = durationOverrides[categoryKey] ?: candidate.durationMinutes
        val nextDuration = QuickShortcutsResolver.stepWorkoutDurationBy5(currentDuration, direction)
        if (nextDuration == currentDuration) return

        durationOverrides = durationOverrides + (categoryKey to nextDuration)
        val updated = QuickShortcutsResolver.adjustWorkoutShortcutDuration(
            shortcut = candidate,
            newDurationMinutes = nextDuration,
            language = lang,
            referenceCaloriesPerMinute = referenceKcalPerMin(candidate)
        )
        if (pinnedItems.any { QuickShortcutsResolver.workoutCategoryKey(it) == categoryKey }) {
            pinnedItems = pinnedItems.map { pinned ->
                if (QuickShortcutsResolver.workoutCategoryKey(pinned) == categoryKey) {
                    updated.copy(id = pinned.id, isPinned = true)
                } else {
                    pinned
                }
            }
        }
    }

    fun toggleCategoryPin(candidate: QuickWorkoutShortcut) {
        val categoryKey = QuickShortcutsResolver.workoutCategoryKey(candidate)
        val exists = pinnedItems.any { QuickShortcutsResolver.workoutCategoryKey(it) == categoryKey }
        pinnedItems = if (exists) {
            pinnedItems.filterNot { QuickShortcutsResolver.workoutCategoryKey(it) == categoryKey }
        } else if (pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS) {
            pinnedItems + adjustedCandidate(candidate).copy(isPinned = true)
        } else {
            pinnedItems
        }
    }

    fun removePinnedItem(item: QuickWorkoutShortcut) {
        val normTitle = QuickShortcutsResolver.normalizeKey(item.title)
        pinnedItems = pinnedItems.filterNot {
            it.id == item.id || QuickShortcutsResolver.normalizeKey(it.title) == normTitle
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        scrimColor = Color.Black.copy(alpha = 0.65f),
        containerColor = if (isDark) HealthColors.SurfaceContainerHigh else MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier
            .fillMaxWidth()
            .clearFocusOnTap()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str("Hızlı Sporları Özelleştir", "Customize Quick Workouts"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = str(
                            "Seçtiklerin hem burada hem ana ekran widget'ında (2×3) tek tıkla görünür.",
                            "Your selections appear both here and in your Home Screen widget (2×3)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = str("Kapat", "Close"))
                }
            }

            // Mode selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val modes = listOf(
                    QuickShortcutMode.FREQUENT to str("Sık Yapılan", "Frequent"),
                    QuickShortcutMode.RECENT to str("Son Yapılan", "Recent"),
                    QuickShortcutMode.CUSTOM to str("Özel Seçim", "Custom Only")
                )
                modes.forEach { (itemMode, label) ->
                    val selected = mode == itemMode
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = if (selected) accentOrange else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { mode = itemMode }
                            .bounceClick()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pinned count & add custom button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strFmt(
                            "Sabitlenen Favoriler ({0}/6)",
                            "Pinned Favorites ({0}/6)",
                            pinnedItems.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentOrange.copy(alpha = 0.15f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showAddForm = !showAddForm }
                            .bounceClick()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = null,
                                tint = accentOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = str("Yeni Ekle", "Add New"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentOrange
                            )
                        }
                    }
                }

                // Inline custom shortcut creator with SportIcons vector selector
                AnimatedVisibility(visible = showAddForm) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, accentOrange.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = {
                                    newTitle = it
                                    if (it.isNotBlank()) {
                                        val detected = SportType.fromRawText(it)
                                        if (detected != SportType.OTHER) newSport = detected
                                    }
                                },
                                label = { Text(str("Spor Adı (Örn: 35 dk Yüzme)", "Workout Name (e.g. 35 min Swim)")) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newDuration,
                                    onValueChange = { newDuration = it.filter(Char::isDigit).take(3) },
                                    label = { Text(str("Süre (dk)", "Duration (m)")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = newCalories,
                                    onValueChange = { newCalories = it.filter(Char::isDigit).take(4) },
                                    label = { Text(str("Kalori (kcal)", "Calories")) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SportIcons.SELECTABLE_SPORTS.forEach { sport ->
                                    val selected = newSport == sport
                                    val sportAccent = sport.accentColor()
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) sportAccent.copy(alpha = 0.24f) else sportAccent.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) sportAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        ),
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .clickable { newSport = sport }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = sport.iconVector(),
                                                contentDescription = sport.localizedTitle(lang),
                                                tint = if (selected) sportAccent else sportAccent.copy(alpha = 0.8f),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    val title = newTitle.trim()
                                    val dur = newDuration.toIntOrNull()?.coerceIn(1, 300) ?: 30
                                    val kcal = newCalories.toIntOrNull()?.coerceIn(10, 3000) ?: 200
                                    if (title.isNotBlank() && pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS) {
                                        val norm = QuickShortcutsResolver.normalizeKey(title)
                                        val filtered = pinnedItems.filterNot {
                                            QuickShortcutsResolver.normalizeKey(it.title) == norm
                                        }
                                        pinnedItems = filtered + QuickWorkoutShortcut(
                                            id = "custom_w_${title.hashCode()}",
                                            title = title,
                                            durationMinutes = dur,
                                            caloriesBurned = kcal,
                                            emoji = newSport.emoji,
                                            isPinned = true,
                                            sportType = newSport.name
                                        )
                                        newTitle = ""
                                        showAddForm = false
                                    }
                                },
                                enabled = newTitle.isNotBlank() && pinnedItems.size < QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentOrange),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(str("Favorilere Ekle", "Add to Favorites"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Pinned list preview chips with vector sport icons
                if (pinnedItems.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pinnedItems.forEach { pinned ->
                            val sport = pinned.resolvedSportType()
                            val sportAccent = sport.accentColor()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = sportAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, sportAccent.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(sportAccent.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = sport.iconVector(),
                                            contentDescription = null,
                                            tint = sportAccent,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = pinned.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = str("Kaldır", "Remove"),
                                        tint = sportAccent,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .clickable { removePinnedItem(pinned) }
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = str("Spor Kategorileri", "Sport Categories"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = str(
                            "Süreyi ±5 dk ayarlayıp tek dokunuşla favorilere ekleyebilirsin.",
                            "Adjust duration in ±5 min steps and tap to pin favorites."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val minUnit = str("dk", "min")
                candidates.forEach { candidate ->
                    val categoryKey = QuickShortcutsResolver.workoutCategoryKey(candidate)
                    val adjusted = adjustedCandidate(candidate)
                    val sport = adjusted.resolvedSportType()
                    val sportAccent = sport.accentColor()
                    val isPinned = pinnedItems.any { QuickShortcutsResolver.workoutCategoryKey(it) == categoryKey }
                    val categoryLabel = if (sport != SportType.OTHER) {
                        sport.localizedTitle(lang)
                    } else {
                        QuickShortcutsResolver.stripDurationFromTitle(adjusted.title)
                    }
                    val canDecrease = adjusted.durationMinutes > QuickShortcutsResolver.MIN_WORKOUT_DURATION_MINUTES
                    val canIncrease = adjusted.durationMinutes < QuickShortcutsResolver.MAX_WORKOUT_DURATION_MINUTES

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isPinned) sportAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isPinned) sportAccent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { toggleCategoryPin(candidate) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(sportAccent.copy(alpha = if (isPinned) 0.24f else 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sport.iconVector(),
                                    contentDescription = categoryLabel,
                                    tint = sportAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = categoryLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "-${adjusted.caloriesBurned} kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = sportAccent
                                )
                            }

                            // Inline ±5 min duration stepper
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isDark) {
                                    HealthColors.SurfaceDark.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                },
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isPinned) sportAccent.copy(alpha = 0.38f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 28.dp, height = 28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (canDecrease) sportAccent.copy(alpha = 0.14f) else Color.Transparent
                                            )
                                            .clickable(enabled = canDecrease) {
                                                updateCandidateDuration(candidate, -1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "-5",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (canDecrease) sportAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                    }

                                    Text(
                                        text = "${adjusted.durationMinutes} $minUnit",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .widthIn(min = 46.dp)
                                            .padding(horizontal = 4.dp)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(width = 28.dp, height = 28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (canIncrease) sportAccent.copy(alpha = 0.14f) else Color.Transparent
                                            )
                                            .clickable(enabled = canIncrease) {
                                                updateCandidateDuration(candidate, +1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+5",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (canIncrease) sportAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                        )
                                    }
                                }
                            }

                            Icon(
                                imageVector = if (isPinned) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (isPinned) str("Favoriden Çıkar", "Unpin") else str("Favorilere Ekle", "Pin"),
                                tint = if (isPinned) sportAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        currentConfig.copy(
                            mode = mode,
                            pinnedItems = pinnedItems.take(QuickShortcutsResolver.MAX_WIDGET_SHORTCUTS)
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentOrange, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = str("Kaydet ve Widget'a Yansıt", "Save & Sync to Widget"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
