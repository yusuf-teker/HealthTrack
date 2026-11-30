package com.yusufteker.healthtrack

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutTitleFormatter
import com.yusufteker.healthtrack.core.model.displayTitle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutTitleFormatterTest {

    @Test
    fun formatDisplayTitle_summarizesConversationalMultiSportSentence() {
        val result = WorkoutTitleFormatter.formatDisplayTitle(
            rawText = "Bugün salonda 45 dk ağırlık çalıştım sonra 20 dk yürüyüş yaptım",
            durationMinutes = 65,
            language = AppLanguage.TR
        )

        assertEquals("65 dk Fitness & Yürüyüş", result)
        assertFalse(result.contains("çalıştım", ignoreCase = true))
        assertFalse(result.contains("yaptım", ignoreCase = true))
    }

    @Test
    fun formatDisplayTitle_preservesAlreadyCleanTitle() {
        val result = WorkoutTitleFormatter.formatDisplayTitle(
            rawText = "Akşam Tempolu Koşu",
            durationMinutes = 35,
            language = AppLanguage.TR
        )

        assertEquals("Akşam Tempolu Koşu", result)
    }

    @Test
    fun formatDisplayTitle_formatsSingleSportAndDuration() {
        val result = WorkoutTitleFormatter.formatDisplayTitle(
            rawText = "bugün 60 dk yüzme yaptım",
            durationMinutes = 60,
            language = AppLanguage.TR
        )

        assertEquals("60 dk Yüzme", result)
    }

    @Test
    fun workoutLogDisplayTitle_keepsDailyStepsAndFormatsExplicitWorkout() {
        val stepLog = WorkoutLog(
            id = "2026-11-28_steps",
            userId = 1,
            date = "2026-11-28",
            rawText = "Adım • Günlük Hareket (8.420 adım)",
            caloriesBurned = 290,
            durationMinutes = 52
        )
        val explicitLog = WorkoutLog(
            id = "w_1",
            userId = 1,
            date = "2026-11-28",
            rawText = "dün akşam sahilde 40 dk koştum çok iyi geldi",
            caloriesBurned = 410,
            durationMinutes = 40
        )

        assertEquals("Adım • Günlük Hareket (8.420 adım)", stepLog.displayTitle(AppLanguage.TR))
        val explicitTitle = explicitLog.displayTitle(AppLanguage.TR)
        assertTrue(explicitTitle.contains("Koşu"))
        assertTrue(explicitTitle.contains("40 dk"))
    }
}
