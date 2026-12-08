package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.withLogicalStage
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.BenchDipsAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.BicycleCrunchAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.BodyweightReverseLungeAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.BodyweightSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.BurpeesAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.DeadBugAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.DiamondPushUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.GluteBridgeAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.InclinePushUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.JumpRopeAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.JumpingJacksAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.MountainClimbersAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.PikePushUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.PlankAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.PushUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.RussianTwistAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.SidePlankAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.SingleLegGluteBridgeAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.SupermanHoldAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight.WallSitAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableBicepCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableFacePullAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableFlyAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableGluteKickbackAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableLateralRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.CableWoodchopAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.OverheadCableTricepExtAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.StraightArmPulldownAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable.TricepRopePushdownAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.ArnoldPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BandBicepCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BandLateralRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BandPullApartAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellBackSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellBenchPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellDeadliftAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellHipThrustAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellOverheadPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BarbellRowAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.BulgarianSplitSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.ConcentrationCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellBicepCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellFarmersWalkAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellFlatFlyAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellFloorPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellLateralRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellStepUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellThrusterAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellTricepKickbackAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.DumbbellWalkingLungeAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.EzBarPreacherCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.EzBarSkullCrusherAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.EzBarStandingCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.GobletSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.HammerCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.HangingLegRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.InclineBarbellPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.InclineDumbbellCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.InclineDumbbellPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.KettlebellGobletThrusterAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.KettlebellSwingAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.OneArmDumbbellRowAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.OverheadDumbbellPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.OverheadDumbbellTricepExtAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.PullUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.RomanianDeadliftDbAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.freeweights.SumoDumbbellSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.AbMachineCrunchAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.ChestPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.CloseGripLatPulldownAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.HipAbductorAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.HipAdductorAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.LegPressAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.PecDeckFlyAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.ReversePecDeckAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.SeatedLegCurlAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.SeatedLegExtensionAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.SeatedRowAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.ShoulderPressMachineAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.SmithSquatAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.StandingCalfRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.machines.WideGripLatPulldownAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.AssistedPullUpAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.BackHyperextensionAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.CaptainsChairKneeRaiseAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.ChestDipsAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.DeclineBenchCrunchAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.EllipticalTrainerAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.InclineTreadmillWalkAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.ParallelBarTricepDipsAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.RowingMachineAnimation
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations.StationaryBikeAnimation

/**
 * Complete registry mapping all 92 HealthTrack exercise catalog IDs to their dedicated
 * 60fps biomechanical Compose Canvas renderers under `animations/`.
 */
object GymMachineAnimations {

    private val renderers: Map<String, ExerciseAnimationRenderer> = mapOf(
        // Gym Machines (15)
        "chest_press_machine" to ChestPressAnimation,
        "leg_extension" to SeatedLegExtensionAnimation,
        "leg_curl" to SeatedLegCurlAnimation,
        "lat_pulldown" to WideGripLatPulldownAnimation,
        "close_grip_lat_pulldown" to CloseGripLatPulldownAnimation,
        "seated_cable_row" to SeatedRowAnimation,
        "shoulder_press_machine" to ShoulderPressMachineAnimation,
        "leg_press" to LegPressAnimation,
        "pec_deck_fly" to PecDeckFlyAnimation,
        "reverse_pec_deck" to ReversePecDeckAnimation,
        "smith_squat" to SmithSquatAnimation,
        "standing_calf_raise" to StandingCalfRaiseAnimation,
        "hip_adductor_machine" to HipAdductorAnimation,
        "hip_abductor_machine" to HipAbductorAnimation,
        "ab_machine_crunch" to AbMachineCrunchAnimation,

        // Cable Tower (9)
        "cable_fly" to CableFlyAnimation,
        "straight_arm_pulldown" to StraightArmPulldownAnimation,
        "cable_face_pull" to CableFacePullAnimation,
        "cable_lateral_raise" to CableLateralRaiseAnimation,
        "cable_bicep_curl" to CableBicepCurlAnimation,
        "tricep_rope_pushdown" to TricepRopePushdownAnimation,
        "overhead_cable_tricep_ext" to OverheadCableTricepExtAnimation,
        "cable_glute_kickback" to CableGluteKickbackAnimation,
        "cable_woodchop" to CableWoodchopAnimation,

        // Stations & Cardio Machines (10)
        "chest_dips" to ChestDipsAnimation,
        "parallel_bar_tricep_dips" to ParallelBarTricepDipsAnimation,
        "assisted_pull_up" to AssistedPullUpAnimation,
        "captains_chair_knee_raise" to CaptainsChairKneeRaiseAnimation,
        "back_hyperextension" to BackHyperextensionAnimation,
        "decline_bench_crunch" to DeclineBenchCrunchAnimation,
        "elliptical_trainer" to EllipticalTrainerAnimation,
        "rowing_machine" to RowingMachineAnimation,
        "incline_treadmill_walk" to InclineTreadmillWalkAnimation,
        "stationary_bike" to StationaryBikeAnimation,

        // Free Weights & Bands (38)
        "bench_press" to BarbellBenchPressAnimation,
        "incline_barbell_press" to InclineBarbellPressAnimation,
        "incline_dumbbell_press" to InclineDumbbellPressAnimation,
        "dumbbell_floor_press" to DumbbellFloorPressAnimation,
        "dumbbell_flat_fly" to DumbbellFlatFlyAnimation,
        "barbell_row" to BarbellRowAnimation,
        "one_arm_dumbbell_row" to OneArmDumbbellRowAnimation,
        "pull_up" to PullUpAnimation,
        "hanging_leg_raise" to HangingLegRaiseAnimation,
        "band_pull_apart" to BandPullApartAnimation,
        "overhead_dumbbell_press" to OverheadDumbbellPressAnimation,
        "barbell_overhead_press" to BarbellOverheadPressAnimation,
        "arnold_press" to ArnoldPressAnimation,
        "dumbbell_lateral_raise" to DumbbellLateralRaiseAnimation,
        "band_lateral_raise" to BandLateralRaiseAnimation,
        "dumbbell_bicep_curl" to DumbbellBicepCurlAnimation,
        "hammer_curl" to HammerCurlAnimation,
        "band_bicep_curl" to BandBicepCurlAnimation,
        "ez_bar_standing_curl" to EzBarStandingCurlAnimation,
        "ez_bar_preacher_curl" to EzBarPreacherCurlAnimation,
        "incline_dumbbell_curl" to InclineDumbbellCurlAnimation,
        "concentration_curl" to ConcentrationCurlAnimation,
        "overhead_dumbbell_tricep_ext" to OverheadDumbbellTricepExtAnimation,
        "ez_bar_skull_crusher" to EzBarSkullCrusherAnimation,
        "dumbbell_tricep_kickback" to DumbbellTricepKickbackAnimation,
        "barbell_back_squat" to BarbellBackSquatAnimation,
        "goblet_squat" to GobletSquatAnimation,
        "sumo_dumbbell_squat" to SumoDumbbellSquatAnimation,
        "barbell_deadlift" to BarbellDeadliftAnimation,
        "romanian_deadlift_db" to RomanianDeadliftDbAnimation,
        "barbell_hip_thrust" to BarbellHipThrustAnimation,
        "bulgarian_split_squat" to BulgarianSplitSquatAnimation,
        "dumbbell_walking_lunge" to DumbbellWalkingLungeAnimation,
        "dumbbell_step_up" to DumbbellStepUpAnimation,
        "kettlebell_swing" to KettlebellSwingAnimation,
        "kettlebell_goblet_thruster" to KettlebellGobletThrusterAnimation,
        "dumbbell_thruster" to DumbbellThrusterAnimation,
        "dumbbell_farmers_walk" to DumbbellFarmersWalkAnimation,

        // Bodyweight & Mat Conditioning (20)
        "push_up" to PushUpAnimation,
        "incline_push_up" to InclinePushUpAnimation,
        "diamond_push_up" to DiamondPushUpAnimation,
        "pike_push_up" to PikePushUpAnimation,
        "bench_dips" to BenchDipsAnimation,
        "superman_hold" to SupermanHoldAnimation,
        "bodyweight_squat" to BodyweightSquatAnimation,
        "bodyweight_reverse_lunge" to BodyweightReverseLungeAnimation,
        "wall_sit" to WallSitAnimation,
        "glute_bridge" to GluteBridgeAnimation,
        "single_leg_glute_bridge" to SingleLegGluteBridgeAnimation,
        "plank" to PlankAnimation,
        "side_plank" to SidePlankAnimation,
        "bicycle_crunch" to BicycleCrunchAnimation,
        "mountain_climbers" to MountainClimbersAnimation,
        "russian_twist" to RussianTwistAnimation,
        "dead_bug" to DeadBugAnimation,
        "burpees" to BurpeesAnimation,
        "jumping_jacks" to JumpingJacksAnimation,
        "jump_rope" to JumpRopeAnimation
    )

    fun isSupported(exerciseId: String): Boolean = exerciseId in renderers

    fun DrawScope.drawExercise(
        exerciseId: String,
        motionProgress: Float,
        accent: Color,
        breathFill: Float = 0.5f,
        bottomReserveRatio: Float = 0.11f
    ) {
        val renderer = renderers[exerciseId] ?: return
        val p = motionProgress.coerceIn(0f, 1f)
        withLogicalStage(bottomReserveRatio = bottomReserveRatio) {
            with(renderer) {
                draw(p = p, accent = accent, breathFill = breathFill)
            }
        }
    }
}
