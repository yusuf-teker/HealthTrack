package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.stations

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCommercialWeightStack
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontAthleticTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawFrontHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawLeatherPad
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawPullUpBarFrame
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRubberMachineFoot
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight

/**
 * Commercial Parallel Bar Chest Dips (`chest_dips`, forward lean).
 */
object ChestDipsAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawParallelBarDips(p = p, accent = accent, breathFill = breathFill, isChestDip = true)
    }
}

/**
 * Commercial Parallel Bar Triceps Dips (`parallel_bar_tricep_dips`, upright torso).
 */
object ParallelBarTricepDipsAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawParallelBarDips(p = p, accent = accent, breathFill = breathFill, isChestDip = false)
    }
}

private fun DrawScope.drawParallelBarDips(
    p: Float,
    accent: Color,
    breathFill: Float,
    isChestDip: Boolean
) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

    // Dip tower frame
    drawRubberMachineFoot(114f, floorY, 18f)
    drawRubberMachineFoot(246f, floorY, 18f)
    drawSteelBeam(Offset(108f, floorY - 5f), Offset(252f, floorY - 5f), thickness = 7.5f)
    drawSteelBeam(Offset(118f, floorY - 5f), Offset(118f, 124f), thickness = 8.0f)
    drawSteelBeam(Offset(238f, floorY - 5f), Offset(238f, 124f), thickness = 8.0f)

    // Parallel dip bars
    val barY = 124f
    drawSteelBeam(Offset(118f, barY - 3f), Offset(228f, barY - 3f), thickness = 5.0f, lightColor = Color(0xFF364255), midColor = Color(0xFF1D2635), darkColor = Color(0xFF0D131E))
    val nearGrip = Offset(174f, barY)
    val farGrip = Offset(182f, barY - 3f)

    val dropY = lerp(0f, 32f, p)
    val leanX = if (isChestDip) lerp(8f, 20f, p) else 4f
    val hip = Offset(168f - leanX * 0.4f, 124f + dropY)
    val shoulder = Offset(170f + leanX, 74f + dropY)
    val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)

    // Bent knees suspended above floor
    val knee = Offset(hip.x + 12f, hip.y + 44f)
    val ankle = Offset(hip.x - 6f, hip.y + 72f)

    drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -2f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawRotatedTrainingSneaker(ankle + Offset(5f, -2f), footAngleDeg = 18f, accent = accent, isFar = true)

    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawRotatedTrainingSneaker(ankle, footAngleDeg = 18f, accent = accent, isFar = false)

    // Far arm
    val farElbow = solveTwoBoneIk(shoulder + Offset(4f, -2f), farGrip, 31f, 30f, bendDir = 1f)
    drawSculptedLimb(shoulder + Offset(4f, -2f), farElbow, 7.4f, 5.4f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(farElbow, farGrip, 5.2f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = if (isChestDip) 12f else 4f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

    if (isChestDip) {
        drawMuscleActivationGlow(center = Offset(shoulder.x + 10f, shoulder.y + 10f), rx = 9.0f, ry = 11.0f, angleDeg = -10f, intensity = 0.25f + p * 0.72f, accent = accent)
    }

    // Near dip rail & near arm
    drawSteelBeam(Offset(118f, barY), Offset(228f, barY), thickness = 5.5f)
    drawErgonomicHandle(nearGrip, gripLength = 16f, angleDeg = 90f, accent = accent)

    val nearElbow = solveTwoBoneIk(shoulder, nearGrip, 31f, 30f, bendDir = 1f)
    drawSculptedLimb(shoulder, nearElbow, 8.6f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, nearElbow.x, 0.42f), lerp(shoulder.y, nearElbow.y, 0.42f)), 9.6f, 8.2f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    if (!isChestDip) {
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, nearElbow.x, 0.55f) - 5f, lerp(shoulder.y, nearElbow.y, 0.55f)), rx = 5.2f, ry = 10.0f, angleDeg = 18f, intensity = 0.25f + p * 0.72f, accent = accent)
    }
    drawSculptedLimb(nearElbow, nearGrip, 6.0f, 4.5f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawGrippingHand(nearGrip, isFar = false)
}

/**
 * Commercial Counterweighted Assisted Pull-Up Station (`assisted_pull_up`).
 * Front symmetric view: knees resting on padded counterweight platform, arms pulling chin over bar.
 */
object AssistedPullUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        val cx = 180f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(cx, 120f))

        drawCommercialWeightStack(
            leftX = cx - 30f, topY = 34f, bottomY = floorY, width = 60f,
            totalPlates = 8, movingPlates = 4, liftPx = (1f - p) * 20f, accent = accent
        )
        val barY = 32f
        drawPullUpBarFrame(floorY = floorY, barY = barY, cx = cx)

        val liftY = lerp(0f, -44f, p)
        val shoulderY = 104f + liftY
        val hipY = 160f + liftY
        val kneeY = 194f + liftY

        // Counterweight assist knee pad rising with user
        drawChromeBar(Offset(cx, floorY - 8f), Offset(cx, kneeY + 8f), thickness = 4.8f)
        drawLeatherPad(center = Offset(cx, kneeY + 6f), width = 56f, height = 11f, angleDeg = 0f, cornerRadius = 5f)

        drawSculptedLimb(Offset(cx - 12f, hipY + 8f), Offset(cx - 14f, kneeY), 11.5f, 8.6f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(Offset(cx + 12f, hipY + 8f), Offset(cx + 14f, kneeY), 11.5f, 8.6f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)

        drawFrontAthleticTorso(cx = cx, shoulderY = shoulderY, hipY = hipY, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx - 18f, shoulderY + 26f), rx = 6.5f, ry = 16f, angleDeg = 10f, intensity = p, accent = accent)
        drawMuscleActivationGlow(center = Offset(cx + 18f, shoulderY + 26f), rx = 6.5f, ry = 16f, angleDeg = -10f, intensity = p, accent = accent)
        drawFrontHead(neckBase = Offset(cx, shoulderY - 5f))

        val leftShoulder = Offset(cx - 24f, shoulderY + 3f)
        val rightShoulder = Offset(cx + 24f, shoulderY + 3f)
        val leftHand = Offset(cx - 46f, barY)
        val rightHand = Offset(cx + 46f, barY)
        val leftElbow = solveTwoBoneIk(leftShoulder, leftHand, 38f, 38f, bendDir = -1f)
        val rightElbow = solveTwoBoneIk(rightShoulder, rightHand, 38f, 38f, bendDir = 1f)

        drawSculptedLimb(leftShoulder, leftElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(leftElbow, leftHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightShoulder, rightElbow, 8.4f, 6.2f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(rightElbow, rightHand, 6.0f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(leftHand, isFar = false)
        drawGrippingHand(rightHand, isFar = false)
    }
}

/**
 * Commercial Captain's Chair Knee Raise (`captains_chair_knee_raise`).
 * Side-profile view: forearms supported on pads, legs hanging (`p=0`) -> knees tucked high (`p=1`).
 */
object CaptainsChairKneeRaiseAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 126f))

        drawRubberMachineFoot(108f, floorY, 18f)
        drawRubberMachineFoot(218f, floorY, 18f)
        drawSteelBeam(Offset(104f, floorY - 5f), Offset(224f, floorY - 5f), thickness = 7.5f)
        drawSteelBeam(Offset(118f, floorY - 5f), Offset(118f, 52f), thickness = 8.0f)
        drawSteelBeam(Offset(118f, 108f), Offset(180f, 108f), thickness = 6.0f)

        // Backrest & forearm pad
        drawLeatherPad(center = Offset(128f, 94f), width = 14f, height = 66f, angleDeg = -4f, cornerRadius = 6f)
        drawLeatherPad(center = Offset(152f, 106f), width = 38f, height = 10f, angleDeg = 0f, cornerRadius = 4.5f)
        val grip = Offset(176f, 100f)
        drawErgonomicHandle(grip, gripLength = 12f, angleDeg = 0f, accent = accent)

        val hip = Offset(142f, 124f)
        val shoulder = Offset(138f, 74f)
        val neckBase = Offset(140f, 64f)

        val knee = Offset(lerp(144f, 188f, p), lerp(168f, 118f, p))
        val ankle = Offset(lerp(142f, 184f, p), lerp(212f, 162f, p))

        drawSculptedLimb(hip + Offset(4f, -2f), knee + Offset(5f, -2f), 11.8f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + Offset(5f, -2f), ankle + Offset(5f, -2f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + Offset(5f, -2f), footAngleDeg = 8f, accent = accent, isFar = true)

        drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 8f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 2f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawMuscleActivationGlow(center = Offset(148f, 112f), rx = 7.0f, ry = 13.0f, angleDeg = 0f, intensity = p, accent = accent)

        val elbow = Offset(140f, 102f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.45f), lerp(shoulder.y, elbow.y, 0.45f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawSculptedLimb(elbow, grip, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(grip, isFar = false)
    }
}
