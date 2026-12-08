package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Contract for an individual 60fps biomechanical Compose Canvas exercise animation.
 * Each gym machine lives in its own dedicated file under `animations/machines/`.
 */
fun interface ExerciseAnimationRenderer {
    fun DrawScope.draw(
        p: Float,
        accent: Color,
        breathFill: Float
    )
}
