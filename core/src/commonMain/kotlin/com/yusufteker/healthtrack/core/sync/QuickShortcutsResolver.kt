package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.CustomFoodItem
import com.yusufteker.healthtrack.core.model.FoodItem
import com.yusufteker.healthtrack.core.model.FoodLog
import com.yusufteker.healthtrack.core.model.FoodQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.QuickFoodShortcut
import com.yusufteker.healthtrack.core.model.QuickShortcutMode
import com.yusufteker.healthtrack.core.model.QuickWorkoutShortcut
import com.yusufteker.healthtrack.core.model.SportType
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import kotlin.math.roundToInt

/**
 * Deterministic resolver for user-customizable Quick Workout and Quick Food shortcuts.
 * Shared across WorkoutScreen, FoodScreen, Android Widgets, and iOS WidgetKit so all
 * surfaces display the exact same user-selected favorites and frequent/recent entries.
 */
object QuickShortcutsResolver {

    const val MAX_WIDGET_SHORTCUTS = 6
    const val MIN_WORKOUT_DURATION_MINUTES = 5
    const val MAX_WORKOUT_DURATION_MINUTES = 240
    const val WORKOUT_DURATION_STEP_MINUTES = 5

    val SPORT_CATEGORY_ORDER: List<SportType> = listOf(
        SportType.TENNIS,
        SportType.FITNESS,
        SportType.RUNNING,
        SportType.ROWING,
        SportType.BASKETBALL,
        SportType.FOOTBALL,
        SportType.CYCLING,
        SportType.SWIMMING,
        SportType.WALKING,
        SportType.YOGA_PILATES,
        SportType.VOLLEYBALL,
        SportType.BOXING,
        SportType.HIIT,
        SportType.CALISTHENICS,
        SportType.DANCE
    )

    private val leadingDurationRegex = Regex(
        """^\s*\d+(?:[.,]\d+)?\s*(?:dk|dak|dakika|min|mins|minute|minutes|saat|sa|hr|hrs|hour|hours)\s+""",
        RegexOption.IGNORE_CASE
    )

    private val trailingDurationRegex = Regex(
        """\s*[-•(]?\s*\d+(?:[.,]\d+)?\s*(?:dk|dak|dakika|min|mins|minute|minutes|saat|sa|hr|hrs|hour|hours)\s*\)?\s*$""",
        RegexOption.IGNORE_CASE
    )

    fun normalizeKey(text: String): String =
        text.trim().lowercase().replace(Regex("\\s+"), " ")

    fun stripDurationFromTitle(title: String): String {
        var cleaned = title.trim()
        cleaned = leadingDurationRegex.replace(cleaned, "").trim()
        cleaned = trailingDurationRegex.replace(cleaned, "").trim()
        return cleaned.ifBlank { title.trim() }
    }

    fun workoutCategoryKey(sport: SportType, title: String): String =
        if (sport != SportType.OTHER) {
            "sport:${sport.name}"
        } else {
            val base = normalizeKey(stripDurationFromTitle(title))
            if (base.isBlank()) "sport:${SportType.OTHER.name}" else "other:$base"
        }

    fun workoutCategoryKey(shortcut: QuickWorkoutShortcut): String =
        workoutCategoryKey(shortcut.resolvedSportType(), shortcut.title)

    fun formatWorkoutShortcutTitle(
        baseLabel: String,
        durationMinutes: Int,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String {
        val minUnit = trEn("dk", "min", language)
        val cleanBase = stripDurationFromTitle(baseLabel)
        return "$durationMinutes $minUnit $cleanBase"
    }

    fun roundToNearest5Minutes(minutes: Double): Int =
        (((minutes / WORKOUT_DURATION_STEP_MINUTES.toDouble()).roundToInt()) * WORKOUT_DURATION_STEP_MINUTES)
            .coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)

    fun stepWorkoutDurationBy5(currentMinutes: Int, direction: Int): Int {
        val safeCurrent = currentMinutes.coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)
        return when {
            direction > 0 -> (((safeCurrent / WORKOUT_DURATION_STEP_MINUTES) + 1) * WORKOUT_DURATION_STEP_MINUTES)
                .coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)
            direction < 0 -> ((((safeCurrent - 1) / WORKOUT_DURATION_STEP_MINUTES)) * WORKOUT_DURATION_STEP_MINUTES)
                .coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)
            else -> safeCurrent
        }
    }

    fun adjustWorkoutShortcutDuration(
        shortcut: QuickWorkoutShortcut,
        newDurationMinutes: Int,
        language: AppLanguage = LocalizationManager.currentLanguage,
        referenceCaloriesPerMinute: Double? = null
    ): QuickWorkoutShortcut {
        val clampedDuration = newDurationMinutes.coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)
        val sport = shortcut.resolvedSportType()
        val kcalPerMin = referenceCaloriesPerMinute?.takeIf { it > 0.0 } ?: when {
            shortcut.durationMinutes > 0 && shortcut.caloriesBurned > 0 ->
                shortcut.caloriesBurned.toDouble() / shortcut.durationMinutes.toDouble()
            sport.defaultDurationMinutes > 0 ->
                sport.defaultCalories.toDouble() / sport.defaultDurationMinutes.toDouble()
            else -> 7.0
        }
        val updatedCalories = if (clampedDuration == shortcut.durationMinutes && shortcut.caloriesBurned > 0) {
            shortcut.caloriesBurned
        } else {
            (kcalPerMin * clampedDuration).roundToInt().coerceIn(10, 4000)
        }
        val stripped = stripDurationFromTitle(shortcut.title)
        val baseLabel = if (stripped.isNotBlank()) stripped else sport.localizedTitle(language)
        return shortcut.copy(
            title = formatWorkoutShortcutTitle(baseLabel, clampedDuration, language),
            durationMinutes = clampedDuration,
            caloriesBurned = updatedCalories,
            emoji = sport.emoji,
            sportType = sport.name
        )
    }

    fun defaultWorkoutShortcuts(language: AppLanguage = LocalizationManager.currentLanguage): List<QuickWorkoutShortcut> =
        listOf(
            QuickWorkoutShortcut(
                id = "preset_run_30",
                title = trEn("30 dk Koşu", "30 min Run", language),
                durationMinutes = 30,
                caloriesBurned = 310,
                emoji = SportType.RUNNING.emoji,
                sportType = SportType.RUNNING.name
            ),
            QuickWorkoutShortcut(
                id = "preset_fitness_45",
                title = trEn("45 dk Fitness", "45 min Fitness", language),
                durationMinutes = 45,
                caloriesBurned = 260,
                emoji = SportType.FITNESS.emoji,
                sportType = SportType.FITNESS.name
            ),
            QuickWorkoutShortcut(
                id = "preset_walk_30",
                title = trEn("30 dk Yürüyüş", "30 min Walk", language),
                durationMinutes = 30,
                caloriesBurned = 150,
                emoji = SportType.WALKING.emoji,
                sportType = SportType.WALKING.name
            ),
            QuickWorkoutShortcut(
                id = "preset_cycling_30",
                title = trEn("30 dk Bisiklet", "30 min Cycling", language),
                durationMinutes = 30,
                caloriesBurned = 250,
                emoji = SportType.CYCLING.emoji,
                sportType = SportType.CYCLING.name
            ),
            QuickWorkoutShortcut(
                id = "preset_hiit_20",
                title = trEn("20 dk HIIT", "20 min HIIT", language),
                durationMinutes = 20,
                caloriesBurned = 240,
                emoji = SportType.HIIT.emoji,
                sportType = SportType.HIIT.name
            ),
            QuickWorkoutShortcut(
                id = "preset_yoga_30",
                title = trEn("30 dk Pilates", "30 min Pilates", language),
                durationMinutes = 30,
                caloriesBurned = 130,
                emoji = SportType.YOGA_PILATES.emoji,
                sportType = SportType.YOGA_PILATES.name
            )
        )

    fun allSportCategoryPresets(language: AppLanguage = LocalizationManager.currentLanguage): List<QuickWorkoutShortcut> =
        SPORT_CATEGORY_ORDER.map { sport ->
            val duration = sport.defaultDurationMinutes.coerceIn(MIN_WORKOUT_DURATION_MINUTES, MAX_WORKOUT_DURATION_MINUTES)
            QuickWorkoutShortcut(
                id = "preset_sport_${sport.name.lowercase()}",
                title = formatWorkoutShortcutTitle(sport.localizedTitle(language), duration, language),
                durationMinutes = duration,
                caloriesBurned = sport.defaultCalories,
                emoji = sport.emoji,
                sportType = sport.name
            )
        }

    fun defaultFoodShortcuts(language: AppLanguage = LocalizationManager.currentLanguage): List<QuickFoodShortcut> =
        listOf(
            QuickFoodShortcut(
                id = "preset_food_eggs",
                name = trEn("Haşlanmış Yumurta", "Boiled Eggs", language),
                portion = trEn("2 Adet", "2 pcs", language),
                calories = 144,
                proteinG = 12.6,
                carbsG = 0.8,
                fatG = 9.6,
                fiberG = 0.0,
                emoji = "🥚"
            ),
            QuickFoodShortcut(
                id = "preset_food_chicken",
                name = trEn("Tavuk Göğsü", "Chicken Breast", language),
                portion = "150g",
                calories = 248,
                proteinG = 46.5,
                carbsG = 0.0,
                fatG = 5.4,
                fiberG = 0.0,
                emoji = "🍗"
            ),
            QuickFoodShortcut(
                id = "preset_food_oats",
                name = trEn("Yulaf Ezmesi", "Rolled Oats", language),
                portion = "50g",
                calories = 190,
                proteinG = 6.6,
                carbsG = 33.8,
                fatG = 3.3,
                fiberG = 5.0,
                emoji = "🥣"
            ),
            QuickFoodShortcut(
                id = "preset_food_yogurt",
                name = trEn("Süzme Yoğurt", "Greek Yogurt", language),
                portion = "150g",
                calories = 140,
                proteinG = 15.0,
                carbsG = 5.5,
                fatG = 6.5,
                fiberG = 0.0,
                emoji = "🥛"
            ),
            QuickFoodShortcut(
                id = "preset_food_banana",
                name = trEn("Muz", "Banana", language),
                portion = trEn("1 Adet", "1 pc", language),
                calories = 105,
                proteinG = 1.3,
                carbsG = 27.0,
                fatG = 0.4,
                fiberG = 3.1,
                emoji = "🍌"
            ),
            QuickFoodShortcut(
                id = "preset_food_whey",
                name = trEn("Protein Shake", "Protein Shake", language),
                portion = trEn("1 Ölçek", "1 Scoop", language),
                calories = 120,
                proteinG = 24.0,
                carbsG = 2.5,
                fatG = 1.5,
                fiberG = 0.0,
                emoji = "🥤"
            )
        )

    fun guessFoodEmoji(name: String): String {
        val lower = SportType.normalizeForSportMatch(name)
        return when {
            lower.contains("yumurta") || lower.contains("omlet") || lower.contains("egg") || lower.contains("menemen") -> "🥚"
            lower.contains("tavuk") || lower.contains("hindi") || lower.contains("chicken") || lower.contains("turkey") -> "🍗"
            lower.contains("balik") || lower.contains("somon") || lower.contains("ton") || lower.contains("fish") || lower.contains("salmon") || lower.contains("tuna") -> "🐟"
            lower.contains("et") || lower.contains("kofte") || lower.contains("dana") || lower.contains("biftek") || lower.contains("beef") || lower.contains("steak") -> "🥩"
            lower.contains("yulaf") || lower.contains("oat") || lower.contains("corba") || lower.contains("soup") || lower.contains("kase") -> "🥣"
            lower.contains("pilav") || lower.contains("pirinc") || lower.contains("bulgur") || lower.contains("rice") -> "🍚"
            lower.contains("makarna") || lower.contains("pasta") || lower.contains("spagetti") -> "🍝"
            lower.contains("salata") || lower.contains("salad") || lower.contains("sebze") || lower.contains("brokoli") -> "🥗"
            lower.contains("ekmek") || lower.contains("tost") || lower.contains("simit") || lower.contains("bread") || lower.contains("toast") -> "🍞"
            lower.contains("sut") || lower.contains("yogurt") || lower.contains("ayran") || lower.contains("kefir") || lower.contains("milk") -> "🥛"
            lower.contains("peynir") || lower.contains("kasar") || lower.contains("lor") || lower.contains("cheese") -> "🧀"
            lower.contains("muz") || lower.contains("banana") -> "🍌"
            lower.contains("elma") || lower.contains("apple") -> "🍎"
            lower.contains("avokado") || lower.contains("avocado") -> "🥑"
            lower.contains("kahve") || lower.contains("latte") || lower.contains("coffee") || lower.contains("espresso") -> "☕"
            lower.contains("protein") || lower.contains("whey") || lower.contains("shake") -> "🥤"
            lower.contains("badem") || lower.contains("ceviz") || lower.contains("findik") || lower.contains("fistik") || lower.contains("nut") -> "🥜"
            else -> "🍽️"
        }
    }

    private data class WorkoutBucket(
        val key: String,
        val title: String,
        val durationMinutes: Int,
        val caloriesBurned: Int,
        val sport: SportType,
        val count: Int,
        val lastTimestamp: Long
    )

    private fun aggregateWorkouts(
        allWorkouts: List<WorkoutLog>,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): List<WorkoutBucket> {
        val explicit = allWorkouts.filter { !it.isDeleted && !it.isDailySteps && it.rawText.isNotBlank() }
        if (explicit.isEmpty()) return emptyList()

        // Collapse all logs of the same sport category (e.g., 12/13/14 min Google Fit walks -> single WALKING bucket)
        val grouped = LinkedHashMap<String, MutableList<WorkoutLog>>()
        explicit.forEach { log ->
            val sport = SportType.fromWorkout(log)
            val key = workoutCategoryKey(sport, log.rawText)
            if (key.isNotBlank()) {
                grouped.getOrPut(key) { mutableListOf() }.add(log)
            }
        }

        return grouped.map { (key, logs) ->
            val latest = logs.maxByOrNull { maxOf(it.updatedAt, it.createdAt) } ?: logs.first()
            val sport = SportType.fromWorkout(latest)
            val validDurs = logs.map { it.durationMinutes }.filter { it > 0 }
            val avgDur = validDurs.takeIf { it.isNotEmpty() }?.average()
                ?: sport.defaultDurationMinutes.toDouble()
            val roundedDur = roundToNearest5Minutes(avgDur)

            val paired = logs.filter { it.durationMinutes > 0 && it.caloriesBurned > 0 }
            val kcalPerMin = if (paired.isNotEmpty()) {
                paired.sumOf { it.caloriesBurned }.toDouble() / paired.sumOf { it.durationMinutes }.toDouble()
            } else {
                sport.defaultCalories.toDouble() / sport.defaultDurationMinutes.coerceAtLeast(1).toDouble()
            }
            val estimatedCal = (kcalPerMin * roundedDur).roundToInt().coerceIn(10, 4000)

            val baseLabel = if (sport != SportType.OTHER) {
                sport.localizedTitle(language)
            } else {
                stripDurationFromTitle(
                    com.yusufteker.healthtrack.core.model.WorkoutTitleFormatter.formatDisplayTitle(
                        rawText = latest.rawText,
                        durationMinutes = 0,
                        aiAnalysis = latest.aiAnalysis,
                        language = language
                    )
                ).ifBlank { sport.localizedTitle(language) }
            }

            WorkoutBucket(
                key = key,
                title = formatWorkoutShortcutTitle(baseLabel, roundedDur, language),
                durationMinutes = roundedDur,
                caloriesBurned = estimatedCal,
                sport = sport,
                count = logs.size,
                lastTimestamp = maxOf(latest.updatedAt, latest.createdAt)
            )
        }
    }

    fun resolveQuickWorkouts(
        allWorkouts: List<WorkoutLog>,
        config: WorkoutQuickShortcutsConfig,
        language: AppLanguage = LocalizationManager.currentLanguage,
        limit: Int = MAX_WIDGET_SHORTCUTS
    ): List<QuickWorkoutShortcut> {
        val result = mutableListOf<QuickWorkoutShortcut>()
        val seenPinnedTitles = mutableSetOf<String>()
        val seenCategories = mutableSetOf<String>()
        val hidden = config.hiddenKeys.map(::normalizeKey).toSet()

        fun addCategoryItemIfNew(item: QuickWorkoutShortcut): Boolean {
            if (result.size >= limit) return false
            val categoryKey = workoutCategoryKey(item)
            if (categoryKey.isBlank() || categoryKey in seenCategories) return false
            seenCategories.add(categoryKey)
            result.add(item)
            return true
        }

        // 1. Pinned favorites always come first in user's chosen order
        config.pinnedItems.forEach { pinned ->
            if (result.size < limit) {
                val titleKey = normalizeKey(pinned.title)
                if (titleKey.isNotBlank() && seenPinnedTitles.add(titleKey)) {
                    val sport = pinned.resolvedSportType()
                    seenCategories.add(workoutCategoryKey(sport, pinned.title))
                    result.add(
                        pinned.copy(
                            isPinned = true,
                            emoji = sport.emoji,
                            sportType = pinned.sportType ?: sport.name
                        )
                    )
                }
            }
        }

        if (config.mode == QuickShortcutMode.CUSTOM && result.isNotEmpty()) {
            return result.take(limit)
        }

        // 2. Fill from user's history according to selected mode (FREQUENT or RECENT), 1 entry per sport category
        val buckets = aggregateWorkouts(allWorkouts, language)
        val orderedBuckets = when (config.mode) {
            QuickShortcutMode.RECENT -> buckets.sortedByDescending { it.lastTimestamp }
            QuickShortcutMode.FREQUENT, QuickShortcutMode.CUSTOM -> buckets.sortedWith(
                compareByDescending<WorkoutBucket> { it.count }
                    .thenByDescending { it.lastTimestamp }
            )
        }

        orderedBuckets.forEach { bucket ->
            val isHidden = normalizeKey(bucket.key) in hidden || normalizeKey(bucket.title) in hidden
            if (!isHidden) {
                addCategoryItemIfNew(
                    QuickWorkoutShortcut(
                        id = "hist_${bucket.key.hashCode()}",
                        title = bucket.title,
                        durationMinutes = bucket.durationMinutes,
                        caloriesBurned = bucket.caloriesBurned,
                        emoji = bucket.sport.emoji,
                        isPinned = false,
                        sportType = bucket.sport.name
                    )
                )
            }
        }

        // 3. Ensure at least 3 sensible defaults for new users so the bar & widget are always immediately useful
        if (result.size < 3) {
            defaultWorkoutShortcuts(language).forEach { preset ->
                val presetCat = workoutCategoryKey(preset)
                val isHidden = normalizeKey(presetCat) in hidden || normalizeKey(preset.title) in hidden
                if (result.size < 3 && !isHidden) {
                    addCategoryItemIfNew(preset)
                }
            }
        }

        return result.take(limit)
    }

    fun collectWorkoutCandidates(
        allWorkouts: List<WorkoutLog>,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): List<QuickWorkoutShortcut> {
        val result = mutableListOf<QuickWorkoutShortcut>()
        val seenCategories = mutableSetOf<String>()

        aggregateWorkouts(allWorkouts, language)
            .sortedWith(compareByDescending<WorkoutBucket> { it.count }.thenByDescending { it.lastTimestamp })
            .forEach { bucket ->
                if (seenCategories.add(bucket.key)) {
                    result.add(
                        QuickWorkoutShortcut(
                            id = "hist_${bucket.key.hashCode()}",
                            title = bucket.title,
                            durationMinutes = bucket.durationMinutes,
                            caloriesBurned = bucket.caloriesBurned,
                            emoji = bucket.sport.emoji,
                            sportType = bucket.sport.name
                        )
                    )
                }
            }

        allSportCategoryPresets(language).forEach { preset ->
            if (seenCategories.add(workoutCategoryKey(preset))) {
                result.add(preset)
            }
        }

        return result
    }

    private data class FoodBucket(
        val key: String,
        val latestItem: FoodItem,
        val count: Int,
        val lastTimestamp: Long
    )

    private fun aggregateFoods(allFoods: List<FoodLog>): List<FoodBucket> {
        val validLogs = allFoods.filter { !it.isDeleted }
        if (validLogs.isEmpty()) return emptyList()

        val grouped = LinkedHashMap<String, MutableList<Pair<FoodItem, Long>>>()
        validLogs.forEach { log ->
            val logTs = maxOf(log.updatedAt, log.createdAt)
            log.items.forEach { item ->
                val cleanName = item.name.trim()
                if (cleanName.isNotBlank() && item.calories > 0) {
                    val key = normalizeKey(cleanName)
                    val ts = item.loggedAt ?: logTs
                    grouped.getOrPut(key) { mutableListOf() }.add(item to ts)
                }
            }
        }

        return grouped.map { (key, entries) ->
            val latestPair = entries.maxByOrNull { it.second } ?: entries.first()
            FoodBucket(
                key = key,
                latestItem = latestPair.first,
                count = entries.size,
                lastTimestamp = latestPair.second
            )
        }
    }

    fun resolveQuickFoods(
        allFoods: List<FoodLog>,
        customFoods: List<CustomFoodItem>,
        config: FoodQuickShortcutsConfig,
        language: AppLanguage = LocalizationManager.currentLanguage,
        limit: Int = MAX_WIDGET_SHORTCUTS
    ): List<QuickFoodShortcut> {
        val result = mutableListOf<QuickFoodShortcut>()
        val seenKeys = mutableSetOf<String>()
        val hidden = config.hiddenKeys.map(::normalizeKey).toSet()

        fun addIfNew(item: QuickFoodShortcut): Boolean {
            if (result.size >= limit) return false
            val key = normalizeKey(item.name)
            if (key.isBlank() || key in seenKeys) return false
            seenKeys.add(key)
            result.add(item)
            return true
        }

        // 1. User-pinned favorite foods always appear first
        config.pinnedItems.forEach { pinned ->
            addIfNew(pinned.copy(isPinned = true))
        }

        if (config.mode == QuickShortcutMode.CUSTOM && result.isNotEmpty()) {
            return result.take(limit)
        }

        // 2. Fill from logged food history according to selected mode (FREQUENT or RECENT)
        val buckets = aggregateFoods(allFoods)
        val orderedBuckets = when (config.mode) {
            QuickShortcutMode.RECENT -> buckets.sortedByDescending { it.lastTimestamp }
            QuickShortcutMode.FREQUENT, QuickShortcutMode.CUSTOM -> buckets.sortedWith(
                compareByDescending<FoodBucket> { it.count }
                    .thenByDescending { it.lastTimestamp }
            )
        }

        orderedBuckets.forEach { bucket ->
            if (bucket.key !in hidden) {
                val item = bucket.latestItem
                addIfNew(
                    QuickFoodShortcut(
                        id = "food_${bucket.key.hashCode()}",
                        name = item.name.trim(),
                        portion = item.formattedPortion.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                        calories = item.calories,
                        proteinG = item.proteinG,
                        carbsG = item.carbsG,
                        fatG = item.fatG,
                        fiberG = item.fiberG,
                        emoji = guessFoodEmoji(item.name),
                        isPinned = false
                    )
                )
            }
        }

        // 3. Also fill from user's custom inventory if still under limit
        if (result.size < limit) {
            customFoods.filter { it.name.isNotBlank() && it.calories > 0 }.forEach { custom ->
                val key = normalizeKey(custom.name)
                if (key !in hidden) {
                    addIfNew(
                        QuickFoodShortcut(
                            id = "custom_${custom.id}",
                            name = custom.name.trim(),
                            portion = custom.portionUnit.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                            calories = custom.calories,
                            proteinG = custom.proteinG,
                            carbsG = custom.carbsG,
                            fatG = custom.fatG,
                            fiberG = custom.fiberG,
                            emoji = guessFoodEmoji(custom.name),
                            isPinned = false
                        )
                    )
                }
            }
        }

        // 4. Pad at least 3 verified staples for new users
        if (result.size < 3) {
            defaultFoodShortcuts(language).forEach { preset ->
                if (result.size < 3 && normalizeKey(preset.name) !in hidden) {
                    addIfNew(preset)
                }
            }
        }

        return result.take(limit)
    }

    fun collectFoodCandidates(
        allFoods: List<FoodLog>,
        customFoods: List<CustomFoodItem>,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): List<QuickFoodShortcut> {
        val result = mutableListOf<QuickFoodShortcut>()
        val seen = mutableSetOf<String>()

        aggregateFoods(allFoods)
            .sortedWith(compareByDescending<FoodBucket> { it.count }.thenByDescending { it.lastTimestamp })
            .forEach { bucket ->
                if (seen.add(bucket.key)) {
                    val item = bucket.latestItem
                    result.add(
                        QuickFoodShortcut(
                            id = "food_${bucket.key.hashCode()}",
                            name = item.name.trim(),
                            portion = item.formattedPortion.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                            calories = item.calories,
                            proteinG = item.proteinG,
                            carbsG = item.carbsG,
                            fatG = item.fatG,
                            fiberG = item.fiberG,
                            emoji = guessFoodEmoji(item.name)
                        )
                    )
                }
            }

        customFoods.filter { it.name.isNotBlank() && it.calories > 0 }.forEach { custom ->
            if (seen.add(normalizeKey(custom.name))) {
                result.add(
                    QuickFoodShortcut(
                        id = "custom_${custom.id}",
                        name = custom.name.trim(),
                        portion = custom.portionUnit.ifBlank { trEn("1 Porsiyon", "1 Serving", language) },
                        calories = custom.calories,
                        proteinG = custom.proteinG,
                        carbsG = custom.carbsG,
                        fatG = custom.fatG,
                        fiberG = custom.fiberG,
                        emoji = guessFoodEmoji(custom.name)
                    )
                )
            }
        }

        defaultFoodShortcuts(language).forEach { preset ->
            if (seen.add(normalizeKey(preset.name))) {
                result.add(preset)
            }
        }

        return result
    }
}
