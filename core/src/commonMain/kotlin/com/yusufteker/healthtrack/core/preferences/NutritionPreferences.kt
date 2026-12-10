package com.yusufteker.healthtrack.core.preferences

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.FoodQuickShortcutsConfig
import com.yusufteker.healthtrack.core.model.MealPlannerWeeklyQuota
import com.yusufteker.healthtrack.core.model.RestModeConfig
import com.yusufteker.healthtrack.core.model.UserSession
import com.yusufteker.healthtrack.core.model.WorkoutQuickShortcutsConfig
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import com.yusufteker.healthtrack.core.utils.getTodayIso
import com.yusufteker.healthtrack.core.utils.getWeekBoundsIso
import com.yusufteker.healthtrack.core.utils.shiftDateIso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Stores nutrition-related preferences:
 * - Hidden frequent foods
 * - Excluded & favorite food ingredients (for smart meal suggestions & planner)
 * - Weekly meal planner free-tier quota tracking
 * - Rest Mode configuration & streak protection archive
 */
class NutritionPreferences(
    private val settings: Settings = Settings(),
    private val currentUserIdProvider: () -> Int = { settings.getInt(KEY_USER_ID, 0) },
    private val isPremiumProvider: () -> Boolean = { computeIsPremiumFromSettings(settings) }
) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _restModeFlow = MutableStateFlow(loadRestModeConfigRaw())
    val restModeFlow: StateFlow<RestModeConfig> = _restModeFlow.asStateFlow()

    private val _excludedFoodIngredientsFlow = MutableStateFlow(getExcludedFoodIngredients())
    val excludedFoodIngredientsFlow: StateFlow<Set<String>> = _excludedFoodIngredientsFlow.asStateFlow()

    private val _favoriteFoodIngredientsFlow = MutableStateFlow(getFavoriteFoodIngredients())
    val favoriteFoodIngredientsFlow: StateFlow<Set<String>> = _favoriteFoodIngredientsFlow.asStateFlow()

    private val _workoutQuickShortcutsFlow = MutableStateFlow(getWorkoutQuickShortcutsConfig())
    val workoutQuickShortcutsFlow: StateFlow<WorkoutQuickShortcutsConfig> = _workoutQuickShortcutsFlow.asStateFlow()

    private val _foodQuickShortcutsFlow = MutableStateFlow(getFoodQuickShortcutsConfig())
    val foodQuickShortcutsFlow: StateFlow<FoodQuickShortcutsConfig> = _foodQuickShortcutsFlow.asStateFlow()

    // ── Hidden Frequent Foods ────────────────────────────────────────────

    fun getHiddenFrequentFoodNames(userId: Int): Set<String> {
        val raw = settings.getStringOrNull("${KEY_HIDDEN_FREQUENT_FOODS}_$userId") ?: return emptySet()
        return raw.split(LIST_DELIMITER).map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
    }

    fun hideFrequentFoodName(userId: Int, foodName: String) {
        val normalized = foodName.trim().lowercase()
        if (normalized.isBlank()) return
        val updated = getHiddenFrequentFoodNames(userId) + normalized
        settings.putString("${KEY_HIDDEN_FREQUENT_FOODS}_$userId", updated.joinToString(LIST_DELIMITER))
    }

    fun unhideFrequentFoodName(userId: Int, foodName: String) {
        val normalized = foodName.trim().lowercase()
        if (normalized.isBlank()) return
        val updated = getHiddenFrequentFoodNames(userId) - normalized
        val key = "${KEY_HIDDEN_FREQUENT_FOODS}_$userId"
        if (updated.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, updated.joinToString(LIST_DELIMITER))
        }
    }

    // ── Excluded & Favorite Ingredients ──────────────────────────────────

    fun getExcludedFoodIngredients(userId: Int = currentUserIdProvider()): Set<String> {
        if (userId == 0) return emptySet()
        val raw = settings.getStringOrNull("${KEY_EXCLUDED_FOOD_INGREDIENTS}_$userId") ?: return emptySet()
        return raw.split(LIST_DELIMITER).map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    fun setExcludedFoodIngredients(
        ingredients: Set<String>,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId == 0) return
        val clean = ingredients.map { it.trim() }.filter { it.isNotBlank() }.toSet()
        val key = "${KEY_EXCLUDED_FOOD_INGREDIENTS}_$userId"
        if (clean.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, clean.joinToString(LIST_DELIMITER))
        }
        if (userId == currentUserIdProvider()) {
            _excludedFoodIngredientsFlow.value = clean
        }
    }

    fun getFavoriteFoodIngredients(userId: Int = currentUserIdProvider()): Set<String> {
        if (userId == 0) return emptySet()
        val raw = settings.getStringOrNull("${KEY_FAVORITE_FOOD_INGREDIENTS}_$userId") ?: return emptySet()
        return raw.split(LIST_DELIMITER).map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    fun setFavoriteFoodIngredients(
        ingredients: Set<String>,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId == 0) return
        val clean = ingredients.map { it.trim() }.filter { it.isNotBlank() }.toSet()
        val key = "${KEY_FAVORITE_FOOD_INGREDIENTS}_$userId"
        if (clean.isEmpty()) {
            settings.remove(key)
        } else {
            settings.putString(key, clean.joinToString(LIST_DELIMITER))
        }
        if (userId == currentUserIdProvider()) {
            _favoriteFoodIngredientsFlow.value = clean
        }
    }

    // ── Weekly Meal Planner Quota ────────────────────────────────────────

    private fun normalizeQuotaUserId(userId: Int): Int = userId.takeIf { it != 0 } ?: -1

    fun getMealPlannerWeeklyQuota(
        userId: Int = currentUserIdProvider(),
        todayIso: String = getTodayIso(),
        existingPlanWeekStartIso: String? = null
    ): MealPlannerWeeklyQuota {
        val uid = normalizeQuotaUserId(userId)
        val weekMondayIso = getWeekBoundsIso(todayIso).first
        val nextResetIso = shiftDateIso(weekMondayIso, 7)
        val storedWeek = settings.getStringOrNull("${KEY_MEAL_PLANNER_QUOTA_WEEK}_$uid")
        val isSameWeek = storedWeek == weekMondayIso
        val storedPlansUsed = if (isSameWeek) {
            settings.getInt("${KEY_MEAL_PLANNER_PLANS_USED}_$uid", 0).coerceAtLeast(0)
        } else {
            0
        }
        val storedSwapsUsed = if (isSameWeek) {
            settings.getInt("${KEY_MEAL_PLANNER_SWAPS_USED}_$uid", 0).coerceAtLeast(0)
        } else {
            0
        }
        val existingPlanInSameWeek = !existingPlanWeekStartIso.isNullOrBlank() &&
            getWeekBoundsIso(existingPlanWeekStartIso).first == weekMondayIso
        val effectivePlansUsed = if (existingPlanInSameWeek) {
            maxOf(storedPlansUsed, 1)
        } else {
            storedPlansUsed
        }
        return MealPlannerWeeklyQuota(
            isPremium = isPremiumProvider(),
            weekStartMondayIso = weekMondayIso,
            nextResetDateIso = nextResetIso,
            plansUsedThisWeek = effectivePlansUsed,
            swapsUsedThisWeek = storedSwapsUsed
        )
    }

    fun recordMealPlannerPlanGeneration(
        userId: Int = currentUserIdProvider(),
        todayIso: String = getTodayIso()
    ): MealPlannerWeeklyQuota {
        val uid = normalizeQuotaUserId(userId)
        val weekMondayIso = getWeekBoundsIso(todayIso).first
        val weekKey = "${KEY_MEAL_PLANNER_QUOTA_WEEK}_$uid"
        val plansKey = "${KEY_MEAL_PLANNER_PLANS_USED}_$uid"
        val swapsKey = "${KEY_MEAL_PLANNER_SWAPS_USED}_$uid"
        val isSameWeek = settings.getStringOrNull(weekKey) == weekMondayIso
        val nextPlansUsed = (if (isSameWeek) settings.getInt(plansKey, 0).coerceAtLeast(0) else 0) + 1
        val currentSwapsUsed = if (isSameWeek) settings.getInt(swapsKey, 0).coerceAtLeast(0) else 0
        settings.putString(weekKey, weekMondayIso)
        settings.putInt(plansKey, nextPlansUsed)
        settings.putInt(swapsKey, currentSwapsUsed)
        return getMealPlannerWeeklyQuota(uid, todayIso)
    }

    fun recordMealPlannerSwap(
        userId: Int = currentUserIdProvider(),
        todayIso: String = getTodayIso()
    ): MealPlannerWeeklyQuota {
        val uid = normalizeQuotaUserId(userId)
        val weekMondayIso = getWeekBoundsIso(todayIso).first
        val weekKey = "${KEY_MEAL_PLANNER_QUOTA_WEEK}_$uid"
        val plansKey = "${KEY_MEAL_PLANNER_PLANS_USED}_$uid"
        val swapsKey = "${KEY_MEAL_PLANNER_SWAPS_USED}_$uid"
        val isSameWeek = settings.getStringOrNull(weekKey) == weekMondayIso
        val currentPlansUsed = if (isSameWeek) settings.getInt(plansKey, 0).coerceAtLeast(0) else 0
        val nextSwapsUsed = (if (isSameWeek) settings.getInt(swapsKey, 0).coerceAtLeast(0) else 0) + 1
        settings.putString(weekKey, weekMondayIso)
        settings.putInt(plansKey, currentPlansUsed)
        settings.putInt(swapsKey, nextSwapsUsed)
        return getMealPlannerWeeklyQuota(uid, todayIso)
    }

    // ── Rest Mode Configuration ──────────────────────────────────────────

    private fun loadRestModeConfigRaw(): RestModeConfig {
        val raw = settings.getStringOrNull(KEY_REST_MODE_CONFIG) ?: return RestModeConfig()
        return runCatching {
            json.decodeFromString<RestModeConfig>(raw)
        }.getOrDefault(RestModeConfig())
    }

    fun getRestModeConfig(todayIso: String = getTodayIso()): RestModeConfig {
        val current = loadRestModeConfigRaw()
        val end = current.endDateIso?.takeIf { it.isNotBlank() }
        if (current.isEnabled && end != null && todayIso > end) {
            val archived = current.allProtectedDatesUpTo(end).sorted().takeLast(MAX_REST_HISTORY_DAYS).toSet()
            val expiredConfig = current.copy(
                isEnabled = false,
                startDateIso = "",
                endDateIso = null,
                historicalProtectedDates = archived
            )
            saveRestModeConfig(expiredConfig)
            return expiredConfig
        }
        return current
    }

    fun saveRestModeConfig(config: RestModeConfig) {
        val trimmedHistory = config.historicalProtectedDates.sorted().takeLast(MAX_REST_HISTORY_DAYS).toSet()
        val sanitized = config.copy(historicalProtectedDates = trimmedHistory)
        settings.putString(KEY_REST_MODE_CONFIG, json.encodeToString(sanitized))
        _restModeFlow.value = sanitized
    }

    fun disableRestMode(todayIso: String = getTodayIso()): RestModeConfig {
        val current = loadRestModeConfigRaw()
        val archived = current.allProtectedDatesUpTo(todayIso).sorted().takeLast(MAX_REST_HISTORY_DAYS).toSet()
        val disabled = current.copy(
            isEnabled = false,
            startDateIso = "",
            endDateIso = null,
            historicalProtectedDates = archived
        )
        saveRestModeConfig(disabled)
        return disabled
    }

    // ── Quick Workout & Food Shortcuts (App + Home Screen Widgets) ──────

    fun getWorkoutQuickShortcutsConfig(userId: Int = currentUserIdProvider()): WorkoutQuickShortcutsConfig {
        if (userId == 0) return WorkoutQuickShortcutsConfig()
        val raw = settings.getStringOrNull("${KEY_WORKOUT_QUICK_SHORTCUTS}_$userId") ?: return WorkoutQuickShortcutsConfig()
        return runCatching {
            json.decodeFromString<WorkoutQuickShortcutsConfig>(raw)
        }.getOrDefault(WorkoutQuickShortcutsConfig())
    }

    fun saveWorkoutQuickShortcutsConfig(
        config: WorkoutQuickShortcutsConfig,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId == 0) return
        val sanitized = config.copy(pinnedItems = config.pinnedItems.take(6))
        settings.putString("${KEY_WORKOUT_QUICK_SHORTCUTS}_$userId", json.encodeToString(sanitized))
        if (userId == currentUserIdProvider()) {
            _workoutQuickShortcutsFlow.value = sanitized
        }
    }

    fun getFoodQuickShortcutsConfig(userId: Int = currentUserIdProvider()): FoodQuickShortcutsConfig {
        if (userId == 0) return FoodQuickShortcutsConfig()
        val raw = settings.getStringOrNull("${KEY_FOOD_QUICK_SHORTCUTS}_$userId") ?: return FoodQuickShortcutsConfig()
        return runCatching {
            json.decodeFromString<FoodQuickShortcutsConfig>(raw)
        }.getOrDefault(FoodQuickShortcutsConfig())
    }

    fun saveFoodQuickShortcutsConfig(
        config: FoodQuickShortcutsConfig,
        userId: Int = currentUserIdProvider()
    ) {
        if (userId == 0) return
        val sanitized = config.copy(pinnedItems = config.pinnedItems.take(6))
        settings.putString("${KEY_FOOD_QUICK_SHORTCUTS}_$userId", json.encodeToString(sanitized))
        if (userId == currentUserIdProvider()) {
            _foodQuickShortcutsFlow.value = sanitized
        }
    }

    // ── Guest Migration & Session Lifecycle ──────────────────────────────

    fun migrateFromGuest(targetUserId: Int, todayIso: String = getTodayIso()) {
        val guestUid = UserSession.GUEST_USER_ID
        val guestHidden = getHiddenFrequentFoodNames(guestUid)
        if (guestHidden.isNotEmpty()) {
            val mergedHidden = getHiddenFrequentFoodNames(targetUserId) + guestHidden
            settings.putString("${KEY_HIDDEN_FREQUENT_FOODS}_$targetUserId", mergedHidden.joinToString(LIST_DELIMITER))
            settings.remove("${KEY_HIDDEN_FREQUENT_FOODS}_$guestUid")
        }

        val guestExcluded = getExcludedFoodIngredients(guestUid)
        if (guestExcluded.isNotEmpty()) {
            val mergedExcluded = getExcludedFoodIngredients(targetUserId) + guestExcluded
            setExcludedFoodIngredients(mergedExcluded, targetUserId)
            settings.remove("${KEY_EXCLUDED_FOOD_INGREDIENTS}_$guestUid")
        }

        val guestFavorites = getFavoriteFoodIngredients(guestUid)
        if (guestFavorites.isNotEmpty()) {
            val mergedFavorites = getFavoriteFoodIngredients(targetUserId) + guestFavorites
            setFavoriteFoodIngredients(mergedFavorites, targetUserId)
            settings.remove("${KEY_FAVORITE_FOOD_INGREDIENTS}_$guestUid")
        }

        val guestWorkoutShortcuts = getWorkoutQuickShortcutsConfig(guestUid)
        if (guestWorkoutShortcuts.pinnedItems.isNotEmpty() || guestWorkoutShortcuts.hiddenKeys.isNotEmpty()) {
            val targetConfig = getWorkoutQuickShortcutsConfig(targetUserId)
            val mergedPinned = (targetConfig.pinnedItems + guestWorkoutShortcuts.pinnedItems)
                .distinctBy { it.title.trim().lowercase() }
                .take(6)
            saveWorkoutQuickShortcutsConfig(
                targetConfig.copy(
                    pinnedItems = mergedPinned,
                    hiddenKeys = targetConfig.hiddenKeys + guestWorkoutShortcuts.hiddenKeys
                ),
                targetUserId
            )
            settings.remove("${KEY_WORKOUT_QUICK_SHORTCUTS}_$guestUid")
        }

        val guestFoodShortcuts = getFoodQuickShortcutsConfig(guestUid)
        if (guestFoodShortcuts.pinnedItems.isNotEmpty() || guestFoodShortcuts.hiddenKeys.isNotEmpty()) {
            val targetConfig = getFoodQuickShortcutsConfig(targetUserId)
            val mergedPinned = (targetConfig.pinnedItems + guestFoodShortcuts.pinnedItems)
                .distinctBy { it.name.trim().lowercase() }
                .take(6)
            saveFoodQuickShortcutsConfig(
                targetConfig.copy(
                    pinnedItems = mergedPinned,
                    hiddenKeys = targetConfig.hiddenKeys + guestFoodShortcuts.hiddenKeys
                ),
                targetUserId
            )
            settings.remove("${KEY_FOOD_QUICK_SHORTCUTS}_$guestUid")
        }

        migrateGuestMealPlannerQuota(targetUserId = targetUserId, todayIso = todayIso)
    }

    private fun migrateGuestMealPlannerQuota(targetUserId: Int, todayIso: String = getTodayIso()) {
        val guestUid = UserSession.GUEST_USER_ID
        val targetUid = normalizeQuotaUserId(targetUserId)
        if (targetUid == guestUid) return
        val guestWeekKey = "${KEY_MEAL_PLANNER_QUOTA_WEEK}_$guestUid"
        val guestPlansKey = "${KEY_MEAL_PLANNER_PLANS_USED}_$guestUid"
        val guestSwapsKey = "${KEY_MEAL_PLANNER_SWAPS_USED}_$guestUid"

        val weekMondayIso = getWeekBoundsIso(todayIso).first
        if (settings.getStringOrNull(guestWeekKey) == weekMondayIso) {
            val guestPlans = settings.getInt(guestPlansKey, 0).coerceAtLeast(0)
            val guestSwaps = settings.getInt(guestSwapsKey, 0).coerceAtLeast(0)
            val targetWeekKey = "${KEY_MEAL_PLANNER_QUOTA_WEEK}_$targetUid"
            val targetPlansKey = "${KEY_MEAL_PLANNER_PLANS_USED}_$targetUid"
            val targetSwapsKey = "${KEY_MEAL_PLANNER_SWAPS_USED}_$targetUid"
            val targetSameWeek = settings.getStringOrNull(targetWeekKey) == weekMondayIso
            val targetPlans = if (targetSameWeek) settings.getInt(targetPlansKey, 0).coerceAtLeast(0) else 0
            val targetSwaps = if (targetSameWeek) settings.getInt(targetSwapsKey, 0).coerceAtLeast(0) else 0
            settings.putString(targetWeekKey, weekMondayIso)
            settings.putInt(targetPlansKey, maxOf(targetPlans, guestPlans))
            settings.putInt(targetSwapsKey, maxOf(targetSwaps, guestSwaps))
        }
        settings.remove(guestWeekKey)
        settings.remove(guestPlansKey)
        settings.remove(guestSwapsKey)
    }

    fun reloadForUser(userId: Int) {
        _excludedFoodIngredientsFlow.value = getExcludedFoodIngredients(userId)
        _favoriteFoodIngredientsFlow.value = getFavoriteFoodIngredients(userId)
        _workoutQuickShortcutsFlow.value = getWorkoutQuickShortcutsConfig(userId)
        _foodQuickShortcutsFlow.value = getFoodQuickShortcutsConfig(userId)
    }

    fun resetInMemoryState() {
        _excludedFoodIngredientsFlow.value = emptySet()
        _favoriteFoodIngredientsFlow.value = emptySet()
        _workoutQuickShortcutsFlow.value = WorkoutQuickShortcutsConfig()
        _foodQuickShortcutsFlow.value = FoodQuickShortcutsConfig()
    }

    companion object {
        private const val KEY_USER_ID = "ht_user_id"
        private const val KEY_IS_PREMIUM = "ht_is_premium"
        private const val KEY_PREMIUM_UNTIL = "ht_premium_until"
        private const val LIST_DELIMITER = "||"
        private const val MAX_REST_HISTORY_DAYS = 90

        private const val KEY_HIDDEN_FREQUENT_FOODS = "ht_hidden_frequent_foods"
        private const val KEY_EXCLUDED_FOOD_INGREDIENTS = "ht_excluded_food_ingredients"
        private const val KEY_FAVORITE_FOOD_INGREDIENTS = "ht_favorite_food_ingredients"
        private const val KEY_WORKOUT_QUICK_SHORTCUTS = "ht_workout_quick_shortcuts"
        private const val KEY_FOOD_QUICK_SHORTCUTS = "ht_food_quick_shortcuts"
        private const val KEY_REST_MODE_CONFIG = "ht_rest_mode_config"
        private const val KEY_MEAL_PLANNER_QUOTA_WEEK = "ht_meal_planner_quota_week"
        private const val KEY_MEAL_PLANNER_PLANS_USED = "ht_meal_planner_plans_used"
        private const val KEY_MEAL_PLANNER_SWAPS_USED = "ht_meal_planner_swaps_used"

        @OptIn(ExperimentalTime::class)
        private fun computeIsPremiumFromSettings(settings: Settings): Boolean {
            if (!settings.getBoolean(KEY_IS_PREMIUM, false)) return false
            val untilRaw = settings.getStringOrNull(KEY_PREMIUM_UNTIL) ?: return true
            val parsed = runCatching { Instant.parse(untilRaw) }.getOrNull() ?: return true
            return parsed.toEpochMilliseconds() > currentTimeMillis()
        }
    }
}
