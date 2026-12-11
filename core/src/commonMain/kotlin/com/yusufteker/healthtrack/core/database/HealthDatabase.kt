package com.yusufteker.healthtrack.core.database

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.core.model.*
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class FavoriteFoodListPayload(
    val userId: Int,
    val foodIds: List<String>
)

data class GuestMigrationSummary(
    val foodsMigrated: Int = 0,
    val workoutsMigrated: Int = 0,
    val weightsMigrated: Int = 0,
    val watersMigrated: Int = 0,
    val customFoodsMigrated: Int = 0,
    val goalMigrated: Boolean = false,
    val favoritesMigrated: Int = 0,
    val reportsMigrated: Int = 0,
    val mealPlansMigrated: Int = 0
) {
    val totalRecords: Int
        get() = foodsMigrated + workoutsMigrated + weightsMigrated + watersMigrated +
            customFoodsMigrated + (if (goalMigrated) 1 else 0) + favoritesMigrated +
            reportsMigrated + mealPlansMigrated
}

/**
 * HealthTrack Offline-First Local Database.
 * Acts as the Single Source of Truth (SSOT) for the entire application.
 *
 * Backed by normalized SQLite tables via [SqliteHealthRecordStore] on Android/iOS/JVM
 * (with one-time automatic migration from legacy [Settings] JSON blobs) and [Settings]
 * fallback on Web (JS/WasmJS).
 */
class HealthDatabase(
    private val settings: Settings = Settings(),
    private val recordStore: HealthRecordStore = createDefaultHealthRecordStore(settings)
) {

    private val dbMutex = Mutex()
    private val useRowStore: Boolean = recordStore !is SettingsHealthRecordStore

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val _foodsFlow = MutableStateFlow<List<FoodLog>>(emptyList())
    private val _goalsFlow = MutableStateFlow<Map<Int, NutritionGoal>>(emptyMap())
    private val _workoutsFlow = MutableStateFlow<List<WorkoutLog>>(emptyList())
    private val _weightsFlow = MutableStateFlow<List<WeightEntry>>(emptyList())
    private val _customFoodsFlow = MutableStateFlow<List<CustomFoodItem>>(emptyList())
    private val _favoriteFoodsFlow = MutableStateFlow<Map<Int, List<String>>>(emptyMap())
    private val _reportsFlow = MutableStateFlow<List<HealthAiReport>>(emptyList())
    private val _waterFlow = MutableStateFlow<List<WaterEntry>>(emptyList())
    private val _dailyMealPlansFlow = MutableStateFlow<List<DailyMealPlan>>(emptyList())
    private val _weeklyMealPlansFlow = MutableStateFlow<List<WeeklyMealPlan>>(emptyList())
    private val _mealPlannerPrefsFlow = MutableStateFlow<Map<Int, MealPlannerPreferences>>(emptyMap())
    private val _workoutProgramsFlow = MutableStateFlow<List<WorkoutProgram>>(emptyList())
    private val _workoutPlannerPrefsFlow = MutableStateFlow<Map<Int, WorkoutPlannerPreferences>>(emptyMap())

    init {
        if (useRowStore) {
            migrateLegacySettingsIfNeeded()
            val allBuckets = recordStore.loadAllBuckets()
            if (allBuckets != null) {
                _foodsFlow.value = decodeBucketList(BUCKET_FOODS, allBuckets[BUCKET_FOODS].orEmpty())
                _goalsFlow.value = decodeBucketList<NutritionGoal>(BUCKET_GOALS, allBuckets[BUCKET_GOALS].orEmpty()).associateBy { it.userId }
                _workoutsFlow.value = decodeBucketList(BUCKET_WORKOUTS, allBuckets[BUCKET_WORKOUTS].orEmpty())
                _weightsFlow.value = decodeBucketList(BUCKET_WEIGHTS, allBuckets[BUCKET_WEIGHTS].orEmpty())
                _customFoodsFlow.value = decodeBucketList(BUCKET_CUSTOM_FOODS, allBuckets[BUCKET_CUSTOM_FOODS].orEmpty())
                _favoriteFoodsFlow.value = decodeBucketList<FavoriteFoodListPayload>(BUCKET_FAVORITE_FOODS, allBuckets[BUCKET_FAVORITE_FOODS].orEmpty())
                    .associate { it.userId to it.foodIds }
                _reportsFlow.value = decodeBucketList(BUCKET_AI_REPORTS, allBuckets[BUCKET_AI_REPORTS].orEmpty())
                _waterFlow.value = decodeBucketList(BUCKET_WATER, allBuckets[BUCKET_WATER].orEmpty())
                _dailyMealPlansFlow.value = decodeBucketList(BUCKET_DAILY_MEAL_PLANS, allBuckets[BUCKET_DAILY_MEAL_PLANS].orEmpty())
                _weeklyMealPlansFlow.value = decodeBucketList(BUCKET_WEEKLY_MEAL_PLANS, allBuckets[BUCKET_WEEKLY_MEAL_PLANS].orEmpty())
                _mealPlannerPrefsFlow.value = decodeBucketList<MealPlannerPreferences>(BUCKET_MEAL_PLANNER_PREFS, allBuckets[BUCKET_MEAL_PLANNER_PREFS].orEmpty())
                    .associateBy { it.userId }
                _workoutProgramsFlow.value = decodeBucketList(BUCKET_WORKOUT_PROGRAMS, allBuckets[BUCKET_WORKOUT_PROGRAMS].orEmpty())
                _workoutPlannerPrefsFlow.value = decodeBucketList<WorkoutPlannerPreferences>(BUCKET_WORKOUT_PLANNER_PREFS, allBuckets[BUCKET_WORKOUT_PLANNER_PREFS].orEmpty())
                    .associateBy { it.userId }
            } else {
                _foodsFlow.value = loadBucketList(BUCKET_FOODS)
                _goalsFlow.value = loadBucketList<NutritionGoal>(BUCKET_GOALS).associateBy { it.userId }
                _workoutsFlow.value = loadBucketList(BUCKET_WORKOUTS)
                _weightsFlow.value = loadBucketList(BUCKET_WEIGHTS)
                _customFoodsFlow.value = loadBucketList(BUCKET_CUSTOM_FOODS)
                _favoriteFoodsFlow.value = loadBucketList<FavoriteFoodListPayload>(BUCKET_FAVORITE_FOODS)
                    .associate { it.userId to it.foodIds }
                _reportsFlow.value = loadBucketList(BUCKET_AI_REPORTS)
                _waterFlow.value = loadBucketList(BUCKET_WATER)
                _dailyMealPlansFlow.value = loadBucketList(BUCKET_DAILY_MEAL_PLANS)
                _weeklyMealPlansFlow.value = loadBucketList(BUCKET_WEEKLY_MEAL_PLANS)
                _mealPlannerPrefsFlow.value = loadBucketList<MealPlannerPreferences>(BUCKET_MEAL_PLANNER_PREFS)
                    .associateBy { it.userId }
                _workoutProgramsFlow.value = loadBucketList(BUCKET_WORKOUT_PROGRAMS)
                _workoutPlannerPrefsFlow.value = loadBucketList<WorkoutPlannerPreferences>(BUCKET_WORKOUT_PLANNER_PREFS)
                    .associateBy { it.userId }
            }
        } else {
            _foodsFlow.value = loadList(KEY_FOODS)
            _goalsFlow.value = loadMap(KEY_GOALS)
            _workoutsFlow.value = loadList(KEY_WORKOUTS)
            _weightsFlow.value = loadList(KEY_WEIGHTS)
            _customFoodsFlow.value = loadList(KEY_CUSTOM_FOODS)
            _favoriteFoodsFlow.value = loadMap(KEY_FAVORITE_FOODS)
            _reportsFlow.value = loadList(KEY_AI_REPORTS)
            _waterFlow.value = loadList(KEY_WATER)
            _dailyMealPlansFlow.value = loadList(KEY_DAILY_MEAL_PLANS)
            _weeklyMealPlansFlow.value = loadList(KEY_WEEKLY_MEAL_PLANS)
            _mealPlannerPrefsFlow.value = loadMap(KEY_MEAL_PLANNER_PREFS)
            _workoutProgramsFlow.value = loadList(KEY_WORKOUT_PROGRAMS)
            _workoutPlannerPrefsFlow.value = loadMap(KEY_WORKOUT_PLANNER_PREFS)
        }
    }

    /**
     * One-time atomic migration from legacy [Settings] JSON blobs into SQLite [HealthRecordStore].
     * Ensures users updating from older versions keep all historical data intact.
     */
    private fun migrateLegacySettingsIfNeeded() {
        if (settings.getBoolean(KEY_SQLITE_MIGRATED_V1, false)) return
        try {
            val rows = mutableListOf<HealthRecordRow>()

            loadList<FoodLog>(KEY_FOODS).forEach { rows.add(it.toRow()) }
            loadMap<Int, NutritionGoal>(KEY_GOALS).values.forEach { rows.add(it.toRow()) }
            loadList<WorkoutLog>(KEY_WORKOUTS).forEach { rows.add(it.toRow()) }
            loadList<WeightEntry>(KEY_WEIGHTS).forEach { rows.add(it.toRow()) }
            loadList<CustomFoodItem>(KEY_CUSTOM_FOODS).forEach { rows.add(it.toRow()) }
            loadMap<Int, List<String>>(KEY_FAVORITE_FOODS).forEach { (uid, ids) ->
                rows.add(favoriteRow(uid, ids))
            }
            loadList<HealthAiReport>(KEY_AI_REPORTS).forEach { rows.add(it.toRow()) }
            loadList<WaterEntry>(KEY_WATER).forEach { rows.add(it.toRow()) }
            loadList<DailyMealPlan>(KEY_DAILY_MEAL_PLANS).forEach { rows.add(it.toRow()) }

            if (rows.isNotEmpty() && recordStore.isEmpty()) {
                recordStore.upsertRecords(rows)
                Napier.i("Migrated ${rows.size} legacy records into SQLite.", tag = "HEALTH_DB")
            }
            settings.putBoolean(KEY_SQLITE_MIGRATED_V1, true)
        } catch (e: Exception) {
            Napier.e("Legacy Settings -> SQLite migration failed: ${e.message}", e, tag = "HEALTH_DB")
        }
    }

    // ─────────────────────────────────────────────────────────────
    // FOOD OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun observeFoods(userId: Int, date: String): Flow<List<FoodLog>> {
        return _foodsFlow.map { list ->
            list.filter { it.userId == userId && it.date == date && !it.isDeleted }
                .sortedByDescending { it.updatedAt }
        }
    }

    fun observeAllFoods(userId: Int): Flow<List<FoodLog>> {
        return _foodsFlow.map { list ->
            list.filter { it.userId == userId && !it.isDeleted }
                .sortedByDescending { it.updatedAt }
        }
    }

    fun getFoods(userId: Int, date: String): List<FoodLog> {
        return _foodsFlow.value.filter { it.userId == userId && it.date == date && !it.isDeleted }
    }

    fun getAllFoods(userId: Int): List<FoodLog> {
        return _foodsFlow.value.filter { it.userId == userId && !it.isDeleted }
    }

    suspend fun getFoodById(id: String): FoodLog? {
        return _foodsFlow.value.find { it.id == id && !it.isDeleted }
    }

    suspend fun upsertFood(food: FoodLog) = dbMutex.withLock {
        val current = _foodsFlow.value.toMutableList()
        val now = currentTimeMillis()
        val changedRows = mutableListOf<HealthRecordRow>()
        val index = current.indexOfFirst {
            it.id == food.id || (it.userId == food.userId && it.date == food.date && !it.isDeleted)
        }
        if (index >= 0) {
            val existing = current[index]
            val updated = food.copy(
                id = existing.id,
                createdAt = existing.createdAt,
                updatedAt = if (food.updatedAt > existing.updatedAt) food.updatedAt else now
            )
            current[index] = updated
            changedRows.add(updated.toRow())
            for (i in current.indices) {
                if (i != index && current[i].userId == food.userId && current[i].date == food.date && !current[i].isDeleted) {
                    val tombstone = current[i].copy(
                        isDeleted = true,
                        rawText = "",
                        summary = null,
                        totalCalories = 0,
                        items = emptyList(),
                        updatedAt = now,
                        syncStatus = SyncStatus.PENDING
                    )
                    current[i] = tombstone
                    changedRows.add(tombstone.toRow())
                }
            }
        } else {
            current.add(food)
            changedRows.add(food.toRow())
        }
        _foodsFlow.value = current
        persistChanges(KEY_FOODS, current, changedRows)
    }

    suspend fun deleteFood(id: String) = dbMutex.withLock {
        val current = _foodsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val tombstone = current[index].copy(
                isDeleted = true,
                rawText = "",
                summary = null,
                totalCalories = 0,
                items = emptyList(),
                syncStatus = SyncStatus.PENDING,
                updatedAt = currentTimeMillis()
            )
            current[index] = tombstone
            _foodsFlow.value = current
            persistChanges(KEY_FOODS, current, listOf(tombstone.toRow()))
        }
    }

    fun getPendingFoods(userId: Int): List<FoodLog> {
        return _foodsFlow.value.filter { it.userId == userId && it.syncStatus == SyncStatus.PENDING }
    }

    fun getAllFoodsForSync(userId: Int): List<FoodLog> {
        return _foodsFlow.value.filter { it.userId == userId }
    }

    suspend fun markFoodsSynced(ids: List<String>) = dbMutex.withLock {
        if (ids.isEmpty()) return@withLock
        val idSet = ids.toSet()
        val current = _foodsFlow.value
        var changed = false
        val updatedList = mutableListOf<FoodLog>()
        val rowsToUpsert = mutableListOf<HealthRecordRow>()
        val idsToDelete = mutableListOf<String>()

        for (item in current) {
            if (idSet.contains(item.id)) {
                if (item.isDeleted) {
                    idsToDelete.add(item.id)
                    changed = true
                } else if (item.syncStatus == SyncStatus.PENDING) {
                    val synced = item.copy(syncStatus = SyncStatus.SYNCED)
                    updatedList.add(synced)
                    rowsToUpsert.add(synced.toRow())
                    changed = true
                } else {
                    updatedList.add(item)
                }
            } else {
                updatedList.add(item)
            }
        }
        if (changed) {
            _foodsFlow.value = updatedList
            persistChanges(KEY_FOODS, updatedList, rowsToUpsert, BUCKET_FOODS, idsToDelete)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CUSTOM FOODS & FAVORITES OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun observeCustomFoods(userId: Int): Flow<List<CustomFoodItem>> {
        return _customFoodsFlow.map { list ->
            list.filter { it.userId == userId || it.userId == 0 }
                .sortedByDescending { it.updatedAt }
        }
    }

    fun getCustomFoods(userId: Int): List<CustomFoodItem> {
        return _customFoodsFlow.value
            .filter { it.userId == userId || it.userId == 0 }
            .sortedByDescending { it.updatedAt }
    }

    suspend fun upsertCustomFood(item: CustomFoodItem) = dbMutex.withLock {
        val current = _customFoodsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            current[index] = item
        } else {
            current.add(0, item)
        }
        _customFoodsFlow.value = current
        persistChanges(KEY_CUSTOM_FOODS, current, listOf(item.toRow()))
    }

    suspend fun deleteCustomFood(id: String) = dbMutex.withLock {
        val current = _customFoodsFlow.value.filter { it.id != id }
        _customFoodsFlow.value = current
        persistChanges(KEY_CUSTOM_FOODS, current, emptyList(), BUCKET_CUSTOM_FOODS, listOf(id))
    }

    fun observeFavoriteFoodIds(userId: Int): Flow<Set<String>> {
        return _favoriteFoodsFlow.map { map ->
            (map[userId] ?: emptyList()).toSet()
        }
    }

    suspend fun toggleFavoriteFood(userId: Int, foodId: String): Boolean = dbMutex.withLock {
        val current = _favoriteFoodsFlow.value.toMutableMap()
        val userFavorites = (current[userId] ?: emptyList()).toMutableList()
        val isNowFavorite = if (userFavorites.contains(foodId)) {
            userFavorites.remove(foodId)
            false
        } else {
            userFavorites.add(0, foodId)
            true
        }
        current[userId] = userFavorites
        _favoriteFoodsFlow.value = current
        if (useRowStore) {
            recordStore.upsertRecord(favoriteRow(userId, userFavorites))
        } else {
            saveMap(KEY_FAVORITE_FOODS, current)
        }
        return@withLock isNowFavorite
    }

    // ─────────────────────────────────────────────────────────────
    // NUTRITION GOAL OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun observeNutritionGoal(userId: Int): Flow<NutritionGoal> {
        return _goalsFlow.map { map ->
            map[userId] ?: NutritionGoal(
                id = "goal_$userId",
                userId = userId,
                updatedAt = currentTimeMillis(),
                syncStatus = SyncStatus.PENDING
            )
        }
    }

    suspend fun upsertNutritionGoal(goal: NutritionGoal) = dbMutex.withLock {
        val current = _goalsFlow.value.toMutableMap()
        current[goal.userId] = goal
        _goalsFlow.value = current
        if (useRowStore) {
            recordStore.upsertRecord(goal.toRow())
        } else {
            saveMap(KEY_GOALS, current)
        }
    }

    fun getPendingNutritionGoal(userId: Int): NutritionGoal? {
        val goal = _goalsFlow.value[userId]
        return if (goal != null && goal.syncStatus == SyncStatus.PENDING) goal else null
    }

    fun getNutritionGoalForSync(userId: Int): NutritionGoal? {
        return _goalsFlow.value[userId]
    }

    suspend fun markNutritionGoalSynced(userId: Int) = dbMutex.withLock {
        val current = _goalsFlow.value.toMutableMap()
        val goal = current[userId]
        if (goal != null && goal.syncStatus == SyncStatus.PENDING) {
            val synced = goal.copy(syncStatus = SyncStatus.SYNCED)
            current[userId] = synced
            _goalsFlow.value = current
            if (useRowStore) {
                recordStore.upsertRecord(synced.toRow())
            } else {
                saveMap(KEY_GOALS, current)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────
    // WORKOUT OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun observeWorkouts(userId: Int, date: String): Flow<List<WorkoutLog>> {
        return _workoutsFlow.map { list ->
            list.filter { it.userId == userId && it.date == date && !it.isDeleted }
                .sortedByDescending { it.updatedAt }
        }
    }

    fun observeAllWorkouts(userId: Int): Flow<List<WorkoutLog>> {
        return _workoutsFlow.map { list ->
            list.filter { it.userId == userId && !it.isDeleted }
                .sortedByDescending { it.updatedAt }
        }
    }

    fun getWorkouts(userId: Int, date: String): List<WorkoutLog> {
        return _workoutsFlow.value.filter { it.userId == userId && it.date == date && !it.isDeleted }
    }

    fun getAllWorkouts(userId: Int): List<WorkoutLog> {
        return _workoutsFlow.value.filter { it.userId == userId && !it.isDeleted }
    }

    suspend fun upsertWorkout(workout: WorkoutLog) = dbMutex.withLock {
        val current = _workoutsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == workout.id }
        if (index >= 0) {
            current[index] = workout
        } else {
            current.add(workout)
        }
        _workoutsFlow.value = current
        persistChanges(KEY_WORKOUTS, current, listOf(workout.toRow()))
    }

    suspend fun deleteWorkout(id: String) = dbMutex.withLock {
        val current = _workoutsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val targetLog = current[index]
            val deletedUserId = targetLog.userId
            val deletedDate = targetLog.date
            val deletedAnalysis = targetLog.aiAnalysis
            val now = currentTimeMillis()

            val tombstone = targetLog.copy(
                isDeleted = true,
                rawText = "",
                caloriesBurned = 0,
                durationMinutes = 0,
                aiAnalysis = null,
                syncStatus = SyncStatus.PENDING,
                updatedAt = now
            )
            current[index] = tombstone
            _workoutsFlow.value = current
            persistChanges(KEY_WORKOUTS, current, listOf(tombstone.toRow()))

            // If a logged workout program day was deleted, clear its date checkmark from active program(s)
            if (deletedDate.isNotBlank()) {
                val remainingActiveOnDate = current.filter {
                    !it.isDeleted && it.userId == deletedUserId && it.date == deletedDate
                }
                val programs = _workoutProgramsFlow.value.toMutableList()
                val updatedRows = mutableListOf<HealthRecordRow>()
                var anyProgramChanged = false

                programs.forEachIndexed { pIdx, prog ->
                    if (prog.userId == deletedUserId && !prog.isSavedTemplate) {
                        val hasDateLogged = prog.weeks.any { w ->
                            w.days.any { d -> deletedDate in d.loggedDatesIso }
                        }
                        if (hasDateLogged) {
                            val deletedMatchesProgram = deletedAnalysis?.startsWith("${prog.name} •") == true ||
                                deletedAnalysis?.contains("• Hafta ") == true ||
                                deletedAnalysis?.contains("• Week ") == true
                            val stillHasProgramLogOnDate = remainingActiveOnDate.any { log ->
                                log.aiAnalysis?.startsWith("${prog.name} •") == true
                            }
                            if ((deletedMatchesProgram || remainingActiveOnDate.isEmpty()) && !stillHasProgramLogOnDate) {
                                val cleanedProg = prog.copy(
                                    weeks = prog.weeks.map { week ->
                                        week.copy(
                                            days = week.days.map { day ->
                                                if (deletedDate in day.loggedDatesIso) {
                                                    day.copy(loggedDatesIso = day.loggedDatesIso - deletedDate)
                                                } else {
                                                    day
                                                }
                                            }
                                        )
                                    },
                                    updatedAt = now
                                )
                                programs[pIdx] = cleanedProg
                                updatedRows.add(cleanedProg.toRow())
                                anyProgramChanged = true
                            }
                        }
                    }
                }

                if (anyProgramChanged) {
                    _workoutProgramsFlow.value = programs
                    persistChanges(
                        legacyKey = KEY_WORKOUT_PROGRAMS,
                        fullList = programs,
                        rowsToUpsert = updatedRows
                    )
                }
            }
        }
    }

    fun getPendingWorkouts(userId: Int): List<WorkoutLog> {
        return _workoutsFlow.value.filter { it.userId == userId && it.syncStatus == SyncStatus.PENDING }
    }

    fun getAllWorkoutsForSync(userId: Int): List<WorkoutLog> {
        return _workoutsFlow.value.filter { it.userId == userId }
    }

    suspend fun markWorkoutsSynced(ids: List<String>) = dbMutex.withLock {
        if (ids.isEmpty()) return@withLock
        val idSet = ids.toSet()
        val current = _workoutsFlow.value
        var changed = false
        val updatedList = mutableListOf<WorkoutLog>()
        val rowsToUpsert = mutableListOf<HealthRecordRow>()
        val idsToDelete = mutableListOf<String>()

        for (item in current) {
            if (idSet.contains(item.id)) {
                if (item.isDeleted) {
                    idsToDelete.add(item.id)
                    changed = true
                } else if (item.syncStatus == SyncStatus.PENDING) {
                    val synced = item.copy(syncStatus = SyncStatus.SYNCED)
                    updatedList.add(synced)
                    rowsToUpsert.add(synced.toRow())
                    changed = true
                } else {
                    updatedList.add(item)
                }
            } else {
                updatedList.add(item)
            }
        }
        if (changed) {
            _workoutsFlow.value = updatedList
            persistChanges(KEY_WORKOUTS, updatedList, rowsToUpsert, BUCKET_WORKOUTS, idsToDelete)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // WEIGHT OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun getWeights(userId: Int): List<WeightEntry> = _weightsFlow.value.filter { it.userId == userId && !it.isDeleted }

    fun observeWeights(userId: Int): Flow<List<WeightEntry>> {
        return _weightsFlow.map { list ->
            list.filter { it.userId == userId && !it.isDeleted }
                .groupBy { it.date }
                .map { (_, entries) -> entries.maxByOrNull { it.updatedAt } ?: entries.first() }
                .sortedBy { it.date }
        }
    }

    suspend fun upsertWeight(weight: WeightEntry) = dbMutex.withLock {
        val current = _weightsFlow.value.toMutableList()
        val now = currentTimeMillis()
        val changedRows = mutableListOf<HealthRecordRow>()
        val index = current.indexOfFirst {
            it.id == weight.id || (it.userId == weight.userId && it.date == weight.date && !it.isDeleted)
        }
        if (index >= 0) {
            val existing = current[index]
            val updated = weight.copy(
                id = existing.id,
                createdAt = existing.createdAt,
                updatedAt = if (weight.updatedAt > existing.updatedAt) weight.updatedAt else now
            )
            current[index] = updated
            changedRows.add(updated.toRow())
            for (i in current.indices) {
                if (i != index && current[i].userId == weight.userId && current[i].date == weight.date && !current[i].isDeleted) {
                    val tombstone = current[i].copy(
                        isDeleted = true,
                        bodyFatPercent = null,
                        muscleMassKg = null,
                        musclePercent = null,
                        note = null,
                        updatedAt = now,
                        syncStatus = SyncStatus.PENDING
                    )
                    current[i] = tombstone
                    changedRows.add(tombstone.toRow())
                }
            }
        } else {
            current.add(weight)
            changedRows.add(weight.toRow())
        }
        _weightsFlow.value = current
        persistChanges(KEY_WEIGHTS, current, changedRows)
    }

    suspend fun deleteWeight(id: String) = dbMutex.withLock {
        val current = _weightsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val tombstone = current[index].copy(
                isDeleted = true,
                bodyFatPercent = null,
                muscleMassKg = null,
                musclePercent = null,
                note = null,
                syncStatus = SyncStatus.PENDING,
                updatedAt = currentTimeMillis()
            )
            current[index] = tombstone
            _weightsFlow.value = current
            persistChanges(KEY_WEIGHTS, current, listOf(tombstone.toRow()))
        }
    }

    fun getPendingWeights(userId: Int): List<WeightEntry> {
        return _weightsFlow.value.filter { it.userId == userId && it.syncStatus == SyncStatus.PENDING }
    }

    fun getAllWeightsForSync(userId: Int): List<WeightEntry> {
        return _weightsFlow.value.filter { it.userId == userId }
    }

    suspend fun markWeightsSynced(ids: List<String>) = dbMutex.withLock {
        if (ids.isEmpty()) return@withLock
        val idSet = ids.toSet()
        val current = _weightsFlow.value
        var changed = false
        val updatedList = mutableListOf<WeightEntry>()
        val rowsToUpsert = mutableListOf<HealthRecordRow>()
        val idsToDelete = mutableListOf<String>()

        for (item in current) {
            if (idSet.contains(item.id)) {
                if (item.isDeleted) {
                    idsToDelete.add(item.id)
                    changed = true
                } else if (item.syncStatus == SyncStatus.PENDING) {
                    val synced = item.copy(syncStatus = SyncStatus.SYNCED)
                    updatedList.add(synced)
                    rowsToUpsert.add(synced.toRow())
                    changed = true
                } else {
                    updatedList.add(item)
                }
            } else {
                updatedList.add(item)
            }
        }
        if (changed) {
            _weightsFlow.value = updatedList
            persistChanges(KEY_WEIGHTS, updatedList, rowsToUpsert, BUCKET_WEIGHTS, idsToDelete)
        }
    }

    /**
     * Cleans up any corrupted dates (e.g., negative years) and deduplicates multiple active records
     * for the same (userId, date) so only the most recently updated record remains active while
     * older duplicates are queued as deletion tombstones for the remote server.
     */
    suspend fun deduplicateAndSanitizeLocalData(userId: Int, isoDateRegex: Regex) = dbMutex.withLock {
        val now = currentTimeMillis()

        // 1. Foods: remove invalid dates, deduplicate same-day active logs
        val currentFoods = _foodsFlow.value
        var foodsChanged = false
        val removedFoodIds = mutableListOf<String>()
        val validFoods = currentFoods.filter {
            val valid = isoDateRegex.matches(it.date)
            if (!valid) {
                foodsChanged = true
                removedFoodIds.add(it.id)
            }
            valid
        }.toMutableList()

        val upsertedFoodRows = mutableListOf<HealthRecordRow>()
        val activeFoodsByDate = validFoods
            .filter { it.userId == userId && !it.isDeleted }
            .groupBy { it.date }

        for ((_, logs) in activeFoodsByDate) {
            if (logs.size > 1) {
                val winner = logs.maxByOrNull { it.updatedAt } ?: logs.first()
                for (i in validFoods.indices) {
                    val item = validFoods[i]
                    if (item.userId == userId && item.date == winner.date && !item.isDeleted && item.id != winner.id) {
                        val tombstone = item.copy(
                            isDeleted = true,
                            rawText = "",
                            summary = null,
                            totalCalories = 0,
                            items = emptyList(),
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        validFoods[i] = tombstone
                        upsertedFoodRows.add(tombstone.toRow())
                        foodsChanged = true
                    }
                }
            }
        }
        if (foodsChanged) {
            _foodsFlow.value = validFoods
            persistChanges(KEY_FOODS, validFoods, upsertedFoodRows, BUCKET_FOODS, removedFoodIds)
        }

        // 2. Weights: remove invalid dates, deduplicate same-day active weights
        val currentWeights = _weightsFlow.value
        var weightsChanged = false
        val removedWeightIds = mutableListOf<String>()
        val validWeights = currentWeights.filter {
            val valid = isoDateRegex.matches(it.date)
            if (!valid) {
                weightsChanged = true
                removedWeightIds.add(it.id)
            }
            valid
        }.toMutableList()

        val upsertedWeightRows = mutableListOf<HealthRecordRow>()
        val activeWeightsByDate = validWeights
            .filter { it.userId == userId && !it.isDeleted }
            .groupBy { it.date }

        for ((_, entries) in activeWeightsByDate) {
            if (entries.size > 1) {
                val winner = entries.maxByOrNull { it.updatedAt } ?: entries.first()
                for (i in validWeights.indices) {
                    val item = validWeights[i]
                    if (item.userId == userId && item.date == winner.date && !item.isDeleted && item.id != winner.id) {
                        val tombstone = item.copy(
                            isDeleted = true,
                            bodyFatPercent = null,
                            muscleMassKg = null,
                            musclePercent = null,
                            note = null,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        validWeights[i] = tombstone
                        upsertedWeightRows.add(tombstone.toRow())
                        weightsChanged = true
                    }
                }
            }
        }
        if (weightsChanged) {
            _weightsFlow.value = validWeights
            persistChanges(KEY_WEIGHTS, validWeights, upsertedWeightRows, BUCKET_WEIGHTS, removedWeightIds)
        }

        // 3. Workouts: remove invalid dates and migrate legacy >36-char device workout IDs to VARCHAR(36)-safe IDs
        val currentWorkouts = _workoutsFlow.value
        var workoutsChanged = false
        val removedWorkoutIds = mutableListOf<String>()
        val normalizedWorkouts = mutableMapOf<String, WorkoutLog>()
        for (workout in currentWorkouts) {
            if (!isoDateRegex.matches(workout.date)) {
                workoutsChanged = true
                removedWorkoutIds.add(workout.id)
                continue
            }
            val safeId = normalizeWorkoutId(workout.id)
            if (safeId != workout.id) {
                workoutsChanged = true
                removedWorkoutIds.add(workout.id)
            }
            val candidate = if (safeId != workout.id) workout.copy(id = safeId) else workout
            val existing = normalizedWorkouts[safeId]
            if (existing == null || candidate.updatedAt >= existing.updatedAt) {
                if (existing != null) workoutsChanged = true
                normalizedWorkouts[safeId] = candidate
            } else {
                workoutsChanged = true
            }
        }
        if (workoutsChanged) {
            val cleanedList = normalizedWorkouts.values.toList()
            _workoutsFlow.value = cleanedList
            persistChanges(
                KEY_WORKOUTS,
                cleanedList,
                cleanedList.map { it.toRow() },
                BUCKET_WORKOUTS,
                removedWorkoutIds
            )
        }
    }

    private fun normalizeWorkoutId(id: String): String {
        if (id.length <= 36 && !id.startsWith("workout_dev_")) return id
        return id
            .replace("workout_dev_", "wdev_")
            .replace("_daily_steps", "_steps")
            .take(36)
    }

    // ─────────────────────────────────────────────────────────────
    // SYNC PULL MERGE ENGINE (LAST-WRITE-WINS & TOMBSTONE PURGE)
    // ─────────────────────────────────────────────────────────────

    suspend fun mergePullFoods(incoming: List<FoodLog>) = dbMutex.withLock {
        if (incoming.isEmpty()) return@withLock
        val now = currentTimeMillis()
        val current = _foodsFlow.value.toMutableList()
        val upsertedRows = mutableListOf<HealthRecordRow>()
        val deletedIds = mutableListOf<String>()

        incoming.forEach { remote ->
            val index = current.indexOfFirst { it.id == remote.id }
            if (remote.isDeleted) {
                if (index >= 0) {
                    val local = current[index]
                    if (remote.updatedAt >= local.updatedAt) {
                        current.removeAt(index)
                        deletedIds.add(remote.id)
                    }
                }
                return@forEach
            }

            if (index >= 0) {
                val local = current[index]
                if (local.syncStatus == SyncStatus.PENDING && local.updatedAt > remote.updatedAt) {
                    // Keep newer unsynced local modification
                } else if (remote.updatedAt >= local.updatedAt) {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current[index] = synced
                    upsertedRows.add(synced.toRow())
                }
            } else {
                val sameDateIndex = current.indexOfFirst { it.userId == remote.userId && it.date == remote.date && !it.isDeleted }
                if (sameDateIndex >= 0) {
                    val local = current[sameDateIndex]
                    if (remote.updatedAt > local.updatedAt) {
                        val tombstone = local.copy(
                            isDeleted = true,
                            rawText = "",
                            summary = null,
                            totalCalories = 0,
                            items = emptyList(),
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                        current[sameDateIndex] = tombstone
                        current.add(synced)
                        upsertedRows.add(tombstone.toRow())
                        upsertedRows.add(synced.toRow())
                    } else {
                        val tombstone = remote.copy(
                            isDeleted = true,
                            rawText = "",
                            summary = null,
                            totalCalories = 0,
                            items = emptyList(),
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        current.add(tombstone)
                        upsertedRows.add(tombstone.toRow())
                    }
                } else {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current.add(synced)
                    upsertedRows.add(synced.toRow())
                }
            }
        }
        _foodsFlow.value = current
        persistChanges(KEY_FOODS, current, upsertedRows, BUCKET_FOODS, deletedIds)
    }

    suspend fun mergePullNutritionGoal(remote: NutritionGoal) = dbMutex.withLock {
        val current = _goalsFlow.value.toMutableMap()
        val local = current[remote.userId]
        if (local == null || (remote.updatedAt >= local.updatedAt && !(local.syncStatus == SyncStatus.PENDING && local.updatedAt > remote.updatedAt))) {
            val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
            current[remote.userId] = synced
            _goalsFlow.value = current
            if (useRowStore) {
                recordStore.upsertRecord(synced.toRow())
            } else {
                saveMap(KEY_GOALS, current)
            }
        }
    }

    suspend fun mergePullWorkouts(incoming: List<WorkoutLog>) = dbMutex.withLock {
        if (incoming.isEmpty()) return@withLock
        val current = _workoutsFlow.value.toMutableList()
        val upsertedRows = mutableListOf<HealthRecordRow>()
        val deletedIds = mutableListOf<String>()

        incoming.forEach { remote ->
            val index = current.indexOfFirst { it.id == remote.id }
            if (remote.isDeleted) {
                if (index >= 0) {
                    val local = current[index]
                    if (remote.updatedAt >= local.updatedAt) {
                        current.removeAt(index)
                        deletedIds.add(remote.id)
                    }
                }
                return@forEach
            }

            if (index >= 0) {
                val local = current[index]
                if (local.syncStatus == SyncStatus.PENDING && local.updatedAt > remote.updatedAt) {
                    // Keep newer local modification
                } else if (remote.updatedAt >= local.updatedAt) {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current[index] = synced
                    upsertedRows.add(synced.toRow())
                }
            } else {
                val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                current.add(synced)
                upsertedRows.add(synced.toRow())
            }
        }
        _workoutsFlow.value = current
        persistChanges(KEY_WORKOUTS, current, upsertedRows, BUCKET_WORKOUTS, deletedIds)
    }

    suspend fun mergePullWeights(incoming: List<WeightEntry>) = dbMutex.withLock {
        if (incoming.isEmpty()) return@withLock
        val now = currentTimeMillis()
        val current = _weightsFlow.value.toMutableList()
        val upsertedRows = mutableListOf<HealthRecordRow>()
        val deletedIds = mutableListOf<String>()

        incoming.forEach { remote ->
            val index = current.indexOfFirst { it.id == remote.id }
            if (remote.isDeleted) {
                if (index >= 0) {
                    val local = current[index]
                    if (remote.updatedAt >= local.updatedAt) {
                        current.removeAt(index)
                        deletedIds.add(remote.id)
                    }
                }
                return@forEach
            }

            if (index >= 0) {
                val local = current[index]
                if (local.syncStatus == SyncStatus.PENDING && local.updatedAt > remote.updatedAt) {
                    // Keep newer local modification
                } else if (remote.updatedAt >= local.updatedAt) {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current[index] = synced
                    upsertedRows.add(synced.toRow())
                }
            } else {
                val sameDateIndex = current.indexOfFirst { it.userId == remote.userId && it.date == remote.date && !it.isDeleted }
                if (sameDateIndex >= 0) {
                    val local = current[sameDateIndex]
                    if (remote.updatedAt > local.updatedAt) {
                        val tombstone = local.copy(
                            isDeleted = true,
                            bodyFatPercent = null,
                            muscleMassKg = null,
                            musclePercent = null,
                            note = null,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                        current[sameDateIndex] = tombstone
                        current.add(synced)
                        upsertedRows.add(tombstone.toRow())
                        upsertedRows.add(synced.toRow())
                    } else {
                        val tombstone = remote.copy(
                            isDeleted = true,
                            bodyFatPercent = null,
                            muscleMassKg = null,
                            musclePercent = null,
                            note = null,
                            updatedAt = now,
                            syncStatus = SyncStatus.PENDING
                        )
                        current.add(tombstone)
                        upsertedRows.add(tombstone.toRow())
                    }
                } else {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current.add(synced)
                    upsertedRows.add(synced.toRow())
                }
            }
        }
        _weightsFlow.value = current
        persistChanges(KEY_WEIGHTS, current, upsertedRows, BUCKET_WEIGHTS, deletedIds)
    }

    // ─────────────────────────────────────────────────────────────
    // AI REPORTS OPERATIONS (DAILY & WEEKLY ANALYTICS)
    // ─────────────────────────────────────────────────────────────

    fun observeAiReports(userId: Int): Flow<List<HealthAiReport>> {
        return _reportsFlow.map { list ->
            list.filter { it.userId == userId }
                .sortedByDescending { it.createdAt }
        }
    }

    fun getAiReports(userId: Int): List<HealthAiReport> {
        return _reportsFlow.value.filter { it.userId == userId }
            .sortedByDescending { it.createdAt }
    }

    suspend fun upsertAiReport(report: HealthAiReport) = dbMutex.withLock {
        val current = _reportsFlow.value.toMutableList()
        val index = current.indexOfFirst {
            it.id == report.id || (
                it.userId == report.userId &&
                it.periodType == report.periodType &&
                it.startDate == report.startDate &&
                it.endDate == report.endDate
            )
        }
        if (index >= 0) {
            current[index] = report
        } else {
            current.add(0, report)
        }
        _reportsFlow.value = current
        persistChanges(KEY_AI_REPORTS, current, listOf(report.toRow()))
    }

    suspend fun markReportSentToWhatsApp(reportId: String) = dbMutex.withLock {
        val current = _reportsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == reportId }
        if (index >= 0) {
            val updated = current[index].copy(isSentToWhatsApp = true)
            current[index] = updated
            _reportsFlow.value = current
            persistChanges(KEY_AI_REPORTS, current, listOf(updated.toRow()))
        }
    }

    suspend fun deleteAiReport(reportId: String) = dbMutex.withLock {
        val current = _reportsFlow.value.filter { it.id != reportId }
        _reportsFlow.value = current
        persistChanges(KEY_AI_REPORTS, current, emptyList(), BUCKET_AI_REPORTS, listOf(reportId))
    }

    // ─────────────────────────────────────────────────────────────
    // DAILY AI MEAL PLAN OPERATIONS
    // ─────────────────────────────────────────────────────────────

    fun observeDailyMealPlan(userId: Int, dateIso: String): Flow<DailyMealPlan?> {
        return _dailyMealPlansFlow.map { list ->
            list.firstOrNull { it.userId == userId && it.dateIso == dateIso }
        }
    }

    fun getDailyMealPlan(userId: Int, dateIso: String): DailyMealPlan? {
        return _dailyMealPlansFlow.value.firstOrNull { it.userId == userId && it.dateIso == dateIso }
    }

    suspend fun upsertDailyMealPlan(plan: DailyMealPlan) = dbMutex.withLock {
        val current = _dailyMealPlansFlow.value.toMutableList()
        val index = current.indexOfFirst { it.userId == plan.userId && it.dateIso == plan.dateIso }
        if (index >= 0) {
            current[index] = plan
        } else {
            current.add(0, plan)
        }
        _dailyMealPlansFlow.value = current
        persistChanges(KEY_DAILY_MEAL_PLANS, current, listOf(plan.toRow()))
    }

    suspend fun clearAll() = dbMutex.withLock {
        _foodsFlow.value = emptyList()
        _goalsFlow.value = emptyMap()
        _workoutsFlow.value = emptyList()
        _weightsFlow.value = emptyList()
        _customFoodsFlow.value = emptyList()
        _favoriteFoodsFlow.value = emptyMap()
        _reportsFlow.value = emptyList()
        _waterFlow.value = emptyList()
        _dailyMealPlansFlow.value = emptyList()
        recordStore.clearAll()
        SettingsHealthRecordStore.LEGACY_KEYS.forEach { settings.remove(it) }
    }

    // ─────────────────────────────────────────────────────────────
    // WATER HYDRATION OPERATIONS & SYNC
    // ─────────────────────────────────────────────────────────────

    fun observeWater(userId: Int, date: String): Flow<WaterEntry?> {
        return _waterFlow.map { list ->
            list.find { it.userId == userId && it.date == date }
        }
    }

    fun observeAllWater(userId: Int): Flow<List<WaterEntry>> {
        return _waterFlow.map { list ->
            list.filter { it.userId == userId }
        }
    }

    suspend fun getWaterForDate(userId: Int, date: String): WaterEntry? {
        return _waterFlow.value.find { it.userId == userId && it.date == date }
    }

    fun getWaterSync(userId: Int, date: String): WaterEntry? {
        return _waterFlow.value.find { it.userId == userId && it.date == date }
    }

    fun getAllWaterSync(userId: Int): List<WaterEntry> {
        return _waterFlow.value.filter { it.userId == userId }
    }

    fun getPendingWaters(userId: Int): List<WaterEntry> {
        return _waterFlow.value.filter { it.userId == userId && it.syncStatus == SyncStatus.PENDING }
    }

    fun getAllWatersForSync(userId: Int): List<WaterEntry> {
        return _waterFlow.value.filter { it.userId == userId }
    }

    suspend fun addWater(userId: Int, date: String, deltaMl: Int, defaultTargetMl: Int = 2500): WaterEntry = dbMutex.withLock {
        val current = _waterFlow.value.toMutableList()
        val now = currentTimeMillis()
        val index = current.indexOfFirst { it.userId == userId && it.date == date }
        val updatedEntry = if (index >= 0) {
            val existing = current[index]
            val newAmount = (existing.amountMl + deltaMl).coerceAtLeast(0)
            existing.copy(
                amountMl = newAmount,
                targetMl = defaultTargetMl,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
        } else {
            WaterEntry(
                date = date,
                userId = userId,
                amountMl = deltaMl.coerceAtLeast(0),
                targetMl = defaultTargetMl,
                updatedAt = now,
                syncStatus = SyncStatus.PENDING
            )
        }
        if (index >= 0) {
            current[index] = updatedEntry
        } else {
            current.add(updatedEntry)
        }
        _waterFlow.value = current
        persistChanges(KEY_WATER, current, listOf(updatedEntry.toRow()))
        updatedEntry
    }

    suspend fun resetWater(userId: Int, date: String) = dbMutex.withLock {
        val current = _waterFlow.value.toMutableList()
        val index = current.indexOfFirst { it.userId == userId && it.date == date }
        if (index >= 0) {
            val updated = current[index].copy(
                amountMl = 0,
                updatedAt = currentTimeMillis(),
                syncStatus = SyncStatus.PENDING
            )
            current[index] = updated
            _waterFlow.value = current
            persistChanges(KEY_WATER, current, listOf(updated.toRow()))
        }
    }

    suspend fun markWatersSynced(userId: Int, dates: List<String>) = dbMutex.withLock {
        if (dates.isEmpty()) return@withLock
        val dateSet = dates.toSet()
        val current = _waterFlow.value.toMutableList()
        val changedRows = mutableListOf<HealthRecordRow>()
        var changed = false
        for (i in current.indices) {
            val item = current[i]
            if (item.userId == userId && dateSet.contains(item.date) && item.syncStatus == SyncStatus.PENDING) {
                val synced = item.copy(syncStatus = SyncStatus.SYNCED)
                current[i] = synced
                changedRows.add(synced.toRow())
                changed = true
            }
        }
        if (changed) {
            _waterFlow.value = current
            persistChanges(KEY_WATER, current, changedRows)
        }
    }

    suspend fun mergePullWaters(incoming: List<WaterEntry>) = dbMutex.withLock {
        if (incoming.isEmpty()) return@withLock
        val current = _waterFlow.value.toMutableList()
        val upsertedRows = mutableListOf<HealthRecordRow>()
        var changed = false

        incoming.forEach { remote ->
            val index = current.indexOfFirst { it.userId == remote.userId && it.date == remote.date }
            if (index >= 0) {
                val local = current[index]
                if (local.syncStatus == SyncStatus.PENDING && local.updatedAt > remote.updatedAt) {
                    // Keep newer unsynced local modification
                } else if (remote.updatedAt >= local.updatedAt) {
                    val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                    current[index] = synced
                    upsertedRows.add(synced.toRow())
                    changed = true
                }
            } else {
                val synced = remote.copy(syncStatus = SyncStatus.SYNCED)
                current.add(synced)
                upsertedRows.add(synced.toRow())
                changed = true
            }
        }
        if (changed) {
            _waterFlow.value = current
            persistChanges(KEY_WATER, current, upsertedRows)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // WEEKLY MEAL PLANNER (OFFLINE-FIRST)
    // ─────────────────────────────────────────────────────────────

    fun observeLatestWeeklyMealPlan(userId: Int): Flow<WeeklyMealPlan?> =
        _weeklyMealPlansFlow.map { list ->
            list.filter { it.userId == userId }
                .maxByOrNull { maxOf(it.updatedAt, it.createdAt) }
        }

    fun observeWeeklyMealPlans(userId: Int): Flow<List<WeeklyMealPlan>> =
        _weeklyMealPlansFlow.map { list ->
            list.filter { it.userId == userId }
                .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }
        }

    fun getLatestWeeklyMealPlanSync(userId: Int): WeeklyMealPlan? =
        _weeklyMealPlansFlow.value
            .filter { it.userId == userId }
            .maxByOrNull { maxOf(it.updatedAt, it.createdAt) }

    suspend fun saveWeeklyMealPlan(plan: WeeklyMealPlan) = dbMutex.withLock {
        val current = _weeklyMealPlansFlow.value.toMutableList()
        val now = currentTimeMillis()
        val stamped = plan.copy(
            createdAt = if (plan.createdAt > 0L) plan.createdAt else now,
            updatedAt = now
        )
        val idx = current.indexOfFirst { it.id == stamped.id }
        if (idx >= 0) {
            current[idx] = stamped
        } else {
            current.add(stamped)
        }
        // Keep last 6 weekly plans per user to prevent unbounded local bloat
        val userPlans = current.filter { it.userId == stamped.userId }
            .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }
        val toEvict = if (userPlans.size > 6) userPlans.drop(6).map { it.id } else emptyList()
        if (toEvict.isNotEmpty()) {
            current.removeAll { it.id in toEvict }
        }
        _weeklyMealPlansFlow.value = current
        persistChanges(
            legacyKey = KEY_WEEKLY_MEAL_PLANS,
            fullList = current,
            rowsToUpsert = listOf(stamped.toRow()),
            deleteBucket = BUCKET_WEEKLY_MEAL_PLANS,
            idsToDelete = toEvict
        )
    }

    suspend fun deleteWeeklyMealPlan(planId: String) = dbMutex.withLock {
        val current = _weeklyMealPlansFlow.value.toMutableList()
        if (current.removeAll { it.id == planId }) {
            _weeklyMealPlansFlow.value = current
            persistChanges(
                legacyKey = KEY_WEEKLY_MEAL_PLANS,
                fullList = current,
                rowsToUpsert = emptyList(),
                deleteBucket = BUCKET_WEEKLY_MEAL_PLANS,
                idsToDelete = listOf(planId)
            )
        }
    }

    fun observeMealPlannerPreferences(userId: Int): Flow<MealPlannerPreferences?> =
        _mealPlannerPrefsFlow.map { it[userId] }

    fun getMealPlannerPreferencesSync(userId: Int): MealPlannerPreferences? =
        _mealPlannerPrefsFlow.value[userId]

    suspend fun saveMealPlannerPreferences(prefs: MealPlannerPreferences) = dbMutex.withLock {
        val stamped = prefs.copy(updatedAt = currentTimeMillis())
        val updated = _mealPlannerPrefsFlow.value.toMutableMap().apply {
            put(stamped.userId, stamped)
        }
        _mealPlannerPrefsFlow.value = updated
        if (useRowStore) {
            try {
                recordStore.upsertRecord(stamped.toRow())
            } catch (e: Exception) {
                Napier.e("SQLite saveMealPlannerPreferences failed: ${e.message}", e, tag = "HEALTH_DB")
            }
        } else {
            saveMap(KEY_MEAL_PLANNER_PREFS, updated)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // SMART WORKOUT PROGRAM PLANNER (OFFLINE-FIRST)
    // ─────────────────────────────────────────────────────────────

    fun observeActiveWorkoutProgram(userId: Int): Flow<WorkoutProgram?> =
        _workoutProgramsFlow.map { list ->
            list.filter { it.userId == userId && !it.isSavedTemplate }
                .maxByOrNull { maxOf(it.updatedAt, it.createdAt) }
        }

    fun getActiveWorkoutProgramSync(userId: Int): WorkoutProgram? =
        _workoutProgramsFlow.value
            .filter { it.userId == userId && !it.isSavedTemplate }
            .maxByOrNull { maxOf(it.updatedAt, it.createdAt) }

    fun observeSavedWorkoutPrograms(userId: Int): Flow<List<WorkoutProgram>> =
        _workoutProgramsFlow.map { list ->
            list.filter { it.userId == userId && it.isSavedTemplate }
                .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }
        }

    fun getSavedWorkoutProgramsSync(userId: Int): List<WorkoutProgram> =
        _workoutProgramsFlow.value
            .filter { it.userId == userId && it.isSavedTemplate }
            .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }

    suspend fun saveWorkoutProgram(program: WorkoutProgram) = dbMutex.withLock {
        val current = _workoutProgramsFlow.value.toMutableList()
        val now = currentTimeMillis()
        val stamped = program.copy(
            createdAt = if (program.createdAt > 0L) program.createdAt else now,
            updatedAt = now
        )
        val idx = current.indexOfFirst { it.id == stamped.id }
        if (idx >= 0) {
            current[idx] = stamped
        } else {
            current.add(stamped)
        }
        val activeUserPrograms = current.filter { it.userId == stamped.userId && !it.isSavedTemplate }
            .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }
        val savedUserTemplates = current.filter { it.userId == stamped.userId && it.isSavedTemplate }
            .sortedByDescending { maxOf(it.updatedAt, it.createdAt) }
        val toEvict = buildList {
            if (activeUserPrograms.size > 4) addAll(activeUserPrograms.drop(4).map { it.id })
            if (savedUserTemplates.size > 20) addAll(savedUserTemplates.drop(20).map { it.id })
        }
        if (toEvict.isNotEmpty()) {
            current.removeAll { it.id in toEvict }
        }
        _workoutProgramsFlow.value = current
        persistChanges(
            legacyKey = KEY_WORKOUT_PROGRAMS,
            fullList = current,
            rowsToUpsert = listOf(stamped.toRow()),
            deleteBucket = BUCKET_WORKOUT_PROGRAMS,
            idsToDelete = toEvict
        )
    }

    suspend fun deleteWorkoutProgram(programId: String) = dbMutex.withLock {
        val current = _workoutProgramsFlow.value.toMutableList()
        if (current.removeAll { it.id == programId }) {
            _workoutProgramsFlow.value = current
            persistChanges(
                legacyKey = KEY_WORKOUT_PROGRAMS,
                fullList = current,
                rowsToUpsert = emptyList(),
                deleteBucket = BUCKET_WORKOUT_PROGRAMS,
                idsToDelete = listOf(programId)
            )
        }
    }

    fun observeWorkoutPlannerPreferences(userId: Int): Flow<WorkoutPlannerPreferences?> =
        _workoutPlannerPrefsFlow.map { it[userId] }

    fun getWorkoutPlannerPreferencesSync(userId: Int): WorkoutPlannerPreferences? =
        _workoutPlannerPrefsFlow.value[userId]

    suspend fun saveWorkoutPlannerPreferences(prefs: WorkoutPlannerPreferences) = dbMutex.withLock {
        val stamped = prefs.copy(updatedAt = currentTimeMillis())
        val updated = _workoutPlannerPrefsFlow.value.toMutableMap().apply {
            put(stamped.userId, stamped)
        }
        _workoutPlannerPrefsFlow.value = updated
        if (useRowStore) {
            try {
                recordStore.upsertRecord(stamped.toRow())
            } catch (e: Exception) {
                Napier.e("SQLite saveWorkoutPlannerPreferences failed: ${e.message}", e, tag = "HEALTH_DB")
            }
        } else {
            saveMap(KEY_WORKOUT_PLANNER_PREFS, updated)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // GUEST MODE MIGRATION & USER DATA CLEANUP
    // ─────────────────────────────────────────────────────────────

    fun hasDataForUser(userId: Int): Boolean {
        if (_foodsFlow.value.any { it.userId == userId && !it.isDeleted }) return true
        if (_workoutsFlow.value.any { it.userId == userId && !it.isDeleted }) return true
        if (_weightsFlow.value.any { it.userId == userId && !it.isDeleted }) return true
        if (_waterFlow.value.any { it.userId == userId && it.amountMl > 0 }) return true
        if (_goalsFlow.value[userId]?.let { !it.isDeleted } == true) return true
        if (_customFoodsFlow.value.any { it.userId == userId }) return true
        if (!_favoriteFoodsFlow.value[userId].isNullOrEmpty()) return true
        if (_reportsFlow.value.any { it.userId == userId }) return true
        if (_dailyMealPlansFlow.value.any { it.userId == userId }) return true
        if (_weeklyMealPlansFlow.value.any { it.userId == userId }) return true
        return false
    }

    /**
     * Atomically transfers all local records owned by [guestUserId] to [targetUserId]
     * and marks syncable entities as [SyncStatus.PENDING] so [SyncEngine] pushes them to the backend.
     */
    suspend fun migrateGuestDataToUser(
        guestUserId: Int = UserSession.GUEST_USER_ID,
        targetUserId: Int,
        preferGuestGoal: Boolean = true
    ): GuestMigrationSummary = dbMutex.withLock {
        if (guestUserId == targetUserId || targetUserId <= 0) return@withLock GuestMigrationSummary()

        val now = currentTimeMillis()

        // 1. Foods
        var foodsMigrated = 0
        val foodsList = _foodsFlow.value.toMutableList()
        val foodRows = mutableListOf<HealthRecordRow>()
        for (i in foodsList.indices) {
            val item = foodsList[i]
            if (item.userId == guestUserId) {
                val migrated = item.copy(
                    userId = targetUserId,
                    syncStatus = SyncStatus.PENDING,
                    updatedAt = maxOf(item.updatedAt, now)
                )
                foodsList[i] = migrated
                foodRows.add(migrated.toRow())
                if (!item.isDeleted) foodsMigrated++
            }
        }
        if (foodRows.isNotEmpty()) {
            _foodsFlow.value = foodsList
            persistChanges(KEY_FOODS, foodsList, foodRows)
        }

        // 2. Workouts
        var workoutsMigrated = 0
        val workoutsList = _workoutsFlow.value.toMutableList()
        val workoutRows = mutableListOf<HealthRecordRow>()
        for (i in workoutsList.indices) {
            val item = workoutsList[i]
            if (item.userId == guestUserId) {
                val migrated = item.copy(
                    userId = targetUserId,
                    syncStatus = SyncStatus.PENDING,
                    updatedAt = maxOf(item.updatedAt, now)
                )
                workoutsList[i] = migrated
                workoutRows.add(migrated.toRow())
                if (!item.isDeleted) workoutsMigrated++
            }
        }
        if (workoutRows.isNotEmpty()) {
            _workoutsFlow.value = workoutsList
            persistChanges(KEY_WORKOUTS, workoutsList, workoutRows)
        }

        // 3. Weights
        var weightsMigrated = 0
        val weightsList = _weightsFlow.value.toMutableList()
        val weightRows = mutableListOf<HealthRecordRow>()
        for (i in weightsList.indices) {
            val item = weightsList[i]
            if (item.userId == guestUserId) {
                val migrated = item.copy(
                    userId = targetUserId,
                    syncStatus = SyncStatus.PENDING,
                    updatedAt = maxOf(item.updatedAt, now)
                )
                weightsList[i] = migrated
                weightRows.add(migrated.toRow())
                if (!item.isDeleted) weightsMigrated++
            }
        }
        if (weightRows.isNotEmpty()) {
            _weightsFlow.value = weightsList
            persistChanges(KEY_WEIGHTS, weightsList, weightRows)
        }

        // 4. Water entries (recordId includes userId -> delete old guest rows, upsert target rows)
        var watersMigrated = 0
        val watersList = _waterFlow.value.toMutableList()
        val guestWaters = watersList.filter { it.userId == guestUserId }
        if (guestWaters.isNotEmpty()) {
            val deleteIds = mutableListOf<String>()
            val upsertRows = mutableListOf<HealthRecordRow>()
            watersList.removeAll { it.userId == guestUserId }
            guestWaters.forEach { gw ->
                deleteIds.add("${guestUserId}_${gw.date}")
                val existingIdx = watersList.indexOfFirst { it.userId == targetUserId && it.date == gw.date }
                val merged = if (existingIdx >= 0) {
                    val existing = watersList[existingIdx]
                    existing.copy(
                        amountMl = maxOf(existing.amountMl, gw.amountMl),
                        targetMl = if (gw.targetMl > 0) gw.targetMl else existing.targetMl,
                        updatedAt = maxOf(existing.updatedAt, gw.updatedAt, now),
                        syncStatus = SyncStatus.PENDING
                    )
                } else {
                    gw.copy(
                        userId = targetUserId,
                        updatedAt = maxOf(gw.updatedAt, now),
                        syncStatus = SyncStatus.PENDING
                    )
                }
                if (existingIdx >= 0) {
                    watersList[existingIdx] = merged
                } else {
                    watersList.add(merged)
                }
                upsertRows.add(merged.toRow())
                if (gw.amountMl > 0) watersMigrated++
            }
            _waterFlow.value = watersList
            persistChanges(
                legacyKey = KEY_WATER,
                fullList = watersList,
                rowsToUpsert = upsertRows,
                deleteBucket = BUCKET_WATER,
                idsToDelete = deleteIds
            )
        }

        // 5. Nutrition Goal (recordId = userId.toString())
        var goalMigrated = false
        val goalsMap = _goalsFlow.value.toMutableMap()
        val guestGoal = goalsMap.remove(guestUserId)
        if (guestGoal != null) {
            val existingGoal = goalsMap[targetUserId]
            val shouldApplyGuestGoal = !guestGoal.isDeleted && (existingGoal == null || existingGoal.isDeleted || preferGuestGoal)
            if (shouldApplyGuestGoal) {
                val migratedGoal = guestGoal.copy(
                    userId = targetUserId,
                    updatedAt = maxOf(guestGoal.updatedAt, now),
                    syncStatus = SyncStatus.PENDING
                )
                goalsMap[targetUserId] = migratedGoal
                goalMigrated = true
                if (useRowStore) {
                    recordStore.deleteRecord(BUCKET_GOALS, guestUserId.toString())
                    recordStore.upsertRecord(migratedGoal.toRow())
                }
            } else if (useRowStore) {
                recordStore.deleteRecord(BUCKET_GOALS, guestUserId.toString())
            }
            _goalsFlow.value = goalsMap
            if (!useRowStore) {
                saveMap(KEY_GOALS, goalsMap)
            }
        }

        // 6. Custom Foods
        var customFoodsMigrated = 0
        val customFoodsList = _customFoodsFlow.value.toMutableList()
        val customFoodRows = mutableListOf<HealthRecordRow>()
        for (i in customFoodsList.indices) {
            val item = customFoodsList[i]
            if (item.userId == guestUserId) {
                val migrated = item.copy(userId = targetUserId, updatedAt = maxOf(item.updatedAt, now))
                customFoodsList[i] = migrated
                customFoodRows.add(migrated.toRow())
                customFoodsMigrated++
            }
        }
        if (customFoodRows.isNotEmpty()) {
            _customFoodsFlow.value = customFoodsList
            persistChanges(KEY_CUSTOM_FOODS, customFoodsList, customFoodRows)
        }

        // 7. Favorite Foods
        var favoritesMigrated = 0
        val favMap = _favoriteFoodsFlow.value.toMutableMap()
        val guestFavs = favMap.remove(guestUserId)
        if (guestFavs != null) {
            val mergedFavs = (favMap[targetUserId].orEmpty() + guestFavs).distinct()
            favoritesMigrated = guestFavs.size
            if (mergedFavs.isNotEmpty()) {
                favMap[targetUserId] = mergedFavs
            }
            _favoriteFoodsFlow.value = favMap
            if (useRowStore) {
                recordStore.deleteRecord(BUCKET_FAVORITE_FOODS, guestUserId.toString())
                if (mergedFavs.isNotEmpty()) {
                    recordStore.upsertRecord(favoriteRow(targetUserId, mergedFavs))
                }
            } else {
                saveMap(KEY_FAVORITE_FOODS, favMap)
            }
        }

        // 8. AI Reports
        var reportsMigrated = 0
        val reportsList = _reportsFlow.value.toMutableList()
        val reportRows = mutableListOf<HealthRecordRow>()
        for (i in reportsList.indices) {
            val item = reportsList[i]
            if (item.userId == guestUserId) {
                val migrated = item.copy(userId = targetUserId)
                reportsList[i] = migrated
                reportRows.add(migrated.toRow())
                reportsMigrated++
            }
        }
        if (reportRows.isNotEmpty()) {
            _reportsFlow.value = reportsList
            persistChanges(KEY_AI_REPORTS, reportsList, reportRows)
        }

        // 9. Daily Meal Plans (recordId = "${userId}_$dateIso")
        var mealPlansMigrated = 0
        val plansList = _dailyMealPlansFlow.value.toMutableList()
        val guestPlans = plansList.filter { it.userId == guestUserId }
        if (guestPlans.isNotEmpty()) {
            val deleteIds = mutableListOf<String>()
            val upsertRows = mutableListOf<HealthRecordRow>()
            plansList.removeAll { it.userId == guestUserId }
            guestPlans.forEach { gp ->
                deleteIds.add("${guestUserId}_${gp.dateIso}")
                val existingIdx = plansList.indexOfFirst { it.userId == targetUserId && it.dateIso == gp.dateIso }
                if (existingIdx < 0) {
                    val migrated = gp.copy(userId = targetUserId)
                    plansList.add(migrated)
                    upsertRows.add(migrated.toRow())
                    mealPlansMigrated++
                }
            }
            _dailyMealPlansFlow.value = plansList
            persistChanges(
                legacyKey = KEY_DAILY_MEAL_PLANS,
                fullList = plansList,
                rowsToUpsert = upsertRows,
                deleteBucket = BUCKET_DAILY_MEAL_PLANS,
                idsToDelete = deleteIds
            )
        }

        val summary = GuestMigrationSummary(
            foodsMigrated = foodsMigrated,
            workoutsMigrated = workoutsMigrated,
            weightsMigrated = weightsMigrated,
            watersMigrated = watersMigrated,
            customFoodsMigrated = customFoodsMigrated,
            goalMigrated = goalMigrated,
            favoritesMigrated = favoritesMigrated,
            reportsMigrated = reportsMigrated,
            mealPlansMigrated = mealPlansMigrated
        )
        Napier.i(
            "Migrated guest data ($guestUserId -> $targetUserId): total=${summary.totalRecords}",
            tag = "HEALTH_DB"
        )
        summary
    }

    /**
     * Deletes all local records belonging to [userId] without touching other users' cached data.
     */
    suspend fun clearUserData(userId: Int) = dbMutex.withLock {
        val foodDeleteIds = _foodsFlow.value.filter { it.userId == userId }.map { it.id }
        if (foodDeleteIds.isNotEmpty()) {
            val remaining = _foodsFlow.value.filterNot { it.userId == userId }
            _foodsFlow.value = remaining
            persistChanges(KEY_FOODS, remaining, emptyList(), BUCKET_FOODS, foodDeleteIds)
        }

        val workoutDeleteIds = _workoutsFlow.value.filter { it.userId == userId }.map { it.id }
        if (workoutDeleteIds.isNotEmpty()) {
            val remaining = _workoutsFlow.value.filterNot { it.userId == userId }
            _workoutsFlow.value = remaining
            persistChanges(KEY_WORKOUTS, remaining, emptyList(), BUCKET_WORKOUTS, workoutDeleteIds)
        }

        val weightDeleteIds = _weightsFlow.value.filter { it.userId == userId }.map { it.id }
        if (weightDeleteIds.isNotEmpty()) {
            val remaining = _weightsFlow.value.filterNot { it.userId == userId }
            _weightsFlow.value = remaining
            persistChanges(KEY_WEIGHTS, remaining, emptyList(), BUCKET_WEIGHTS, weightDeleteIds)
        }

        val waterDeleteIds = _waterFlow.value.filter { it.userId == userId }.map { "${it.userId}_${it.date}" }
        if (waterDeleteIds.isNotEmpty()) {
            val remaining = _waterFlow.value.filterNot { it.userId == userId }
            _waterFlow.value = remaining
            persistChanges(KEY_WATER, remaining, emptyList(), BUCKET_WATER, waterDeleteIds)
        }

        if (_goalsFlow.value.containsKey(userId)) {
            val remaining = _goalsFlow.value.toMutableMap().apply { remove(userId) }
            _goalsFlow.value = remaining
            if (useRowStore) recordStore.deleteRecord(BUCKET_GOALS, userId.toString())
            else saveMap(KEY_GOALS, remaining)
        }

        val customDeleteIds = _customFoodsFlow.value.filter { it.userId == userId }.map { it.id }
        if (customDeleteIds.isNotEmpty()) {
            val remaining = _customFoodsFlow.value.filterNot { it.userId == userId }
            _customFoodsFlow.value = remaining
            persistChanges(KEY_CUSTOM_FOODS, remaining, emptyList(), BUCKET_CUSTOM_FOODS, customDeleteIds)
        }

        if (_favoriteFoodsFlow.value.containsKey(userId)) {
            val remaining = _favoriteFoodsFlow.value.toMutableMap().apply { remove(userId) }
            _favoriteFoodsFlow.value = remaining
            if (useRowStore) recordStore.deleteRecord(BUCKET_FAVORITE_FOODS, userId.toString())
            else saveMap(KEY_FAVORITE_FOODS, remaining)
        }

        val reportDeleteIds = _reportsFlow.value.filter { it.userId == userId }.map { it.id }
        if (reportDeleteIds.isNotEmpty()) {
            val remaining = _reportsFlow.value.filterNot { it.userId == userId }
            _reportsFlow.value = remaining
            persistChanges(KEY_AI_REPORTS, remaining, emptyList(), BUCKET_AI_REPORTS, reportDeleteIds)
        }

        val planDeleteIds = _dailyMealPlansFlow.value.filter { it.userId == userId }.map { "${it.userId}_${it.dateIso}" }
        if (planDeleteIds.isNotEmpty()) {
            val remaining = _dailyMealPlansFlow.value.filterNot { it.userId == userId }
            _dailyMealPlansFlow.value = remaining
            persistChanges(KEY_DAILY_MEAL_PLANS, remaining, emptyList(), BUCKET_DAILY_MEAL_PLANS, planDeleteIds)
        }

        val weeklyPlanDeleteIds = _weeklyMealPlansFlow.value.filter { it.userId == userId }.map { it.id }
        if (weeklyPlanDeleteIds.isNotEmpty()) {
            val remaining = _weeklyMealPlansFlow.value.filterNot { it.userId == userId }
            _weeklyMealPlansFlow.value = remaining
            persistChanges(KEY_WEEKLY_MEAL_PLANS, remaining, emptyList(), BUCKET_WEEKLY_MEAL_PLANS, weeklyPlanDeleteIds)
        }

        if (_mealPlannerPrefsFlow.value.containsKey(userId)) {
            val remaining = _mealPlannerPrefsFlow.value.toMutableMap().apply { remove(userId) }
            _mealPlannerPrefsFlow.value = remaining
            if (useRowStore) recordStore.deleteRecord(BUCKET_MEAL_PLANNER_PREFS, userId.toString())
            else saveMap(KEY_MEAL_PLANNER_PREFS, remaining)
        }

        val workoutProgramDeleteIds = _workoutProgramsFlow.value.filter { it.userId == userId }.map { it.id }
        if (workoutProgramDeleteIds.isNotEmpty()) {
            val remaining = _workoutProgramsFlow.value.filterNot { it.userId == userId }
            _workoutProgramsFlow.value = remaining
            persistChanges(KEY_WORKOUT_PROGRAMS, remaining, emptyList(), BUCKET_WORKOUT_PROGRAMS, workoutProgramDeleteIds)
        }

        if (_workoutPlannerPrefsFlow.value.containsKey(userId)) {
            val remaining = _workoutPlannerPrefsFlow.value.toMutableMap().apply { remove(userId) }
            _workoutPlannerPrefsFlow.value = remaining
            if (useRowStore) recordStore.deleteRecord(BUCKET_WORKOUT_PLANNER_PREFS, userId.toString())
            else saveMap(KEY_WORKOUT_PLANNER_PREFS, remaining)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // PERSISTENCE & ROW MAPPING HELPERS
    // ─────────────────────────────────────────────────────────────

    private inline fun <reified T> persistChanges(
        legacyKey: String,
        fullList: List<T>,
        rowsToUpsert: List<HealthRecordRow>,
        deleteBucket: String = "",
        idsToDelete: List<String> = emptyList()
    ) {
        if (useRowStore) {
            try {
                if (rowsToUpsert.isNotEmpty()) {
                    recordStore.upsertRecords(rowsToUpsert)
                }
                if (idsToDelete.isNotEmpty() && deleteBucket.isNotEmpty()) {
                    recordStore.deleteRecords(deleteBucket, idsToDelete)
                }
            } catch (e: Exception) {
                Napier.e("SQLite persistChanges failed ($legacyKey): ${e.message}", e, tag = "HEALTH_DB")
            }
        } else {
            saveList(legacyKey, fullList)
        }
    }

    private inline fun <reified T> loadBucketList(bucket: String): List<T> {
        return decodeBucketList(bucket, recordStore.loadBucket(bucket))
    }

    private inline fun <reified T> decodeBucketList(bucket: String, payloads: List<String>): List<T> {
        return payloads.mapNotNull { payload ->
            try {
                json.decodeFromString<T>(payload)
            } catch (e: Exception) {
                Napier.e("Failed to decode row from bucket=$bucket: ${e.message}", e, tag = "HEALTH_DB")
                null
            }
        }
    }

    private fun FoodLog.toRow() = HealthRecordRow(
        bucket = BUCKET_FOODS,
        recordId = id,
        userId = userId,
        date = date,
        updatedAt = updatedAt,
        isDeleted = isDeleted,
        syncStatus = syncStatus.name,
        payloadJson = json.encodeToString(this)
    )

    private fun NutritionGoal.toRow() = HealthRecordRow(
        bucket = BUCKET_GOALS,
        recordId = userId.toString(),
        userId = userId,
        updatedAt = updatedAt,
        isDeleted = isDeleted,
        syncStatus = syncStatus.name,
        payloadJson = json.encodeToString(this)
    )

    private fun WorkoutLog.toRow() = HealthRecordRow(
        bucket = BUCKET_WORKOUTS,
        recordId = id,
        userId = userId,
        date = date,
        updatedAt = updatedAt,
        isDeleted = isDeleted,
        syncStatus = syncStatus.name,
        payloadJson = json.encodeToString(this)
    )

    private fun WeightEntry.toRow() = HealthRecordRow(
        bucket = BUCKET_WEIGHTS,
        recordId = id,
        userId = userId,
        date = date,
        updatedAt = updatedAt,
        isDeleted = isDeleted,
        syncStatus = syncStatus.name,
        payloadJson = json.encodeToString(this)
    )

    private fun CustomFoodItem.toRow() = HealthRecordRow(
        bucket = BUCKET_CUSTOM_FOODS,
        recordId = id,
        userId = userId,
        updatedAt = updatedAt,
        payloadJson = json.encodeToString(this)
    )

    private fun favoriteRow(userId: Int, ids: List<String>) = HealthRecordRow(
        bucket = BUCKET_FAVORITE_FOODS,
        recordId = userId.toString(),
        userId = userId,
        payloadJson = json.encodeToString(FavoriteFoodListPayload(userId = userId, foodIds = ids))
    )

    private fun HealthAiReport.toRow() = HealthRecordRow(
        bucket = BUCKET_AI_REPORTS,
        recordId = id,
        userId = userId,
        date = endDate,
        updatedAt = createdAt,
        payloadJson = json.encodeToString(this)
    )

    private fun WaterEntry.toRow() = HealthRecordRow(
        bucket = BUCKET_WATER,
        recordId = "${userId}_$date",
        userId = userId,
        date = date,
        updatedAt = updatedAt,
        syncStatus = syncStatus.name,
        payloadJson = json.encodeToString(this)
    )

    private fun DailyMealPlan.toRow() = HealthRecordRow(
        bucket = BUCKET_DAILY_MEAL_PLANS,
        recordId = "${userId}_$dateIso",
        userId = userId,
        date = dateIso,
        updatedAt = createdAt,
        payloadJson = json.encodeToString(this)
    )

    private fun WeeklyMealPlan.toRow() = HealthRecordRow(
        bucket = BUCKET_WEEKLY_MEAL_PLANS,
        recordId = id,
        userId = userId,
        date = weekStartIso,
        updatedAt = updatedAt,
        payloadJson = json.encodeToString(this)
    )

    private fun MealPlannerPreferences.toRow() = HealthRecordRow(
        bucket = BUCKET_MEAL_PLANNER_PREFS,
        recordId = userId.toString(),
        userId = userId,
        updatedAt = updatedAt,
        payloadJson = json.encodeToString(this)
    )

    private fun WorkoutProgram.toRow() = HealthRecordRow(
        bucket = BUCKET_WORKOUT_PROGRAMS,
        recordId = id,
        userId = userId,
        updatedAt = updatedAt,
        payloadJson = json.encodeToString(this)
    )

    private fun WorkoutPlannerPreferences.toRow() = HealthRecordRow(
        bucket = BUCKET_WORKOUT_PLANNER_PREFS,
        recordId = userId.toString(),
        userId = userId,
        updatedAt = updatedAt,
        payloadJson = json.encodeToString(this)
    )

    private inline fun <reified T> loadList(key: String): List<T> {
        val serialized = settings.getStringOrNull(key) ?: return emptyList()
        return try {
            json.decodeFromString(serialized)
        } catch (e: Exception) {
            Napier.e("Failed to decode legacy list for key=$key: ${e.message}", e, tag = "HEALTH_DB")
            emptyList()
        }
    }

    private inline fun <reified T> saveList(key: String, list: List<T>) {
        try {
            settings.putString(key, json.encodeToString(list))
        } catch (e: Exception) {
            Napier.e("Failed to save list for key=$key: ${e.message}", e, tag = "HEALTH_DB")
        }
    }

    private inline fun <reified K, reified V> loadMap(key: String): Map<K, V> {
        val serialized = settings.getStringOrNull(key) ?: return emptyMap()
        return try {
            json.decodeFromString(serialized)
        } catch (e: Exception) {
            Napier.e("Failed to decode legacy map for key=$key: ${e.message}", e, tag = "HEALTH_DB")
            emptyMap()
        }
    }

    private inline fun <reified K, reified V> saveMap(key: String, map: Map<K, V>) {
        try {
            settings.putString(key, json.encodeToString(map))
        } catch (e: Exception) {
            Napier.e("Failed to save map for key=$key: ${e.message}", e, tag = "HEALTH_DB")
        }
    }

    private fun currentTimeMillis(): Long = com.yusufteker.healthtrack.core.utils.currentTimeMillis()

    companion object {
        private const val KEY_SQLITE_MIGRATED_V1 = "ht_sqlite_migrated_v1"

        private const val BUCKET_FOODS = "foods"
        private const val BUCKET_GOALS = "goals"
        private const val BUCKET_WORKOUTS = "workouts"
        private const val BUCKET_WEIGHTS = "weights"
        private const val BUCKET_CUSTOM_FOODS = "custom_foods"
        private const val BUCKET_FAVORITE_FOODS = "favorite_foods"
        private const val BUCKET_AI_REPORTS = "ai_reports"
        private const val BUCKET_WATER = "water"
        private const val BUCKET_DAILY_MEAL_PLANS = "daily_meal_plans"
        private const val BUCKET_WEEKLY_MEAL_PLANS = "weekly_meal_plans"
        private const val BUCKET_MEAL_PLANNER_PREFS = "meal_planner_prefs"
        private const val BUCKET_WORKOUT_PROGRAMS = "workout_programs"
        private const val BUCKET_WORKOUT_PLANNER_PREFS = "workout_planner_prefs"

        private const val KEY_FOODS = "ht_db_foods"
        private const val KEY_GOALS = "ht_db_goals"
        private const val KEY_WORKOUTS = "ht_db_workouts"
        private const val KEY_WEIGHTS = "ht_db_weights"
        private const val KEY_CUSTOM_FOODS = "ht_db_custom_foods"
        private const val KEY_FAVORITE_FOODS = "ht_db_favorite_foods"
        private const val KEY_AI_REPORTS = "ht_db_ai_reports"
        private const val KEY_WATER = "ht_db_water"
        private const val KEY_DAILY_MEAL_PLANS = "ht_db_daily_meal_plans"
        private const val KEY_WEEKLY_MEAL_PLANS = "ht_db_weekly_meal_plans"
        private const val KEY_MEAL_PLANNER_PREFS = "ht_db_meal_planner_prefs"
        private const val KEY_WORKOUT_PROGRAMS = "ht_db_workout_programs"
        private const val KEY_WORKOUT_PLANNER_PREFS = "ht_db_workout_planner_prefs"
    }
}
