package com.yusufteker.healthtrack.feature.body.presentation

import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

enum class BodyGender {
    MALE,
    FEMALE
}

enum class BodyVisualMode(
    val labelTr: String,
    val labelEn: String
) {
    SCULPT("3D", "3D"),
    MUSCLE("Kas", "Muscle"),
    SCAN("Tarama", "Scan")
}

enum class BodyMeasurementZone(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val minCm: Float,
    val maxCm: Float,
    val defaultMaleCm: Float,
    val defaultFemaleCm: Float
) {
    CHEST("CHEST", "Göğüs", "Chest", 70f, 145f, 98f, 88f),
    WAIST("WAIST", "Bel", "Waist", 54f, 135f, 82f, 68f),
    HIP("HIP", "Kalça", "Hips", 74f, 145f, 96f, 95f),
    ARM("ARM", "Kol", "Arm", 22f, 54f, 35f, 27f),
    THIGH("THIGH", "Bacak", "Thigh", 40f, 82f, 56f, 53f),
    CALF("CALF", "Baldır", "Calf", 26f, 52f, 37f, 34f);

    fun defaultFor(gender: BodyGender): Float =
        if (gender == BodyGender.FEMALE) defaultFemaleCm else defaultMaleCm
}

data class BodyHistorySnapshot(
    val dateIso: String,
    val weightKg: Float,
    val bodyFatPercent: Float,
    val musclePercent: Float
)

data class BodyState(
    val gender: BodyGender = BodyGender.MALE,
    val heightCm: Float = 176f,
    val weightKg: Float = 75f,
    val bodyFatPercent: Float = 17f,
    val musclePercent: Float = 42f,
    val waterIntakeLiters: Float = 1.6f,
    val proteinIntakeGrams: Float = 95f,
    val targetWaterLiters: Float = 2.5f,
    val fitnessGoal: FitnessGoal = FitnessGoal.MAINTAIN,
    val loggedWaterLiters: Float = 1.6f,
    val loggedProteinGrams: Float = 95f,
    val isUsingCustomNutritionAvg: Boolean = false,
    val hasUnsavedNutritionAvg: Boolean = false,
    val visualMode: BodyVisualMode = BodyVisualMode.SCULPT,
    val age: Int = 26,
    val chestCm: Float = 98f,
    val waistCm: Float = 82f,
    val hipCm: Float = 96f,
    val armCm: Float = 35f,
    val thighCm: Float = 56f,
    val calfCm: Float = 37f,
    val activeMeasurementZone: BodyMeasurementZone? = null,
    val hasCustomMeasurements: Boolean = false,
    val hasUnsavedMeasurements: Boolean = false,
    val profileHeightCm: Float = 176f,
    val profileWeightKg: Float = 75f,
    val profileBodyFatPercent: Float = 17f,
    val profileMusclePercent: Float = 42f,
    val profileChestCm: Float = 98f,
    val profileWaistCm: Float = 82f,
    val profileHipCm: Float = 96f,
    val profileArmCm: Float = 35f,
    val profileThighCm: Float = 56f,
    val profileCalfCm: Float = 37f,
    val historyTimeline: List<BodyHistorySnapshot> = emptyList(),
    val selectedHistoryIndex: Int = 0
) {
    val hasHistoryTimeline: Boolean
        get() = historyTimeline.size >= 2

    val isViewingHistory: Boolean
        get() = hasHistoryTimeline && selectedHistoryIndex in 0 until historyTimeline.lastIndex

    val selectedSnapshotDateIso: String?
        get() = historyTimeline.getOrNull(selectedHistoryIndex)?.dateIso

    val weightDeltaFromFirstKg: Float?
        get() {
            if (historyTimeline.size < 2) return null
            val first = historyTimeline.first().weightKg
            val current = historyTimeline.getOrNull(selectedHistoryIndex)?.weightKg ?: weightKg
            return current - first
        }

    val bmi: Float
        get() {
            val hMeters = (heightCm / 100f).coerceAtLeast(1.0f)
            return weightKg / hMeters.pow(2)
        }

    val leanMassKg: Float
        get() = (weightKg * (1f - bodyFatPercent / 100f)).coerceAtLeast(20f)

    val muscleMassKg: Float
        get() = (weightKg * (musclePercent / 100f)).coerceAtLeast(10f)

    val fatMassKg: Float
        get() = (weightKg * (bodyFatPercent / 100f)).coerceAtLeast(2f)

    val otherMassPercent: Float
        get() = (100f - bodyFatPercent - musclePercent).coerceAtLeast(5f)

    fun measurementValue(zone: BodyMeasurementZone): Float = when (zone) {
        BodyMeasurementZone.CHEST -> chestCm
        BodyMeasurementZone.WAIST -> waistCm
        BodyMeasurementZone.HIP -> hipCm
        BodyMeasurementZone.ARM -> armCm
        BodyMeasurementZone.THIGH -> thighCm
        BodyMeasurementZone.CALF -> calfCm
    }

    fun currentMeasurements(): BodyMeasurements = BodyMeasurements(
        chestCm = chestCm,
        waistCm = waistCm,
        hipCm = hipCm,
        armCm = armCm,
        thighCm = thighCm,
        calfCm = calfCm
    )

    fun profileMeasurements(): BodyMeasurements = BodyMeasurements(
        chestCm = profileChestCm,
        waistCm = profileWaistCm,
        hipCm = profileHipCm,
        armCm = profileArmCm,
        thighCm = profileThighCm,
        calfCm = profileCalfCm
    )

    private val recommendedMeasurements: BodyMeasurements
        get() = BodyAnthropometry.estimate(gender, heightCm, weightKg, bodyFatPercent, musclePercent)

    val isMeasurementsAtRecommended: Boolean
        get() {
            val rec = recommendedMeasurements
            return abs(chestCm - rec.chestCm) < 0.4f &&
                abs(waistCm - rec.waistCm) < 0.4f &&
                abs(hipCm - rec.hipCm) < 0.4f &&
                abs(armCm - rec.armCm) < 0.3f &&
                abs(thighCm - rec.thighCm) < 0.4f &&
                abs(calfCm - rec.calfCm) < 0.3f
        }

    // ── Normalized 3D Morph Target Weights & True 3D Volume Scales ────────
    // Global morphs (fat, muscle, height, belly, torso) drive the natural recommended physique.
    // Regional zone morphs apply the user's custom deviation from recommendedMeasurements
    // plus anatomical compensation where GLB global morphs under-cover (notably calves,
    // since fat_high stops at y=0.39m), preventing double-stacking on arms & upper thighs.
    val femaleMorph: Float get() = if (gender == BodyGender.FEMALE) 1f else 0f
    val heightMorph: Float get() = ((heightCm - 173f) / 38f).coerceIn(-0.75f, 0.85f)

    private val bmiExcess: Float get() = ((bmi - 25.0f) / 14f).coerceAtLeast(0f)
    private val bmiDeficit: Float get() = ((20.0f - bmi) / 7f).coerceAtLeast(0f)

    val fatMorph: Float
        get() {
            val fromFat = (bodyFatPercent - (if (gender == BodyGender.FEMALE) 22f else 17f)) / 14f
            val fromBmi = (bmi - 23f) / 12f
            return (fromFat * 0.55f + fromBmi * 0.65f).coerceIn(-1.05f, 1.35f)
        }

    val muscleMorph: Float
        get() = ((musclePercent - (if (gender == BodyGender.FEMALE) 35f else 40f)) / 14f).coerceIn(-0.95f, 1.05f)

    private val globalMassBias: Float
        get() = ((bmi - 23f) / 14f).coerceIn(-0.65f, 1.15f)

    val chestMorph: Float
        get() {
            val customDelta = chestCm - recommendedMeasurements.chestCm
            val base = globalMassBias * 0.25f + muscleMorph * 0.22f
            return (base + customDelta / 16f).coerceIn(-1.40f, 2.80f)
        }

    val waistMorph: Float
        get() {
            val customDelta = waistCm - recommendedMeasurements.waistCm
            val base = globalMassBias * 0.35f + fatMorph.coerceAtLeast(0f) * 0.25f
            return (base + customDelta / 18f).coerceIn(-1.40f, 2.60f)
        }

    val hipMorph: Float
        get() {
            val customDelta = hipCm - recommendedMeasurements.hipCm
            val base = globalMassBias * 0.35f + fatMorph.coerceAtLeast(0f) * 0.20f
            return (base + customDelta / 17f).coerceIn(-1.40f, 2.80f)
        }

    val armMorph: Float
        get() {
            val customDelta = armCm - recommendedMeasurements.armCm
            // fat_high + muscle_high already build upper arms strongly; keep baseline minimal
            val base = globalMassBias * 0.10f
            return (base + customDelta / 6.5f).coerceIn(-1.35f, 2.80f)
        }

    val thighMorph: Float
        get() {
            val customDelta = thighCm - recommendedMeasurements.thighCm
            // fat_high + muscle_high already build upper thighs strongly; keep baseline subtle
            val base = globalMassBias * 0.14f
            return (base + customDelta / 9.5f).coerceIn(-1.35f, 2.80f)
        }

    val calfMorph: Float
        get() {
            val customDelta = calfCm - recommendedMeasurements.calfCm
            // GLB's fat_high ends above the knee (y=0.39m), so give calves a matching
            // proportional baseline so lower legs stay balanced with upper thighs
            val base = globalMassBias * 0.65f + muscleMorph * 0.30f
            return (base + customDelta / 5.5f).coerceIn(-1.35f, 2.80f)
        }

    val bellyMorph: Float
        get() {
            val customWaistOver = ((waistCm - recommendedMeasurements.waistCm) / 28f).coerceAtLeast(0f)
            val fromFat = ((bodyFatPercent - (if (gender == BodyGender.FEMALE) 26f else 21f)) / 24f).coerceAtLeast(0f)
            return (bmiExcess * 0.38f + fromFat * 0.35f + customWaistOver * 0.65f).coerceIn(0f, 1.05f)
        }

    val torsoDepthMorph: Float
        get() {
            val customWaistOver = ((waistCm - recommendedMeasurements.waistCm) / 32f).coerceAtLeast(0f)
            return (bmiExcess * 0.25f + customWaistOver * 0.45f).coerceIn(0f, 0.80f)
        }

    val torsoWideMorph: Float
        get() {
            val customChestOver = ((chestCm - recommendedMeasurements.chestCm) / 30f).coerceAtLeast(0f)
            return (bmiExcess * 0.28f + customChestOver * 0.45f).coerceIn(0f, 0.85f)
        }

    val scaleY3D: Float
        get() {
            val norm = ((heightCm - 145f) / (210f - 145f)).coerceIn(0f, 1f)
            return 0.92f + norm * 0.14f
        }

    val scaleX3D: Float
        get() = (1.0f + (bmiExcess * 0.09f).coerceAtMost(0.18f) - (bmiDeficit * 0.07f).coerceAtMost(0.09f))
            .coerceIn(0.90f, 1.18f)

    val scaleZ3D: Float
        get() = (1.0f + (bmiExcess * 0.11f).coerceAtMost(0.20f) - (bmiDeficit * 0.07f).coerceAtMost(0.09f))
            .coerceIn(0.90f, 1.20f)

    val waterProgress: Float
        get() = (waterIntakeLiters / targetWaterLiters.coerceAtLeast(1f)).coerceIn(0f, 1f)

    val waterNeededLiters: Float
        get() = (targetWaterLiters - waterIntakeLiters).coerceAtLeast(0f)

    /** Recommended daily protein in grams — uses the exact same [calculateProteinTarget] formula as Food tab */
    val targetProteinGrams: Float
        get() = calculateProteinTarget(
            weightKg = weightKg.toDouble(),
            goal = fitnessGoal,
            bodyFatPercent = bodyFatPercent.toDouble()
        ).toFloat()

    val proteinProgress: Float
        get() = (proteinIntakeGrams / targetProteinGrams).coerceIn(0f, 1f)

    val proteinNeededGrams: Int
        get() = (targetProteinGrams - proteinIntakeGrams).coerceAtLeast(0f).roundToInt()
}

sealed interface BodyIntent {
    data object OnBackPressed : BodyIntent
    data class OnWaterIntakeChanged(val waterLiters: Float) : BodyIntent
    data class OnProteinIntakeChanged(val proteinGrams: Float) : BodyIntent
    data object OnSaveNutritionAvg : BodyIntent
    data object OnResetNutritionAvgToAuto : BodyIntent
    data class OnMeasurementChanged(val zone: BodyMeasurementZone, val valueCm: Float) : BodyIntent
    data class OnActiveZoneChanged(val zone: BodyMeasurementZone?) : BodyIntent
    data object OnSaveMeasurements : BodyIntent
    data object OnResetMeasurementsToRecommended : BodyIntent
    data class OnSelectHistoryIndex(val index: Int) : BodyIntent
}

sealed interface BodyEffect {
    data object Close : BodyEffect
}
