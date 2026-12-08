package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSteelBeam
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

object BodyweightSquatAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 138f))

        val shoulder = Offset(lerp(176f, 186f, p), lerp(82f, 130f, p))
        val hip = Offset(lerp(172f, 144f, p), lerp(134f, 178f, p))
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val ankle = Offset(188f, floorY - 9f)
        val knee = solveTwoBoneIk(hip, ankle, 50f, 48f, bendDir = -1f)

        drawSculptedLimb(hip, knee, 13.4f, 9.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.4f, 11.8f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), lerp(hip.y, knee.y, 0.55f) - 4f), rx = 16f, ry = 6.5f, angleDeg = lerp(65f, 12f, p), intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(0f, 10f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        val hand = Offset(shoulder.x + lerp(8f, 48f, p), shoulder.y + lerp(54f, 4f, p))
        val elbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BodyweightReverseLungeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 140f))

        val dropY = lerp(0f, 38f, p)
        val hip = Offset(172f, 134f + dropY)
        val shoulder = Offset(176f, 84f + dropY)
        val neckBase = Offset(178f, 74f + dropY)

        val frontAnkle = Offset(lerp(182f, 212f, p), floorY - 8.5f)
        val rearAnkle = Offset(lerp(172f, 118f, p), floorY - 8.5f)
        val frontKnee = solveTwoBoneIk(hip, frontAnkle, 48f, 46f, bendDir = -1f)
        val rearKnee = solveTwoBoneIk(hip, rearAnkle, 48f, 46f, bendDir = -1f)

        drawSculptedLimb(hip, rearKnee, 12.0f, 8.4f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(rearKnee, rearAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(rearAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        drawSculptedLimb(hip, frontKnee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.56f), lerp(hip.y, frontKnee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, frontKnee.x, 0.55f), lerp(hip.y, frontKnee.y, 0.55f) - 4f), rx = 15f, ry = 6.5f, angleDeg = 20f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawSculptedLimb(shoulder, Offset(shoulder.x + 12f, shoulder.y + 42f), 7.4f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

object WallSitAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 148f))

        // Vertical studio wall on left
        drawSteelBeam(Offset(118f, 36f), Offset(118f, floorY), thickness = 10.0f)

        val hip = Offset(134f, 168f)
        val shoulder = Offset(132f, 118f)
        val neckBase = Offset(135f, 108f)
        val knee = Offset(184f, 168f)
        val ankle = Offset(186f, floorY - 8.5f)

        drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, knee.x, 0.55f), hip.y - 5f), rx = 18f, ry = 6.5f, angleDeg = 0f, intensity = 0.55f + p * 0.35f, accent = accent)
        drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)
        drawSculptedLimb(shoulder, Offset(shoulder.x + 6f, shoulder.y + 46f), 7.4f, 4.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    }
}

object GluteBridgeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawMatBridge(p = p, accent = accent, breathFill = breathFill, isSingleLeg = false)
    }
}

object SingleLegGluteBridgeAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawMatBridge(p = p, accent = accent, breathFill = breathFill, isSingleLeg = true)
    }
}

private fun DrawScope.drawMatBridge(p: Float, accent: Color, breathFill: Float, isSingleLeg: Boolean) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 184f))
    drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

    val shoulder = Offset(112f, 218f)
    val neckBase = Offset(102f, 216f)
    val hip = Offset(164f, lerp(220f, 184f, p))
    val knee = Offset(208f, 182f)
    val ankle = Offset(228f, floorY - 8.5f)

    if (isSingleLeg) {
        val extAnkle = Offset(248f, lerp(164f, 128f, p))
        drawSculptedLimb(hip, extAnkle, 11.8f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(extAnkle, footAngleDeg = -35f, accent = accent, isFar = true)
    }

    drawSculptedLimb(hip, knee, 13.0f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 14.0f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = false, tiltDeg = -84f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
    drawMuscleActivationGlow(center = Offset(hip.x, hip.y + 4f), rx = 10f, ry = 8f, angleDeg = 0f, intensity = p, accent = accent)
    drawSculptedLimb(shoulder, Offset(shoulder.x + 42f, floorY - 8f), 6.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
}
