package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.sync.WorkoutActivityAnalytics
import com.yusufteker.healthtrack.core.sync.WorkoutActivityRange
import com.yusufteker.healthtrack.core.sync.WorkoutChartMetric
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutActivityAnalyticsTest {

    private fun log(
        id: String,
        date: String,
        rawText: String,
        calories: Int,
        duration: Int,
        isDeleted: Boolean = false
    ) = WorkoutLog(
        id = id,
        userId = 1,
        date = date,
        rawText = rawText,
        caloriesBurned = calories,
        durationMinutes = duration,
        isDeleted = isDeleted
    )

    private val sampleLogs = listOf(
        // Same week (2026-11-02 Mon .. 2026-11-08 Sun)
        log("w1", "2026-11-02", "30 dk Koşu", 300, 30),
        log("w2", "2026-11-04", "45 dk Fitness", 250, 45),
        log("w3", "2026-11-06", "45 dk Tenis", 320, 45),
        // Daily steps & deleted records (must be excluded)
        log("wdev_1_2026-11-06_steps", "2026-11-06", "8000 Adım • Günlük Hareket", 310, 80),
        log("w_del", "2026-11-06", "60 dk Futbol", 450, 60, isDeleted = true),
        // Previous week in Nov 2026
        log("w4", "2026-10-28", "40 dk Bisiklet", 280, 40),
        // Earlier in 2026
        log("w5", "2026-06-15", "30 dk Yüzme", 270, 30),
        // Previous year
        log("w6", "2025-05-10", "30 dk Koşu", 310, 30)
    )

    @Test
    fun excludesDailyStepsAndDeletedRecords() {
        val summary = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.DAY,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            language = AppLanguage.TR
        )
        assertEquals(1, summary.totalSessions)
        assertEquals(320, summary.totalCaloriesBurned)
        assertEquals(45, summary.totalDurationMinutes)
        assertEquals(listOf("w3"), summary.filteredWorkouts.map { it.id })
    }

    @Test
    fun weekModeProducesSevenBucketsAndSupportsOffset() {
        val currentWeek = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.WEEK,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            periodOffset = 0,
            language = AppLanguage.TR
        )
        assertEquals(7, currentWeek.buckets.size)
        assertFalse(currentWeek.canGoForward)
        assertEquals(3, currentWeek.totalSessions)
        assertEquals(870, currentWeek.totalCaloriesBurned)
        assertEquals(120, currentWeek.totalDurationMinutes)
        assertEquals(3, currentWeek.activeDaysCount)
        assertEquals(300, currentWeek.buckets[0].caloriesBurned) // Mon 2026-11-02
        assertEquals(250, currentWeek.buckets[2].caloriesBurned) // Wed 2026-11-04
        assertEquals(320, currentWeek.buckets[4].caloriesBurned) // Fri 2026-11-06
        assertTrue(currentWeek.buckets[4].isCurrentBucket)

        val prevWeek = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.WEEK,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            periodOffset = -1,
            language = AppLanguage.TR
        )
        assertTrue(prevWeek.canGoForward)
        assertEquals(1, prevWeek.totalSessions)
        assertEquals(280, prevWeek.totalCaloriesBurned)
    }

    @Test
    fun monthModeCoversAllDaysAndSumsCorrectly() {
        val novSummary = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.MONTH,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            language = AppLanguage.TR
        )
        assertEquals(5, novSummary.buckets.size) // Nov has 30 days -> 1-7, 8-14, 15-21, 22-28, 29-30
        assertEquals(870, novSummary.buckets[0].caloriesBurned)
        assertEquals(870, novSummary.totalCaloriesBurned)
        assertEquals("Kasım 2026", novSummary.periodLabel)
    }

    @Test
    fun yearModeProducesTwelveMonthlyBuckets() {
        val yearSummary = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.YEAR,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            language = AppLanguage.TR
        )
        assertEquals(12, yearSummary.buckets.size)
        assertEquals("Oca", yearSummary.buckets[0].label)
        assertEquals("Ara", yearSummary.buckets[11].label)
        assertEquals(270, yearSummary.buckets[5].caloriesBurned) // June
        assertEquals(280, yearSummary.buckets[9].caloriesBurned) // October
        assertEquals(870, yearSummary.buckets[10].caloriesBurned) // November
        assertEquals(1420, yearSummary.totalCaloriesBurned)
        assertEquals(5, yearSummary.totalSessions)
    }

    @Test
    fun allModeSpansMultipleYearsAndAppliesSportFilter() {
        val allSummary = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = sampleLogs,
            range = WorkoutActivityRange.ALL,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06",
            metric = WorkoutChartMetric.CALORIES,
            sportFilter = SportType.RUNNING,
            language = AppLanguage.TR
        )
        // 2025-05 to 2026-11 > 12 months -> 2 yearly buckets (2025, 2026)
        assertEquals(2, allSummary.buckets.size)
        assertEquals("2025", allSummary.buckets[0].label)
        assertEquals("2026", allSummary.buckets[1].label)
        // Filtered to RUNNING only: w1 (300) + w6 (310)
        assertEquals(2, allSummary.totalSessions)
        assertEquals(610, allSummary.totalCaloriesBurned)
        // Breakdown still includes all sports in period (5 sports)
        assertTrue(allSummary.sportBreakdown.size >= 4)
        val runningItem = allSummary.sportBreakdown.first { it.sport == SportType.RUNNING }
        assertEquals(610, runningItem.caloriesBurned)
    }

    @Test
    fun emptyWorkoutsProduceSafeZeroedSummary() {
        val empty = WorkoutActivityAnalytics.buildSummary(
            allWorkouts = emptyList(),
            range = WorkoutActivityRange.WEEK,
            selectedDateIso = "2026-11-06",
            todayIso = "2026-11-06"
        )
        assertEquals(7, empty.buckets.size)
        assertEquals(0, empty.totalCaloriesBurned)
        assertEquals(0, empty.totalSessions)
        assertEquals(0, empty.activeDaysCount)
        assertTrue(empty.sportBreakdown.isEmpty())
        assertTrue(empty.filteredWorkouts.isEmpty())
    }
}
