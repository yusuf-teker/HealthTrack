package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.DeviceSleepRecord
import kotlin.math.roundToInt

enum class TelemetryTone {
    OPTIMAL,
    GOOD,
    ATTENTION,
    NEUTRAL
}

data class NutritionScoreFactor(
    val key: String,
    val titleTr: String,
    val titleEn: String,
    val detailTr: String,
    val detailEn: String,
    val earnedPoints: Int,
    val maxPoints: Int,
    val deltaLabel: String,
    val tone: TelemetryTone
) {
    fun localizedTitle(language: AppLanguage): String = trEn(titleTr, titleEn, language)
    fun localizedDetail(language: AppLanguage): String = trEn(detailTr, detailEn, language)
}

data class NutritionScoreBreakdown(
    val score: Int,
    val hasData: Boolean,
    val tone: TelemetryTone,
    val summaryTr: String,
    val summaryEn: String,
    val factors: List<NutritionScoreFactor>
) {
    fun localizedSummary(language: AppLanguage): String = trEn(summaryTr, summaryEn, language)

    companion object {
        fun empty(): NutritionScoreBreakdown = NutritionScoreBreakdown(
            score = 0,
            hasData = false,
            tone = TelemetryTone.NEUTRAL,
            summaryTr = "Öğün veya su ekledikçe günlük beslenme skorun canlı hesaplanır.",
            summaryEn = "Your daily nutrition score updates live as you log meals or water.",
            factors = emptyList()
        )
    }
}

data class SleepScoreResult(
    val score: Int,
    val tone: TelemetryTone,
    val durationLabelTr: String,
    val durationLabelEn: String,
    val headlineTr: String,
    val headlineEn: String,
    val record: DeviceSleepRecord
) {
    fun localizedDuration(language: AppLanguage): String = trEn(durationLabelTr, durationLabelEn, language)
    fun localizedHeadline(language: AppLanguage): String = trEn(headlineTr, headlineEn, language)
}

data class EnergyTimelinePoint(
    val hourLabel: String,
    val level: Int
)

data class EnergyBankSnapshot(
    val currentBattery: Int,
    val startOfDayBattery: Int,
    val drainPoints: Int,
    val rechargePoints: Int,
    val strainScore: Int,
    val isSleepBacked: Boolean,
    val tone: TelemetryTone,
    val statusTr: String,
    val statusEn: String,
    val tipTr: String,
    val tipEn: String,
    val timeline: List<EnergyTimelinePoint>
) {
    fun localizedStatus(language: AppLanguage): String = trEn(statusTr, statusEn, language)
    fun localizedTip(language: AppLanguage): String = trEn(tipTr, tipEn, language)

    companion object {
        fun empty(): EnergyBankSnapshot = EnergyBankSnapshot(
            currentBattery = 80,
            startOfDayBattery = 82,
            drainPoints = 4,
            rechargePoints = 2,
            strainScore = 0,
            isSleepBacked = false,
            tone = TelemetryTone.GOOD,
            statusTr = "Dengeli",
            statusEn = "Balanced",
            tipTr = "Gün içi aktivite ve beslenme ile enerji eğrin canlı izlenir.",
            tipEn = "Your daily energy curve updates live with activity and nutrition.",
            timeline = listOf(
                EnergyTimelinePoint("07:00", 82),
                EnergyTimelinePoint("10:00", 80)
            )
        )
    }
}

/**
 * Deterministic bio-telemetry engine inspired by Bevel Health:
 * 1. Nutrition Score (0–100) with transparent per-factor deltas (+30 / -8)
 * 2. Sleep Score (0–100) from Apple Health stages, RHR & HRV
 * 3. Energy Bank / Body Battery (0–100%) + Daily Strain (0–100)
 */
object BioTelemetryScoreEngine {

    fun calculateNutritionScore(
        consumedCalories: Int,
        targetCalories: Int,
        proteinG: Double,
        proteinTargetG: Double,
        carbsG: Double,
        carbsTargetG: Double,
        fatG: Double,
        fatTargetG: Double,
        fiberG: Double,
        fiberTargetG: Double,
        waterMl: Int,
        waterTargetMl: Int
    ): NutritionScoreBreakdown {
        if (consumedCalories <= 0 && waterMl <= 0) {
            return NutritionScoreBreakdown.empty()
        }

        val safeCalTarget = targetCalories.coerceAtLeast(1000)
        val safeProTarget = proteinTargetG.coerceAtLeast(40.0)
        val safeCarbsTarget = carbsTargetG.coerceAtLeast(50.0)
        val safeFatTarget = fatTargetG.coerceAtLeast(25.0)
        val safeFiberTarget = fiberTargetG.coerceAtLeast(15.0)
        val safeWaterTarget = waterTargetMl.coerceAtLeast(1000)

        // 1. Calorie Alignment (max 35 pts)
        val calRatio = consumedCalories / safeCalTarget.toDouble()
        val calorieFactor = when {
            consumedCalories <= 0 -> NutritionScoreFactor(
                key = "calories",
                titleTr = "Kalori Uyumu",
                titleEn = "Calorie Target Fit",
                detailTr = "Henüz öğün eklenmedi",
                detailEn = "No meals logged yet",
                earnedPoints = 0,
                maxPoints = 35,
                deltaLabel = "0",
                tone = TelemetryTone.NEUTRAL
            )
            calRatio in 0.85..1.05 -> NutritionScoreFactor(
                key = "calories",
                titleTr = "Kalori Uyumu",
                titleEn = "Calorie Target Fit",
                detailTr = "Kalori hedef aralığında ($consumedCalories / $safeCalTarget kcal)",
                detailEn = "Right on calorie target ($consumedCalories / $safeCalTarget kcal)",
                earnedPoints = 35,
                maxPoints = 35,
                deltaLabel = "+35",
                tone = TelemetryTone.OPTIMAL
            )
            calRatio in 0.70..0.85 -> {
                val pts = (26 + ((calRatio - 0.70) / 0.15 * 8.0)).roundToInt().coerceIn(26, 34)
                NutritionScoreFactor(
                    key = "calories",
                    titleTr = "Kalori Uyumu",
                    titleEn = "Calorie Target Fit",
                    detailTr = "Hedefe çok yakın (${safeCalTarget - consumedCalories} kcal kaldı)",
                    detailEn = "Close to target (${safeCalTarget - consumedCalories} kcal remaining)",
                    earnedPoints = pts,
                    maxPoints = 35,
                    deltaLabel = "+$pts",
                    tone = TelemetryTone.GOOD
                )
            }
            calRatio < 0.70 -> {
                val pts = (calRatio / 0.70 * 25.0).roundToInt().coerceIn(2, 25)
                NutritionScoreFactor(
                    key = "calories",
                    titleTr = "Kalori Uyumu",
                    titleEn = "Calorie Target Fit",
                    detailTr = "Gün henüz sürüyor (${(calRatio * 100).roundToInt()}% doldu)",
                    detailEn = "Day in progress (${(calRatio * 100).roundToInt()}% of target)",
                    earnedPoints = pts,
                    maxPoints = 35,
                    deltaLabel = "+$pts",
                    tone = TelemetryTone.NEUTRAL
                )
            }
            else -> {
                val overPct = (calRatio - 1.05) * 100.0
                val penalty = (overPct * 0.7).roundToInt().coerceIn(1, 25)
                val pts = (35 - penalty).coerceAtLeast(10)
                val overKcal = (consumedCalories - safeCalTarget).coerceAtLeast(1)
                NutritionScoreFactor(
                    key = "calories",
                    titleTr = "Kalori Uyumu",
                    titleEn = "Calorie Target Fit",
                    detailTr = "Hedefin +$overKcal kcal üstünde",
                    detailEn = "+$overKcal kcal above daily target",
                    earnedPoints = pts,
                    maxPoints = 35,
                    deltaLabel = "-$penalty",
                    tone = if (calRatio > 1.15) TelemetryTone.ATTENTION else TelemetryTone.GOOD
                )
            }
        }

        // 2. Protein Sufficiency (max 30 pts)
        val proRatio = proteinG / safeProTarget
        val roundedPro = proteinG.roundToInt()
        val roundedProTarget = safeProTarget.roundToInt()
        val proteinFactor = when {
            proteinG <= 0.0 -> NutritionScoreFactor(
                key = "protein",
                titleTr = "Protein Yeterliliği",
                titleEn = "Protein Sufficiency",
                detailTr = "0 / ${roundedProTarget}g protein",
                detailEn = "0 / ${roundedProTarget}g protein",
                earnedPoints = 0,
                maxPoints = 30,
                deltaLabel = "0",
                tone = TelemetryTone.NEUTRAL
            )
            proRatio >= 0.95 -> NutritionScoreFactor(
                key = "protein",
                titleTr = "Protein Yeterliliği",
                titleEn = "Protein Sufficiency",
                detailTr = "Protein harika ($roundedPro / ${roundedProTarget}g)",
                detailEn = "Great protein ($roundedPro / ${roundedProTarget}g)",
                earnedPoints = 30,
                maxPoints = 30,
                deltaLabel = "+30",
                tone = TelemetryTone.OPTIMAL
            )
            proRatio >= 0.70 -> {
                val pts = (proRatio / 0.95 * 30.0).roundToInt().coerceIn(22, 29)
                NutritionScoreFactor(
                    key = "protein",
                    titleTr = "Protein Yeterliliği",
                    titleEn = "Protein Sufficiency",
                    detailTr = "İyi ilerleme ($roundedPro / ${roundedProTarget}g)",
                    detailEn = "Solid progress ($roundedPro / ${roundedProTarget}g)",
                    earnedPoints = pts,
                    maxPoints = 30,
                    deltaLabel = "+$pts",
                    tone = TelemetryTone.GOOD
                )
            }
            else -> {
                val pts = (proRatio / 0.95 * 30.0).roundToInt().coerceIn(2, 22)
                NutritionScoreFactor(
                    key = "protein",
                    titleTr = "Protein Yeterliliği",
                    titleEn = "Protein Sufficiency",
                    detailTr = "Protein biraz düşük ($roundedPro / ${roundedProTarget}g)",
                    detailEn = "Protein slightly low ($roundedPro / ${roundedProTarget}g)",
                    earnedPoints = pts,
                    maxPoints = 30,
                    deltaLabel = "+$pts",
                    tone = TelemetryTone.ATTENTION
                )
            }
        }

        // 3. Macro & Fiber Balance (max 20 pts)
        val balanceFactor = if (consumedCalories <= 0) {
            NutritionScoreFactor(
                key = "balance",
                titleTr = "Makro & Lif Dengesi",
                titleEn = "Macro & Fiber Balance",
                detailTr = "Öğün girildiğinde dengelenir",
                detailEn = "Evaluated once meals are logged",
                earnedPoints = 0,
                maxPoints = 20,
                deltaLabel = "0",
                tone = TelemetryTone.NEUTRAL
            )
        } else {
            val carbPenalty = if (carbsG > safeCarbsTarget * 1.15) {
                (((carbsG / safeCarbsTarget) - 1.15) * 20.0).roundToInt().coerceIn(2, 7)
            } else 0
            val fatPenalty = if (fatG > safeFatTarget * 1.15) {
                (((fatG / safeFatTarget) - 1.15) * 20.0).roundToInt().coerceIn(2, 7)
            } else 0
            val fiberPenalty = if (calRatio >= 0.60 && fiberG < safeFiberTarget * 0.40) 3 else 0
            val totalPenalty = carbPenalty + fatPenalty + fiberPenalty
            val pts = (20 - totalPenalty).coerceIn(4, 20)

            val detailTr = when {
                carbPenalty > 0 && fatPenalty > 0 -> "Karbonhidrat ve yağ biraz yüksek"
                carbPenalty > 0 -> "Karbonhidrat biraz yüksek"
                fatPenalty > 0 -> "Yağ hedef sınırının üstünde"
                fiberPenalty > 0 -> "Lif alımı düşük (${fiberG.roundToInt()}g)"
                else -> "Karb, yağ ve lif dengeli"
            }
            val detailEn = when {
                carbPenalty > 0 && fatPenalty > 0 -> "Carbs & fat slightly high"
                carbPenalty > 0 -> "Carbs slightly high"
                fatPenalty > 0 -> "Fat above target limit"
                fiberPenalty > 0 -> "Fiber intake is low (${fiberG.roundToInt()}g)"
                else -> "Carbs, fat & fiber well balanced"
            }
            val delta = if (totalPenalty > 0) "-$totalPenalty" else "+$pts"
            val tone = when {
                totalPenalty == 0 -> TelemetryTone.OPTIMAL
                totalPenalty <= 4 -> TelemetryTone.GOOD
                else -> TelemetryTone.ATTENTION
            }
            NutritionScoreFactor(
                key = "balance",
                titleTr = "Makro & Lif Dengesi",
                titleEn = "Macro & Fiber Balance",
                detailTr = detailTr,
                detailEn = detailEn,
                earnedPoints = pts,
                maxPoints = 20,
                deltaLabel = delta,
                tone = tone
            )
        }

        // 4. Water & Hydration (max 15 pts)
        val waterRatio = (waterMl / safeWaterTarget.toDouble()).coerceIn(0.0, 1.0)
        val waterPts = (waterRatio * 15.0).roundToInt().coerceIn(0, 15)
        val waterTone = when {
            waterRatio >= 0.85 -> TelemetryTone.OPTIMAL
            waterRatio >= 0.50 -> TelemetryTone.GOOD
            else -> TelemetryTone.ATTENTION
        }
        val waterFactor = NutritionScoreFactor(
            key = "water",
            titleTr = "Su & Hidrasyon",
            titleEn = "Water & Hydration",
            detailTr = "$waterMl / $safeWaterTarget ml içildi",
            detailEn = "$waterMl / $safeWaterTarget ml consumed",
            earnedPoints = waterPts,
            maxPoints = 15,
            deltaLabel = if (waterPts > 0) "+$waterPts" else "0",
            tone = waterTone
        )

        val factors = listOf(calorieFactor, proteinFactor, balanceFactor, waterFactor)
        val totalScore = factors.sumOf { it.earnedPoints }.coerceIn(0, 100)
        val overallTone = when {
            totalScore >= 80 -> TelemetryTone.OPTIMAL
            totalScore >= 55 -> TelemetryTone.GOOD
            else -> TelemetryTone.ATTENTION
        }
        val summaryTr = when {
            totalScore >= 85 -> "Beslenme kaliten çok güçlü, hedeflerle tam uyumdasın."
            totalScore >= 65 -> "Genel denge iyi; protein veya suyla skoru yukarı taşıyabilirsin."
            else -> "Öğün, protein veya su hedefini tamamlayarak skoru yükseltebilirsin."
        }
        val summaryEn = when {
            totalScore >= 85 -> "Outstanding nutrition quality and strong target alignment."
            totalScore >= 65 -> "Solid balance; top up protein or hydration to boost your score."
            else -> "Log balanced meals, protein, and water to raise today's score."
        }

        return NutritionScoreBreakdown(
            score = totalScore,
            hasData = true,
            tone = overallTone,
            summaryTr = summaryTr,
            summaryEn = summaryEn,
            factors = factors
        )
    }

    fun calculateSleepScore(record: DeviceSleepRecord): SleepScoreResult {
        val total = record.totalSleepMinutes.coerceAtLeast(1)

        // Duration (50 pts)
        val durationPts = when {
            total in 420..540 -> 50
            total < 420 -> (total / 420.0 * 50.0).roundToInt().coerceIn(10, 49)
            else -> (50 - ((total - 540) / 15.0 * 3.0).roundToInt()).coerceIn(30, 49)
        }

        // Stages (25 pts)
        val stageSum = record.deepMinutes + record.remMinutes
        val stagePts = if (stageSum > 0) {
            val deepRatio = record.deepMinutes.toDouble() / total
            val remRatio = record.remMinutes.toDouble() / total
            val deepScore = (deepRatio / 0.18).coerceAtMost(1.0) * 12.5
            val remScore = (remRatio / 0.22).coerceAtMost(1.0) * 12.5
            (deepScore + remScore).roundToInt().coerceIn(6, 25)
        } else {
            18 // Neutral fallback when wearable logs duration without stages
        }

        // Efficiency (15 pts)
        val denom = (total + record.awakeMinutes).coerceAtLeast(1)
        val efficiency = total.toDouble() / denom
        val efficiencyPts = ((efficiency - 0.70) / 0.25 * 15.0).roundToInt().coerceIn(4, 15)

        // Vitals (10 pts): HRV + RHR
        val hrvPts = when (val hrv = record.hrvMs) {
            null -> 3.5
            else -> when {
                hrv >= 50.0 -> 5.0
                hrv >= 30.0 -> 4.0
                else -> 2.0
            }
        }
        val rhrPts = when (val rhr = record.restingHeartRateBpm) {
            null -> 3.5
            else -> when {
                rhr <= 60 -> 5.0
                rhr <= 70 -> 4.0
                else -> 2.0
            }
        }
        val vitalPts = (hrvPts + rhrPts).roundToInt().coerceIn(4, 10)

        val totalScore = (durationPts + stagePts + efficiencyPts + vitalPts).coerceIn(0, 100)
        val tone = when {
            totalScore >= 80 -> TelemetryTone.OPTIMAL
            totalScore >= 60 -> TelemetryTone.GOOD
            else -> TelemetryTone.ATTENTION
        }

        val hours = total / 60
        val mins = total % 60
        val durationTr = "${hours}s ${mins}dk"
        val durationEn = "${hours}h ${mins}m"
        val headlineTr = when {
            totalScore >= 82 -> "Derin ve dinlendirici uyku"
            totalScore >= 65 -> "İyi gece uykusu"
            else -> "Uyku süresi veya derinliği düşük"
        }
        val headlineEn = when {
            totalScore >= 82 -> "Deep, restorative sleep"
            totalScore >= 65 -> "Solid night's rest"
            else -> "Short or fragmented sleep"
        }

        return SleepScoreResult(
            score = totalScore,
            tone = tone,
            durationLabelTr = durationTr,
            durationLabelEn = durationEn,
            headlineTr = headlineTr,
            headlineEn = headlineEn,
            record = record
        )
    }

    fun calculateStrainScore(
        burnedCalories: Int,
        workoutDurationMinutes: Int
    ): Int = ((burnedCalories / 450.0 * 65.0) + (workoutDurationMinutes / 45.0 * 35.0))
        .roundToInt()
        .coerceIn(0, 100)

    fun calculateEnergyBank(
        sleepScore: SleepScoreResult?,
        burnedCalories: Int,
        workoutDurationMinutes: Int,
        yesterdayBurnedCalories: Int,
        nutritionScore: NutritionScoreBreakdown,
        waterMl: Int,
        waterTargetMl: Int,
        currentHour: Int,
        currentMinute: Int = 0,
        isToday: Boolean
    ): EnergyBankSnapshot {
        // Daily Cardiovascular / Muscular Strain (0–100)
        val strainScore = calculateStrainScore(burnedCalories, workoutDurationMinutes)

        val isSleepBacked = sleepScore != null
        val startOfDayBattery = if (sleepScore != null) {
            (45 + sleepScore.score * 0.55).roundToInt().coerceIn(40, 100)
        } else {
            val yesterdayPenalty = when {
                yesterdayBurnedCalories >= 600 -> 6
                yesterdayBurnedCalories >= 350 -> 2
                else -> 0
            }
            (84 - yesterdayPenalty).coerceIn(72, 86)
        }

        val safeNowMinutes = currentHour.coerceIn(0, 23) * 60 + currentMinute.coerceIn(0, 59)
        val effectiveMinutes = if (isToday) {
            safeNowMinutes.coerceIn(7 * 60, 23 * 60 + 59)
        } else {
            22 * 60
        }
        val dayFraction = ((effectiveMinutes - 7 * 60).coerceAtLeast(0) / (15.0 * 60.0)).coerceIn(0.0, 1.0)

        val baseWakeDrain = (dayFraction * 24.0).roundToInt()
        val strainDrain = (strainScore * 0.34).roundToInt()
        val totalDrain = baseWakeDrain + strainDrain

        val waterRatio = (waterMl.toDouble() / waterTargetMl.coerceAtLeast(1000)).coerceIn(0.0, 1.0)
        val waterBoost = (waterRatio * 8.0).roundToInt()
        val nutritionBoost = if (nutritionScore.hasData && nutritionScore.score >= 60) {
            ((nutritionScore.score - 50) / 50.0 * 8.0).roundToInt().coerceIn(0, 8)
        } else 0
        val totalRecharge = waterBoost + nutritionBoost

        val currentBattery = (startOfDayBattery - totalDrain + totalRecharge).coerceIn(8, 100)

        val checkpointMinutes = listOf(7 * 60, 10 * 60, 13 * 60, 16 * 60, 19 * 60, 22 * 60)
        val visibleMinutes: List<Int> = if (!isToday) {
            checkpointMinutes
        } else if (safeNowMinutes <= 7 * 60) {
            val startMin = if (safeNowMinutes >= 60) safeNowMinutes - 60 else 0
            listOf(startMin, safeNowMinutes)
        } else {
            val priorCheckpoints = checkpointMinutes.filter { cp ->
                cp < safeNowMinutes && (cp == 7 * 60 || safeNowMinutes - cp >= 30)
            }
            (priorCheckpoints + safeNowMinutes).distinct()
        }

        val span = (visibleMinutes.last() - visibleMinutes.first()).coerceAtLeast(1).toDouble()
        val timeline = visibleMinutes.mapIndexed { idx, minuteOfDay ->
            val t = ((minuteOfDay - visibleMinutes.first()) / span).coerceIn(0.0, 1.0)
            // Apply subtle mid-day nutrition stabilization hump around 13:00-16:00
            val rechargeWave = kotlin.math.sin(t * kotlin.math.PI) * (totalRecharge * 0.35)
            val level = when (idx) {
                0 -> startOfDayBattery
                visibleMinutes.lastIndex -> currentBattery
                else -> (startOfDayBattery + (currentBattery - startOfDayBattery) * t + rechargeWave)
                    .roundToInt()
                    .coerceIn(8, 100)
            }
            val h = (minuteOfDay / 60).coerceIn(0, 23)
            val m = (minuteOfDay % 60).coerceIn(0, 59)
            val label = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
            EnergyTimelinePoint(hourLabel = label, level = level)
        }

        val tone = when {
            currentBattery >= 65 -> TelemetryTone.OPTIMAL
            currentBattery >= 35 -> TelemetryTone.GOOD
            else -> TelemetryTone.ATTENTION
        }
        val statusTr = when {
            currentBattery >= 70 -> "Yüksek Enerji"
            currentBattery >= 40 -> "Dengeli"
            else -> "Dinlenme Zamanı"
        }
        val statusEn = when {
            currentBattery >= 70 -> "High Energy"
            currentBattery >= 40 -> "Balanced"
            else -> "Time to Recharge"
        }
        val tipTr = when {
            currentBattery < 35 -> "Enerjin düşük görünüyor — su içip dinlenmeye odaklan."
            !isSleepBacked && strainScore < 30 -> "Aktivite ve beslenmeye göre tahmini değer; uyku verisiyle kişiselleşir."
            waterRatio < 0.45 -> "Su tüketimini artırarak gün içi enerjini koruyabilirsin."
            strainScore >= 65 -> "Güçlü efor! Protein ve suyla toparlanmayı destekle."
            else -> "Günlük ritmin dengeli ilerliyor."
        }
        val tipEn = when {
            currentBattery < 35 -> "Energy reserves are low — prioritize hydration and recovery."
            !isSleepBacked && strainScore < 30 -> "Estimated from activity & nutrition; sync sleep data to personalize."
            waterRatio < 0.45 -> "Drink more water to stabilize your afternoon battery."
            strainScore >= 65 -> "Strong daily strain! Support recovery with protein and water."
            else -> "Your energy rhythm is well balanced today."
        }

        return EnergyBankSnapshot(
            currentBattery = currentBattery,
            startOfDayBattery = startOfDayBattery,
            drainPoints = totalDrain,
            rechargePoints = totalRecharge,
            strainScore = strainScore,
            isSleepBacked = isSleepBacked,
            tone = tone,
            statusTr = statusTr,
            statusEn = statusEn,
            tipTr = tipTr,
            tipEn = tipEn,
            timeline = timeline
        )
    }
}
