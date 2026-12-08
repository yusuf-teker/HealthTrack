package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.*
import com.yusufteker.healthtrack.core.network.*
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data class Success(val message: String) : SyncState
    data class Error(val message: String) : SyncState
}

class SyncEngine(
    private val database: HealthDatabase,
    private val apiClient: HealthApiClient,
    private val tokenStorage: TokenStorage,
    private val gamificationManager: GamificationManager? = null,
    private val challengeRepository: ChallengeRepository? = null
) {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val isoDateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val syncMutex = Mutex()
    private val deferredSyncScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var deferredWorkoutSyncJob: Job? = null
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    companion object {
        /**
         * 1-minute grace window before pushing a newly logged workout to the backend
         * so accidental entries deleted within 60 seconds never trigger push notifications.
         */
        const val WORKOUT_NOTIFICATION_GRACE_MS = 60_000L

        fun remainingWorkoutGraceMs(workout: WorkoutLog, nowMs: Long): Long {
            if (workout.isDeleted || workout.syncStatus != SyncStatus.PENDING) return 0L
            if (workout.createdAt <= 0L) return 0L
            val ageMs = nowMs - workout.createdAt
            return if (ageMs in 0L until WORKOUT_NOTIFICATION_GRACE_MS) {
                WORKOUT_NOTIFICATION_GRACE_MS - ageMs
            } else {
                0L
            }
        }

        fun isWorkoutInGraceWindow(workout: WorkoutLog, nowMs: Long): Boolean =
            remainingWorkoutGraceMs(workout, nowMs) > 0L
    }

    private fun scheduleDeferredWorkoutSync(delayMs: Long) {
        val safeDelay = (delayMs + 1000L).coerceIn(2_000L, WORKOUT_NOTIFICATION_GRACE_MS + 2_000L)
        deferredWorkoutSyncJob?.cancel()
        deferredWorkoutSyncJob = deferredSyncScope.launch {
            Napier.d("SYNC: Yeni egzersiz için ${safeDelay / 1000}sn bekleme planlandı (silinirse bildirim gitmez).", tag = "SYNC_LOG")
            delay(safeDelay)
            sync(forceFullPull = false)
        }
    }

    suspend fun sync(forceFullPull: Boolean = false): Boolean = performSync(forceFullPull)

    private suspend fun performSync(forceFullPull: Boolean): Boolean = syncMutex.withLock {
        val userId = tokenStorage.getUserId()
        if (tokenStorage.isGuest()) {
            _syncState.value = SyncState.Idle
            return@withLock false
        }
        if (userId <= 0 || tokenStorage.getAccessToken().isNullOrBlank()) {
            _syncState.value = SyncState.Error(trEn("Oturum açılmamış.", "Not signed in."))
            return@withLock false
        }

        _syncState.value = SyncState.Syncing
        Napier.d("SYNC: Senkronizasyon başlatılıyor (userId=$userId, forceFullPull=$forceFullPull)...", tag = "SYNC_LOG")

        try {
            // ── 0. SANITIZE & DEDUPLICATE LOCAL DATA ──
            database.deduplicateAndSanitizeLocalData(userId, isoDateRegex)

            // ── 1. GATHER LOCAL CHANGES TO PUSH ──
            val nowMs = currentTimeMillis()
            val foodsToPush = (if (forceFullPull) database.getAllFoodsForSync(userId) else database.getPendingFoods(userId))
                .filter { isoDateRegex.matches(it.date) }
            val goalToPush = if (forceFullPull) database.getNutritionGoalForSync(userId) else database.getPendingNutritionGoal(userId)
            val allCandidateWorkouts = (if (forceFullPull) database.getAllWorkoutsForSync(userId) else database.getPendingWorkouts(userId))
                .filter { isoDateRegex.matches(it.date) }
            val deferredWorkouts = allCandidateWorkouts.filter { isWorkoutInGraceWindow(it, nowMs) }
            val workoutsToPush = allCandidateWorkouts.filterNot { isWorkoutInGraceWindow(it, nowMs) }
            var minDeferredGraceMs: Long? = deferredWorkouts.minOfOrNull { remainingWorkoutGraceMs(it, nowMs) }
            val weightsToPush = (if (forceFullPull) database.getAllWeightsForSync(userId) else database.getPendingWeights(userId))
                .filter { isoDateRegex.matches(it.date) }
            val watersToPush = (if (forceFullPull) database.getAllWatersForSync(userId) else database.getPendingWaters(userId))
                .filter { isoDateRegex.matches(it.date) }

            val pushPayload = buildPushPayload(
                foods = foodsToPush,
                goal = goalToPush,
                workouts = workoutsToPush,
                weights = weightsToPush,
                waters = watersToPush
            )

            // ── 2. PUSH TO BACKEND ──
            val hasPending = foodsToPush.isNotEmpty() || goalToPush != null ||
                    workoutsToPush.isNotEmpty() || weightsToPush.isNotEmpty() || watersToPush.isNotEmpty()

            var pushError: String? = null
            if (hasPending) {
                val pushResult = apiClient.pushSync(pushPayload)
                if (pushResult.isFailure) {
                    val err = pushResult.exceptionOrNull()?.message
                    Napier.e("SYNC: Push hatası: $err", pushResult.exceptionOrNull(), tag = "SYNC_LOG")
                    pushError = err
                } else {
                    val pushResponse = pushResult.getOrThrow()
                    Napier.d("SYNC: Push başarılı. Senkronlanan: foods=${pushResponse.syncedFoodIds.size}, workouts=${pushResponse.syncedWorkoutIds.size}, weights=${pushResponse.syncedWeightIds.size}, waters=${pushResponse.syncedWaterDates.size}", tag = "SYNC_LOG")
                    database.markFoodsSynced(pushResponse.syncedFoodIds)
                    if (pushResponse.syncedNutritionGoalId != null) {
                        database.markNutritionGoalSynced(userId)
                    }
                    database.markWorkoutsSynced(pushResponse.syncedWorkoutIds)
                    database.markWeightsSynced(pushResponse.syncedWeightIds)
                    database.markWatersSynced(userId, pushResponse.syncedWaterDates)
                }
            }

            // ── 3. PULL FULL STATE FROM BACKEND (Planora-style 0L pull avoids clock-skew/offline timestamp misses) ──
            val pullResult = apiClient.pullSync(0L)
            if (pullResult.isFailure) {
                val pullThrowable = pullResult.exceptionOrNull()
                Napier.e("SYNC: Pull hatası: ${pullThrowable?.message}", pullThrowable, tag = "SYNC_LOG")
                val friendlyPullErr = pullThrowable?.let {
                    formatActionableApiError(it, "Senkronizasyon", "Sync")
                } ?: trEn("Senkronizasyon başarısız.", "Sync failed.")
                _syncState.value = SyncState.Error(
                    pushError?.let { "Push: $it | $friendlyPullErr" } ?: friendlyPullErr
                )
                return@withLock false
            }

            val pullData = pullResult.getOrThrow()
            Napier.d("SYNC: Pull başarılı. Gelen: foods=${pullData.foods.size}, workouts=${pullData.workouts.size}, weights=${pullData.weights.size}", tag = "SYNC_LOG")

            val applyPulledState: suspend () -> Unit = {
                // Merge Foods
                database.mergePullFoods(pullData.foods.filter { isoDateRegex.matches(it.date) }.map {
                    val items = if (it.isDeleted) emptyList() else try { json.decodeFromString<List<FoodItem>>(it.itemsJson) } catch (e: Exception) { emptyList() }
                    FoodLog(
                        id = it.id,
                        userId = userId,
                        date = it.date,
                        rawText = if (it.isDeleted) "" else it.rawText,
                        summary = if (it.isDeleted) null else it.summary,
                        totalCalories = if (it.isDeleted) 0 else it.totalCalories,
                        items = items,
                        updatedAt = it.updatedAt,
                        isDeleted = it.isDeleted,
                        syncStatus = SyncStatus.SYNCED
                    )
                })

                // Merge Weights
                database.mergePullWeights(pullData.weights.filter { isoDateRegex.matches(it.date) }.map {
                    WeightEntry(
                        id = it.id,
                        userId = userId,
                        date = it.date,
                        weightKg = it.weightKg,
                        targetWeightKg = it.targetWeightKg,
                        bodyFatPercent = if (it.isDeleted) null else it.bodyFatPercent,
                        muscleMassKg = if (it.isDeleted) null else it.muscleMassKg,
                        musclePercent = if (it.isDeleted) null else it.musclePercent,
                        note = if (it.isDeleted) null else it.note,
                        updatedAt = it.updatedAt,
                        isDeleted = it.isDeleted,
                        syncStatus = SyncStatus.SYNCED
                    )
                })

                // Update UserProfilePreferences weight & targetWeight from merged local DB
                val profilePrefs = tokenStorage.profile
                val mergedWeights = database.getWeights(userId)
                val latestWeight = mergedWeights.maxByOrNull { it.date }
                if (latestWeight != null) {
                    profilePrefs.setWeight(latestWeight.weightKg)
                    val latestTarget = mergedWeights.filter { it.targetWeightKg != null }.maxByOrNull { it.date }?.targetWeightKg
                        ?: latestWeight.targetWeightKg
                    if (latestTarget != null && latestTarget > 0.0) {
                        profilePrefs.setTargetWeight(latestTarget)
                    }
                }

                // Merge Nutrition Goal & Restore Fitness Goal + Height/Age/Gender in UserProfilePreferences
                pullData.nutritionGoals?.let { goalDto ->
                    val localGoal = database.getNutritionGoalForSync(userId)
                    val shouldApplyRemoteGoal = localGoal == null ||
                        (localGoal.syncStatus != SyncStatus.PENDING && goalDto.updatedAt >= localGoal.updatedAt)

                    val currentWeight = latestWeight?.weightKg
                        ?: profilePrefs.getWeight().takeIf { it > 0.0 }
                        ?: 0.0

                    val explicitGoal = goalDto.fitnessGoal?.takeIf { it.isNotBlank() }?.let { FitnessGoal.fromId(it) }
                    val inferredGoal = explicitGoal ?: if (currentWeight > 0.0) {
                        val ratio = goalDto.proteinG / currentWeight
                        when {
                            ratio >= 1.50 -> FitnessGoal.BODY_RECOMP
                            ratio >= 1.35 -> FitnessGoal.BUILD_MUSCLE
                            ratio in 1.10..1.30 -> FitnessGoal.LOSE_WEIGHT
                            else -> FitnessGoal.MAINTAIN
                        }
                    } else {
                        profilePrefs.getFitnessGoal()
                    }

                    if (shouldApplyRemoteGoal) {
                        profilePrefs.setFitnessGoal(inferredGoal)
                        goalDto.heightCm?.takeIf { it > 0.0 }?.let { profilePrefs.setHeight(it) }
                        goalDto.age?.takeIf { it > 0 }?.let { profilePrefs.setAge(it) }
                        goalDto.gender?.takeIf { it.isNotBlank() }?.let { profilePrefs.setGender(it) }
                    }

                    database.mergePullNutritionGoal(
                        NutritionGoal(
                            id = goalDto.id,
                            userId = userId,
                            calories = goalDto.calories,
                            proteinG = goalDto.proteinG,
                            carbsG = goalDto.carbsG,
                            fatG = goalDto.fatG,
                            fiberG = goalDto.fiberG,
                            vitaminCMg = goalDto.vitaminCMg,
                            vitaminDUg = goalDto.vitaminDUg,
                            vitaminB12Ug = goalDto.vitaminB12Ug,
                            ironMg = goalDto.ironMg,
                            calciumMg = goalDto.calciumMg,
                            magnesiumMg = goalDto.magnesiumMg,
                            fitnessGoal = if (shouldApplyRemoteGoal) inferredGoal.id else localGoal.fitnessGoal,
                            heightCm = if (shouldApplyRemoteGoal) {
                                goalDto.heightCm?.takeIf { it > 0.0 } ?: localGoal?.heightCm
                            } else {
                                localGoal.heightCm
                            },
                            age = if (shouldApplyRemoteGoal) {
                                goalDto.age?.takeIf { it > 0 } ?: localGoal?.age
                            } else {
                                localGoal.age
                            },
                            gender = if (shouldApplyRemoteGoal) {
                                goalDto.gender?.takeIf { it.isNotBlank() } ?: localGoal?.gender
                            } else {
                                localGoal.gender
                            },
                            updatedAt = goalDto.updatedAt,
                            isDeleted = goalDto.isDeleted,
                            syncStatus = SyncStatus.SYNCED
                        )
                    )
                }

                // Fallback defaults only after cloud pull has had a chance to restore height & age
                if (latestWeight != null) {
                    if (profilePrefs.getHeight() <= 0.0) {
                        profilePrefs.setHeight(175.0)
                    }
                    if (profilePrefs.getAge() <= 0) {
                        profilePrefs.setAge(26)
                    }
                }

                // Merge Workouts
                database.mergePullWorkouts(pullData.workouts.filter { isoDateRegex.matches(it.date) }.map {
                    WorkoutLog(
                        id = it.id,
                        userId = userId,
                        date = it.date,
                        rawText = if (it.isDeleted) "" else it.rawText,
                        caloriesBurned = if (it.isDeleted) 0 else it.caloriesBurned,
                        durationMinutes = if (it.isDeleted) 0 else it.durationMinutes,
                        targetCalories = it.targetCalories,
                        targetDurationMinutes = it.targetDurationMinutes,
                        aiAnalysis = if (it.isDeleted) null else it.aiAnalysis,
                        updatedAt = it.updatedAt,
                        isDeleted = it.isDeleted,
                        syncStatus = SyncStatus.SYNCED
                    )
                })

                // Merge Water Hydration
                database.mergePullWaters(pullData.waters.filter { isoDateRegex.matches(it.date) }.map {
                    WaterEntry(
                        date = it.date,
                        userId = userId,
                        amountMl = it.amountMl,
                        targetMl = it.targetMl,
                        updatedAt = it.updatedAt,
                        syncStatus = SyncStatus.SYNCED
                    )
                })
            }

            if (gamificationManager != null) {
                gamificationManager.runQuietly { applyPulledState() }
            } else {
                applyPulledState()
            }

            // ── 4. POST-MERGE RECONCILIATION & CLEANUP PUSH ──
            // Ensure any local active items missing/outdated on server OR newly generated duplicate-cleanup tombstones are pushed immediately
            val remoteFoodMap = pullData.foods.associateBy { it.id }
            val remoteWeightMap = pullData.weights.associateBy { it.id }
            val remoteWorkoutMap = pullData.workouts.associateBy { it.id }

            val reconcileFoods = database.getAllFoodsForSync(userId).filter { local ->
                isoDateRegex.matches(local.date) && (
                    local.syncStatus == SyncStatus.PENDING ||
                    (!local.isDeleted && (remoteFoodMap[local.id] == null || local.updatedAt > (remoteFoodMap[local.id]?.updatedAt ?: 0L)))
                )
            } + pullData.foods.filter { remote ->
                isoDateRegex.matches(remote.date) && remote.isDeleted &&
                    (remote.rawText.isNotBlank() || (remote.itemsJson.isNotBlank() && remote.itemsJson != "[]"))
            }.map { remote ->
                FoodLog(
                    id = remote.id,
                    userId = userId,
                    date = remote.date,
                    rawText = "",
                    summary = null,
                    totalCalories = 0,
                    items = emptyList(),
                    updatedAt = remote.updatedAt + 1,
                    isDeleted = true,
                    syncStatus = SyncStatus.PENDING
                )
            }
            val reconcileWeights = database.getAllWeightsForSync(userId).filter { local ->
                isoDateRegex.matches(local.date) && (
                    local.syncStatus == SyncStatus.PENDING ||
                    (!local.isDeleted && (remoteWeightMap[local.id] == null || local.updatedAt > (remoteWeightMap[local.id]?.updatedAt ?: 0L)))
                )
            }
            val reconcileNowMs = currentTimeMillis()
            val allReconcileWorkouts = database.getAllWorkoutsForSync(userId).filter { local ->
                isoDateRegex.matches(local.date) && (
                    local.syncStatus == SyncStatus.PENDING ||
                    (!local.isDeleted && (remoteWorkoutMap[local.id] == null || local.updatedAt > (remoteWorkoutMap[local.id]?.updatedAt ?: 0L)))
                )
            }
            val reconcileDeferred = allReconcileWorkouts.filter { isWorkoutInGraceWindow(it, reconcileNowMs) }
            reconcileDeferred.minOfOrNull { remainingWorkoutGraceMs(it, reconcileNowMs) }?.let { rem ->
                minDeferredGraceMs = minOf(minDeferredGraceMs ?: rem, rem)
            }
            val reconcileWorkouts = allReconcileWorkouts.filterNot { isWorkoutInGraceWindow(it, reconcileNowMs) }
            val localGoalAfterMerge = database.getNutritionGoalForSync(userId)
            val reconcileGoal = localGoalAfterMerge?.takeIf { local ->
                local.syncStatus == SyncStatus.PENDING ||
                pullData.nutritionGoals == null ||
                local.updatedAt > pullData.nutritionGoals.updatedAt
            }

            if (reconcileFoods.isNotEmpty() || reconcileWeights.isNotEmpty() || reconcileWorkouts.isNotEmpty() || reconcileGoal != null) {
                Napier.d("SYNC: Post-merge uzlaştırma push çalıştırılıyor (foods=${reconcileFoods.size}, weights=${reconcileWeights.size}, workouts=${reconcileWorkouts.size}, goal=${reconcileGoal != null})", tag = "SYNC_LOG")
                val cleanupPayload = buildPushPayload(
                    foods = reconcileFoods,
                    goal = reconcileGoal,
                    workouts = reconcileWorkouts,
                    weights = reconcileWeights
                )
                val cleanupResult = apiClient.pushSync(cleanupPayload)
                if (cleanupResult.isSuccess) {
                    val resp = cleanupResult.getOrThrow()
                    database.markFoodsSynced(resp.syncedFoodIds)
                    if (resp.syncedNutritionGoalId != null) {
                        database.markNutritionGoalSynced(userId)
                    }
                    database.markWorkoutsSynced(resp.syncedWorkoutIds)
                    database.markWeightsSynced(resp.syncedWeightIds)
                    pushError = null
                }
            }

            if (pullData.serverTimestamp > 0) {
                tokenStorage.setLastSyncTimestamp(pullData.serverTimestamp)
            }

            minDeferredGraceMs?.let { waitMs ->
                scheduleDeferredWorkoutSync(waitMs)
            }

            if (pushError != null) {
                _syncState.value = SyncState.Error(
                    trEn(
                        "Yerel değişiklikler iletilemedi ($pushError) ancak sunucu güncellemeleri alındı.",
                        "Local changes could not be pushed ($pushError), but server updates were pulled."
                    )
                )
                return@withLock false
            } else {
                _syncState.value = SyncState.Success(
                    trEn("Veriler başarıyla senkronize edildi.", "Data synced successfully.")
                )
                if (foodsToPush.isNotEmpty() || workoutsToPush.isNotEmpty() ||
                    reconcileFoods.isNotEmpty() || reconcileWorkouts.isNotEmpty()
                ) {
                    runCatching { challengeRepository?.refresh(force = true) }
                }
                Napier.i("SYNC: Senkronizasyon başarıyla tamamlandı.", tag = "SYNC_LOG")
                return@withLock true
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Napier.e("SYNC: Senkronizasyon hatası: ${e.message}", e, tag = "SYNC_LOG")
            _syncState.value = SyncState.Error(
                formatActionableApiError(e, "Senkronizasyon", "Sync")
            )
            return@withLock false
        }
    }

    private fun buildPushPayload(
        foods: List<FoodLog>,
        goal: NutritionGoal?,
        workouts: List<WorkoutLog>,
        weights: List<WeightEntry>,
        waters: List<WaterEntry> = emptyList()
    ): PushRequestPayload {
        return PushRequestPayload(
            foods = foods.map {
                FoodSyncPayload(
                    id = it.id,
                    date = it.date,
                    rawText = if (it.isDeleted) "" else it.rawText,
                    summary = if (it.isDeleted) null else it.summary,
                    totalCalories = if (it.isDeleted) 0 else it.totalCalories,
                    itemsJson = if (it.isDeleted) "[]" else json.encodeToString(it.items),
                    updatedAt = it.updatedAt,
                    isDeleted = it.isDeleted
                )
            },
            nutritionGoals = goal?.let {
                NutritionGoalSyncPayload(
                    id = it.id,
                    calories = it.calories,
                    proteinG = it.proteinG,
                    carbsG = it.carbsG,
                    fatG = it.fatG,
                    fiberG = it.fiberG,
                    vitaminCMg = it.vitaminCMg,
                    vitaminDUg = it.vitaminDUg,
                    vitaminB12Ug = it.vitaminB12Ug,
                    ironMg = it.ironMg,
                    calciumMg = it.calciumMg,
                    magnesiumMg = it.magnesiumMg,
                    fitnessGoal = it.fitnessGoal,
                    heightCm = it.heightCm ?: tokenStorage.profile.getHeight().takeIf { h -> h > 0.0 },
                    age = it.age ?: tokenStorage.profile.getAge().takeIf { a -> a > 0 },
                    gender = it.gender ?: tokenStorage.profile.getGender().takeIf { g -> g.isNotBlank() },
                    updatedAt = it.updatedAt,
                    isDeleted = it.isDeleted
                )
            },
            workouts = workouts.map {
                WorkoutSyncPayload(
                    id = it.id,
                    date = it.date,
                    rawText = if (it.isDeleted) "" else it.rawText,
                    caloriesBurned = if (it.isDeleted) 0 else it.caloriesBurned,
                    durationMinutes = if (it.isDeleted) 0 else it.durationMinutes,
                    targetCalories = if (it.isDeleted) 0 else it.targetCalories,
                    targetDurationMinutes = if (it.isDeleted) 0 else it.targetDurationMinutes,
                    aiAnalysis = if (it.isDeleted) null else it.aiAnalysis,
                    updatedAt = it.updatedAt,
                    isDeleted = it.isDeleted
                )
            },
            weights = weights.map {
                WeightSyncPayload(
                    id = it.id,
                    date = it.date,
                    weightKg = it.weightKg,
                    targetWeightKg = it.targetWeightKg,
                    bodyFatPercent = if (it.isDeleted) null else it.bodyFatPercent,
                    muscleMassKg = if (it.isDeleted) null else it.muscleMassKg,
                    musclePercent = if (it.isDeleted) null else it.musclePercent,
                    note = if (it.isDeleted) null else it.note,
                    updatedAt = it.updatedAt,
                    isDeleted = it.isDeleted
                )
            },
            waters = waters.map {
                WaterSyncPayload(
                    date = it.date,
                    amountMl = it.amountMl,
                    targetMl = it.targetMl,
                    updatedAt = it.updatedAt
                )
            }
        )
    }
}
