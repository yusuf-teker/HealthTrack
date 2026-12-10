package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.ExerciseAnimationBox
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private fun previewExercise(id: String) =
    ExerciseCatalog.byId(id) ?: ExerciseCatalog.all.first()

@Composable
private fun MachineThreePosePreviewStrip(exerciseId: String) {
    val exercise = previewExercise(exerciseId)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Large Hero View (Peak contraction)
        ExerciseAnimationBox(
            exercise = exercise,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            shape = RoundedCornerShape(20.dp),
            showPhaseBadge = true,
            showPlayPauseControl = true,
            showCompactBreathingBar = false,
            forcedMotionProgress = 0.85f
        )
        // Start / Mid / Peak 104dp thumbnail cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0f, 0.5f, 1f).forEach { progress ->
                ExerciseAnimationBox(
                    exercise = exercise,
                    modifier = Modifier.size(104.dp),
                    shape = RoundedCornerShape(16.dp),
                    showPhaseBadge = true,
                    showPlayPauseControl = false,
                    forcedMotionProgress = progress
                )
            }
        }
    }
}

@Preview
@Composable
fun ChestPressMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("chest_press_machine")
    }
}

@Preview
@Composable
fun ChestPressMachineLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MachineThreePosePreviewStrip("chest_press_machine")
    }
}

@Preview
@Composable
fun LegExtensionMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("leg_extension")
    }
}

@Preview
@Composable
fun LegExtensionMachineLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MachineThreePosePreviewStrip("leg_extension")
    }
}

@Preview
@Composable
fun LegCurlMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("leg_curl")
    }
}

@Preview
@Composable
fun LatPulldownMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("lat_pulldown")
    }
}

@Preview
@Composable
fun SeatedRowMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("seated_cable_row")
    }
}

@Preview
@Composable
fun ShoulderPressMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("shoulder_press_machine")
    }
}

@Preview
@Composable
fun LegPressMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("leg_press")
    }
}

@Preview
@Composable
fun PecDeckMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("pec_deck_fly")
    }
}

@Preview
@Composable
fun SmithSquatMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("smith_squat")
    }
}

@Preview
@Composable
fun CalfRaiseMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("standing_calf_raise")
    }
}

@Preview
@Composable
fun HipAbductorMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("hip_abductor_machine")
    }
}

@Preview
@Composable
fun AbCrunchMachineDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("ab_machine_crunch")
    }
}

@Preview
@Composable
fun AbCrunchMachineLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MachineThreePosePreviewStrip("ab_machine_crunch")
    }
}

@Preview
@Composable
fun CableFacePullDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("cable_face_pull")
    }
}

@Preview
@Composable
fun CableFacePullLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MachineThreePosePreviewStrip("cable_face_pull")
    }
}

@Preview
@Composable
fun OverheadCableTricepDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("overhead_cable_tricep_ext")
    }
}

@Preview
@Composable
fun BarbellDeadliftDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("barbell_deadlift")
    }
}

@Preview
@Composable
fun SidePlankDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("side_plank")
    }
}

@Preview
@Composable
fun SidePlankLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        MachineThreePosePreviewStrip("side_plank")
    }
}

@Preview
@Composable
fun JumpRopeDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        MachineThreePosePreviewStrip("jump_rope")
    }
}
