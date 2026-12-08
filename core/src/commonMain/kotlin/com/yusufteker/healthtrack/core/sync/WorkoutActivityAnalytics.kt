package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.utils.formatDayMonthYear
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.formatMonthYearHeader
import com.yusufteker.healthtrack.core.utils.formatWeekRangeTr
import com.yusufteker.healthtrack.core.utils.getLocalizedMonthNamesShort
import com.yusufteker.healthtrack.core.utils.getLocalizedWeekdayHeaders
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.getWeekBoundsIso
import com.yusufteker.healthtrack.core.utils.parseYearMonth
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import com.yusufteker.healthtrack.core.utils.shiftYearMonth
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

enum class WorkoutActivityRange {
    DAY,
    WEEK,
    MONTH,
    YEAR,
    ALL;

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String = when (this) {
        DAY -> trEn("Bugün", "Today", language)
        WEEK -> trEn("Hafta", "Week", language)
        MONTH -> trEn("Ay", "Month", language)
        YEAR -> trEn("Yıl", "Year", language)
        ALL -> trEn("Tümü", "All", language)
    }
}

enum class WorkoutChartMetric {
    CALORIES,
    DURATION,
    SESSIONS;

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String = when (this) {
        CALORIES -> trEn("Kalori", "Calories", language)
        DURATION -> trEn("Süre", "Duration", language)
        SESSIONS -> trEn("Seans", "Sessions", language)
    }
}

data class WorkoutChartBucket(
    val key: String,
    val label: String,
    val detailLabel: String,
    val caloriesBurned: Int,
    val durationMinutes: Int,
    val sessionCount: Int,
    val workouts: List<WorkoutLog>,
    val isCurrentBucket: Boolean = false
) {
    fun valueFor(metric: WorkoutChartMetric): Int = when (metric) {
        WorkoutChartMetric.CALORIES -> caloriesBurned
        WorkoutChartMetric.DURATION -> durationMinutes
        WorkoutChartMetric.SESSIONS -> sessionCount
    }
}

data class SportBreakdownItem(
    val sport: SportType,
    val caloriesBurned: Int,
    val durationMinutes: Int,
    val sessionCount: Int,
    val shareFraction: Float
)

data class WorkoutActivitySummary(
    val range: WorkoutActivityRange,
    val periodLabel: String,
    val canGoForward: Boolean,
    val totalCaloriesBurned: Int,
    val totalDurationMinutes: Int,
    val totalSessions: Int,
    val activeDaysCount: Int,
    val averageCaloriesPerSession: Int,
    val buckets: List<WorkoutChartBucket>,
    val sportBreakdown: List<SportBreakdownItem>,
    val filteredWorkouts: List<WorkoutLog>
)

object WorkoutActivityAnalytics {

    fun buildSummary(
        allWorkouts: List<WorkoutLog>,
        range: WorkoutActivityRange,
        selectedDateIso: String,
        todayIso: String = getTodayIso(),
        periodOffset: Int = 0,
        metric: WorkoutChartMetric = WorkoutChartMetric.CALORIES,
        sportFilter: SportType? = null,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): WorkoutActivitySummary {
        val validWorkouts = allWorkouts.filter { !it.isDeleted && !it.isDailySteps }
        val safeOffset = periodOffset.coerceAtMost(0)
        val canGoForward = safeOffset < 0

        val periodData = when (range) {
            WorkoutActivityRange.DAY -> buildDayPeriod(validWorkouts, selectedDateIso, todayIso, language)
            WorkoutActivityRange.WEEK -> buildWeekPeriod(validWorkouts, selectedDateIso, todayIso, safeOffset, language)
            WorkoutActivityRange.MONTH -> buildMonthPeriod(validWorkouts, selectedDateIso, todayIso, safeOffset, language)
            WorkoutActivityRange.YEAR -> buildYearPeriod(validWorkouts, selectedDateIso, todayIso, safeOffset, language)
            WorkoutActivityRange.ALL -> buildAllPeriod(validWorkouts, todayIso, language)
        }

        val periodWorkouts = periodData.workouts
        val sportBreakdown = computeSportBreakdown(periodWorkouts, metric)

        val filteredBuckets = periodData.buckets.map { bucket ->
            val matching = if (sportFilter == null) {
                bucket.workouts
            } else {
                bucket.workouts.filter { SportType.fromRawText(it.rawText) == sportFilter }
            }
            val sortedMatching = sortWorkoutsDesc(matching)
            bucket.copy(
                caloriesBurned = sortedMatching.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                durationMinutes = sortedMatching.sumOf { it.durationMinutes.coerceAtLeast(0) },
                sessionCount = sortedMatching.size,
                workouts = sortedMatching
            )
        }

        val filteredWorkouts = sortWorkoutsDesc(
            if (sportFilter == null) {
                periodWorkouts
            } else {
                periodWorkouts.filter { SportType.fromRawText(it.rawText) == sportFilter }
            }
        )

        val totalCalories = filteredWorkouts.sumOf { it.caloriesBurned.coerceAtLeast(0) }
        val totalDuration = filteredWorkouts.sumOf { it.durationMinutes.coerceAtLeast(0) }
        val totalSessions = filteredWorkouts.size
        val activeDaysCount = filteredWorkouts.map { it.date }.distinct().size
        val avgCalories = if (totalSessions > 0) totalCalories / totalSessions else 0

        return WorkoutActivitySummary(
            range = range,
            periodLabel = periodData.periodLabel,
            canGoForward = if (range == WorkoutActivityRange.DAY || range == WorkoutActivityRange.ALL) false else canGoForward,
            totalCaloriesBurned = totalCalories,
            totalDurationMinutes = totalDuration,
            totalSessions = totalSessions,
            activeDaysCount = activeDaysCount,
            averageCaloriesPerSession = avgCalories,
            buckets = filteredBuckets,
            sportBreakdown = sportBreakdown,
            filteredWorkouts = filteredWorkouts
        )
    }

    private data class PeriodRawData(
        val periodLabel: String,
        val workouts: List<WorkoutLog>,
        val buckets: List<WorkoutChartBucket>
    )

    private fun buildDayPeriod(
        validWorkouts: List<WorkoutLog>,
        selectedDateIso: String,
        todayIso: String,
        language: AppLanguage
    ): PeriodRawData {
        val dayWorkouts = validWorkouts.filter { it.date == selectedDateIso }
        return PeriodRawData(
            periodLabel = formatDisplayDateTr(selectedDateIso, language),
            workouts = dayWorkouts,
            buckets = if (dayWorkouts.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    WorkoutChartBucket(
                        key = selectedDateIso,
                        label = formatDayMonthYear(selectedDateIso, language),
                        detailLabel = formatDisplayDateTr(selectedDateIso, language),
                        caloriesBurned = dayWorkouts.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                        durationMinutes = dayWorkouts.sumOf { it.durationMinutes.coerceAtLeast(0) },
                        sessionCount = dayWorkouts.size,
                        workouts = dayWorkouts,
                        isCurrentBucket = selectedDateIso == todayIso
                    )
                )
            }
        )
    }

    private fun buildWeekPeriod(
        validWorkouts: List<WorkoutLog>,
        selectedDateIso: String,
        todayIso: String,
        periodOffset: Int,
        language: AppLanguage
    ): PeriodRawData {
        val baseMondayIso = getWeekBoundsIso(selectedDateIso).first
        val mondayIso = shiftDateIso(baseMondayIso, periodOffset * 7)
        val sundayIso = shiftDateIso(mondayIso, 6)
        val weekdayHeaders = getLocalizedWeekdayHeaders(language)
        val byDate = validWorkouts.filter { it.date in mondayIso..sundayIso }.groupBy { it.date }

        val buckets = (0..6).map { dayIdx ->
            val dateIso = shiftDateIso(mondayIso, dayIdx)
            val list = byDate[dateIso].orEmpty()
            WorkoutChartBucket(
                key = dateIso,
                label = weekdayHeaders.getOrElse(dayIdx) { "" },
                detailLabel = formatDayMonthYear(dateIso, language),
                caloriesBurned = list.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                durationMinutes = list.sumOf { it.durationMinutes.coerceAtLeast(0) },
                sessionCount = list.size,
                workouts = list,
                isCurrentBucket = dateIso == todayIso
            )
        }

        return PeriodRawData(
            periodLabel = formatWeekRangeTr(mondayIso, sundayIso, language),
            workouts = buckets.flatMap { it.workouts },
            buckets = buckets
        )
    }

    private fun buildMonthPeriod(
        validWorkouts: List<WorkoutLog>,
        selectedDateIso: String,
        todayIso: String,
        periodOffset: Int,
        language: AppLanguage
    ): PeriodRawData {
        val (baseYear, baseMonth) = parseYearMonth(selectedDateIso)
        val (year, month) = shiftYearMonth(baseYear, baseMonth, periodOffset)
        val firstOfMonth = LocalDate(year, month, 1)
        val nextMonthFirst = firstOfMonth.plus(1, DateTimeUnit.MONTH)
        val daysInMonth = (nextMonthFirst.toEpochDays() - firstOfMonth.toEpochDays()).toInt()
        val monthShort = getLocalizedMonthNamesShort(language).getOrElse(month - 1) { "" }

        val ranges = buildList {
            add(1..7)
            add(8..14)
            add(15..21)
            add(22..28)
            if (daysInMonth > 28) add(29..daysInMonth)
        }

        val monthPrefix = "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}"
        val monthWorkouts = validWorkouts.filter { it.date.startsWith(monthPrefix) }
        val todayParsed = runCatching { LocalDate.parse(todayIso.trim()) }.getOrNull()

        val buckets = ranges.map { dayRange ->
            val startIso = "$monthPrefix-${dayRange.first.toString().padStart(2, '0')}"
            val endIso = "$monthPrefix-${dayRange.last.toString().padStart(2, '0')}"
            val list = monthWorkouts.filter { it.date in startIso..endIso }
            val isCurrent = todayParsed != null &&
                todayParsed.year == year &&
                (todayParsed.month.ordinal + 1) == month &&
                todayParsed.day in dayRange

            val startPadded = dayRange.first.toString().padStart(2, '0')
            val endPadded = dayRange.last.toString().padStart(2, '0')
            WorkoutChartBucket(
                key = "$monthPrefix:${dayRange.first}-${dayRange.last}",
                label = "${dayRange.first}-${dayRange.last}",
                detailLabel = "$startPadded - $endPadded $monthShort",
                caloriesBurned = list.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                durationMinutes = list.sumOf { it.durationMinutes.coerceAtLeast(0) },
                sessionCount = list.size,
                workouts = list,
                isCurrentBucket = isCurrent
            )
        }

        return PeriodRawData(
            periodLabel = formatMonthYearHeader(firstOfMonth.toString(), language),
            workouts = monthWorkouts,
            buckets = buckets
        )
    }

    private fun buildYearPeriod(
        validWorkouts: List<WorkoutLog>,
        selectedDateIso: String,
        todayIso: String,
        periodOffset: Int,
        language: AppLanguage
    ): PeriodRawData {
        val baseYear = parseYearMonth(selectedDateIso).first
        val year = (baseYear + periodOffset).coerceAtLeast(1970)
        val yearPrefix = year.toString().padStart(4, '0')
        val yearWorkouts = validWorkouts.filter { it.date.startsWith("$yearPrefix-") }
        val shortMonths = getLocalizedMonthNamesShort(language)
        val (todayYear, todayMonth) = parseYearMonth(todayIso)

        val buckets = (1..12).map { month ->
            val monthPrefix = "$yearPrefix-${month.toString().padStart(2, '0')}"
            val list = yearWorkouts.filter { it.date.startsWith(monthPrefix) }
            val monthName = shortMonths.getOrElse(month - 1) { "" }
            WorkoutChartBucket(
                key = monthPrefix,
                label = monthName,
                detailLabel = "$monthName $year",
                caloriesBurned = list.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                durationMinutes = list.sumOf { it.durationMinutes.coerceAtLeast(0) },
                sessionCount = list.size,
                workouts = list,
                isCurrentBucket = year == todayYear && month == todayMonth
            )
        }

        return PeriodRawData(
            periodLabel = year.toString(),
            workouts = yearWorkouts,
            buckets = buckets
        )
    }

    private fun buildAllPeriod(
        validWorkouts: List<WorkoutLog>,
        todayIso: String,
        language: AppLanguage
    ): PeriodRawData {
        val periodLabel = trEn("Tüm Zamanlar", "All Time", language)
        if (validWorkouts.isEmpty()) {
            val (todayYear, todayMonth) = parseYearMonth(todayIso)
            val shortMonths = getLocalizedMonthNamesShort(language)
            val emptyBuckets = (-5..0).map { delta ->
                val (y, m) = shiftYearMonth(todayYear, todayMonth, delta)
                val monthName = shortMonths.getOrElse(m - 1) { "" }
                val key = "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}"
                WorkoutChartBucket(
                    key = key,
                    label = "$monthName ${(y % 100).toString().padStart(2, '0')}",
                    detailLabel = "$monthName $y",
                    caloriesBurned = 0,
                    durationMinutes = 0,
                    sessionCount = 0,
                    workouts = emptyList(),
                    isCurrentBucket = delta == 0
                )
            }
            return PeriodRawData(periodLabel, emptyList(), emptyBuckets)
        }

        val parsedDates = validWorkouts.mapNotNull { w ->
            runCatching { LocalDate.parse(w.date.trim()) }.getOrNull()?.let { w to it }
        }
        if (parsedDates.isEmpty()) {
            return PeriodRawData(periodLabel, validWorkouts, emptyList())
        }

        val minDate = parsedDates.minOf { it.second }
        val maxDate = parsedDates.maxOf { it.second }
        val minYear = minDate.year
        val maxYear = maxDate.year
        val totalMonthsSpan = (maxYear - minYear) * 12 + (maxDate.month.ordinal - minDate.month.ordinal) + 1
        val (todayYear, todayMonth) = parseYearMonth(todayIso)

        val buckets = if (maxYear > minYear && totalMonthsSpan > 12) {
            (minYear..maxYear).map { y ->
                val yearStr = y.toString().padStart(4, '0')
                val list = validWorkouts.filter { it.date.startsWith("$yearStr-") }
                WorkoutChartBucket(
                    key = yearStr,
                    label = yearStr,
                    detailLabel = yearStr,
                    caloriesBurned = list.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                    durationMinutes = list.sumOf { it.durationMinutes.coerceAtLeast(0) },
                    sessionCount = list.size,
                    workouts = list,
                    isCurrentBucket = y == todayYear
                )
            }
        } else {
            val shortMonths = getLocalizedMonthNamesShort(language)
            val startMonthCount = (totalMonthsSpan).coerceIn(6, 12)
            val endY = maxYear
            val endM = maxDate.month.ordinal + 1
            (-(startMonthCount - 1)..0).map { delta ->
                val (y, m) = shiftYearMonth(endY, endM, delta)
                val key = "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}"
                val list = validWorkouts.filter { it.date.startsWith(key) }
                val monthName = shortMonths.getOrElse(m - 1) { "" }
                WorkoutChartBucket(
                    key = key,
                    label = "$monthName ${(y % 100).toString().padStart(2, '0')}",
                    detailLabel = "$monthName $y",
                    caloriesBurned = list.sumOf { it.caloriesBurned.coerceAtLeast(0) },
                    durationMinutes = list.sumOf { it.durationMinutes.coerceAtLeast(0) },
                    sessionCount = list.size,
                    workouts = list,
                    isCurrentBucket = y == todayYear && m == todayMonth
                )
            }
        }

        return PeriodRawData(
            periodLabel = periodLabel,
            workouts = validWorkouts,
            buckets = buckets
        )
    }

    private fun computeSportBreakdown(
        workouts: List<WorkoutLog>,
        metric: WorkoutChartMetric
    ): List<SportBreakdownItem> {
        if (workouts.isEmpty()) return emptyList()
        val grouped = workouts.groupBy { SportType.fromRawText(it.rawText) }
        val totalMetric = workouts.sumOf {
            when (metric) {
                WorkoutChartMetric.CALORIES -> it.caloriesBurned.coerceAtLeast(0)
                WorkoutChartMetric.DURATION -> it.durationMinutes.coerceAtLeast(0)
                WorkoutChartMetric.SESSIONS -> 1
            }
        }
        val fallbackTotal = workouts.size.coerceAtLeast(1)

        return grouped.map { (sport, list) ->
            val cal = list.sumOf { it.caloriesBurned.coerceAtLeast(0) }
            val dur = list.sumOf { it.durationMinutes.coerceAtLeast(0) }
            val count = list.size
            val numerator = when (metric) {
                WorkoutChartMetric.CALORIES -> cal
                WorkoutChartMetric.DURATION -> dur
                WorkoutChartMetric.SESSIONS -> count
            }
            val fraction = if (totalMetric > 0) {
                numerator.toFloat() / totalMetric.toFloat()
            } else {
                count.toFloat() / fallbackTotal.toFloat()
            }
            SportBreakdownItem(
                sport = sport,
                caloriesBurned = cal,
                durationMinutes = dur,
                sessionCount = count,
                shareFraction = fraction.coerceIn(0f, 1f)
            )
        }.sortedWith(
            compareByDescending<SportBreakdownItem> { it.shareFraction }
                .thenByDescending { it.caloriesBurned }
        )
    }

    private fun sortWorkoutsDesc(workouts: List<WorkoutLog>): List<WorkoutLog> {
        return workouts.sortedWith(
            compareByDescending<WorkoutLog> { it.date }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )
    }
}
