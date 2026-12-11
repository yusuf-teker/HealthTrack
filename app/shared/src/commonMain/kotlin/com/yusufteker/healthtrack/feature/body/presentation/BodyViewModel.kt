package com.yusufteker.healthtrack.feature.body.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.model.WorkoutTelemetryHelper
import com.yusufteker.healthtrack.core.network.TokenStorage
import com.yusufteker.healthtrack.core.utils.getTodayIso
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

class BodyViewModel(
    private val database: HealthDatabase,
    private val tokenStorage: TokenStorage
) : ViewModel() {

    private val profilePrefs = tokenStorage.profile

    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<BodyState> = _state.asStateFlow()

    private val _effects = Channel<BodyEffect>(Channel.BUFFERED)
    val effects: Flow<BodyEffect> = _effects.receiveAsFlow()

    private var waterObsJob: Job? = null
    private var foodObsJob: Job? = null
    private var workoutObsJob: Job? = null

    init {
        viewModelScope.launch {
            tokenStorage.sessionFlow.collectLatest { session ->
                waterObsJob?.cancel()
                foodObsJob?.cancel()
                workoutObsJob?.cancel()
                if (!session.hasActiveSession || session.userId == 0) return@collectLatest

                val userId = session.userId
                val todayIso = getTodayIso()

                waterObsJob = launch {
                    database.observeWater(userId, todayIso).collect { entry ->
                        val liters = ((entry?.amountMl ?: 0) / 1000f).coerceIn(0f, 5.0f)
                        _state.update { current ->
                            current.copy(
                                loggedWaterLiters = liters,
                                waterIntakeLiters = if (current.isUsingCustomNutritionAvg) {
                                    current.waterIntakeLiters
                                } else {
                                    liters
                                }
                            )
                        }
                    }
                }

                foodObsJob = launch {
                    database.observeFoods(userId, todayIso).collect { logs ->
                        val protein = logs.filter { !it.isDeleted }
                            .flatMap { it.items }
                            .sumOf { it.proteinG }
                            .toFloat()
                            .coerceIn(0f, 300f)
                        _state.update { current ->
                            current.copy(
                                loggedProteinGrams = protein,
                                proteinIntakeGrams = if (current.isUsingCustomNutritionAvg) {
                                    current.proteinIntakeGrams
                                } else {
                                    protein
                                }
                            )
                        }
                    }
                }

                workoutObsJob = launch {
                    database.observeWorkouts(userId, todayIso).collect { workouts ->
                        val activeWorkouts = workouts.filter { !it.isDeleted }
                        val explicitWorkouts = activeWorkouts.filter { !it.isDailySteps }
                        val stepLog = activeWorkouts.firstOrNull { it.isDailySteps }
                        val totalBurned = WorkoutTelemetryHelper.calculateEffectiveDailyBurn(explicitWorkouts, stepLog)
                        val extraWater = (totalBurned / 200) * 350
                        val dynamicWaterTargetL = ((2500 + extraWater).coerceIn(2000, 4500)) / 1000f
                        _state.update { it.copy(targetWaterLiters = dynamicWaterTargetL) }
                    }
                }
            }
        }
    }

    private fun buildInitialState(): BodyState {
        val isFemale = profilePrefs.getGender().equals("FEMALE", ignoreCase = true)
        val gender = if (isFemale) BodyGender.FEMALE else BodyGender.MALE
        val height = profilePrefs.getHeight().takeIf { it > 50.0 }?.toFloat() ?: if (isFemale) 165f else 176f
        val age = profilePrefs.getAge().takeIf { it > 0 } ?: 26

        val defaultFat = if (isFemale) 23f else 17f
        val defaultMuscle = if (isFemale) 36f else 42f

        val session = tokenStorage.sessionFlow.value
        val allWeights = if (session.hasActiveSession && session.userId != 0) {
            database.getWeights(session.userId)
                .groupBy { it.date }
                .mapNotNull { (_, entries) -> entries.maxByOrNull { maxOf(it.updatedAt, it.createdAt) } }
                .sortedBy { it.date }
        } else {
            emptyList()
        }

        // Build chronological history timeline with smooth carry-forward for fat/muscle %
        var lastKnownFat = allWeights.firstNotNullOfOrNull { it.bodyFatPercent?.toFloat()?.coerceIn(5f, 45f) }
            ?: defaultFat
        var lastKnownMuscle = allWeights.firstNotNullOfOrNull { it.musclePercent?.toFloat()?.coerceIn(20f, 55f) }
            ?: defaultMuscle

        val timeline = allWeights.map { entry ->
            val fat = entry.bodyFatPercent?.toFloat()?.coerceIn(5f, 45f)?.also { lastKnownFat = it } ?: lastKnownFat
            val musc = entry.musclePercent?.toFloat()?.coerceIn(20f, 55f)?.also { lastKnownMuscle = it } ?: lastKnownMuscle
            BodyHistorySnapshot(
                dateIso = entry.date,
                weightKg = entry.weightKg.toFloat().coerceIn(35f, 200f),
                bodyFatPercent = fat,
                musclePercent = musc
            )
        }

        val latestSnapshot = timeline.lastOrNull()
        val weight = latestSnapshot?.weightKg
            ?: profilePrefs.getWeight().takeIf { it > 25.0 }?.toFloat()
            ?: if (isFemale) 59f else 75f
        val bodyFat = latestSnapshot?.bodyFatPercent ?: defaultFat
        val muscle = latestSnapshot?.musclePercent ?: defaultMuscle

        // Logged today's water & protein from local DB
        val todayIso = getTodayIso()
        val fitnessGoal = profilePrefs.getFitnessGoal()
        val loggedWater = if (session.hasActiveSession && session.userId != 0) {
            (database.getWaterSync(session.userId, todayIso)?.amountMl ?: 0) / 1000f
        } else {
            0f
        }.coerceIn(0f, 5.0f)

        val dynamicWaterTargetL = if (session.hasActiveSession && session.userId != 0) {
            val activeWorkouts = database.getWorkouts(session.userId, todayIso).filter { !it.isDeleted }
            val explicitWorkouts = activeWorkouts.filter { !it.isDailySteps }
            val stepLog = activeWorkouts.firstOrNull { it.isDailySteps }
            val totalBurned = WorkoutTelemetryHelper.calculateEffectiveDailyBurn(explicitWorkouts, stepLog)
            val extraWater = (totalBurned / 200) * 350
            ((2500 + extraWater).coerceIn(2000, 4500)) / 1000f
        } else {
            2.5f
        }

        val loggedProtein = if (session.hasActiveSession && session.userId != 0) {
            database.getFoods(session.userId, todayIso)
                .flatMap { it.items }
                .sumOf { it.proteinG }
                .toFloat()
        } else {
            0f
        }.coerceIn(0f, 300f)

        val customAvgWater = profilePrefs.getCustomAvgWaterLiters()?.toFloat()?.coerceIn(0f, 5.0f)
        val customAvgProtein = profilePrefs.getCustomAvgProteinGrams()?.toFloat()?.coerceIn(0f, 300f)
        val usingCustomNutrition = customAvgWater != null || customAvgProtein != null

        val activeWater = customAvgWater ?: loggedWater
        val activeProtein = customAvgProtein ?: loggedProtein

        val currentEst = BodyAnthropometry.estimate(gender, height, weight, bodyFat, muscle)

        val savedChest = profilePrefs.getChestCm().takeIf { it > 40.0 }?.toFloat()
        val savedWaist = profilePrefs.getWaistCm().takeIf { it > 40.0 }?.toFloat()
        val savedHip = profilePrefs.getHipCm().takeIf { it > 40.0 }?.toFloat()
        val savedArm = profilePrefs.getArmCm().takeIf { it > 15.0 }?.toFloat()
        val savedThigh = profilePrefs.getThighCm().takeIf { it > 25.0 }?.toFloat()
        val savedCalf = profilePrefs.getCalfCm().takeIf { it > 15.0 }?.toFloat()

        val hasSavedCustom = listOf(savedChest, savedWaist, savedHip, savedArm, savedThigh, savedCalf).any { it != null }
        val refWeight = profilePrefs.getMeasurementRefWeightKg().takeIf { it > 20.0 }?.toFloat() ?: weight
        val refHeight = profilePrefs.getMeasurementRefHeightCm().takeIf { it > 100.0 }?.toFloat() ?: height

        // If the user saved measurements at an earlier weight and later gained/lost weight,
        // automatically adapt their saved measurements preserving their personal ratios.
        val initialMeasurements = if (hasSavedCustom) {
            val savedEst = BodyAnthropometry.estimate(gender, refHeight, refWeight, bodyFat, muscle)
            val savedRaw = BodyMeasurements(
                chestCm = savedChest ?: savedEst.chestCm,
                waistCm = savedWaist ?: savedEst.waistCm,
                hipCm = savedHip ?: savedEst.hipCm,
                armCm = savedArm ?: savedEst.armCm,
                thighCm = savedThigh ?: savedEst.thighCm,
                calfCm = savedCalf ?: savedEst.calfCm
            )
            if (abs(weight - refWeight) > 0.4f || abs(height - refHeight) > 0.8f) {
                BodyAnthropometry.adapt(savedRaw, savedEst, currentEst)
            } else {
                savedRaw
            }
        } else {
            currentEst
        }

        return BodyState(
            gender = gender,
            heightCm = height,
            weightKg = weight,
            bodyFatPercent = bodyFat,
            musclePercent = muscle,
            waterIntakeLiters = activeWater,
            proteinIntakeGrams = activeProtein,
            targetWaterLiters = dynamicWaterTargetL,
            fitnessGoal = fitnessGoal,
            loggedWaterLiters = loggedWater,
            loggedProteinGrams = loggedProtein,
            isUsingCustomNutritionAvg = usingCustomNutrition,
            hasUnsavedNutritionAvg = false,
            visualMode = BodyVisualMode.SCULPT,
            age = age,
            chestCm = initialMeasurements.chestCm,
            waistCm = initialMeasurements.waistCm,
            hipCm = initialMeasurements.hipCm,
            armCm = initialMeasurements.armCm,
            thighCm = initialMeasurements.thighCm,
            calfCm = initialMeasurements.calfCm,
            hasCustomMeasurements = hasSavedCustom,
            hasUnsavedMeasurements = false,
            profileHeightCm = height,
            profileWeightKg = weight,
            profileBodyFatPercent = bodyFat,
            profileMusclePercent = muscle,
            profileChestCm = initialMeasurements.chestCm,
            profileWaistCm = initialMeasurements.waistCm,
            profileHipCm = initialMeasurements.hipCm,
            profileArmCm = initialMeasurements.armCm,
            profileThighCm = initialMeasurements.thighCm,
            profileCalfCm = initialMeasurements.calfCm,
            historyTimeline = timeline,
            selectedHistoryIndex = (timeline.lastIndex).coerceAtLeast(0)
        )
    }

    fun onIntent(intent: BodyIntent) {
        when (intent) {
            BodyIntent.OnBackPressed -> {
                viewModelScope.launch { _effects.send(BodyEffect.Close) }
            }

            is BodyIntent.OnWaterIntakeChanged -> {
                _state.update {
                    it.copy(
                        waterIntakeLiters = intent.waterLiters.coerceIn(0f, 5.0f),
                        isUsingCustomNutritionAvg = true,
                        hasUnsavedNutritionAvg = true
                    )
                }
            }

            is BodyIntent.OnProteinIntakeChanged -> {
                _state.update {
                    it.copy(
                        proteinIntakeGrams = intent.proteinGrams.coerceIn(0f, 260f),
                        isUsingCustomNutritionAvg = true,
                        hasUnsavedNutritionAvg = true
                    )
                }
            }

            BodyIntent.OnSaveNutritionAvg -> {
                val s = _state.value
                profilePrefs.setCustomAvgWaterLiters(s.waterIntakeLiters.toDouble())
                profilePrefs.setCustomAvgProteinGrams(s.proteinIntakeGrams.toDouble())
                _state.update {
                    it.copy(
                        isUsingCustomNutritionAvg = true,
                        hasUnsavedNutritionAvg = false
                    )
                }
            }

            BodyIntent.OnResetNutritionAvgToAuto -> {
                profilePrefs.clearCustomAvgWaterProtein()
                _state.update {
                    it.copy(
                        waterIntakeLiters = it.loggedWaterLiters,
                        proteinIntakeGrams = it.loggedProteinGrams,
                        isUsingCustomNutritionAvg = false,
                        hasUnsavedNutritionAvg = false
                    )
                }
            }

            is BodyIntent.OnMeasurementChanged -> {
                val clamped = intent.valueCm.coerceIn(intent.zone.minCm, intent.zone.maxCm)
                _state.update { current ->
                    val updated = when (intent.zone) {
                        BodyMeasurementZone.CHEST -> current.copy(chestCm = clamped)
                        BodyMeasurementZone.WAIST -> current.copy(waistCm = clamped)
                        BodyMeasurementZone.HIP -> current.copy(hipCm = clamped)
                        BodyMeasurementZone.ARM -> current.copy(armCm = clamped)
                        BodyMeasurementZone.THIGH -> current.copy(thighCm = clamped)
                        BodyMeasurementZone.CALF -> current.copy(calfCm = clamped)
                    }
                    updated.copy(
                        activeMeasurementZone = intent.zone,
                        hasCustomMeasurements = true,
                        hasUnsavedMeasurements = true
                    )
                }
            }

            is BodyIntent.OnActiveZoneChanged -> {
                _state.update { it.copy(activeMeasurementZone = intent.zone) }
            }

            BodyIntent.OnSaveMeasurements -> {
                val s = _state.value
                profilePrefs.setChestCm(s.chestCm.toDouble())
                profilePrefs.setWaistCm(s.waistCm.toDouble())
                profilePrefs.setHipCm(s.hipCm.toDouble())
                profilePrefs.setArmCm(s.armCm.toDouble())
                profilePrefs.setThighCm(s.thighCm.toDouble())
                profilePrefs.setCalfCm(s.calfCm.toDouble())
                profilePrefs.setMeasurementRefWeightKg(s.profileWeightKg.toDouble())
                profilePrefs.setMeasurementRefHeightCm(s.profileHeightCm.toDouble())
                _state.update {
                    it.copy(
                        hasCustomMeasurements = true,
                        hasUnsavedMeasurements = false,
                        profileChestCm = s.chestCm,
                        profileWaistCm = s.waistCm,
                        profileHipCm = s.hipCm,
                        profileArmCm = s.armCm,
                        profileThighCm = s.thighCm,
                        profileCalfCm = s.calfCm
                    )
                }
            }

            BodyIntent.OnResetMeasurementsToRecommended -> {
                profilePrefs.clearBodyMeasurements()
                _state.update { current ->
                    val recCurrent = BodyAnthropometry.estimate(
                        gender = current.gender,
                        heightCm = current.heightCm,
                        weightKg = current.weightKg,
                        bodyFatPercent = current.bodyFatPercent,
                        musclePercent = current.musclePercent
                    )
                    val recProfile = BodyAnthropometry.estimate(
                        gender = current.gender,
                        heightCm = current.profileHeightCm,
                        weightKg = current.profileWeightKg,
                        bodyFatPercent = current.profileBodyFatPercent,
                        musclePercent = current.profileMusclePercent
                    )
                    current.copy(
                        chestCm = recCurrent.chestCm,
                        waistCm = recCurrent.waistCm,
                        hipCm = recCurrent.hipCm,
                        armCm = recCurrent.armCm,
                        thighCm = recCurrent.thighCm,
                        calfCm = recCurrent.calfCm,
                        profileChestCm = recProfile.chestCm,
                        profileWaistCm = recProfile.waistCm,
                        profileHipCm = recProfile.hipCm,
                        profileArmCm = recProfile.armCm,
                        profileThighCm = recProfile.thighCm,
                        profileCalfCm = recProfile.calfCm,
                        activeMeasurementZone = null,
                        hasCustomMeasurements = false,
                        hasUnsavedMeasurements = false
                    )
                }
            }

            is BodyIntent.OnSelectHistoryIndex -> {
                _state.update { current ->
                    if (current.historyTimeline.isEmpty()) return@update current
                    val clampedIdx = intent.index.coerceIn(0, current.historyTimeline.lastIndex)
                    val snap = current.historyTimeline[clampedIdx]

                    val profileEst = BodyAnthropometry.estimate(
                        gender = current.gender,
                        heightCm = current.profileHeightCm,
                        weightKg = current.profileWeightKg,
                        bodyFatPercent = current.profileBodyFatPercent,
                        musclePercent = current.profileMusclePercent
                    )
                    val snapEst = BodyAnthropometry.estimate(
                        gender = current.gender,
                        heightCm = current.profileHeightCm,
                        weightKg = snap.weightKg,
                        bodyFatPercent = snap.bodyFatPercent,
                        musclePercent = snap.musclePercent
                    )
                    val adapted = if (clampedIdx == current.historyTimeline.lastIndex) {
                        current.profileMeasurements()
                    } else {
                        BodyAnthropometry.adapt(current.profileMeasurements(), profileEst, snapEst)
                    }

                    current.copy(
                        selectedHistoryIndex = clampedIdx,
                        weightKg = snap.weightKg,
                        bodyFatPercent = snap.bodyFatPercent,
                        musclePercent = snap.musclePercent,
                        chestCm = adapted.chestCm,
                        waistCm = adapted.waistCm,
                        hipCm = adapted.hipCm,
                        armCm = adapted.armCm,
                        thighCm = adapted.thighCm,
                        calfCm = adapted.calfCm,
                        activeMeasurementZone = null
                    )
                }
            }
        }
    }
}
