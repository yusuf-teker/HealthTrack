package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.bodyweight

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.solveTwoBoneIk
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawAdjustableBench
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawExerciseMat
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawRotatedTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import kotlin.math.PI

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

    // Rigid straight-body plank pivoting around anchored toes on mat top (y = 229.5)
    val ankle = Offset(86f, 209.5f)
    val plankRad = lerp(-0.25f, -0.05f, p)
    val knee = arcPoint(ankle, 46f, plankRad)
    val hip = arcPoint(knee, 46f, plankRad)
    val shoulder = arcPoint(hip, 52f, plankRad)
    val neckBase = arcPoint(shoulder, 9f, plankRad)
    val hand = Offset(if (isDiamond) 222f else 228f, 228.5f)

    // Far leg
    val farOffset = Offset(4f, -3f)
    drawSculptedLimb(hip + farOffset, knee + farOffset, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + farOffset, ankle + farOffset, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawRotatedTrainingSneaker(ankle + farOffset, footAngleDeg = 58f, accent = accent, isFar = true)

    // Far arm (tucked close under sternum for Diamond Push-Up, wider stance for standard Push-Up)
    val farShoulder = shoulder + Offset(4f, -3f)
    val farHand = if (isDiamond) hand + Offset(-3f, -2f) else hand + Offset(7f, -2f)
    val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
    drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawGrippingHand(farHand, isFar = true)

    // Near leg
    drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawRotatedTrainingSneaker(ankle, footAngleDeg = 58f, accent = accent, isFar = false)

    val plankDeg = plankRad * 180f / PI.toFloat()
    drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 88f + plankDeg)
    drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

    // Near arm (29+29=58px reach > max dist 55.2px -> ZERO stretch; elbows track back-up cleanly)
    val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
    drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
    drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
    drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)

    if (isDiamond) {
        drawMuscleActivationGlow(center = Offset(lerp(shoulder.x, elbow.x, 0.5f) - 4f, lerp(shoulder.y, elbow.y, 0.5f)), rx = 5.5f, ry = 9f, angleDeg = 35f, intensity = 0.25f + p * 0.72f, accent = accent)
    } else {
        drawMuscleActivationGlow(center = Offset(shoulder.x - 8f, shoulder.y + 8f), rx = 10f, ry = 7f, angleDeg = plankDeg, intensity = 0.25f + p * 0.72f, accent = accent)
    }
    drawGrippingHand(hand, isFar = false)
}

object InclinePushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 248f, backrestAngleDeg = 0f)

        // Rigid straight-body incline plank pivoting from anchored toes (elbows stay ABOVE bench top y=169.5!)
        val ankle = Offset(82f, 211f)
        val plankRad = lerp(-0.70f, -0.44f, p)
        val knee = arcPoint(ankle, 46f, plankRad)
        val hip = arcPoint(knee, 46f, plankRad)
        val shoulder = arcPoint(hip, 52f, plankRad)
        val neckBase = arcPoint(shoulder, 9f, plankRad)
        val hand = Offset(214f, 169f)

        // Far leg
        val farOffset = Offset(4f, -3f)
        drawSculptedLimb(hip + farOffset, knee + farOffset, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + farOffset, ankle + farOffset, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + farOffset, footAngleDeg = 55f, accent = accent, isFar = true)

        // Far arm
        val farShoulder = shoulder + Offset(4f, -3f)
        val farHand = hand + Offset(6f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.58f), lerp(hip.y, knee.y, 0.58f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 55f, accent = accent, isFar = false)

        val plankDeg = plankRad * 180f / PI.toFloat()
        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 88f + plankDeg)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(shoulder.x - 6f, shoulder.y + 8f), rx = 9f, ry = 7f, angleDeg = plankDeg, intensity = 0.25f + p * 0.72f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 29f, 29f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object PikePushUpAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawExerciseMat(floorY = floorY, leftX = 54f, rightX = 306f, accent = accent)

        val ankle = Offset(94f, 211f)
        val hip = Offset(lerp(144f, 156f, p), lerp(132f, 146f, p))
        val knee = solveTwoBoneIk(hip, ankle, 48f, 46f, bendDir = -1f)

        // Rigid 52px torso diving forward-down while keeping crown cleanly above mat (y <= 222)
        val torsoRad = lerp(0.78f, 0.94f, p)
        val shoulder = arcPoint(hip, 52f, torsoRad)
        val neckBase = arcPoint(shoulder, 8f, torsoRad)
        val hand = Offset(198f, 228.5f)

        // Far leg
        val farOffset = Offset(4f, -3f)
        drawSculptedLimb(hip + farOffset, knee + farOffset, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + farOffset, ankle + farOffset, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + farOffset, footAngleDeg = 46f, accent = accent, isFar = true)

        // Far arm
        val farShoulder = shoulder + Offset(4f, -3f)
        val farHand = hand + Offset(6f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 46f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 88f + torsoRad * 180f / PI.toFloat())
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = shoulder, rx = 8.5f, ry = 8f, angleDeg = 0f, intensity = 0.25f + p * 0.72f, accent = accent)

        val elbow = solveTwoBoneIk(shoulder, hand, 32f, 32f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}

object BenchDipsAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 166f))
        drawAdjustableBench(floorY = floorY, seatCenterX = 104f, backrestAngleDeg = 0f)

        val dropY = lerp(0f, 28f, p)
        // Hips & torso positioned cleanly forward of bench right edge (x = 150)
        val hip = Offset(170f, 168f + dropY)
        val shoulder = Offset(160f, hip.y - 48f)
        val neckBase = Offset(162f, shoulder.y - 10f)
        val ankle = Offset(246f, floorY - 8.5f)
        val knee = solveTwoBoneIk(hip, ankle, 46f, 46f, bendDir = -1f)
        val hand = Offset(146f, 169f)

        // Far arm gripping bench edge
        val farShoulder = shoulder + Offset(4f, -2f)
        val farHand = hand + Offset(-4f, -2f)
        val farElbow = solveTwoBoneIk(farShoulder, farHand, 28f, 28f, bendDir = 1f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Far leg
        val farHip = hip + Offset(4f, -2f)
        val farAnkle = ankle + Offset(5f, -1f)
        val farKnee = solveTwoBoneIk(farHip, farAnkle, 46f, 46f, bendDir = -1f)
        drawSculptedLimb(farHip, farKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(farKnee, farAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(farAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.6f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.2f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 6f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)

        val elbow = solveTwoBoneIk(shoulder, hand, 28f, 28f, bendDir = 1f)
        drawSculptedLimb(shoulder, elbow, 8.4f, 6.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.4f, 8.0f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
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

        // Belly rests cleanly ON TOP of mat (y = 229.5) while rigid torso, arms & legs arch upward
        val hip = Offset(164f, 217f)
        val torsoRad = lerp(-0.04f, -0.34f, p)
        val shoulder = arcPoint(hip, 50f, torsoRad)
        val neckBase = arcPoint(shoulder, 9f, torsoRad)

        val legRad = lerp(PI.toFloat() - 0.04f, PI.toFloat() + 0.26f, p)
        val knee = arcPoint(hip, 44f, legRad)
        val ankle = arcPoint(knee, 42f, legRad + 0.04f)

        val armRad = lerp(0.06f, -0.44f, p)
        val elbow = arcPoint(shoulder, 28f, armRad)
        val hand = arcPoint(elbow, 26f, armRad - 0.08f)

        // Far leg
        val farOffset = Offset(4f, -3f)
        drawSculptedLimb(hip + farOffset, knee + farOffset, 11.4f, 8.0f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(knee + farOffset, ankle + farOffset, 7.4f, 4.6f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawRotatedTrainingSneaker(ankle + farOffset, footAngleDeg = 162f, accent = accent, isFar = true)

        // Far arm
        val farShoulder = shoulder + Offset(4f, -3f)
        val farElbow = elbow + Offset(4f, -3f)
        val farHand = hand + Offset(4f, -3f)
        drawSculptedLimb(farShoulder, farElbow, 7.2f, 5.2f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.0f, 3.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        // Near leg
        drawSculptedLimb(hip, knee, 12.2f, 8.6f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.56f), lerp(hip.y, knee.y, 0.56f)), 13.4f, 11.0f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(knee, ankle, 8.0f, 5.0f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawRotatedTrainingSneaker(ankle, footAngleDeg = 162f, accent = accent, isFar = false)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 82f + torsoRad * 180f / PI.toFloat())
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.1f)
        drawMuscleActivationGlow(center = Offset(lerp(hip.x, shoulder.x, 0.4f), lerp(hip.y, shoulder.y, 0.4f) - 5f), rx = 14f, ry = 6f, angleDeg = torsoRad * 180f / PI.toFloat(), intensity = p, accent = accent)

        // Near arm with clear elbow joint & sleeve
        drawSculptedLimb(shoulder, elbow, 8.2f, 5.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)), 9.2f, 7.8f, lightColor = GymStudioPalette.ApparelLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ApparelDark)
        drawDeltoidCap(shoulder, radius = 8.2f, isClothed = true)
        drawSculptedLimb(elbow, hand, 5.8f, 4.4f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawGrippingHand(hand, isFar = false)
    }
}
