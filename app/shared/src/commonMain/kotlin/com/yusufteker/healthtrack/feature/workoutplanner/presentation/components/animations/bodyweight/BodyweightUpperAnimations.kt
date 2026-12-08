package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker

object PushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawFloorPushUp(p = p, accent = accent, breathFill = breathFill, isDiamond = false)
    }
}

object DiamondPushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        drawFloorPushUp(p = p, accent = accent, breathFill = breathFill, isDiamond = true)
    }
}

private fun DrawScope.drawFloorPushUp(p: Float, accent: Color, breathFill: Float, isDiamond: Boolean) {
    val floorY = 236f
    drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 182f))
    drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

    val ankle = Offset(86f, floorY - 12f)
    val knee = Offset(132f, lerp(206f, 218f, p))
    val hip = Offset(174f, lerp(184f, 208f, p))
    val shoulder = Offset(228f, lerp(176f, 206f, p))
    val neckBase = Offset(238f, shoulder.y - 2f)
    val hand = Offset(230f, floorY - 6f)

    drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawRotatedTrainingSneaker(ankle, footAngleDeg = 72f, accent = accent, isFar = false)

    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 76f)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

    val elbow = solveTwoBoneIk(shoulder, hand, 26f, 26f, bendDir = 1f)
    drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (isDiamond) {
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.5f) - 4f, lerp(shoulder.y, elbow.y, 0.5f)), rx = 5.5f, ry = 9f, angleDeg = 35f, intensity = 0.25f + p * 0.72f, accent = accent)
    } else {
        drawMuscleActivationGlow(center = Offset(shoulder.x - 8f, shoulder.y + 8f), rx = 10f, ry = 7f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)
    }
    drawGrippingHand(hand, isFar = false)
}

object InclinePushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 244f, backrestAngleDeg = 0f)

        val ankle = Offset(88f, floorY - 10f)
        val knee = Offset(130f, lerp(200f, 210f, p))
        val hip = Offset(168f, lerp(168f, 188f, p))
        val shoulder = Offset(214f, lerp(136f, 160f, p))
        val neckBase = Offset(222f, shoulder.y - 6f)
        val hand = Offset(226f, 170f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 60f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 52f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 6f, shoulder.y + 8f), rx = 9f, ry = 7f, angleDeg = -28f, intensity = 0.25f + p * 0.72f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 26f, 26f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object PikePushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val ankle = Offset(94f, floorY - 10f)
        val knee = Offset(122f, 184f)
        val hip = Offset(150f, 134f)
        val shoulder = Offset(lerp(194f, 212f, p), lerp(180f, 206f, p))
        val neckBase = Offset(shoulder.x + 8f, shoulder.y + 6f)
        val hand = Offset(214f, floorY - 6f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 48f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 128f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = shoulder, rx = 8.5f, ry = 8f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BenchDipsAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 110f, backrestAngleDeg = 0f)

        val dropY = lerp(0f, 26f, p)
        val hip = Offset(158f, 182f + dropY)
        val shoulder = Offset(146f, 134f + dropY)
        val neckBase = Offset(148f, 124f + dropY)
        val knee = Offset(198f, 198f + dropY * 0.3f)
        val ankle = Offset(234f, floorY - 8.5f)
        val hand = Offset(134f, 170f)

        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 6f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 26f, 26f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.5f) - 4f, lerp(shoulder.y, elbow.y, 0.5f)), rx = 5.5f, ry = 9.5f, angleDeg = 18f, intensity = 0.25f + p * 0.72f, accent = accent)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object SupermanHoldAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 198f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val hip = Offset(164f, 222f)
        val shoulder = Offset(212f, lerp(218f, 200f, p))
        val neckBase = Offset(222f, shoulder.y - 2f)
        val knee = Offset(122f, lerp(222f, 210f, p))
        val ankle = Offset(84f, lerp(224f, 196f, p))
        val hand = Offset(258f, lerp(222f, 188f, p))

        drawSculptedLimb(hip, knee, 12.2f, 8.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.4f, 11.0f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 90f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = lerp(80f, 58f, p))
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.4f), lerp(hip.y, shoulder.y, 0.4f) - 5f), rx = 14f, ry = 6f, angleDeg = lerp(-4f, -20f, p), intensity = p, accent = accent)

        drawSculptedLimb(shoulder, hand, 7.2f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}
