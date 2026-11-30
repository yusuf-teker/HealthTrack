package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.NutritionGoal
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.utils.calculateDaysBetween
import com.yusufteker.healthtrack.core.utils.formatDisplayDateTr
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlin.math.roundToInt

enum class DailyRecapTone {
    POSITIVE,
    WARNING,
    NEUTRAL
}

data class DailyRecapCategory(
    val tone: DailyRecapTone,
    val badgeTr: String,
    val badgeEn: String,
    val headlineTr: String,
    val headlineEn: String,
    val messageTr: String,
    val messageEn: String,
    val metricLabelTr: String,
    val metricLabelEn: String
) {
    fun localizedBadge(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(badgeTr, badgeEn, language)

    fun localizedHeadline(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(headlineTr, headlineEn, language)

    fun localizedMessage(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(messageTr, messageEn, language)

    fun localizedMetricLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(metricLabelTr, metricLabelEn, language)
}

data class DailyRecapSnapshot(
    val todayIso: String,
    val yesterdayIso: String,
    val yesterdayLabelTr: String,
    val yesterdayLabelEn: String,
    val nutrition: DailyRecapCategory,
    val workout: DailyRecapCategory
) {
    fun localizedYesterdayLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(yesterdayLabelTr, yesterdayLabelEn, language)

    companion object {
        fun sampleOverAndInactive(): DailyRecapSnapshot = DailyRecapSnapshot(
            todayIso = "2026-11-29",
            yesterdayIso = "2026-11-28",
            yesterdayLabelTr = "28 Kasım 2026",
            yesterdayLabelEn = "28 November 2026",
            nutrition = DailyRecapCategory(
                tone = DailyRecapTone.WARNING,
                badgeTr = "Kalori Sınırı Aşıldı",
                badgeEn = "Calorie Limit Exceeded",
                headlineTr = "Dün biraz fazla kalori aldın",
                headlineEn = "You went slightly over yesterday",
                messageTr = "Dün hedefinin 320 kcal üzerinde (2420 / 2100 kcal) beslendin. Endişelenme — bugün biraz daha hafif, bol proteinli ve dengeli öğünlerle bunu kolayca telafi edebilirsin.",
                messageEn = "You logged 320 kcal above your goal (2420 / 2100 kcal) yesterday. No worries — you can easily balance it out today with lighter, protein-rich meals.",
                metricLabelTr = "2420 / 2100 kcal",
                metricLabelEn = "2420 / 2100 kcal"
            ),
            workout = DailyRecapCategory(
                tone = DailyRecapTone.WARNING,
                badgeTr = "Harekete Geç",
                badgeEn = "Time to Move",
                headlineTr = "Son 4 gündür spor yapmıyorsun",
                headlineEn = "No workouts logged in 4 days",
                messageTr = "Son 4 gündür kayıtlı antrenmanın yok. Kalp sağlığını korumak, enerjini yükseltmek ve metabolizmanı canlı tutmak için bugün 20-30 dakikalık bir egzersiz veya tempolu yürüyüş yapmaya ne dersin?",
                messageEn = "You haven't logged a workout in 4 days. To boost heart health, energy, and metabolism, try fitting in a 20-30 min workout or brisk walk today.",
                metricLabelTr = "Son spor: 4 gün önce",
                metricLabelEn = "Last workout: 4d ago"
            )
        )

        fun sampleHealthyAndActive(): DailyRecapSnapshot = DailyRecapSnapshot(
            todayIso = "2026-11-29",
            yesterdayIso = "2026-11-28",
            yesterdayLabelTr = "28 Kasım 2026",
            yesterdayLabelEn = "28 November 2026",
            nutrition = DailyRecapCategory(
                tone = DailyRecapTone.POSITIVE,
                badgeTr = "Harika Denge",
                badgeEn = "Great Balance",
                headlineTr = "Dün çok sağlıklı beslendin!",
                headlineEn = "You ate very well yesterday!",
                messageTr = "Dün 1980 kcal ile günlük hedefine (2100 kcal) harika uyum sağladın. Bu istikrarlı beslenme düzeniyle böyle devam et!",
                messageEn = "You stayed right on target at 1980 / 2100 kcal yesterday. Keep up this awesome consistency!",
                metricLabelTr = "1980 / 2100 kcal",
                metricLabelEn = "1980 / 2100 kcal"
            ),
            workout = DailyRecapCategory(
                tone = DailyRecapTone.POSITIVE,
                badgeTr = "Harika Tempo",
                badgeEn = "Great Momentum",
                headlineTr = "Süper bir spor ritmindesin!",
                headlineEn = "Awesome workout streak!",
                messageTr = "Son 3 günde 2 kez antrenman yaptın! Düzenli hareket ederek hem formunu hem sağlığını güçlendiriyorsun, çok iyi gidiyorsun — böyle devam et!",
                messageEn = "You worked out 2 times in the last 3 days! Staying active keeps your fitness and health strong — keep it up!",
                metricLabelTr = "Son 3 günde 2 antrenman",
                metricLabelEn = "2 workouts in 3d"
            )
        )
    }
}

/**
 * Deterministic daily launch evaluation builder (0 AI quota cost) covering yesterday's nutrition
 * and recent workout cadence.
 */
class DailyRecapBuilder(
    private val database: HealthDatabase,
    private val tokenStorage: TokenStorage
) {
    fun buildDailyRecap(
        userId: Int = tokenStorage.getUserId(),
        todayIso: String = getTodayIso()
    ): DailyRecapSnapshot? {
        if (userId == 0 || todayIso.isBlank()) return null
        val foods = database.getAllFoods(userId)
        val workouts = database.getAllWorkouts(userId)
        val goal = database.getNutritionGoalForSync(userId) ?: NutritionGoal(
            id = "goal_$userId",
            userId = userId
        )
        return buildFromData(
            todayIso = todayIso,
            foods = foods,
            workouts = workouts,
            goal = goal
        )
    }

    companion object {
        fun buildFromData(
            todayIso: String,
            foods: List<FoodLog>,
            workouts: List<WorkoutLog>,
            goal: NutritionGoal
        ): DailyRecapSnapshot {
            val yesterdayIso = shiftDateIso(todayIso, -1)
            val targetCalories = goal.calories.coerceAtLeast(1200)
            val yesterdayCalories = foods
                .filter { !it.isDeleted && it.date == yesterdayIso }
                .sumOf { it.totalCalories }

            val nutrition = buildNutritionCategory(
                yesterdayCalories = yesterdayCalories,
                targetCalories = targetCalories
            )

            val explicitWorkouts = workouts.filter { !it.isDeleted && !it.isDailySteps && it.date <= todayIso }
            val workout = buildWorkoutCategory(
                todayIso = todayIso,
                explicitWorkouts = explicitWorkouts
            )

            return DailyRecapSnapshot(
                todayIso = todayIso,
                yesterdayIso = yesterdayIso,
                yesterdayLabelTr = formatDisplayDateTr(yesterdayIso, AppLanguage.TR),
                yesterdayLabelEn = formatDisplayDateTr(yesterdayIso, AppLanguage.EN),
                nutrition = nutrition,
                workout = workout
            )
        }

        private fun buildNutritionCategory(
            yesterdayCalories: Int,
            targetCalories: Int
        ): DailyRecapCategory {
            val upperThreshold = (targetCalories * 1.05).roundToInt()
            val lowerThreshold = (targetCalories * 0.75).roundToInt()

            return when {
                yesterdayCalories > upperThreshold -> {
                    val excess = yesterdayCalories - targetCalories
                    DailyRecapCategory(
                        tone = DailyRecapTone.WARNING,
                        badgeTr = "Kalori Sınırı Aşıldı",
                        badgeEn = "Over Target",
                        headlineTr = "Dün biraz fazla kalori aldın",
                        headlineEn = "You consumed extra calories yesterday",
                        messageTr = "Dün hedefinin $excess kcal üzerinde ($yesterdayCalories / $targetCalories kcal) beslendin. Endişelenme — bugün daha sağlıklı, bol proteinli ve dengeli öğünlerle bunu kolayca telafi edebilirsin.",
                        messageEn = "You went $excess kcal over your goal ($yesterdayCalories / $targetCalories kcal) yesterday. You can easily balance it out today with lighter, nutrient-dense meals.",
                        metricLabelTr = "$yesterdayCalories / $targetCalories kcal",
                        metricLabelEn = "$yesterdayCalories / $targetCalories kcal"
                    )
                }
                yesterdayCalories >= lowerThreshold -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.POSITIVE,
                        badgeTr = "Harika Denge",
                        badgeEn = "Great Balance",
                        headlineTr = "Dün çok sağlıklı beslendin!",
                        headlineEn = "You ate very well yesterday!",
                        messageTr = "Dün $yesterdayCalories kcal ile günlük hedefine ($targetCalories kcal) harika uyum sağladın. Bu istikrarlı beslenme düzeniyle böyle devam et!",
                        messageEn = "You hit $yesterdayCalories kcal against your $targetCalories kcal goal yesterday. Keep up this healthy consistency!",
                        metricLabelTr = "$yesterdayCalories / $targetCalories kcal",
                        metricLabelEn = "$yesterdayCalories / $targetCalories kcal"
                    )
                }
                yesterdayCalories > 0 -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.NEUTRAL,
                        badgeTr = "Düşük Kalori",
                        badgeEn = "Under Target",
                        headlineTr = "Dün hedefin altında kaldın",
                        headlineEn = "You were under target yesterday",
                        messageTr = "Dün yalnızca $yesterdayCalories kcal aldın (hedef: $targetCalories kcal). Enerjini ve kas sağlığını korumak için bugün yeterli ve besleyici öğünler tüketmeye özen göster.",
                        messageEn = "You only logged $yesterdayCalories kcal yesterday (goal: $targetCalories kcal). Be sure to fuel your body with balanced, nourishing meals today.",
                        metricLabelTr = "$yesterdayCalories / $targetCalories kcal",
                        metricLabelEn = "$yesterdayCalories / $targetCalories kcal"
                    )
                }
                else -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.NEUTRAL,
                        badgeTr = "Kayıt Yok",
                        badgeEn = "No Log",
                        headlineTr = "Dün beslenme kaydı girilmedi",
                        headlineEn = "No meals logged yesterday",
                        messageTr = "Dün için öğün kaydın bulunmuyor. Bugün yediklerini düzenli kaydederek günlük kalori ve makro hedeflerini çok daha kolay takip edebilirsin.",
                        messageEn = "You didn't log any meals yesterday. Tracking today's meals helps you stay on top of your calorie and macro targets.",
                        metricLabelTr = "0 / $targetCalories kcal",
                        metricLabelEn = "0 / $targetCalories kcal"
                    )
                }
            }
        }

        private fun buildWorkoutCategory(
            todayIso: String,
            explicitWorkouts: List<WorkoutLog>
        ): DailyRecapCategory {
            val last3Start = shiftDateIso(todayIso, -3)
            val last7Start = shiftDateIso(todayIso, -7)
            val workoutsLast3Days = explicitWorkouts.count { it.date in last3Start..todayIso }
            val workoutsLast7Days = explicitWorkouts.count { it.date in last7Start..todayIso }
            val lastWorkoutDate = explicitWorkouts.maxByOrNull { it.date }?.date
            val daysSinceLastWorkout = lastWorkoutDate?.let { calculateDaysBetween(it, todayIso).coerceAtLeast(0) }

            return when {
                workoutsLast3Days >= 2 -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.POSITIVE,
                        badgeTr = "Harika Tempo",
                        badgeEn = "Strong Rhythm",
                        headlineTr = "Süper bir spor ritmindesin!",
                        headlineEn = "You're in a great workout rhythm!",
                        messageTr = "Son 3 günde $workoutsLast3Days kez antrenman yaptın! Düzenli hareket ederek hem formunu hem sağlığını güçlendiriyorsun, çok iyi gidiyorsun — böyle devam et!",
                        messageEn = "You completed $workoutsLast3Days workouts in the last 3 days! Your consistency is building real strength and health — keep it up!",
                        metricLabelTr = "Son 3 günde $workoutsLast3Days antrenman",
                        metricLabelEn = "$workoutsLast3Days workouts in 3d"
                    )
                }
                daysSinceLastWorkout != null && daysSinceLastWorkout <= 2 -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.POSITIVE,
                        badgeTr = "Aktif Ritim",
                        badgeEn = "Active Pace",
                        headlineTr = "Spor düzenini koruyorsun",
                        headlineEn = "You're keeping your momentum",
                        messageTr = "Son günlerde aktif kalarak güzel bir tempo yakaladın (son 7 günde $workoutsLast7Days antrenman). Bugün de kısa bir egzersiz veya tempolu yürüyüşle bu ivmeyi sürdürebilirsin.",
                        messageEn = "You've stayed active recently ($workoutsLast7Days workout(s) in the last 7 days). Keep the streak going with a session or brisk walk today.",
                        metricLabelTr = "Son 7 günde $workoutsLast7Days antrenman",
                        metricLabelEn = "$workoutsLast7Days workouts in 7d"
                    )
                }
                daysSinceLastWorkout != null && daysSinceLastWorkout >= 3 -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.WARNING,
                        badgeTr = "Harekete Geç",
                        badgeEn = "Time to Move",
                        headlineTr = "Son $daysSinceLastWorkout gündür spor yapmıyorsun",
                        headlineEn = "No workouts in the last $daysSinceLastWorkout days",
                        messageTr = "Son $daysSinceLastWorkout gündür kayıtlı antrenmanın yok. Kalp sağlığını korumak, enerjini yükseltmek ve metabolizmanı canlı tutmak için bugün 20-30 dakikalık bir egzersiz veya tempolu yürüyüş yapmaya ne dersin?",
                        messageEn = "You haven't logged a workout in $daysSinceLastWorkout days. A 20-30 minute workout or brisk walk today will boost your heart health, energy, and metabolism.",
                        metricLabelTr = "Son spor: $daysSinceLastWorkout gün önce",
                        metricLabelEn = "Last workout: ${daysSinceLastWorkout}d ago"
                    )
                }
                else -> {
                    DailyRecapCategory(
                        tone = DailyRecapTone.NEUTRAL,
                        badgeTr = "İlk Adım",
                        badgeEn = "First Step",
                        headlineTr = "Hareket zamanı!",
                        headlineEn = "Time to get moving!",
                        messageTr = "Henüz kayıtlı bir antrenmanın bulunmuyor. Daha zinde, enerjik ve sağlıklı hissetmek için bugün kısa bir yürüyüş ya da hafif bir egzersizle ilk adımı atabilirsin.",
                        messageEn = "You don't have any logged workouts yet. Start today with a short walk or light workout to feel stronger and more energized.",
                        metricLabelTr = "Henüz kayıt yok",
                        metricLabelEn = "No workouts yet"
                    )
                }
            }
        }
    }
}
