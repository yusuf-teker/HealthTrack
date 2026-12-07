package com.yusufteker.healthtrack

import com.russhwolf.settings.MapSettings
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.sync.BioTelemetryScoreEngine
import com.yusufteker.healthtrack.core.sync.TelemetryTone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BioTelemetryScoreEngineTest {

    @Test
    fun nutritionScore_emptyDay_returnsEmpty() {
        val result = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = 0,
            targetCalories = 2100,
            proteinG = 0.0,
            proteinTargetG = 140.0,
            carbsG = 0.0,
            carbsTargetG = 220.0,
            fatG = 0.0,
            fatTargetG = 65.0,
            fiberG = 0.0,
            fiberTargetG = 30.0,
            waterMl = 0,
            waterTargetMl = 2500
        )
        assertFalse(result.hasData)
        assertEquals(0, result.score)
        assertEquals(TelemetryTone.NEUTRAL, result.tone)
    }

    @Test
    fun nutritionScore_optimalDay_scoresHigh() {
        val result = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = 2050,
            targetCalories = 2100,
            proteinG = 138.0,
            proteinTargetG = 140.0,
            carbsG = 205.0,
            carbsTargetG = 220.0,
            fatG = 60.0,
            fatTargetG = 65.0,
            fiberG = 26.0,
            fiberTargetG = 30.0,
            waterMl = 2300,
            waterTargetMl = 2500
        )
        assertTrue(result.hasData)
        assertTrue(result.score >= 95, "Expected >= 95, got ${result.score}")
        assertEquals(TelemetryTone.OPTIMAL, result.tone)
        val proteinFactor = result.factors.first { it.key == "protein" }
        assertEquals("+30", proteinFactor.deltaLabel)
    }

    @Test
    fun nutritionScore_overCaloriesAndCarbs_appliesPenaltyDeltas() {
        val result = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = 2700,
            targetCalories = 2000,
            proteinG = 130.0,
            proteinTargetG = 130.0,
            carbsG = 330.0,
            carbsTargetG = 220.0,
            fatG = 65.0,
            fatTargetG = 65.0,
            fiberG = 20.0,
            fiberTargetG = 30.0,
            waterMl = 1500,
            waterTargetMl = 2500
        )
        val calFactor = result.factors.first { it.key == "calories" }
        val balFactor = result.factors.first { it.key == "balance" }
        assertTrue(calFactor.deltaLabel.startsWith("-"), "Expected penalty for calories: ${calFactor.deltaLabel}")
        assertTrue(balFactor.deltaLabel.startsWith("-"), "Expected penalty for high carbs: ${balFactor.deltaLabel}")
    }

    @Test
    fun sleepScore_withStagesAndVitals_calculatesOptimal() {
        val sleep = DeviceSleepRecord(
            date = "2026-12-04",
            totalSleepMinutes = 465,
            deepMinutes = 90,
            remMinutes = 105,
            coreMinutes = 270,
            awakeMinutes = 15,
            restingHeartRateBpm = 56,
            hrvMs = 62.0,
            sourceName = "Apple Watch"
        )
        val result = BioTelemetryScoreEngine.calculateSleepScore(sleep)
        assertTrue(result.score >= 88, "Expected >= 88, got ${result.score}")
        assertEquals(TelemetryTone.OPTIMAL, result.tone)
    }

    @Test
    fun energyBank_respondsToSleepAndWorkoutStrain() {
        val sleep = BioTelemetryScoreEngine.calculateSleepScore(
            DeviceSleepRecord(
                date = "2026-12-04",
                totalSleepMinutes = 480,
                deepMinutes = 95,
                remMinutes = 110,
                coreMinutes = 275,
                awakeMinutes = 12,
                restingHeartRateBpm = 55,
                hrvMs = 68.0
            )
        )
        val nutrition = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = 1800,
            targetCalories = 2000,
            proteinG = 130.0,
            proteinTargetG = 130.0,
            carbsG = 180.0,
            carbsTargetG = 220.0,
            fatG = 55.0,
            fatTargetG = 65.0,
            fiberG = 25.0,
            fiberTargetG = 30.0,
            waterMl = 2000,
            waterTargetMl = 2500
        )

        val morningRested = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = sleep,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 200,
            nutritionScore = nutrition,
            waterMl = 1000,
            waterTargetMl = 2500,
            currentHour = 9,
            isToday = true
        )
        val eveningHeavyStrain = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = sleep,
            burnedCalories = 620,
            workoutDurationMinutes = 60,
            yesterdayBurnedCalories = 200,
            nutritionScore = nutrition,
            waterMl = 1000,
            waterTargetMl = 2500,
            currentHour = 21,
            isToday = true
        )

        assertTrue(morningRested.isSleepBacked)
        assertTrue(morningRested.currentBattery > eveningHeavyStrain.currentBattery)
        assertTrue(eveningHeavyStrain.strainScore >= 80)
        assertTrue(eveningHeavyStrain.timeline.size >= 5)
    }

    @Test
    fun energyBank_liveTimelineShowsCurrentMinuteAndAvoidsStaleCheckpoints() {
        val nutrition = BioTelemetryScoreEngine.calculateNutritionScore(
            consumedCalories = 1200,
            targetCalories = 2000,
            proteinG = 80.0,
            proteinTargetG = 130.0,
            carbsG = 140.0,
            carbsTargetG = 220.0,
            fatG = 40.0,
            fatTargetG = 65.0,
            fiberG = 18.0,
            fiberTargetG = 30.0,
            waterMl = 1200,
            waterTargetMl = 2500
        )

        val at1000 = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 10,
            currentMinute = 0,
            isToday = true
        )
        val at1225 = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 12,
            currentMinute = 25,
            isToday = true
        )
        val at0830 = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 8,
            currentMinute = 30,
            isToday = true
        )
        val at1015 = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 10,
            currentMinute = 15,
            isToday = true
        )
        val at0615 = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 6,
            currentMinute = 15,
            isToday = true
        )
        val pastDay = BioTelemetryScoreEngine.calculateEnergyBank(
            sleepScore = null,
            burnedCalories = 0,
            workoutDurationMinutes = 0,
            yesterdayBurnedCalories = 0,
            nutritionScore = nutrition,
            waterMl = 1200,
            waterTargetMl = 2500,
            currentHour = 12,
            currentMinute = 25,
            isToday = false
        )

        assertEquals(listOf("07:00", "10:00", "12:25"), at1225.timeline.map { it.hourLabel })
        assertTrue(at1225.currentBattery < at1000.currentBattery)
        assertEquals(listOf("07:00", "08:30"), at0830.timeline.map { it.hourLabel })
        assertEquals(listOf("07:00", "10:15"), at1015.timeline.map { it.hourLabel })
        assertEquals(listOf("05:15", "06:15"), at0615.timeline.map { it.hourLabel })
        assertEquals(
            listOf("07:00", "10:00", "13:00", "16:00", "19:00", "22:00"),
            pastDay.timeline.map { it.hourLabel }
        )
    }

    @Test
    fun tokenStorage_sleepRecordsUpsert_mergesAndEmitsFlow() {
        val tokenStorage = TokenStorage(MapSettings())
        tokenStorage.saveSession(
            userId = 7,
            name = "Test",
            username = "test7",
            accessToken = "tok",
            refreshToken = "ref"
        )

        tokenStorage.deviceSync.upsertSleepRecords(
            listOf(
                DeviceSleepRecord(date = "2026-12-03", totalSleepMinutes = 400, sourceName = "Apple Watch"),
                DeviceSleepRecord(date = "2026-12-04", totalSleepMinutes = 450, hrvMs = 58.0, sourceName = "Apple Watch")
            ),
            userId = 7
        )

        val stored = tokenStorage.deviceSync.sleepRecordsFlow.value
        assertEquals(2, stored.size)
        assertEquals("2026-12-04", stored.first().date)
        assertNotNull(tokenStorage.deviceSync.getSleepRecordForDate("2026-12-04", userId = 7))
    }
}
