package com.yusufteker.healthtrack

import androidx.compose.ui.geometry.Offset
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymMachineAnimations
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExerciseAnimationKinematicsTest {

    @Test
    fun allCatalogExercisesHaveRegisteredRenderers() {
        val allExercises = ExerciseCatalog.all
        assertTrue(allExercises.size >= 92, "Expected at least 92 exercises in catalog, found ${allExercises.size}")
        val unsupported = allExercises.filterNot { GymMachineAnimations.isSupported(it.id) }.map { it.id }
        assertTrue(
            unsupported.isEmpty(),
            "Found exercises without dedicated animation renderers: $unsupported"
        )
    }

    @Test
    fun solveTwoBoneIkConservesExactBoneLengthsWithinReach() {
        val origin = Offset(100f, 100f)
        val l1 = 36f
        val l2 = 34f
        val targets = listOf(
            Offset(145f, 120f),
            Offset(120f, 148f),
            Offset(70f, 118f),
            Offset(130f, 62f)
        )
        for (target in targets) {
            for (bendDir in listOf(-1f, 1f)) {
                val joint = KinematicsEngine.solveTwoBoneIk(origin, target, l1, l2, bendDir)
                val dist1 = hypot(joint.x - origin.x, joint.y - origin.y)
                val dist2 = hypot(target.x - joint.x, target.y - joint.y)
                assertTrue(abs(dist1 - l1) < 0.05f, "Bone 1 length drift: expected $l1 got $dist1")
                assertTrue(abs(dist2 - l2) < 0.05f, "Bone 2 length drift: expected $l2 got $dist2")
            }
        }
    }

    @Test
    fun arcPointMaintainsExactRigidRadiusAcrossFullRevolution() {
        val pivot = Offset(180f, 130f)
        val radius = 52f
        for (deg in 0..360 step 15) {
            val rad = deg * PI.toFloat() / 180f
            val pt = KinematicsEngine.arcPoint(pivot, radius, rad)
            val actualR = hypot(pt.x - pivot.x, pt.y - pivot.y)
            assertTrue(abs(actualR - radius) < 0.01f, "arcPoint drifted at $deg deg: $actualR != $radius")
        }
    }

    @Test
    fun clampReachBoundsTargetsToExactMinAndMaxLimits() {
        val origin = Offset(150f, 120f)
        val farTarget = Offset(290f, 120f)
        val clampedFar = KinematicsEngine.clampReach(origin, farTarget, maxReach = 70f, minReach = 10f)
        assertEquals(220f, clampedFar.x, absoluteTolerance = 0.01f)
        assertEquals(120f, clampedFar.y, absoluteTolerance = 0.01f)

        val nearTarget = Offset(152f, 120f)
        val clampedNear = KinematicsEngine.clampReach(origin, nearTarget, maxReach = 70f, minReach = 12f)
        assertEquals(162f, clampedNear.x, absoluteTolerance = 0.01f)
        assertEquals(120f, clampedNear.y, absoluteTolerance = 0.01f)
    }
}
