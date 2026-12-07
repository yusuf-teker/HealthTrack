package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.WaterEntry
import com.yusufteker.healthtrack.core.model.WeightEntry
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.calculateProteinTarget
import com.yusufteker.healthtrack.core.utils.calculateDaysBetween
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

enum class CalibrationConfidence { MEDIUM, HIGH }

sealed interface AdaptiveTdeeResult {
    data class InsufficientData(
        val loggedFoodDays: Int,
        val minFoodDays: Int = 7,
        val weightSpanDays: Int,
        val minWeightSpanDays: Int = 6,
        val weighInCount: Int
    ) : AdaptiveTdeeResult

    data class Calibrated(
        val estimatedTrueTdee: Int,
        val currentTargetCalories: Int,
        val recommendedTargetCalories: Int,
        val deltaFromCurrentTarget: Int,
        val avgDailyIntakeKcal: Int,
        val weeklyWeightChangeKg: Double,
        val analyzedFoodDays: Int,
        val spanDays: Int,
        val confidence: CalibrationConfidence,
        val explanationTr: String,
        val explanationEn: String
    ) : AdaptiveTdeeResult {
        fun localizedExplanation(language: AppLanguage): String =
            trEn(explanationTr, explanationEn, language)
    }
}

enum class CorrelationCategory {
    SLEEP_NUTRITION,
    WORKOUT_PROTEIN,
    HYDRATION_ADHERENCE,
    CARB_SCALE_SHIFT
}

enum class CorrelationTone { POSITIVE, INFO, ATTENTION }

data class CrossDomainCorrelation(
    val id: String,
    val category: CorrelationCategory,
    val badgeMetric: String,
    val titleTr: String,
    val titleEn: String,
    val detailTr: String,
    val detailEn: String,
    val tone: CorrelationTone,
    val sampleDays: Int
) {
    fun localizedTitle(language: AppLanguage): String = trEn(titleTr, titleEn, language)
    fun localizedDetail(language: AppLanguage): String = trEn(detailTr, detailEn, language)
}

/**
 * Deterministic intelligence engine for:
 * 1. Adaptive TDEE calibration using actual calorie intake vs smoothed scale trend.
 * 2. Cross-domain statistical correlations across sleep, workouts, hydration, nutrition & scale.
 */
object AdaptiveTelemetryEngine {

    private const val KCAL_PER_KG = 7700.0
    private const val MIN_VALID_FOOD_DAY_KCAL = 600
    private const val MIN_FOOD_DAYS = 7
    private const val MIN_WEIGHT_SPAN_DAYS = 6
    private const val MAX_SINGLE_JUMP_KCAL = 350

    fun calculateAdaptiveTdee(
        foodLogs: List<FoodLog>,
        weights: List<WeightEntry>,
        currentGoal: NutritionGoal,
        fitnessGoal: FitnessGoal,
        referenceDateIso: String
    ): AdaptiveTdeeResult {
        val foodCutoff = shiftDateIso(referenceDateIso, -20)
        val validFoodDays = foodLogs
            .filter { !it.isDeleted && it.date in foodCutoff..referenceDateIso && it.totalCalories >= MIN_VALID_FOOD_DAY_KCAL }
            .groupBy { it.date }
            .mapValues { (_, logs) -> logs.sumOf { it.totalCalories } }
            .filterValues { it >= MIN_VALID_FOOD_DAY_KCAL }

        val weightCutoff = shiftDateIso(referenceDateIso, -27)
        val validWeights = weights
            .filter { !it.isDeleted && it.date in weightCutoff..referenceDateIso && it.weightKg > 20.0 }
            .sortedBy { it.date }
            .groupBy { it.date }
            .map { (date, list) -> list.last().copy(date = date) }
            .sortedBy { it.date }

        val weightSpanDays = if (validWeights.size >= 2) {
            calculateDaysBetween(validWeights.first().date, validWeights.last().date)
        } else {
            0
        }

        if (validFoodDays.size < MIN_FOOD_DAYS || validWeights.size < 2 || weightSpanDays < MIN_WEIGHT_SPAN_DAYS) {
            return AdaptiveTdeeResult.InsufficientData(
                loggedFoodDays = validFoodDays.size,
                minFoodDays = MIN_FOOD_DAYS,
                weightSpanDays = weightSpanDays,
                minWeightSpanDays = MIN_WEIGHT_SPAN_DAYS,
                weighInCount = validWeights.size
            )
        }

        val firstDate = validWeights.first().date
        val lastDate = validWeights.last().date
        val startWindowEnd = shiftDateIso(firstDate, 3)
        val endWindowStart = shiftDateIso(lastDate, -3)

        val startCluster = validWeights.filter { it.date <= startWindowEnd }
        val endCluster = validWeights.filter { it.date >= endWindowStart }

        val startAvg = startCluster.map { it.weightKg }.average()
        val endAvg = endCluster.map { it.weightKg }.average()
        val startMidDate = startCluster[startCluster.size / 2].date
        val endMidDate = endCluster[endCluster.size / 2].date

        val effectiveSpanDays = calculateDaysBetween(startMidDate, endMidDate).coerceAtLeast(MIN_WEIGHT_SPAN_DAYS)
        val weightDeltaKg = endAvg - startAvg
        val weeklyWeightChangeKg = roundOneDecimal((weightDeltaKg / effectiveSpanDays) * 7.0)

        val avgDailyIntake = validFoodDays.values.average()
        val dailyEnergyBalance = (weightDeltaKg * KCAL_PER_KG) / effectiveSpanDays
        val estimatedTrueTdee = (avgDailyIntake - dailyEnergyBalance).roundToInt().coerceIn(1200, 4500)

        val goalOffset = when (fitnessGoal) {
            FitnessGoal.LOSE_WEIGHT -> -400
            FitnessGoal.BODY_RECOMP -> -200
            FitnessGoal.BUILD_MUSCLE -> 250
            FitnessGoal.MAINTAIN -> 0
        }

        val rawTarget = (estimatedTrueTdee + goalOffset).coerceIn(1300, 4200)
        val roundedRawTarget = roundToNearest50(rawTarget)
        val currentTarget = currentGoal.calories.coerceAtLeast(1200)
        val clampedDelta = (roundedRawTarget - currentTarget).coerceIn(-MAX_SINGLE_JUMP_KCAL, MAX_SINGLE_JUMP_KCAL)
        val recommendedTarget = roundToNearest50((currentTarget + clampedDelta).coerceIn(1300, 4200))
        val finalDelta = recommendedTarget - currentTarget

        val confidence = if (validFoodDays.size >= 12 && validWeights.size >= 4 && effectiveSpanDays >= 12) {
            CalibrationConfidence.HIGH
        } else {
            CalibrationConfidence.MEDIUM
        }

        val avgIntakeInt = avgDailyIntake.roundToInt()
        val trendTr = when {
            weeklyWeightChangeKg <= -0.1 -> "haftada ${formatSignedKg(weeklyWeightChangeKg)} kg verdin"
            weeklyWeightChangeKg >= 0.1 -> "haftada ${formatSignedKg(weeklyWeightChangeKg)} kg aldın"
            else -> "kilon sabit kaldı (${formatSignedKg(weeklyWeightChangeKg)} kg/hf)"
        }
        val trendEn = when {
            weeklyWeightChangeKg <= -0.1 -> "lost ${abs(weeklyWeightChangeKg)} kg/week"
            weeklyWeightChangeKg >= 0.1 -> "gained +${weeklyWeightChangeKg} kg/week"
            else -> "maintained weight (${formatSignedKg(weeklyWeightChangeKg)} kg/wk)"
        }

        val goalLabelTr = fitnessGoal.localizedTitle(AppLanguage.TR)
        val goalLabelEn = fitnessGoal.localizedTitle(AppLanguage.EN)

        val explanationTr = if (abs(finalDelta) >= 50) {
            "Son ${validFoodDays.size} günde ortalama $avgIntakeInt kcal alarak $trendTr. Gerçek günlük enerji harcaman ~$estimatedTrueTdee kcal hesaplandı; $goalLabelTr hedefin için $recommendedTarget kcal önerilir."
        } else {
            "Son ${validFoodDays.size} günde ortalama $avgIntakeInt kcal ile $trendTr. Gerçek harcaman ~$estimatedTrueTdee kcal ve mevcut $currentTarget kcal hedefin hedefinle uyumlu."
        }

        val explanationEn = if (abs(finalDelta) >= 50) {
            "Averaging $avgIntakeInt kcal over ${validFoodDays.size} days, you $trendEn. Your estimated true expenditure is ~$estimatedTrueTdee kcal/day — $recommendedTarget kcal is recommended for $goalLabelEn."
        } else {
            "Averaging $avgIntakeInt kcal over ${validFoodDays.size} days, you $trendEn. Your estimated true expenditure is ~$estimatedTrueTdee kcal/day and aligns well with your $currentTarget kcal target."
        }

        return AdaptiveTdeeResult.Calibrated(
            estimatedTrueTdee = estimatedTrueTdee,
            currentTargetCalories = currentTarget,
            recommendedTargetCalories = recommendedTarget,
            deltaFromCurrentTarget = finalDelta,
            avgDailyIntakeKcal = avgIntakeInt,
            weeklyWeightChangeKg = weeklyWeightChangeKg,
            analyzedFoodDays = validFoodDays.size,
            spanDays = effectiveSpanDays,
            confidence = confidence,
            explanationTr = explanationTr,
            explanationEn = explanationEn
        )
    }

    fun discoverCorrelations(
        foodLogs: List<FoodLog>,
        workouts: List<WorkoutLog>,
        weights: List<WeightEntry>,
        waters: List<WaterEntry>,
        sleepRecords: List<DeviceSleepRecord>,
        goal: NutritionGoal,
        fitnessGoal: FitnessGoal,
        userWeightKg: Double,
        referenceDateIso: String
    ): List<CrossDomainCorrelation> {
        val cutoff = shiftDateIso(referenceDateIso, -29)

        val foodByDate = foodLogs
            .filter { !it.isDeleted && it.date in cutoff..referenceDateIso && it.totalCalories >= MIN_VALID_FOOD_DAY_KCAL }
            .groupBy { it.date }
            .mapValues { (_, logs) ->
                val items = logs.flatMap { it.items }
                DailyFoodStats(
                    calories = logs.sumOf { it.totalCalories },
                    proteinG = items.sumOf { it.proteinG },
                    carbsG = items.sumOf { it.carbsG }
                )
            }

        val workoutDates = workouts
            .filter { !it.isDeleted && !it.isDailySteps && it.date in cutoff..referenceDateIso }
            .map { it.date }
            .toSet()

        val waterByDate = waters
            .filter { it.date in cutoff..referenceDateIso && it.amountMl > 0 }
            .associateBy { it.date }

        val sleepByDate = sleepRecords
            .filter { it.date in cutoff..referenceDateIso && it.totalSleepMinutes > 0 }
            .associateBy { it.date }

        val weightByDate = weights
            .filter { !it.isDeleted && it.date in cutoff..referenceDateIso && it.weightKg > 20.0 }
            .associateBy { it.date }

        val targetProteinG = calculateProteinTarget(userWeightKg.takeIf { it > 0.0 } ?: 72.0, fitnessGoal)
        val targetCalories = goal.calories.coerceAtLeast(1200)
        val targetCarbsG = goal.carbsG.coerceAtLeast(80.0)

        val results = mutableListOf<CrossDomainCorrelation>()

        // 1. Sleep x Nutrition
        val shortSleepDays = foodByDate.entries.filter { (date, _) ->
            val sleep = sleepByDate[date]?.totalSleepMinutes ?: return@filter false
            sleep < 390
        }.map { it.value }
        val goodSleepDays = foodByDate.entries.filter { (date, _) ->
            val sleep = sleepByDate[date]?.totalSleepMinutes ?: return@filter false
            sleep >= 420
        }.map { it.value }

        if (shortSleepDays.size >= 2 && goodSleepDays.size >= 2) {
            val shortAvgCal = shortSleepDays.map { it.calories }.average()
            val goodAvgCal = goodSleepDays.map { it.calories }.average()
            val calDiff = (shortAvgCal - goodAvgCal).roundToInt()

            val shortAvgCarbs = shortSleepDays.map { it.carbsG }.average()
            val goodAvgCarbs = goodSleepDays.map { it.carbsG }.average()
            val carbDiff = (shortAvgCarbs - goodAvgCarbs).roundToInt()

            if (abs(calDiff) >= 150 || abs(carbDiff) >= 20) {
                val sampleDays = shortSleepDays.size + goodSleepDays.size
                val metric = if (abs(calDiff) >= 150) {
                    "${if (calDiff > 0) "+" else ""}$calDiff kcal"
                } else {
                    "${if (carbDiff > 0) "+" else ""}${carbDiff}g karb"
                }
                val tone = if (calDiff > 0 || carbDiff > 0) CorrelationTone.ATTENTION else CorrelationTone.INFO
                results.add(
                    CrossDomainCorrelation(
                        id = "corr_sleep_nutrition",
                        category = CorrelationCategory.SLEEP_NUTRITION,
                        badgeMetric = metric,
                        titleTr = "Uyku × Beslenme İlişkisi",
                        titleEn = "Sleep × Nutrition Link",
                        detailTr = if (calDiff >= 150) {
                            "6.5 saatten az uyuduğun günlerde iyi uyuduğun günlere kıyasla ortalama +$calDiff kcal ve ${if (carbDiff >= 0) "+$carbDiff" else "$carbDiff"}g karbonhidrat daha fazla alıyorsun."
                        } else if (carbDiff >= 20) {
                            "Az uyuduğun günlerde karbonhidrat tüketimin ortalama +${carbDiff}g artıyor."
                        } else {
                            "7+ saat uyuduğun günlerde kalori kontrolün ortalama ${abs(calDiff)} kcal daha dengeli."
                        },
                        detailEn = if (calDiff >= 150) {
                            "On days with <6.5h sleep, you consume an average of +$calDiff kcal and ${if (carbDiff >= 0) "+$carbDiff" else "$carbDiff"}g carbs compared to well-rested days."
                        } else if (carbDiff >= 20) {
                            "On shorter sleep nights, your carb intake rises by +${carbDiff}g on average."
                        } else {
                            "On 7h+ sleep days, your calorie control stays ${abs(calDiff)} kcal tighter on average."
                        },
                        tone = tone,
                        sampleDays = sampleDays
                    )
                )
            }
        }

        // 2. Workout x Protein
        val workoutFoodDays = foodByDate.entries.filter { it.key in workoutDates }.map { it.value }
        val restFoodDays = foodByDate.entries.filter { it.key !in workoutDates }.map { it.value }
        if (workoutFoodDays.size >= 2 && restFoodDays.size >= 2) {
            val workoutProAvg = workoutFoodDays.map { it.proteinG }.average().roundToInt()
            val restProAvg = restFoodDays.map { it.proteinG }.average().roundToInt()
            val proDiff = workoutProAvg - restProAvg
            val workoutHitPct = ((workoutFoodDays.count { it.proteinG >= targetProteinG * 0.85 }.toDouble() / workoutFoodDays.size) * 100.0).roundToInt()
            val restHitPct = ((restFoodDays.count { it.proteinG >= targetProteinG * 0.85 }.toDouble() / restFoodDays.size) * 100.0).roundToInt()

            if (abs(proDiff) >= 10 || abs(workoutHitPct - restHitPct) >= 12) {
                val sampleDays = workoutFoodDays.size + restFoodDays.size
                results.add(
                    CrossDomainCorrelation(
                        id = "corr_workout_protein",
                        category = CorrelationCategory.WORKOUT_PROTEIN,
                        badgeMetric = if (proDiff >= 0) "+${proDiff}g P" else "${proDiff}g P",
                        titleTr = "Antrenman × Protein Disiplini",
                        titleEn = "Workout × Protein Consistency",
                        detailTr = if (proDiff >= 0) {
                            "Antrenman günlerinde protein alımın dinlenme günlerine göre +${proDiff}g daha yüksek (%$workoutHitPct vs %$restHitPct hedef uyumu)."
                        } else {
                            "Antrenman günlerinde protein alımın dinlenme günlerinin ${abs(proDiff)}g gerisinde kalıyor; spor sonrası toparlanma için ekstra protein ekle."
                        },
                        detailEn = if (proDiff >= 0) {
                            "On workout days your protein averages +${proDiff}g higher than rest days ($workoutHitPct% vs $restHitPct% target hit rate)."
                        } else {
                            "On workout days your protein averages ${abs(proDiff)}g lower than rest days — add extra post-workout protein for recovery."
                        },
                        tone = if (proDiff >= 0) CorrelationTone.POSITIVE else CorrelationTone.ATTENTION,
                        sampleDays = sampleDays
                    )
                )
            }
        }

        // 3. Hydration x Calorie Adherence
        val hydratedFoodDays = foodByDate.entries.filter { (date, _) ->
            val w = waterByDate[date] ?: return@filter false
            val target = w.targetMl.coerceAtLeast(1500)
            w.amountMl >= target * 0.8
        }.map { it.value }
        val lowWaterFoodDays = foodByDate.entries.filter { (date, _) ->
            val w = waterByDate[date]
            val target = (w?.targetMl ?: 2500).coerceAtLeast(1500)
            val amt = w?.amountMl ?: 0
            amt > 0 && amt < target * 0.6
        }.map { it.value }

        if (hydratedFoodDays.size >= 2 && lowWaterFoodDays.size >= 2) {
            val hydAvgCal = hydratedFoodDays.map { it.calories }.average().roundToInt()
            val lowAvgCal = lowWaterFoodDays.map { it.calories }.average().roundToInt()
            val calDiff = lowAvgCal - hydAvgCal
            val hydAdherencePct = ((hydratedFoodDays.count { it.calories <= targetCalories + 100 }.toDouble() / hydratedFoodDays.size) * 100.0).roundToInt()
            val lowAdherencePct = ((lowWaterFoodDays.count { it.calories <= targetCalories + 100 }.toDouble() / lowWaterFoodDays.size) * 100.0).roundToInt()

            if (abs(calDiff) >= 150 || (hydAdherencePct - lowAdherencePct) >= 12) {
                val sampleDays = hydratedFoodDays.size + lowWaterFoodDays.size
                results.add(
                    CrossDomainCorrelation(
                        id = "corr_hydration_adherence",
                        category = CorrelationCategory.HYDRATION_ADHERENCE,
                        badgeMetric = if (calDiff >= 150) "-$calDiff kcal" else "%$hydAdherencePct uyum",
                        titleTr = "Hidrasyon × Kalori Kontrolü",
                        titleEn = "Hydration × Calorie Control",
                        detailTr = if (calDiff >= 150) {
                            "Su hedefinin %80+ tamamlandığı günlerde az su içtiğin günlere göre ortalama $calDiff kcal daha az tüketiyorsun."
                        } else {
                            "İyi hidrasyon günlerinde kalori hedefine uyum oranın %$hydAdherencePct (düşük su günlerinde %$lowAdherencePct)."
                        },
                        detailEn = if (calDiff >= 150) {
                            "On well-hydrated days (80%+ water target), you consume an average of $calDiff kcal less than low-water days."
                        } else {
                            "On well-hydrated days your calorie target adherence is $hydAdherencePct% vs $lowAdherencePct% on low-water days."
                        },
                        tone = CorrelationTone.POSITIVE,
                        sampleDays = sampleDays
                    )
                )
            }
        }

        // 4. High-Carb / Surplus x Next-Day Scale Shift
        val highCarbShifts = mutableListOf<Double>()
        val normalShifts = mutableListOf<Double>()
        foodByDate.forEach { (date, stats) ->
            val todayWeight = weightByDate[date]?.weightKg ?: return@forEach
            val nextDate = shiftDateIso(date, 1)
            val nextWeight = weightByDate[nextDate]?.weightKg ?: return@forEach
            val shift = nextWeight - todayWeight
            if (stats.carbsG > targetCarbsG * 1.15 || stats.calories > targetCalories + 250) {
                highCarbShifts.add(shift)
            } else {
                normalShifts.add(shift)
            }
        }
        if (highCarbShifts.size >= 2 && normalShifts.size >= 2) {
            val highAvgShift = highCarbShifts.average()
            val normalAvgShift = normalShifts.average()
            val diffKg = roundOneDecimal(highAvgShift - normalAvgShift)
            if (diffKg >= 0.2) {
                val sampleDays = highCarbShifts.size + normalShifts.size
                results.add(
                    CrossDomainCorrelation(
                        id = "corr_carb_scale_shift",
                        category = CorrelationCategory.CARB_SCALE_SHIFT,
                        badgeMetric = "+${diffKg} kg",
                        titleTr = "Karbonhidrat × Ertesi Sabah Tartısı",
                        titleEn = "Carbs × Next-Morning Scale Shift",
                        detailTr = "Yüksek karbonhidrat/kalorili günlerin ertesi sabahında tartı normal günlere kıyasla ortalama +$diffKg kg yüksek çıkıyor (geçici glikojen/su tutumu).",
                        detailEn = "After higher-carb or surplus days, the next-morning scale averages +$diffKg kg higher than normal days (temporary glycogen/water retention).",
                        tone = CorrelationTone.INFO,
                        sampleDays = sampleDays
                    )
                )
            }
        }

        return results.take(4)
    }

    private data class DailyFoodStats(
        val calories: Int,
        val proteinG: Double,
        val carbsG: Double
    )

    private fun roundToNearest50(value: Int): Int = ((value + 25) / 50) * 50

    private fun roundOneDecimal(value: Double): Double = round(value * 10.0) / 10.0

    private fun formatSignedKg(value: Double): String = if (value > 0) "+$value" else value.toString()
}
