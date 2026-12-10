package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.network.HealthApiClient
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.formatWeekRangeTr
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Generates personalized Daily and Weekly AI Health, Nutrition & Workout Reports.
 */
@Suppress("UNUSED_PARAMETER")
class HealthReportAiGenerator(
    private val apiClient: HealthApiClient
) {

    suspend fun generateDailyReport(
        userId: Int,
        dateIso: String,
        foodLogs: List<FoodLog>,
        workoutLogs: List<WorkoutLog>,
        weights: List<WeightEntry>,
        goal: NutritionGoal,
        fitnessGoal: FitnessGoal,
        userWeightKg: Double,
        targetWeightKg: Double,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): HealthAiReport {
        val dayFoods = foodLogs.filter { it.date == dateIso && !it.isDeleted }
        val dayWorkouts = workoutLogs.filter { it.date == dateIso && !it.isDeleted }
        val allFoodItems = dayFoods.flatMap { it.items }

        val caloriesIntake = dayFoods.sumOf { it.totalCalories }
        val caloriesBurned = dayWorkouts.sumOf { it.caloriesBurned }
        val workoutMinutes = dayWorkouts.sumOf { it.durationMinutes }
        val netCalories = caloriesIntake - caloriesBurned

        val proteinG = roundOne(allFoodItems.sumOf { it.proteinG })
        val carbsG = roundOne(allFoodItems.sumOf { it.carbsG })
        val fatG = roundOne(allFoodItems.sumOf { it.fatG })
        val fiberG = roundOne(allFoodItems.sumOf { it.fiberG })

        val allMicros = allFoodItems.flatMap { it.micronutrients }
        val vitCMg = allMicros.filter { it.name.contains("C Vit", ignoreCase = true) || it.name.contains("Vitamin C", ignoreCase = true) }.sumOf { it.amount }
        val vitDUg = allMicros.filter { it.name.contains("D Vit", ignoreCase = true) || it.name.contains("Vitamin D", ignoreCase = true) }.sumOf { it.amount }
        val magnesiumMg = allMicros.filter { it.name.contains("Magnezyum", ignoreCase = true) || it.name.contains("Magnesium", ignoreCase = true) }.sumOf { it.amount }

        val exactWeight = weights.filter { !it.isDeleted && it.date <= dateIso }
            .maxByOrNull { it.date }?.weightKg ?: userWeightKg
        val targetProteinG = calculateProteinTarget(exactWeight, fitnessGoal)
        val targetCalories = goal.calories.coerceAtLeast(1200)

        // Score calculation (0..100)
        val calRatio = if (targetCalories > 0) caloriesIntake.toDouble() / targetCalories else 0.0
        val calScore = when {
            caloriesIntake == 0 -> 15
            fitnessGoal == FitnessGoal.LOSE_WEIGHT && netCalories in (targetCalories - 650)..(targetCalories + 50) -> 35
            fitnessGoal == FitnessGoal.BODY_RECOMP && netCalories in (targetCalories - 350)..(targetCalories + 150) -> 35
            fitnessGoal == FitnessGoal.BUILD_MUSCLE && caloriesIntake in (targetCalories - 150)..(targetCalories + 400) -> 35
            abs(calRatio - 1.0) <= 0.15 -> 35
            abs(calRatio - 1.0) <= 0.30 -> 24
            else -> 14
        }

        val proteinRatio = if (targetProteinG > 0) (proteinG / targetProteinG).coerceIn(0.0, 1.3) else 0.0
        val proteinScore = (proteinRatio.coerceAtMost(1.0) * 35.0).roundToInt()

        val workoutScore = when {
            workoutMinutes >= 30 || caloriesBurned >= 200 -> 20
            workoutMinutes > 0 || caloriesBurned > 0 -> 14
            else -> 6
        }

        val fiberAndMicroScore = (
            (if (fiberG >= goal.fiberG * 0.7) 5 else 2) +
                (if (vitCMg >= goal.vitaminCMg * 0.5 || magnesiumMg >= goal.magnesiumMg * 0.5) 5 else 2)
            )

        val totalScore = (calScore + proteinScore + workoutScore + fiberAndMicroScore).coerceIn(10, 100)

        val highlights = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val recommendations = mutableListOf<String>()
        val goalTitle = fitnessGoal.localizedTitle(language)

        if (proteinG >= targetProteinG * 0.9) {
            highlights.add(
                trEnFmt("Günlük protein hedefinizi ({0}g / {1}g) başarıyla yakaladınız ({2} hedefiyle tam uyumlu).", "You successfully hit your daily protein target ({0}g / {1}g), aligned with your {2} goal.", proteinG.toInt(), targetProteinG.toInt(), goalTitle, lang = language)
            )
        } else {
            val missingProtein = (targetProteinG - proteinG).roundToInt().coerceAtLeast(5)
            warnings.add(
                trEnFmt("Protein alımı hedefin {0}g altında kaldı ({1}g / {2}g).", "Protein intake was {0}g below target ({1}g / {2}g).", missingProtein, proteinG.toInt(), targetProteinG.toInt(), lang = language)
            )
            recommendations.add(
                trEn(
                    "Kas dokusunu korumak için akşam/ara öğüne 150g tavuk göğsü, süzme yoğurt veya 1 ölçek whey protein (+25-30g protein) ekleyebilirsiniz.",
                    "To protect muscle mass, add 150g chicken breast, Greek yogurt, or 1 scoop of whey protein (+25–30g protein) to your evening meal or snack.",
                    language
                )
            )
        }

        if (dayWorkouts.isNotEmpty()) {
            highlights.add(
                trEnFmt("Bugün {0} antrenman ile toplam {1} dk aktif kaldınız ve {2} kcal yaktınız.", "You stayed active with {0} workout(s) totaling {1} min and burned {2} kcal today.", dayWorkouts.size, workoutMinutes, caloriesBurned, lang = language)
            )
        } else {
            warnings.add(
                trEn(
                    "Bugün için kayıtlı bir egzersiz veya yürüyüş bulunmuyor.",
                    "No exercise or walk has been logged for today yet.",
                    language
                )
            )
            recommendations.add(
                trEn(
                    "Metabolik hızı desteklemek için en az 25-30 dakikalık tempolu yürüyüş veya mobilite egzersizi ekleyin.",
                    "Add at least a 25–30 minute brisk walk or mobility session to support your metabolic rate.",
                    language
                )
            )
        }

        when (fitnessGoal) {
            FitnessGoal.LOSE_WEIGHT -> {
                if (caloriesIntake > 0 && netCalories <= targetCalories) {
                    highlights.add(
                        trEnFmt("Yağ yakımı için ideal net kalori dengesinde ({0} kcal) kaldınız.", "You stayed in an ideal net calorie balance ({0} kcal) for fat loss.", netCalories, lang = language)
                    )
                } else if (netCalories > targetCalories + 200) {
                    warnings.add(
                        trEnFmt("Net kalori ({0} kcal), kilo verme hedefinizin ({1} kcal) üzerinde.", "Net calories ({0} kcal) exceeded your fat-loss target ({1} kcal).", netCalories, targetCalories, lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Yarın karbonhidrat kaynaklarını kompleks lifli sebzelerle dengeleyerek 300 kcal açık oluşturun.",
                            "Tomorrow, balance carb sources with fibrous vegetables to create a 300 kcal deficit.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.BODY_RECOMP -> {
                if (caloriesIntake > 0 && netCalories <= targetCalories + 150 && proteinG >= targetProteinG * 0.85) {
                    highlights.add(
                        trEnFmt("Body Recomp dengesi harika: hafif kalori kontrolü ({0} kcal) ve yüksek protein ile yağ yakımı + kas sentezi desteklendi.", "Great Body Recomp balance: mild calorie control ({0} kcal) with high protein supported simultaneous fat loss and muscle synthesis.", netCalories, lang = language)
                    )
                } else if (netCalories > targetCalories + 250) {
                    warnings.add(
                        trEnFmt("Net kalori ({0} kcal), Body Recomp hedefinizin ({1} kcal) üzerinde kaldı.", "Net calories ({0} kcal) exceeded your Body Recomp target ({1} kcal).", netCalories, targetCalories, lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Yarın proteini yüksek tutup sade karbonhidrat/yağ porsiyonlarını hafifçe azaltarak ~200 kcal açık hedefleyin.",
                            "Tomorrow, keep protein high and trim refined carbs/fats slightly to hold a ~200 kcal deficit.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.BUILD_MUSCLE -> {
                if (caloriesIntake >= targetCalories * 0.9 && proteinG >= targetProteinG * 0.85) {
                    highlights.add(
                        trEn(
                            "Hipertrofi ve kas inşası için yeterli enerji ve aminoasit havuzu sağlandı.",
                            "Sufficient energy and amino acids were supplied for hypertrophy and muscle growth.",
                            language
                        )
                    )
                } else if (caloriesIntake < targetCalories * 0.8) {
                    warnings.add(
                        trEnFmt("Kas gelişimi için alınan kalori ({0} kcal) hedefin altında kaldı.", "Calorie intake ({0} kcal) was below target for muscle building.", caloriesIntake, lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Antrenman sonrası öğününe yulaf, muz veya fıstık ezmesi gibi temiz kalori kaynakları ekleyin.",
                            "Add clean energy sources like oats, banana, or peanut butter to your post-workout meal.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.MAINTAIN -> {
                if (abs(netCalories - targetCalories) <= 250) {
                    highlights.add(
                        trEnFmt("Form koruma dengeniz ({0} net kcal) hedefinizle uyumlu.", "Your maintenance balance ({0} net kcal) aligns well with your goal.", netCalories, lang = language)
                    )
                }
            }
        }

        if (fiberG < goal.fiberG * 0.6) {
            warnings.add(
                trEnFmt("Lif alımı düşük ({0}g / {1}g).", "Fiber intake is low ({0}g / {1}g).", fiberG.toInt(), goal.fiberG.toInt(), lang = language)
            )
            recommendations.add(
                trEn(
                    "Sindirim ve tokluk süresi için öğünlerinize yeşillik, chia/keten tohumu veya baklagil ekleyin.",
                    "Add leafy greens, chia/flax seeds, or legumes to your meals for better digestion and satiety.",
                    language
                )
            )
        } else {
            highlights.add(
                trEnFmt("Lif tüketiminiz ({0}g) kan şekeri dengesini destekliyor.", "Your fiber intake ({0}g) supports steady blood sugar levels.", fiberG.toInt(), lang = language)
            )
        }

        if (vitDUg < goal.vitaminDUg * 0.4 || magnesiumMg < goal.magnesiumMg * 0.5) {
            recommendations.add(
                trEnFmt("Mikro besin dengesi için D vitamini ve Magnezyum ({0}/{1} mg) seviyenizi desteklemeyi unutmayın.", "Remember to support your Vitamin D and Magnesium ({0}/{1} mg) intake for micronutrient balance.", magnesiumMg.toInt(), goal.magnesiumMg.toInt(), lang = language)
            )
        }

        val headline = when {
            caloriesIntake == 0 && dayWorkouts.isEmpty() -> trEnFmt("Kayıt Bekleniyor: {0}", "Awaiting Logs: {0}", dateIso, lang = language)
            totalScore >= 85 -> trEn("Mükemmel Biyotelemetri Uyumu! 🔥", "Outstanding Bio-Telemetry Alignment! 🔥", language)
            totalScore >= 70 -> trEn("Dengeli ve Hedefe Odaklı Gün 💪", "Balanced & Goal-Focused Day 💪", language)
            totalScore >= 50 -> trEn("Geliştirilebilir Günlük Performans ⚡", "Room to Improve Daily Performance ⚡", language)
            else -> trEn("Hedeflerden Sapma Var — Yarın Dengeleyelim 🎯", "Off Target Today — Let's Rebalance Tomorrow 🎯", language)
        }

        val formattedDate = formatDisplayDateTr(dateIso, language)
        val proteinPct = ((proteinG / targetProteinG.coerceAtLeast(1.0)) * 100).roundToInt()
        val baseSummary = trEnFmt("{0} tarihinde toplam {1} kcal besin aldınız ve egzersizlerle {2} kcal yaktınız (Net: {3} kcal). {4} hedefiniz doğrultusunda günlük protein ihtiyacınızın %{5} kadarı karşılandı.", "On {0}, you consumed {1} kcal and burned {2} kcal through exercise (Net: {3} kcal). Toward your {4} goal, {5}% of your daily protein target was met.", formattedDate, caloriesIntake, caloriesBurned, netCalories, goalTitle, proteinPct, lang = language)

        return HealthAiReport(
            id = "report_daily_${userId}_$dateIso",
            userId = userId,
            periodType = AnalysisPeriodType.DAILY,
            startDate = dateIso,
            endDate = dateIso,
            periodLabel = formattedDate,
            score = totalScore,
            headline = headline,
            summary = baseSummary,
            highlights = highlights,
            warnings = warnings,
            recommendations = recommendations,
            avgCaloriesIntake = caloriesIntake,
            targetCalories = targetCalories,
            totalCaloriesBurned = caloriesBurned,
            totalWorkoutMinutes = workoutMinutes,
            workoutCount = dayWorkouts.size,
            avgProteinG = proteinG,
            targetProteinG = targetProteinG,
            avgCarbsG = carbsG,
            avgFatG = fatG,
            avgFiberG = fiberG,
            startWeightKg = exactWeight,
            endWeightKg = exactWeight,
            targetWeightKg = targetWeightKg,
            loggedDaysCount = if (dayFoods.isNotEmpty() || dayWorkouts.isNotEmpty()) 1 else 0,
            isAutoGenerated = false,
            createdAt = currentTimeMillis()
        )
    }

    suspend fun generateWeeklyReport(
        userId: Int,
        mondayIso: String,
        sundayIso: String,
        foodLogs: List<FoodLog>,
        workoutLogs: List<WorkoutLog>,
        weights: List<WeightEntry>,
        goal: NutritionGoal,
        fitnessGoal: FitnessGoal,
        userWeightKg: Double,
        targetWeightKg: Double,
        isAutoGenerated: Boolean = false,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): HealthAiReport {
        val weekFoods = foodLogs.filter { !it.isDeleted && it.date in mondayIso..sundayIso }
        val weekWorkouts = workoutLogs.filter { !it.isDeleted && it.date in mondayIso..sundayIso }
        val weekWeights = weights.filter { !it.isDeleted && it.date in mondayIso..sundayIso }.sortedBy { it.date }

        val activeFoodDays = weekFoods.filter { it.totalCalories > 0 }.map { it.date }.distinct()
        val divisor = activeFoodDays.size.coerceAtLeast(1)

        val totalCaloriesIntake = weekFoods.sumOf { it.totalCalories }
        val avgCaloriesIntake = (totalCaloriesIntake.toDouble() / divisor).roundToInt()

        val totalCaloriesBurned = weekWorkouts.sumOf { it.caloriesBurned }
        val totalWorkoutMinutes = weekWorkouts.sumOf { it.durationMinutes }
        val workoutCount = weekWorkouts.size

        val allItems = weekFoods.flatMap { it.items }
        val avgProteinG = roundOne(allItems.sumOf { it.proteinG } / divisor)
        val avgCarbsG = roundOne(allItems.sumOf { it.carbsG } / divisor)
        val avgFatG = roundOne(allItems.sumOf { it.fatG } / divisor)
        val avgFiberG = roundOne(allItems.sumOf { it.fiberG } / divisor)

        val startWeight = weekWeights.firstOrNull()?.weightKg
            ?: weights.filter { !it.isDeleted && it.date <= mondayIso }.maxByOrNull { it.date }?.weightKg
            ?: userWeightKg
        val endWeight = weekWeights.lastOrNull()?.weightKg
            ?: weights.filter { !it.isDeleted && it.date <= sundayIso }.maxByOrNull { it.date }?.weightKg
            ?: userWeightKg

        val weightDelta = roundOne(endWeight - startWeight)
        val targetProteinG = calculateProteinTarget(endWeight, fitnessGoal)
        val targetCalories = goal.calories.coerceAtLeast(1200)

        val consistencyScore = ((activeFoodDays.size / 7.0) * 25.0).roundToInt().coerceIn(5, 25)
        val proteinRatio = (avgProteinG / targetProteinG.coerceAtLeast(1.0)).coerceIn(0.0, 1.1)
        val proteinScore = (proteinRatio.coerceAtMost(1.0) * 30.0).roundToInt()
        val workoutScore = when {
            workoutCount >= 4 || totalWorkoutMinutes >= 150 -> 25
            workoutCount >= 2 || totalWorkoutMinutes >= 75 -> 18
            workoutCount >= 1 -> 12
            else -> 4
        }
        val calDiffRatio = if (targetCalories > 0) abs(avgCaloriesIntake - targetCalories).toDouble() / targetCalories else 0.5
        val calorieScore = when {
            activeFoodDays.isEmpty() -> 5
            calDiffRatio <= 0.12 -> 20
            calDiffRatio <= 0.25 -> 14
            else -> 8
        }

        val totalScore = (consistencyScore + proteinScore + workoutScore + calorieScore).coerceIn(12, 100)

        val highlights = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val recommendations = mutableListOf<String>()
        val goalTitle = fitnessGoal.localizedTitle(language)

        if (activeFoodDays.size >= 5) {
            highlights.add(
                trEnFmt("Haftanın {0}/7 günü düzenli beslenme kaydı tutarak yüksek disiplin gösterdiniz.", "Great consistency! You logged nutrition on {0}/7 days this week.", activeFoodDays.size, lang = language)
            )
        } else {
            warnings.add(
                trEnFmt("Bu hafta yalnızca {0}/7 gün beslenme kaydı girildi.", "Nutrition was only logged on {0}/7 days this week.", activeFoodDays.size, lang = language)
            )
            recommendations.add(
                trEn(
                    "AI analizinin doğruluğu için haftanın en az 6 günü öğünlerinizi kaydetmeye özen gösterin.",
                    "Aim to log meals at least 6 days a week for sharper AI trend accuracy.",
                    language
                )
            )
        }

        val weeklyProtPct = ((avgProteinG / targetProteinG.coerceAtLeast(1.0)) * 100).roundToInt()
        if (avgProteinG >= targetProteinG * 0.88) {
            highlights.add(
                trEnFmt("Haftalık ortalama protein alımınız ({0}g/gün), {1} hedefinizle (%{2}) uyumlu.", "Your weekly average protein ({0}g/day) aligns with your {1} goal ({2}%).", avgProteinG.toInt(), goalTitle, weeklyProtPct, lang = language)
            )
        } else {
            warnings.add(
                trEnFmt("Haftalık ortalama protein ({0}g/gün), hedefinizin ({1}g) altında kaldı.", "Weekly average protein ({0}g/day) fell short of your {1}g target.", avgProteinG.toInt(), targetProteinG.toInt(), lang = language)
            )
            recommendations.add(
                trEn(
                    "Yeni haftada kahvaltı ve antrenman sonrası öğünlerinize 20-25g ekstra protein kaynağı sabitleyin.",
                    "Next week, anchor an extra 20–25g protein source at breakfast and post-workout.",
                    language
                )
            )
        }

        if (workoutCount >= 3 || totalWorkoutMinutes >= 120) {
            highlights.add(
                trEnFmt("Hafta boyunca {0} antrenman ile toplam {1} dk spor yaptınız ve {2} kcal yaktınız.", "Across {0} workout(s), you trained for {1} min and burned {2} kcal this week.", workoutCount, totalWorkoutMinutes, totalCaloriesBurned, lang = language)
            )
        } else {
            warnings.add(
                trEnFmt("Haftalık egzersiz hacmi ({0} antrenman, {1} dk) ideal seviyenin (150 dk/hafta) altında.", "Weekly exercise volume ({0} workouts, {1} min) is below the 150 min/week benchmark.", workoutCount, totalWorkoutMinutes, lang = language)
            )
            recommendations.add(
                trEn(
                    "Önümüzdeki hafta en az 3 gün 40-45 dakikalık antrenman veya tempolu yürüyüş planlayın.",
                    "Schedule at least 3 days of 40–45 minute workouts or brisk walks next week.",
                    language
                )
            )
        }

        when (fitnessGoal) {
            FitnessGoal.LOSE_WEIGHT -> {
                if (weightDelta < 0.0) {
                    highlights.add(
                        trEnFmt("Kilo verme hedefiniz doğrultusunda bu hafta {0} kg düşüş sağladınız ({1} → {2} kg).", "Great progress toward fat loss: you dropped {0} kg this week ({1} → {2} kg).", abs(weightDelta), startWeight, endWeight, lang = language)
                    )
                } else if (weightDelta > 0.3) {
                    warnings.add(
                        trEnFmt("Kilo verme hedefinde olmanıza rağmen bu hafta +{0} kg artış gözlemlendi.", "Weight increased by +{0} kg this week despite a fat-loss goal.", weightDelta, lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Akşam saatlerindeki sodyum/karbonhidrat tüketimini azaltıp günlük 350 kcal net açık hedefleyin.",
                            "Trim late-evening sodium and refined carbs and aim for a 350 kcal daily net deficit.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.BODY_RECOMP -> {
                if (weightDelta in -0.6..0.1 && avgProteinG >= targetProteinG * 0.85) {
                    highlights.add(
                        trEnFmt("Body Recomp için ideal hafta: kilonuz kontrollü ilerlerken ({0} → {1} kg) yüksek protein kas artışını destekledi.", "Ideal Body Recomp week: steady weight trend ({0} → {1} kg) paired with high protein supported lean muscle gain.", startWeight, endWeight, lang = language)
                    )
                } else if (weightDelta > 0.35) {
                    warnings.add(
                        trEnFmt("Body Recomp hedefinde bu hafta +{0} kg artış görüldü; kalori açığı korunamamış olabilir.", "Weight rose by +{0} kg during Body Recomp; the mild deficit may not have held.", weightDelta, lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Protein hedefini koruyup günlük ~200 kcal hafif açıkla ilerleyin ve ağırlık antrenmanlarını aksatmayın.",
                            "Maintain your protein target, hold a mild ~200 kcal daily deficit, and stay consistent with resistance training.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.BUILD_MUSCLE -> {
                if (weightDelta >= 0.0 && avgProteinG >= targetProteinG * 0.85) {
                    highlights.add(
                        trEnFmt("Kas inşası sürecinde vücut kütleniz ({0} kg) ve protein sentez dengeniz olumlu ilerliyor.", "Body mass ({0} kg) and protein synthesis are trending positively for muscle gain.", endWeight, lang = language)
                    )
                } else if (weightDelta < -0.5) {
                    warnings.add(
                        trEnFmt("Kaslanma döneminde haftalık {0} kg kayıp yaşandı; kalori açığı oluşmuş olabilir.", "You lost {0} kg during a muscle-gain phase; you may be in a calorie deficit.", abs(weightDelta), lang = language)
                    )
                    recommendations.add(
                        trEn(
                            "Günlük kalori alımınızı +250-300 kcal artırarak kas kaybını önleyin.",
                            "Increase daily intake by +250–300 kcal to prevent lean mass loss.",
                            language
                        )
                    )
                }
            }
            FitnessGoal.MAINTAIN -> {
                if (abs(weightDelta) <= 0.4) {
                    highlights.add(
                        trEnFmt("Haftalık kilo dengeniz ({0} kg, değişim: {1} kg) koruma hedefinizle tam uyumlu.", "Your weekly weight stability ({0} kg, delta: {1} kg) matches your maintenance target.", endWeight, weightDelta, lang = language)
                    )
                }
            }
        }

        val periodLabel = formatWeekRangeTr(mondayIso, sundayIso, language)
        val headline = when {
            activeFoodDays.isEmpty() && weekWorkouts.isEmpty() -> trEnFmt("{0} Haftası İçin Kayıt Yok", "No Logs for Week of {0}", periodLabel, lang = language)
            totalScore >= 85 -> trEn("Şampiyon Haftası! Hedeflerle Tam Uyum 🏆", "Champion Week! Full Target Alignment 🏆", language)
            totalScore >= 70 -> trEn("İstikrarlı ve Güçlü Haftalık Performans 💪", "Consistent & Strong Weekly Performance 💪", language)
            totalScore >= 50 -> trEn("Dengeli Hafta — Yeni Haftada Vites Artıralım ⚡", "Balanced Week — Let's Level Up Next Week ⚡", language)
            else -> trEn("Kayıt ve Makro Disiplinini Artırma Zamanı 🎯", "Time to Boost Logging & Macro Discipline 🎯", language)
        }

        val deltaText = if (weightDelta >= 0) "+$weightDelta" else "$weightDelta"
        val summary = trEnFmt("{0} haftasında {1} gün beslenme ve {2} antrenman kaydedildi. Günlük ortalama {3} kcal alındı, toplam {4} kcal egzersizle yakıldı. Kilo trendi: {5} kg → {6} kg ({7} kg).", "During {0}, {1} nutrition day(s) and {2} workout(s) were logged. Daily average intake was {3} kcal with {4} kcal burned through exercise. Weight trend: {5} kg → {6} kg ({7} kg).", periodLabel, activeFoodDays.size, workoutCount, avgCaloriesIntake, totalCaloriesBurned, startWeight, endWeight, deltaText, lang = language)

        return HealthAiReport(
            id = "report_weekly_${userId}_$mondayIso",
            userId = userId,
            periodType = AnalysisPeriodType.WEEKLY,
            startDate = mondayIso,
            endDate = sundayIso,
            periodLabel = periodLabel,
            score = totalScore,
            headline = headline,
            summary = summary,
            highlights = highlights,
            warnings = warnings,
            recommendations = recommendations,
            avgCaloriesIntake = avgCaloriesIntake,
            targetCalories = targetCalories,
            totalCaloriesBurned = totalCaloriesBurned,
            totalWorkoutMinutes = totalWorkoutMinutes,
            workoutCount = workoutCount,
            avgProteinG = avgProteinG,
            targetProteinG = targetProteinG,
            avgCarbsG = avgCarbsG,
            avgFatG = avgFatG,
            avgFiberG = avgFiberG,
            startWeightKg = startWeight,
            endWeightKg = endWeight,
            targetWeightKg = targetWeightKg,
            loggedDaysCount = activeFoodDays.size,
            isAutoGenerated = isAutoGenerated,
            createdAt = currentTimeMillis()
        )
    }

    private fun roundOne(v: Double): Double = (v * 10.0).roundToInt() / 10.0
}
