package com.yusufteker.healthtrack.feature.body.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yusufteker.healthtrack.feature.body.presentation.BodyState

@Composable
actual fun Body3DViewer(
    state: BodyState,
    isDark: Boolean,
    accentHex: String,
    modifier: Modifier
) {
    AnatomicalBodyCanvas(
        gender = state.gender,
        heightCm = state.heightCm,
        weightKg = state.weightKg,
        bodyFatPercent = state.bodyFatPercent,
        musclePercent = state.musclePercent,
        waterProgress = state.waterProgress,
        visualMode = state.visualMode,
        modifier = modifier
    )
}
