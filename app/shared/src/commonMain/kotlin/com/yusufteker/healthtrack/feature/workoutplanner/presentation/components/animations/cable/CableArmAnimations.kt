package com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.cable

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.ExerciseAnimationRenderer
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.GymStudioPalette
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.arcPoint
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.KinematicsEngine.lerp
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawBraidedCable
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawCableTower
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawChromeBar
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawDeltoidCap
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawErgonomicHandle
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawGrippingHand
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawMuscleActivationGlow
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileHead
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawProfileTorso
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawSculptedLimb
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawStudioFloorAndSpotlight
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTrainingSneaker
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.animations.drawTricepRopeAttachment

/**
 * Commercial Cable Bicep Curl (`cable_bicep_curl`).
 * Side-profile facing low cable pulley on right: elbows pinned cleanly at ribs,
 * both forearms curl on a strict rigid 34px arc from bottom stretch (`p=0`) to peak squeeze (`p=1`)
 * with continuous cable routing from weight stack -> crown -> low pulley -> curl bar.
 */
object CableBicepCurlAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 130f))

        val hip = Offset(124f, 134f)
        val shoulder = Offset(lerp(128f, 126f, p), 86f)
        val neckBase = Offset(shoulder.x + 2f, shoulder.y - 10f)
        val elbow = Offset(shoulder.x + 6f, shoulder.y + 34f)
        val forearmLen = 34f
        val angleRad = lerp(1.18f, -1.02f, p)
        val hand = arcPoint(elbow, forearmLen, angleRad)
        val farOffset = Offset(7f, -4f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset
        val barCenter = Offset((hand.x + farHand.x) * 0.5f, (hand.y + farHand.y) * 0.5f)

        // Commercial cable tower with continuous cable routed from stack to low pulley
        val lowPulley = drawCableTower(
            stackLeftX = 272f,
            topY = 28f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = true,
            pulleyY = 200f,
            movingPlates = 4,
            liftPx = p * 26f,
            cableTarget = barCenter,
            accent = accent,
            drawCableToTarget = false
        )

        val knee = Offset(128f, 182f)
        val ankle = Offset(126f, floorY - 8.5f)
        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        // Far arm (recessed shading for realistic 3D depth)
        drawSculptedLimb(farShoulder, farElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.5f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawGrippingHand(farHand, isFar = true)

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 0f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        // Active cable line cleanly in front of far leg & behind near forearm
        drawBraidedCable(listOf(lowPulley, barCenter))
        drawChromeBar(farHand + Offset(3f, -2f), hand + Offset(-3f, 2f), thickness = 3.8f)

        // Near arm with live bicep peak bulge & muscle glow
        drawSculptedLimb(
            shoulder, elbow, 8.8f, 6.4f,
            muscleBulgeFront = lerp(0.14f, 0.34f, p),
            muscleBulgeBack = 0.08f,
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawDeltoidCap(shoulder, radius = 9.4f, isFar = false)
        drawSculptedLimb(
            shoulder, Offset(lerp(shoulder.x, elbow.x, 0.40f), lerp(shoulder.y, elbow.y, 0.40f)),
            9.6f, 8.2f,
            lightColor = GymStudioPalette.ApparelLight,
            midColor = GymStudioPalette.ApparelMid,
            shadowColor = GymStudioPalette.ApparelDark
        )
        drawMuscleActivationGlow(
            center = Offset(lerp(shoulder.x, elbow.x, 0.56f) + 5.5f, lerp(shoulder.y, elbow.y, 0.56f)),
            rx = 5.6f, ry = 10.5f, angleDeg = 4f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            elbow, hand, 6.0f, 4.4f,
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawErgonomicHandle(hand, gripLength = 11f, angleDeg = 12f, accent = accent)
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Cable Triceps Rope Pushdown (`tricep_rope_pushdown`).
 * Overhead boom pulley aligns vertically above the hands; elbows remain locked to the ribcage
 * while both forearms extend on a rigid 34px arc pulling a braided V-rope down to full lockout (`p=1`).
 */
object TricepRopePushdownAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(175f, 130f))

        val hip = Offset(124f, 135f)
        val shoulder = Offset(136f, 88f) // slight athletic forward lean toward tower
        val neckBase = Offset(140f, 78f)
        val elbow = Offset(144f, 120f)
        val forearmLen = 34f
        val angleRad = lerp(-0.32f, 1.38f, p)
        val hand = arcPoint(elbow, forearmLen, angleRad)
        val farOffset = Offset(7f, -4f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset
        val ropeAnchor = Offset(
            x = (hand.x + farHand.x) * 0.5f + lerp(4f, 8f, p),
            y = minOf(hand.y, farHand.y) - lerp(12f, 16f, p)
        )

        // Overhead boom pulley positioned cleanly above the hands for realistic vertical pull line
        val highPulley = drawCableTower(
            stackLeftX = 272f,
            topY = 26f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = true,
            pulleyY = 38f,
            boomReachPx = 68f,
            movingPlates = 4,
            liftPx = p * 26f,
            cableTarget = ropeAnchor,
            accent = accent,
            drawCableToTarget = false
        )

        val knee = Offset(130f, 183f)
        val ankle = Offset(126f, floorY - 8.5f)
        drawStandingLegsSide(hip, knee, ankle, floorY, accent)

        // Far arm
        drawSculptedLimb(farShoulder, farElbow, 8.0f, 5.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.5f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 8f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        // Vertical cable + braided V-rope attachment
        drawBraidedCable(listOf(highPulley, ropeAnchor))
        drawTricepRopeAttachment(cableAnchor = ropeAnchor, gripPoint = hand, farGripPoint = farHand, accent = accent)
        drawGrippingHand(farHand, isFar = true)

        // Near arm with tricep posterior bulge & glow
        drawSculptedLimb(
            shoulder, elbow, 8.8f, 6.4f,
            muscleBulgeFront = 0.10f,
            muscleBulgeBack = lerp(0.14f, 0.32f, p),
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawDeltoidCap(shoulder, radius = 9.4f, isFar = false)
        drawSculptedLimb(
            shoulder, Offset(lerp(shoulder.x, elbow.x, 0.40f), lerp(shoulder.y, elbow.y, 0.40f)),
            9.6f, 8.2f,
            lightColor = GymStudioPalette.ApparelLight,
            midColor = GymStudioPalette.ApparelMid,
            shadowColor = GymStudioPalette.ApparelDark
        )
        drawMuscleActivationGlow(
            center = Offset(lerp(shoulder.x, elbow.x, 0.56f) - 5.5f, lerp(shoulder.y, elbow.y, 0.56f)),
            rx = 5.4f, ry = 10.8f, angleDeg = -8f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            elbow, hand, 6.0f, 4.4f,
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(hand, isFar = false)
    }
}

/**
 * Commercial Overhead Cable Triceps Extension (`overhead_cable_tricep_ext`).
 * Facing away from mid-high pulley on the left with forward athletic lean:
 * upper arms stay fixed forward-overhead while forearms rotate on a strict 32px arc around
 * the elbow (zero forearm collapse!) pulling the V-rope cleanly above the head to full extension (`p=1`).
 */
object OverheadCableTricepExtAnimation : ExerciseAnimationRenderer {
    override fun DrawScope.draw(p: Float, accent: Color, breathFill: Float) {
        val floorY = 236f
        drawStudioFloorAndSpotlight(floorY = floorY, accent = accent, spotlightCenter = Offset(180f, 128f))

        val hip = Offset(164f, 136f)
        val shoulder = Offset(192f, 96f)
        val neckBase = Offset(198f, 87f)

        // Upper arm fixed forward-upward, completely clear of skull
        val elbow = arcPoint(shoulder, 32f, -0.78f)
        // Forearm sweeps on an exact 32px arc OVER the elbow (never collapses through elbow!)
        val forearmAngle = lerp(-2.62f, -0.46f, p)
        val hand = arcPoint(elbow, 32f, forearmAngle)
        val farOffset = Offset(6f, -4f)
        val farShoulder = shoulder + farOffset
        val farElbow = elbow + farOffset
        val farHand = hand + farOffset
        val ropeAnchor = Offset(
            x = (hand.x + farHand.x) * 0.5f - 10f,
            y = (hand.y + farHand.y) * 0.5f + 4f
        )

        // Mid-high pulley on left routed continuously from moving stack, passing cleanly behind/above head
        val pulley = drawCableTower(
            stackLeftX = 30f,
            topY = 28f,
            floorY = floorY,
            stackWidth = 54f,
            pulleyOnLeftSide = false,
            pulleyY = 66f,
            movingPlates = 4,
            liftPx = p * 26f,
            cableTarget = ropeAnchor,
            accent = accent,
            drawCableToTarget = false
        )

        // Split athletic stance (front foot braced forward, rear foot stabilizing)
        val frontKnee = Offset(188f, 184f)
        val frontAnkle = Offset(192f, floorY - 8.5f)
        val backKnee = Offset(152f, 184f)
        val backAnkle = Offset(140f, floorY - 8.5f)

        // Far/rear leg
        drawSculptedLimb(hip + Offset(-3f, -1f), backKnee, 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
        drawSculptedLimb(backKnee, backAnkle, 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawTrainingSneaker(backAnkle, floorY, facingRight = true, accent = accent, isFar = true)

        // Near/front leg
        drawSculptedLimb(hip, frontKnee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawSculptedLimb(hip, Offset(lerp(hip.x, frontKnee.x, 0.62f), lerp(hip.y, frontKnee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
        drawSculptedLimb(frontKnee, frontAnkle, 8.4f, 5.0f, muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
        drawTrainingSneaker(frontAnkle, floorY, facingRight = true, accent = accent, isFar = false)

        // Far arm
        drawSculptedLimb(farShoulder, farElbow, 7.8f, 5.6f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
        drawSculptedLimb(farElbow, farHand, 5.4f, 4.0f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))

        drawProfileHead(neckBase = neckBase, facingRight = true, tiltDeg = 22f)
        drawProfileTorso(hip = hip, shoulder = shoulder, accent = accent, chestExpandPx = breathFill * 1.2f)

        // Cable & V-rope cleanly above head & shoulder
        drawBraidedCable(listOf(pulley, ropeAnchor))
        drawTricepRopeAttachment(cableAnchor = ropeAnchor, gripPoint = hand, farGripPoint = farHand, accent = accent)
        drawGrippingHand(farHand, isFar = true)

        // Near arm with tricep long-head activation glow
        drawSculptedLimb(
            shoulder, elbow, 8.6f, 6.2f,
            muscleBulgeFront = 0.10f,
            muscleBulgeBack = lerp(0.14f, 0.30f, p),
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawDeltoidCap(shoulder, radius = 9.2f, isFar = false)
        drawSculptedLimb(
            shoulder, Offset(lerp(shoulder.x, elbow.x, 0.42f), lerp(shoulder.y, elbow.y, 0.42f)),
            9.6f, 8.2f,
            lightColor = GymStudioPalette.ApparelLight,
            midColor = GymStudioPalette.ApparelMid,
            shadowColor = GymStudioPalette.ApparelDark
        )
        drawMuscleActivationGlow(
            center = Offset(lerp(shoulder.x, elbow.x, 0.56f) + 4f, lerp(shoulder.y, elbow.y, 0.56f) + 4f),
            rx = 5.5f, ry = 10.5f, angleDeg = 42f, intensity = p, accent = accent
        )
        drawSculptedLimb(
            elbow, hand, 6.0f, 4.4f,
            lightColor = GymStudioPalette.SkinLight,
            midColor = GymStudioPalette.SkinMid,
            shadowColor = GymStudioPalette.SkinShadow
        )
        drawGrippingHand(hand, isFar = false)
    }
}

internal fun DrawScope.drawStandingLegsSide(
    hip: Offset,
    knee: Offset,
    ankle: Offset,
    floorY: Float,
    accent: Color
) {
    drawSculptedLimb(hip + Offset(5f, -2f), knee + Offset(6f, -2f), 11.8f, 8.2f, lightColor = Color(0xFF1A2232), midColor = Color(0xFF111724), shadowColor = Color(0xFF0A0E17))
    drawSculptedLimb(knee + Offset(6f, -2f), ankle + Offset(6f, -1f), 7.8f, 4.8f, lightColor = GymStudioPalette.SkinFarLight, midColor = GymStudioPalette.SkinFarDark, shadowColor = Color(0xFF4F3427))
    drawTrainingSneaker(ankle + Offset(6f, -1f), floorY, facingRight = true, accent = accent, isFar = true)

    drawSculptedLimb(hip, knee, 12.8f, 8.8f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawSculptedLimb(hip, Offset(lerp(hip.x, knee.x, 0.62f), lerp(hip.y, knee.y, 0.62f)), 13.8f, 11.2f, lightColor = GymStudioPalette.ShortsLight, midColor = GymStudioPalette.ApparelMid, shadowColor = GymStudioPalette.ShortsDark)
    drawSculptedLimb(knee, ankle, 8.4f, 5.0f, muscleBulgeFront = 0.05f, muscleBulgeBack = 0.25f, bulgePos = 0.34f, lightColor = GymStudioPalette.SkinLight, midColor = GymStudioPalette.SkinMid, shadowColor = GymStudioPalette.SkinShadow)
    drawTrainingSneaker(ankle, floorY, facingRight = true, accent = accent, isFar = false)
}
