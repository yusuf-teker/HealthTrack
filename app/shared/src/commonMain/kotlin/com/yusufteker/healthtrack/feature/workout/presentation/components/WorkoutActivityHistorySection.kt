@file:OptIn(ExperimentalLayoutApi::class)

package com.yusufteker.healthtrack.feature.workout.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.sync.SportBreakdownItem
import com.yusufteker.healthtrack.core.sync.WorkoutActivityAnalytics
import com.yusufteker.healthtrack.core.sync.WorkoutActivityRange
import com.yusufteker.healthtrack.core.sync.WorkoutActivitySummary
import com.yusufteker.healthtrack.core.sync.WorkoutChartBucket
import com.yusufteker.healthtrack.core.sync.WorkoutChartMetric
import com.yusufteker.healthtrack.core.utils.formatDayMonthYear
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.feature.workout.presentation.LuxuryWorkoutItem
import com.yusufteker.healthtrack.feature.workout.presentation.WorkoutIntent
import com.yusufteker.healthtrack.feature.workout.presentation.WorkoutState
import com.yusufteker.healthtrack.theme.HealthColors
import com.yusufteker.healthtrack.theme.LocalIsDarkTheme
import com.yusufteker.healthtrack.theme.appLang
import com.yusufteker.healthtrack.theme.str
import com.yusufteker.healthtrack.ui.components.GlassCard
import com.yusufteker.healthtrack.ui.components.SportIcons
import com.yusufteker.healthtrack.ui.components.accentColor
import com.yusufteker.healthtrack.ui.components.bounceClick
import kotlin.math.roundToInt

private const val INITIAL_HISTORY_PAGE_SIZE = 8
private const val HISTORY_PAGE_INCREMENT = 8

@Composable
fun WorkoutActivityHistorySection(
    state: WorkoutState,
    todayIso: String,
    isSelectedToday: Boolean,
    onIntent: (WorkoutIntent) -> Unit,
    onDeleteWorkout: (WorkoutLog) -> Unit,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = appLang()
    val summary = remember(
        state.allWorkouts,
        state.activityRange,
        state.selectedDate,
        todayIso,
        state.activityPeriodOffset,
        state.activityMetric,
        state.activitySportFilter,
        lang
    ) {
        WorkoutActivityAnalytics.buildSummary(
            allWorkouts = state.allWorkouts,
            range = state.activityRange,
            selectedDateIso = state.selectedDate,
            todayIso = todayIso,
            periodOffset = state.activityPeriodOffset,
            metric = state.activityMetric,
            sportFilter = state.activitySportFilter,
            language = lang
        )
    }

    var selectedBucketKey by remember(
        state.activityRange,
        state.activityPeriodOffset,
        state.selectedDate,
        state.activitySportFilter
    ) { mutableStateOf<String?>(null) }

    var visibleHistoryLimit by remember(
        state.activityRange,
        state.activityPeriodOffset,
        state.activitySportFilter,
        selectedBucketKey
    ) { mutableIntStateOf(INITIAL_HISTORY_PAGE_SIZE) }

    val selectedBucket = remember(summary.buckets, selectedBucketKey) {
        selectedBucketKey?.let { key -> summary.buckets.firstOrNull { it.key == key } }
    }

    val isDailyMode = state.activityRange == WorkoutActivityRange.DAY
    val sectionTitle = when (state.activityRange) {
        WorkoutActivityRange.DAY -> if (isSelectedToday) {
            str("Bugünkü Aktiviteler", "Today's Activities")
        } else {
            str(
                "${formatDisplayDateTr(state.selectedDate, lang)} Aktiviteleri",
                "${formatDisplayDateTr(state.selectedDate, lang)} Activities"
            )
        }
        WorkoutActivityRange.WEEK -> str("Haftalık Aktiviteler", "Weekly Activities")
        WorkoutActivityRange.MONTH -> str("Aylık Aktiviteler", "Monthly Activities")
        WorkoutActivityRange.YEAR -> str("Yıllık Aktiviteler", "Yearly Activities")
        WorkoutActivityRange.ALL -> str("Tüm Aktiviteler", "All Activities")
    }

    val displayedSessionCount = if (isDailyMode) {
        state.workouts.size
    } else {
        selectedBucket?.sessionCount ?: summary.totalSessions
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ── Section Header + Session Count Badge ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (displayedSessionCount > 0) {
                Surface(
                    color = HealthColors.Primary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = str("$displayedSessionCount seans", "$displayedSessionCount sessions"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthColors.Primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // ── 5-Option Range Segmented Bar ──
        WorkoutRangeSegmentedBar(
            selectedRange = state.activityRange,
            onRangeSelected = { range ->
                onIntent(WorkoutIntent.OnActivityRangeChanged(range))
            }
        )

        // ── Interactive Analytics Chart Card (for WEEK / MONTH / YEAR / ALL) ──
        AnimatedVisibility(
            visible = !isDailyMode,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            WorkoutAnalyticsChartCard(
                summary = summary,
                metric = state.activityMetric,
                sportFilter = state.activitySportFilter,
                selectedBucket = selectedBucket,
                onMetricSelected = { onIntent(WorkoutIntent.OnActivityMetricChanged(it)) },
                onShiftPeriod = { delta -> onIntent(WorkoutIntent.OnActivityPeriodShifted(delta)) },
                onBucketSelected = { bucket ->
                    selectedBucketKey = if (selectedBucketKey == bucket.key) null else bucket.key
                },
                onClearBucketSelection = { selectedBucketKey = null },
                onSportFilterToggled = { sport ->
                    onIntent(WorkoutIntent.OnActivitySportFilterToggled(sport))
                }
            )
        }

        // ── Activities List ──
        if (isDailyMode) {
            if (state.workouts.isEmpty()) {
                EmptyWorkoutHistoryCard(
                    message = if (isSelectedToday) {
                        str("Bugün için henüz egzersiz kaydedilmedi.", "No workouts logged for today yet.")
                    } else {
                        str(
                            "${formatDisplayDateTr(state.selectedDate, lang)} için egzersiz kaydı yok.",
                            "No workouts logged for ${formatDisplayDateTr(state.selectedDate, lang)}."
                        )
                    }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.workouts.forEach { w ->
                        LuxuryWorkoutItem(
                            workout = w,
                            onDelete = { onDeleteWorkout(w) }
                        )
                    }
                }
            }
        } else {
            val feedWorkouts = selectedBucket?.workouts ?: summary.filteredWorkouts
            if (feedWorkouts.isEmpty()) {
                val emptyMsg = when {
                    selectedBucket != null -> str(
                        "${selectedBucket.detailLabel} için kayıtlı egzersiz bulunamadı.",
                        "No workouts recorded for ${selectedBucket.detailLabel}."
                    )
                    state.activitySportFilter != null -> str(
                        "${state.activitySportFilter.localizedTitle(lang)} için bu dönemde kayıt yok.",
                        "No ${state.activitySportFilter.localizedTitle(lang)} workouts in this period."
                    )
                    else -> str(
                        "Bu dönem için henüz egzersiz kaydı yok.",
                        "No workouts recorded for this period yet."
                    )
                }
                EmptyWorkoutHistoryCard(message = emptyMsg)
            } else {
                val visibleItems = feedWorkouts.take(visibleHistoryLimit)
                val groupedByDate = remember(visibleItems) {
                    visibleItems.groupBy { it.date }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    groupedByDate.forEach { (dateIso, dayWorkouts) ->
                        val dayCalories = dayWorkouts.sumOf { it.caloriesBurned.coerceAtLeast(0) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectDate(dateIso) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = HealthColors.Primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (dateIso == todayIso) {
                                        str("Bugün • ${formatDayMonthYear(dateIso, lang)}", "Today • ${formatDayMonthYear(dateIso, lang)}")
                                    } else {
                                        formatDayMonthYear(dateIso, lang)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "$dayCalories kcal",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        dayWorkouts.forEach { w ->
                            LuxuryWorkoutItem(
                                workout = w,
                                onDelete = { onDeleteWorkout(w) }
                            )
                        }
                    }

                    val remaining = feedWorkouts.size - visibleItems.size
                    if (remaining > 0) {
                        TextButton(
                            onClick = { visibleHistoryLimit += HISTORY_PAGE_INCREMENT },
                            modifier = Modifier
                                .fillMaxWidth()
                                .bounceClick()
                        ) {
                            Text(
                                text = str(
                                    "Daha fazla göster (+$remaining)",
                                    "Show more (+$remaining)"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = HealthColors.Primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutRangeSegmentedBar(
    selectedRange: WorkoutActivityRange,
    onRangeSelected: (WorkoutActivityRange) -> Unit
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) {
            HealthColors.SurfaceContainerHigh.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            WorkoutActivityRange.entries.forEach { range ->
                val isSelected = range == selectedRange
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = if (isSelected) HealthColors.Primary.copy(alpha = 0.18f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, HealthColors.Primary.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable { onRangeSelected(range) }
                        .bounceClick()
                ) {
                    Text(
                        text = range.localizedTitle(lang),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = if (isSelected) HealthColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutAnalyticsChartCard(
    summary: WorkoutActivitySummary,
    metric: WorkoutChartMetric,
    sportFilter: SportType?,
    selectedBucket: WorkoutChartBucket?,
    onMetricSelected: (WorkoutChartMetric) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onBucketSelected: (WorkoutChartBucket) -> Unit,
    onClearBucketSelection: () -> Unit,
    onSportFilterToggled: (SportType) -> Unit
) {
    val lang = appLang()
    val isDark = LocalIsDarkTheme.current
    val accentColor = metricAccentColor(metric)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Period Navigator Row ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (summary.range != WorkoutActivityRange.ALL) {
                    IconButton(
                        onClick = { onShiftPeriod(-1) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = str("Önceki dönem", "Previous period"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = summary.periodLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (sportFilter != null) {
                        Text(
                            text = "${sportFilter.emoji} ${sportFilter.localizedTitle(lang)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = sportFilter.accentColor()
                        )
                    }
                }

                if (summary.range != WorkoutActivityRange.ALL) {
                    IconButton(
                        onClick = { if (summary.canGoForward) onShiftPeriod(1) },
                        enabled = summary.canGoForward,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = if (summary.canGoForward) 0.45f else 0.18f
                                )
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = str("Sonraki dönem", "Next period"),
                            tint = if (summary.canGoForward) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(32.dp))
                }
            }

            // ── Metric Selector Pills ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkoutChartMetric.entries.forEach { m ->
                    val selected = m == metric
                    val mColor = metricAccentColor(m)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) mColor.copy(alpha = 0.16f) else Color.Transparent,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) mColor.copy(alpha = 0.48f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onMetricSelected(m) }
                            .bounceClick()
                    ) {
                        Text(
                            text = m.localizedTitle(lang),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) mColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
                        )
                    }
                }
            }

            // ── 3-Column KPI Strip ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isDark) HealthColors.SurfaceContainerHigh.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                    )
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                KpiMiniCell(
                    label = str("Yakılan", "Burned"),
                    value = "${summary.totalCaloriesBurned} kcal",
                    valueColor = HealthColors.Primary,
                    modifier = Modifier.weight(1f)
                )
                KpiMiniCell(
                    label = str("Toplam Süre", "Duration"),
                    value = formatDurationCompact(summary.totalDurationMinutes, lang),
                    valueColor = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
                KpiMiniCell(
                    label = str("Aktiflik", "Activity"),
                    value = str(
                        "${summary.totalSessions} seans • ${summary.activeDaysCount} gün",
                        "${summary.totalSessions}x • ${summary.activeDaysCount}d"
                    ),
                    valueColor = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )
            }

            // ── Interactive Bar Chart ──
            if (summary.buckets.isNotEmpty()) {
                WorkoutInteractiveBarChart(
                    buckets = summary.buckets,
                    metric = metric,
                    accentColor = accentColor,
                    selectedBucketKey = selectedBucket?.key,
                    onBucketTap = onBucketSelected
                )
            }

            // ── Selected Bucket Inspection Pill ──
            AnimatedVisibility(
                visible = selectedBucket != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                selectedBucket?.let { bucket ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bucket.detailLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor
                                )
                                Text(
                                    text = str(
                                        "${bucket.caloriesBurned} kcal • ${bucket.durationMinutes} dk • ${bucket.sessionCount} seans",
                                        "${bucket.caloriesBurned} kcal • ${bucket.durationMinutes} min • ${bucket.sessionCount} sessions"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onClearBucketSelection,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = str("Seçimi temizle", "Clear selection"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Sport Type Breakdown ──
            if (summary.sportBreakdown.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                SportBreakdownSection(
                    items = summary.sportBreakdown,
                    selectedSport = sportFilter,
                    onToggleSport = onSportFilterToggled
                )
            }
        }
    }
}

@Composable
private fun WorkoutInteractiveBarChart(
    buckets: List<WorkoutChartBucket>,
    metric: WorkoutChartMetric,
    accentColor: Color,
    selectedBucketKey: String?,
    onBucketTap: (WorkoutChartBucket) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val values = buckets.map { it.valueFor(metric).toFloat() }
    val rawMax = values.maxOrNull() ?: 0f
    val maxVal = if (rawMax <= 0f) 1f else rawMax * 1.15f
    val nonZeroValues = values.filter { it > 0f }
    val avgValue = if (nonZeroValues.isNotEmpty()) nonZeroValues.average().toFloat() else 0f

    val animatedFractions = values.map { v ->
        val target = (v / maxVal).coerceIn(0f, 1f)
        val animated by animateFloatAsState(
            targetValue = target,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
        animated
    }

    val gridLineColor = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top scale hint
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val maxLabel = if (rawMax > 0f) formatMetricValue(rawMax.roundToInt(), metric) else "0"
            Text(
                text = str("Zirve: $maxLabel", "Peak: $maxLabel"),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
            )
            if (avgValue > 0f) {
                Text(
                    text = str(
                        "Ort: ${formatMetricValue(avgValue.roundToInt(), metric)}",
                        "Avg: ${formatMetricValue(avgValue.roundToInt(), metric)}"
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = accentColor.copy(alpha = 0.9f),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .pointerInput(buckets) {
                    detectTapGestures { tapOffset ->
                        if (buckets.isEmpty()) return@detectTapGestures
                        val slotWidth = size.width.toFloat() / buckets.size
                        val index = (tapOffset.x / slotWidth).toInt().coerceIn(0, buckets.lastIndex)
                        onBucketTap(buckets[index])
                    }
                }
        ) {
            val chartHeight = size.height - 10.dp.toPx()
            val topPadding = 6.dp.toPx()
            val usableHeight = (chartHeight - topPadding).coerceAtLeast(1f)

            // Subtle horizontal grid lines (3 lines)
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                val y = topPadding + usableHeight * (1f - fraction)
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Average dashed line
            if (avgValue > 0f) {
                val avgY = topPadding + usableHeight * (1f - (avgValue / maxVal).coerceIn(0f, 1f))
                drawLine(
                    color = accentColor.copy(alpha = 0.45f),
                    start = Offset(0f, avgY),
                    end = Offset(size.width, avgY),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            val count = buckets.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * if (count >= 10) 0.56f else 0.48f)
                .coerceIn(8.dp.toPx(), 28.dp.toPx())
            val cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            buckets.forEachIndexed { idx, bucket ->
                val fraction = animatedFractions[idx]
                val barLeft = idx * slotWidth + (slotWidth - barWidth) / 2f
                val isSelected = selectedBucketKey == bucket.key
                val isDimmed = selectedBucketKey != null && !isSelected

                // Subtle background track
                drawRoundRect(
                    color = gridLineColor.copy(alpha = 0.5f),
                    topLeft = Offset(barLeft, topPadding),
                    size = Size(barWidth, usableHeight),
                    cornerRadius = cornerRadius
                )

                if (fraction > 0f) {
                    val barHeight = (usableHeight * fraction).coerceAtLeast(4.dp.toPx())
                    val barTop = topPadding + (usableHeight - barHeight)
                    val topColor = when {
                        isSelected -> accentColor
                        isDimmed -> accentColor.copy(alpha = 0.35f)
                        else -> accentColor
                    }
                    val bottomColor = when {
                        isSelected -> accentColor.copy(alpha = 0.65f)
                        isDimmed -> accentColor.copy(alpha = 0.16f)
                        else -> accentColor.copy(alpha = 0.42f)
                    }
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(topColor, bottomColor),
                            startY = barTop,
                            endY = barTop + barHeight
                        ),
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = cornerRadius
                    )
                }

                // Current bucket indicator dot at bottom
                if (bucket.isCurrentBucket) {
                    drawCircle(
                        color = accentColor,
                        radius = 2.6.dp.toPx(),
                        center = Offset(barLeft + barWidth / 2f, size.height - 3.dp.toPx())
                    )
                }
            }
        }

        // X-axis labels aligned under bars
        val labelFontSize = if (buckets.size >= 10) 9.sp else 10.sp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            buckets.forEach { bucket ->
                val isSelected = selectedBucketKey == bucket.key
                Text(
                    text = bucket.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = labelFontSize,
                        fontWeight = if (isSelected || bucket.isCurrentBucket) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = when {
                        isSelected -> accentColor
                        bucket.isCurrentBucket -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SportBreakdownSection(
    items: List<SportBreakdownItem>,
    selectedSport: SportType?,
    onToggleSport: (SportType) -> Unit
) {
    val lang = appLang()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = str("Spor Dağılımı", "Sport Breakdown"),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Stacked proportional horizontal bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items.forEach { item ->
                val weight = item.shareFraction.coerceAtLeast(0.04f)
                val isDimmed = selectedSport != null && selectedSport != item.sport
                Box(
                    modifier = Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            item.sport.accentColor().copy(alpha = if (isDimmed) 0.25f else 0.92f)
                        )
                )
            }
        }

        // Tappable sport chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                val isSelected = selectedSport == item.sport
                val chipColor = item.sport.accentColor()
                val pct = (item.shareFraction * 100f).roundToInt()
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) chipColor.copy(alpha = 0.20f) else chipColor.copy(alpha = 0.10f),
                    border = BorderStroke(
                        width = if (isSelected) 1.25.dp else 1.dp,
                        color = if (isSelected) chipColor else chipColor.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onToggleSport(item.sport) }
                        .bounceClick()
                ) {
                    Text(
                        text = "${item.sport.emoji} ${item.sport.localizedTitle(lang)} %$pct",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) chipColor else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiMiniCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyWorkoutHistoryCard(message: String) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = SportIcons.FitnessDumbbellIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun metricAccentColor(metric: WorkoutChartMetric): Color = when (metric) {
    WorkoutChartMetric.CALORIES -> HealthColors.Primary
    WorkoutChartMetric.DURATION -> Color(0xFFF59E0B)
    WorkoutChartMetric.SESSIONS -> Color(0xFF8B5CF6)
}

@Composable
private fun formatMetricValue(value: Int, metric: WorkoutChartMetric): String = when (metric) {
    WorkoutChartMetric.CALORIES -> "$value kcal"
    WorkoutChartMetric.DURATION -> str("$value dk", "$value min")
    WorkoutChartMetric.SESSIONS -> str("$value seans", "$value")
}

private fun formatDurationCompact(
    minutes: Int,
    language: com.yusufteker.healthtrack.core.i18n.AppLanguage
): String {
    if (minutes < 60) {
        return if (language == com.yusufteker.healthtrack.core.i18n.AppLanguage.TR) "$minutes dk" else "$minutes min"
    }
    val hours = minutes / 60
    val rem = minutes % 60
    return if (language == com.yusufteker.healthtrack.core.i18n.AppLanguage.TR) {
        if (rem == 0) "$hours sa" else "$hours sa $rem dk"
    } else {
        if (rem == 0) "${hours}h" else "${hours}h ${rem}m"
    }
}
