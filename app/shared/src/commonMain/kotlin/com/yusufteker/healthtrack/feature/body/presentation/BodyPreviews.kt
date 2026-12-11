package com.yusufteker.healthtrack.feature.body.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val sampleMaleHistory = listOf(
    BodyHistorySnapshot(dateIso = "2026-01-10", weightKg = 86.5f, bodyFatPercent = 22f, musclePercent = 39f),
    BodyHistorySnapshot(dateIso = "2026-02-15", weightKg = 83.0f, bodyFatPercent = 19.5f, musclePercent = 41f),
    BodyHistorySnapshot(dateIso = "2026-03-20", weightKg = 80.2f, bodyFatPercent = 16.5f, musclePercent = 43f),
    BodyHistorySnapshot(dateIso = "2026-04-12", weightKg = 78.0f, bodyFatPercent = 14f, musclePercent = 45f)
)

private val maleAthleticPreviewState = BodyState(
    gender = BodyGender.MALE,
    heightCm = 180f,
    weightKg = 78f,
    bodyFatPercent = 14f,
    musclePercent = 45f,
    waterIntakeLiters = 2.1f,
    proteinIntakeGrams = 120f,
    loggedWaterLiters = 2.1f,
    loggedProteinGrams = 120f,
    historyTimeline = sampleMaleHistory,
    selectedHistoryIndex = sampleMaleHistory.lastIndex
)

private val maleHistoryScrubPreviewState = maleAthleticPreviewState.copy(
    weightKg = 86.5f,
    bodyFatPercent = 22f,
    musclePercent = 39f,
    selectedHistoryIndex = 0,
    isUsingCustomNutritionAvg = true
)

private val femaleFitPreviewState = BodyState(
    gender = BodyGender.FEMALE,
    heightCm = 167f,
    weightKg = 57f,
    bodyFatPercent = 19f,
    musclePercent = 38f,
    waterIntakeLiters = 1.6f,
    proteinIntakeGrams = 85f,
    loggedWaterLiters = 1.6f,
    loggedProteinGrams = 85f,
    historyTimeline = emptyList(),
    selectedHistoryIndex = 0
)

@Preview
@Composable
fun BodyScreenMaleDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        BodyScreen(state = maleAthleticPreviewState, onIntent = {})
    }
}

@Preview
@Composable
fun BodyScreenMaleLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        BodyScreen(state = maleAthleticPreviewState, onIntent = {})
    }
}

@Preview
@Composable
fun BodyScreenHistoryViewDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        BodyScreen(state = maleHistoryScrubPreviewState, onIntent = {})
    }
}

@Preview
@Composable
fun BodyScreenFemaleDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        BodyScreen(state = femaleFitPreviewState, onIntent = {})
    }
}

@Preview
@Composable
fun BodyScreenFemaleLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        BodyScreen(state = femaleFitPreviewState, onIntent = {})
    }
}
