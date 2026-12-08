package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable

@Serializable
enum class FitnessGoal(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val proteinMultiplier: Double
) {
    LOSE_WEIGHT(
        id = "LOSE_WEIGHT",
        titleTr = "Kilo Verme",
        titleEn = "Fat Loss",
        subtitleTr = "Yağ yakımı & kas koruma (1.2x)",
        subtitleEn = "Fat loss & muscle retention (1.2x)",
        proteinMultiplier = 1.2
    ),
    BODY_RECOMP(
        id = "BODY_RECOMP",
        titleTr = "Yağ Yak & Kas Yap",
        titleEn = "Body Recomp",
        subtitleTr = "Hafif açıkla yağ yakımı & kas artışı (1.6x)",
        subtitleEn = "Lean fat loss & muscle gain (1.6x)",
        proteinMultiplier = 1.6
    ),
    MAINTAIN(
        id = "MAINTAIN",
        titleTr = "Sabit Kalma",
        titleEn = "Maintain",
        subtitleTr = "Kilo & form koruma (1.0x)",
        subtitleEn = "Weight & shape maintenance (1.0x)",
        proteinMultiplier = 1.0
    ),
    BUILD_MUSCLE(
        id = "BUILD_MUSCLE",
        titleTr = "Kaslanma",
        titleEn = "Build Muscle",
        subtitleTr = "Hipertrofi & kas kazanımı (1.4x)",
        subtitleEn = "Hypertrophy & muscle gain (1.4x)",
        proteinMultiplier = 1.4
    );

    val title: String
        get() = localizedTitle()

    val subtitle: String
        get() = localizedSubtitle()

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromId(id: String?): FitnessGoal =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MAINTAIN
    }
}

/**
 * Biometric profile snapshot used for personalized BMR, macro targets,
 * starting workout loads, joint-friendly exercise selection, and calorie burn.
 */
@Serializable
data class UserBiometrics(
    val weightKg: Double = 75.0,
    val heightCm: Double = 175.0,
    val age: Int = 28,
    val gender: String = "MALE",
    val bodyFatPercent: Double? = null,
    val muscleMassKg: Double? = null,
    val musclePercent: Double? = null
) {
    val safeWeightKg: Double
        get() = if (weightKg > 30.0) weightKg else 75.0

    val safeHeightCm: Double
        get() = if (heightCm > 100.0) heightCm else 175.0

    val safeAge: Int
        get() = if (age in 12..100) age else 28

    val isFemale: Boolean
        get() = gender.equals("FEMALE", ignoreCase = true)

    val bmi: Double
        get() {
            val hm = safeHeightCm / 100.0
            return safeWeightKg / (hm * hm)
        }

    val leanBodyMassKg: Double?
        get() = bodyFatPercent
            ?.takeIf { it in 4.0..65.0 }
            ?.let { safeWeightKg * (1.0 - it / 100.0) }

    val effectiveMusclePercent: Double?
        get() = musclePercent?.takeIf { it in 15.0..70.0 }
            ?: muscleMassKg?.takeIf { it in 10.0..90.0 }?.let { (it / safeWeightKg) * 100.0 }

    val isHighBodyFat: Boolean
        get() = when {
            bodyFatPercent != null -> if (isFemale) bodyFatPercent >= 33.0 else bodyFatPercent >= 25.0
            else -> bmi >= 29.5
        }

    val isLowMuscleRatio: Boolean
        get() {
            val mp = effectiveMusclePercent ?: return false
            return if (isFemale) mp < 30.0 else mp < 37.0
        }

    val needsJointProtection: Boolean
        get() = safeAge >= 45 || isHighBodyFat || bmi >= 30.0
}

/**
 * Calculates recommended daily protein in grams based on body weight, fitness goal,
 * and optional body fat percentage.
 * - Without body fat: uses body weight × goal.proteinMultiplier.
 * - With elevated body fat (>25%): anchors protein to Lean Body Mass (LBM) so overweight
 *   users don't receive unrealistically high protein targets, while leaner athletes get
 *   optimal lean-mass protein synthesis support.
 */
fun calculateProteinTarget(
    weightKg: Double,
    goal: FitnessGoal,
    bodyFatPercent: Double? = null
): Double {
    val safeWeight = if (weightKg > 0.0) weightKg else 70.0
    val rawGrams = if (bodyFatPercent != null && bodyFatPercent in 5.0..60.0) {
        val lbm = safeWeight * (1.0 - bodyFatPercent / 100.0)
        val lbmMultiplier = when (goal) {
            FitnessGoal.LOSE_WEIGHT -> 1.65
            FitnessGoal.BODY_RECOMP -> 2.1
            FitnessGoal.MAINTAIN -> 1.3
            FitnessGoal.BUILD_MUSCLE -> 1.9
        }
        (lbm * lbmMultiplier).coerceIn(safeWeight * 0.85, safeWeight * 2.2)
    } else {
        safeWeight * goal.proteinMultiplier
    }
    return kotlin.math.round(rawGrams * 10) / 10.0
}

/**
 * Daily calorie target:
 * - Uses Katch-McArdle BMR (370 + 21.6 × LBM) when bodyFatPercent is known (more accurate for
 *   differing muscle/fat compositions at the same body weight).
 * - Falls back to Mifflin-St Jeor BMR when bodyFatPercent is unknown.
 * - Multiplied by sedentary baseline (1.2) because explicit workouts and step calories are already
 *   tracked and added separately to daily calorie balance, plus goal offset (with body-fat-aware Body Recomp deficit).
 * Rounded to the nearest 50 kcal.
 */
fun calculateCalorieTarget(
    weightKg: Double,
    heightCm: Double,
    age: Int,
    gender: String,
    goal: FitnessGoal,
    bodyFatPercent: Double? = null
): Int {
    val w = if (weightKg > 0.0) weightKg else 70.0
    val h = if (heightCm > 0.0) heightCm else 175.0
    val a = if (age > 0) age else 26
    val isFemale = gender.equals("FEMALE", ignoreCase = true)
    val bmr = if (bodyFatPercent != null && bodyFatPercent in 5.0..60.0) {
        val lbm = w * (1.0 - bodyFatPercent / 100.0)
        370.0 + 21.6 * lbm
    } else {
        10.0 * w + 6.25 * h - 5.0 * a + if (isFemale) -161.0 else 5.0
    }
    val tdee = bmr * 1.2
    val offset = when (goal) {
        FitnessGoal.LOSE_WEIGHT -> -400
        FitnessGoal.BODY_RECOMP -> when {
            bodyFatPercent == null -> -200
            (isFemale && bodyFatPercent >= 33.0) || (!isFemale && bodyFatPercent >= 25.0) -> -250
            (isFemale && bodyFatPercent <= 22.0) || (!isFemale && bodyFatPercent <= 14.0) -> -150
            else -> -200
        }
        FitnessGoal.MAINTAIN -> 0
        FitnessGoal.BUILD_MUSCLE -> 300
    }
    val raw = (tdee + offset).coerceIn(1200.0, 4500.0)
    return (kotlin.math.round(raw / 50.0) * 50).toInt()
}

data class MacroTargets(val calories: Int, val proteinG: Double, val carbsG: Double, val fatG: Double)

/** Protein from body weight (or LBM when bodyFatPercent is known) × goal multiplier, fat = 25% of calories, carbs = remainder. */
fun calculateMacroTargets(
    weightKg: Double,
    heightCm: Double,
    age: Int,
    gender: String,
    goal: FitnessGoal,
    bodyFatPercent: Double? = null
): MacroTargets {
    val calories = calculateCalorieTarget(weightKg, heightCm, age, gender, goal, bodyFatPercent)
    val protein = calculateProteinTarget(weightKg, goal, bodyFatPercent)
    val fat = kotlin.math.round(calories * 0.25 / 9.0)
    val carbs = kotlin.math.round(((calories - protein * 4.0 - fat * 9.0) / 4.0).coerceAtLeast(50.0))
    return MacroTargets(calories, protein, carbs, fat)
}

@Serializable
data class NutritionGoal(
    val id: String,
    val userId: Int,
    val calories: Int = 2000,
    val proteinG: Double = 80.0,
    val carbsG: Double = 250.0,
    val fatG: Double = 65.0,
    val fiberG: Double = 30.0,
    val vitaminCMg: Double = 90.0,
    val vitaminDUg: Double = 15.0,
    val vitaminB12Ug: Double = 2.4,
    val ironMg: Double = 14.0,
    val calciumMg: Double = 1000.0,
    val magnesiumMg: Double = 350.0,
    val fitnessGoal: String = FitnessGoal.MAINTAIN.id,
    val heightCm: Double? = null,
    val age: Int? = null,
    val gender: String? = null,
    val updatedAt: Long = 0L,
    val isDeleted: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.PENDING
) {
    val parsedFitnessGoal: FitnessGoal
        get() = FitnessGoal.fromId(fitnessGoal)
}

@Serializable
data class NutrientProgress(
    val key: String,
    val label: String,
    val current: Double,
    val target: Double,
    val unit: String,
    val colorHex: String
) {
    val percentage: Float
        get() = if (target > 0) ((current / target) * 100).toFloat().coerceIn(0f, 100f) else 0f
}

@Serializable
data class WaterEntry(
    val date: String, // YYYY-MM-DD
    val userId: Int,
    val amountMl: Int,
    val targetMl: Int = 2500,
    val updatedAt: Long = 0L,
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

@Serializable
data class SmartMealSuggestion(
    val id: String,
    val title: String,
    val subtitle: String,
    val tags: List<String> = emptyList(), // e.g. "Az Malzemeli", "Kolay (<10 dk)", "Lif Deposu", "Son 3 gündür yemediniz"
    val prepTimeMinutes: Int = 10,
    val ingredients: List<String> = emptyList(),
    val calories: Int,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val keyMicros: List<Micronutrient> = emptyList(),
    val instructions: String? = null,
    val matchedFavorites: List<String> = emptyList()
)

@Serializable
data class NutrientSynergyTip(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String = "synergy",
    val highlightNutrient: String
)
