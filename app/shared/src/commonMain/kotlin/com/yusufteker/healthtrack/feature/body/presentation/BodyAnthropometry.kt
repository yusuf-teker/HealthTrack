package com.yusufteker.healthtrack.feature.body.presentation

import kotlin.math.pow

data class BodyMeasurements(
    val chestCm: Float,
    val waistCm: Float,
    val hipCm: Float,
    val armCm: Float,
    val thighCm: Float,
    val calfCm: Float
)

/**
 * Anthropometric estimator and personal proportion-preserving adaptation engine.
 *
 * 1. Estimates realistic circumferences (cm) from gender, height, weight, body fat %, and muscle %.
 * 2. Preserves the user's personal body-type distribution ratios whenever weight/height/fat/muscle
 *    change: e.g., if a user has proportionally thicker legs and a slimmer waist, gaining weight
 *    naturally distributes more cm to their legs/hips and proportionally less to their waist.
 */
object BodyAnthropometry {

    fun estimate(
        gender: BodyGender,
        heightCm: Float,
        weightKg: Float,
        bodyFatPercent: Float,
        musclePercent: Float
    ): BodyMeasurements {
        val isFemale = gender == BodyGender.FEMALE
        val hMeters = (heightCm / 100f).coerceAtLeast(1.2f)
        val bmi = weightKg / (hMeters * hMeters)

        val refHeight = if (isFemale) 165f else 176f
        val heightScale = (heightCm / refHeight).coerceIn(0.84f, 1.18f)
        val bmiDelta = bmi - (if (isFemale) 21.8f else 23.0f)
        val fatDelta = bodyFatPercent - (if (isFemale) 22.0f else 16.5f)
        val musDelta = musclePercent - (if (isFemale) 35.0f else 41.0f)

        val chest = (BodyMeasurementZone.CHEST.defaultFor(gender) * heightScale) +
            bmiDelta * (if (isFemale) 1.30f else 1.50f) +
            fatDelta * 0.34f +
            musDelta * (if (isFemale) 0.42f else 0.72f)

        val waist = (BodyMeasurementZone.WAIST.defaultFor(gender) * heightScale) +
            bmiDelta * (if (isFemale) 1.65f else 1.92f) +
            fatDelta * 0.68f -
            musDelta * 0.18f

        val hip = (BodyMeasurementZone.HIP.defaultFor(gender) * heightScale) +
            bmiDelta * (if (isFemale) 1.72f else 1.48f) +
            fatDelta * (if (isFemale) 0.56f else 0.42f) +
            musDelta * 0.26f

        val arm = (BodyMeasurementZone.ARM.defaultFor(gender) * heightScale) +
            bmiDelta * 0.52f +
            fatDelta * 0.14f +
            musDelta * (if (isFemale) 0.28f else 0.42f)

        val thigh = (BodyMeasurementZone.THIGH.defaultFor(gender) * heightScale) +
            bmiDelta * (if (isFemale) 1.02f else 0.90f) +
            fatDelta * (if (isFemale) 0.34f else 0.24f) +
            musDelta * 0.44f

        val calf = (BodyMeasurementZone.CALF.defaultFor(gender) * heightScale) +
            bmiDelta * 0.44f +
            fatDelta * 0.11f +
            musDelta * 0.28f

        return BodyMeasurements(
            chestCm = chest.coerceIn(BodyMeasurementZone.CHEST.minCm, BodyMeasurementZone.CHEST.maxCm),
            waistCm = waist.coerceIn(BodyMeasurementZone.WAIST.minCm, BodyMeasurementZone.WAIST.maxCm),
            hipCm = hip.coerceIn(BodyMeasurementZone.HIP.minCm, BodyMeasurementZone.HIP.maxCm),
            armCm = arm.coerceIn(BodyMeasurementZone.ARM.minCm, BodyMeasurementZone.ARM.maxCm),
            thighCm = thigh.coerceIn(BodyMeasurementZone.THIGH.minCm, BodyMeasurementZone.THIGH.maxCm),
            calfCm = calf.coerceIn(BodyMeasurementZone.CALF.minCm, BodyMeasurementZone.CALF.maxCm)
        )
    }

    /**
     * Adapts existing (possibly manually entered) measurements from an old body state to a new
     * body state while preserving the user's personal zone-by-zone proportion ratios.
     */
    fun adapt(
        current: BodyMeasurements,
        oldEstimate: BodyMeasurements,
        newEstimate: BodyMeasurements
    ): BodyMeasurements {
        fun adaptZone(cur: Float, oldEst: Float, newEst: Float, zone: BodyMeasurementZone): Float {
            val safeOld = oldEst.coerceAtLeast(10f)
            val personalRatio = (cur / safeOld).coerceIn(0.76f, 1.34f)
            val delta = newEst - oldEst
            // Areas where the user naturally carries more volume (ratio > 1) respond slightly stronger to weight changes
            val distributionBias = personalRatio.toDouble().pow(1.25).toFloat()
            val adapted = cur + delta * distributionBias
            return adapted.coerceIn(zone.minCm, zone.maxCm)
        }

        return BodyMeasurements(
            chestCm = adaptZone(current.chestCm, oldEstimate.chestCm, newEstimate.chestCm, BodyMeasurementZone.CHEST),
            waistCm = adaptZone(current.waistCm, oldEstimate.waistCm, newEstimate.waistCm, BodyMeasurementZone.WAIST),
            hipCm = adaptZone(current.hipCm, oldEstimate.hipCm, newEstimate.hipCm, BodyMeasurementZone.HIP),
            armCm = adaptZone(current.armCm, oldEstimate.armCm, newEstimate.armCm, BodyMeasurementZone.ARM),
            thighCm = adaptZone(current.thighCm, oldEstimate.thighCm, newEstimate.thighCm, BodyMeasurementZone.THIGH),
            calfCm = adaptZone(current.calfCm, oldEstimate.calfCm, newEstimate.calfCm, BodyMeasurementZone.CALF)
        )
    }
}
