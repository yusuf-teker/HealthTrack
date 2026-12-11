package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt
import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.ExerciseDefinition
import com.yusufteker.healthtrack.core.model.ExerciseWeightMode
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.core.model.ReadyWorkoutTemplate
import com.yusufteker.healthtrack.core.model.SyncStatus
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutLog
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.core.model.WorkoutProgramWeek
import com.yusufteker.healthtrack.core.model.WorkoutSplitType
import com.yusufteker.healthtrack.core.utils.currentTimeMillis
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Pure multiplatform engine that generates Weekly & 4-Week Monthly workout programs
 * tailored to [FitnessGoal], [WorkoutExperienceLevel], [EquipmentInventory] (Gym / Home / Hybrid),
 * available home weights, and progressive overload rules.
 */
@OptIn(ExperimentalUuidApi::class)
object WorkoutProgramGenerator {

    private data class DayFocusTemplate(
        val titleTr: String,
        val titleEn: String,
        val muscleSlots: List<MuscleCategory>
    )

    fun resolveSplit(daysPerWeek: Int, environment: TrainingEnvironment): WorkoutSplitType {
        val safeDays = daysPerWeek.coerceIn(2, 6)
        return when {
            environment == TrainingEnvironment.HOME && safeDays <= 3 -> WorkoutSplitType.HOME_SCULPT
            safeDays <= 3 -> WorkoutSplitType.FULL_BODY
            safeDays == 4 -> WorkoutSplitType.UPPER_LOWER
            else -> WorkoutSplitType.PUSH_PULL_LEGS
        }
    }

    fun trainingDayIndicesForCount(daysPerWeek: Int): Set<Int> {
        return when (daysPerWeek.coerceIn(1, 7)) {
            1 -> setOf(0)
            2 -> setOf(0, 3)
            3 -> setOf(0, 2, 4)
            4 -> setOf(0, 1, 3, 4)
            5 -> setOf(0, 1, 2, 4, 5)
            6 -> setOf(0, 1, 2, 3, 4, 5)
            else -> setOf(0, 1, 2, 3, 4, 5, 6)
        }
    }

    fun resolveActiveDayIndices(daysPerWeek: Int, inventory: EquipmentInventory): List<Int> {
        if (inventory.restDayIndices.isNotEmpty()) {
            val customActive = (0..6).filterNot { it in inventory.restDayIndices }
            if (customActive.isNotEmpty()) return customActive
        }
        return trainingDayIndicesForCount(daysPerWeek).sorted()
    }

    fun buildDayTitleForMuscles(orderedMuscles: List<MuscleCategory>): Pair<String, String> = when {
        orderedMuscles.isEmpty() -> "Otomatik Antrenman" to "Auto Workout"
        MuscleCategory.FULL_BODY in orderedMuscles -> "Tüm Vücut" to "Full Body"
        orderedMuscles.size == 1 -> {
            val m = orderedMuscles.first()
            "${m.labelTr} Odaklı" to "${m.labelEn} Focus"
        }
        orderedMuscles.size == 2 -> {
            val m1 = orderedMuscles[0]
            val m2 = orderedMuscles[1]
            "${m1.labelTr} & ${m2.labelTr}" to "${m1.labelEn} & ${m2.labelEn}"
        }
        else -> {
            val topTr = orderedMuscles.take(3).joinToString(", ") { it.labelTr }
            val topEn = orderedMuscles.take(3).joinToString(", ") { it.labelEn }
            topTr to topEn
        }
    }

    fun generateSmartProgram(
        userId: Int,
        goal: FitnessGoal,
        level: WorkoutExperienceLevel,
        duration: WorkoutProgramDuration,
        daysPerWeek: Int,
        sessionMinutes: Int,
        inventory: EquipmentInventory,
        preferredSplit: WorkoutSplitType? = null,
        lastWeightsKg: Map<String, Double> = emptyMap(),
        programName: String? = null,
        biometrics: UserBiometrics = UserBiometrics(),
        onlyFavorites: Boolean = false,
        dayMuscleFocus: Map<Int, Set<MuscleCategory>> = inventory.dayMuscleFocus
    ): WorkoutProgram {
        val activeIndices = resolveActiveDayIndices(daysPerWeek, inventory)
        val effectiveDays = activeIndices.size.coerceIn(1, 7)
        val splitDays = effectiveDays.coerceIn(2, 6)
        val hasCustomDayFocus = dayMuscleFocus.values.any { it.isNotEmpty() }
        val split = preferredSplit?.takeIf { it != WorkoutSplitType.CUSTOM }
            ?: if (hasCustomDayFocus) WorkoutSplitType.CUSTOM else resolveSplit(splitDays, inventory.environment)
        val templates = templatesForSplit(split, splitDays, goal, biometrics)
        val fullBodyTemplates = templatesForSplit(WorkoutSplitType.FULL_BODY, splitDays, goal, biometrics)

        val exerciseCountPerDay = when {
            sessionMinutes <= 30 -> 4
            sessionMinutes <= 45 -> 5
            else -> 6
        }

        // Build baseline Week 1 days across 0..6 (Mon..Sun)
        val baseDays = (0..6).map { dayIdx ->
            val slotPos = activeIndices.indexOf(dayIdx)
            val (dayEnv, dayGear) = inventory.equipmentForDay(dayIdx)
            if (slotPos < 0) {
                PlannedWorkoutDay(
                    dayIndex = dayIdx,
                    titleTr = "Dinlenme & Toparlanma",
                    titleEn = "Rest & Recovery",
                    isRestDay = true,
                    environment = dayEnv,
                    exercises = emptyList()
                )
            } else {
                val customMuscles = dayMuscleFocus[dayIdx]?.takeIf { it.isNotEmpty() }
                val (dayTitleTr, dayTitleEn, muscleSlots) = if (customMuscles != null) {
                    if (MuscleCategory.FULL_BODY in customMuscles) {
                        val fbTemplate = fullBodyTemplates[slotPos % fullBodyTemplates.size]
                        Triple("Tüm Vücut", "Full Body", fbTemplate.muscleSlots)
                    } else {
                        val ordered = MuscleCategory.entries.filter { it in customMuscles }
                        val (tTr, tEn) = buildDayTitleForMuscles(ordered)
                        val slots = List(exerciseCountPerDay) { idx -> ordered[idx % ordered.size] }
                        Triple(tTr, tEn, slots)
                    }
                } else {
                    val template = templates[slotPos % templates.size]
                    Triple(template.titleTr, template.titleEn, template.muscleSlots)
                }

                val picked = pickExercisesForDay(
                    muscleSlots = muscleSlots,
                    targetCount = exerciseCountPerDay,
                    goal = goal,
                    environment = dayEnv,
                    availableEquipment = dayGear,
                    biometrics = biometrics,
                    favoriteEquipment = inventory.favoriteEquipment,
                    onlyFavorites = onlyFavorites
                )
                val plannedExercises = picked.map { def ->
                    buildInitialPlannedExercise(
                        def = def,
                        goal = goal,
                        level = level,
                        dayEnv = dayEnv,
                        inventory = inventory,
                        lastWeightsKg = lastWeightsKg,
                        biometrics = biometrics
                    )
                }
                PlannedWorkoutDay(
                    dayIndex = dayIdx,
                    titleTr = dayTitleTr,
                    titleEn = dayTitleEn,
                    isRestDay = false,
                    environment = dayEnv,
                    exercises = plannedExercises
                )
            }
        }

        val weekCount = duration.weekCount
        val weeks = (1..weekCount).map { weekNum ->
            val (focusTr, focusEn) = weekFocusLabels(weekNum, weekCount)
            val weekDays = if (weekNum == 1) {
                baseDays
            } else {
                baseDays.map { day ->
                    if (day.isRestDay) {
                        day
                    } else {
                        val (_, dayGear) = inventory.equipmentForDay(day.dayIndex)
                        day.copy(
                            exercises = day.exercises.map { ex ->
                                applyProgressiveOverload(
                                    planned = ex,
                                    weekNumber = weekNum,
                                    goal = goal,
                                    dayEnv = day.environment,
                                    dayGear = dayGear,
                                    inventory = inventory
                                )
                            }
                        )
                    }
                }
            }
            WorkoutProgramWeek(
                weekNumber = weekNum,
                focusLabelTr = focusTr,
                focusLabelEn = focusEn,
                days = weekDays
            )
        }

        val now = currentTimeMillis()
        val resolvedName = programName?.takeIf { it.isNotBlank() } ?: defaultProgramName(
            duration = duration,
            split = split,
            environment = inventory.environment
        )

        return WorkoutProgram(
            id = Uuid.random().toString(),
            userId = userId,
            name = resolvedName,
            duration = duration,
            creationMode = ProgramCreationMode.AI_SMART,
            splitType = split,
            goal = goal,
            level = level,
            daysPerWeek = effectiveDays,
            sessionMinutes = sessionMinutes,
            inventory = inventory,
            weeks = weeks,
            exerciseLastWeightsKg = lastWeightsKg,
            activeWeekNumber = 1,
            createdAt = now,
            updatedAt = now
        )
    }

    fun createBlankManualProgram(
        userId: Int,
        duration: WorkoutProgramDuration,
        daysPerWeek: Int,
        sessionMinutes: Int,
        inventory: EquipmentInventory,
        goal: FitnessGoal,
        level: WorkoutExperienceLevel,
        lastWeightsKg: Map<String, Double> = emptyMap(),
        programName: String? = null,
        dayMuscleFocus: Map<Int, Set<MuscleCategory>> = inventory.dayMuscleFocus
    ): WorkoutProgram {
        val activeIndices = resolveActiveDayIndices(daysPerWeek, inventory).toSet()
        val effectiveDays = activeIndices.size.coerceIn(1, 7)
        val baseDays = (0..6).map { dayIdx ->
            val (dayEnv, _) = inventory.equipmentForDay(dayIdx)
            val isActive = dayIdx in activeIndices
            val customMuscles = dayMuscleFocus[dayIdx]?.takeIf { it.isNotEmpty() }
            val (titleTr, titleEn) = when {
                !isActive -> "Dinlenme Günü" to "Rest Day"
                customMuscles != null -> {
                    val ordered = MuscleCategory.entries.filter { it in customMuscles }
                    buildDayTitleForMuscles(ordered)
                }
                else -> "Tüm Vücut Antrenmanı" to "Full Body Workout"
            }
            PlannedWorkoutDay(
                dayIndex = dayIdx,
                titleTr = titleTr,
                titleEn = titleEn,
                isRestDay = !isActive,
                environment = dayEnv,
                exercises = emptyList()
            )
        }
        val weeks = (1..duration.weekCount).map { weekNum ->
            val (focusTr, focusEn) = weekFocusLabels(weekNum, duration.weekCount)
            WorkoutProgramWeek(
                weekNumber = weekNum,
                focusLabelTr = focusTr,
                focusLabelEn = focusEn,
                days = baseDays.map { it.copy() }
            )
        }
        val now = currentTimeMillis()
        return WorkoutProgram(
            id = Uuid.random().toString(),
            userId = userId,
            name = programName?.takeIf { it.isNotBlank() }
                ?: trEn("Özel Antrenman Programım", "My Custom Workout Plan"),
            duration = duration,
            creationMode = ProgramCreationMode.MANUAL,
            splitType = WorkoutSplitType.CUSTOM,
            goal = goal,
            level = level,
            daysPerWeek = effectiveDays,
            sessionMinutes = sessionMinutes,
            inventory = inventory,
            weeks = weeks,
            exerciseLastWeightsKg = lastWeightsKg,
            activeWeekNumber = 1,
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Instantiates a curated [ReadyWorkoutTemplate] into a personalized [WorkoutProgram],
     * scaling starting weights from [biometrics], [lastWeightsKg], and user home dumbbell sets,
     * and applying progressive overload automatically if [duration] is [WorkoutProgramDuration.MONTHLY].
     */
    fun buildFromReadyTemplate(
        userId: Int,
        template: ReadyWorkoutTemplate,
        duration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY,
        userInventory: EquipmentInventory = EquipmentInventory(),
        lastWeightsKg: Map<String, Double> = emptyMap(),
        biometrics: UserBiometrics = UserBiometrics(),
        language: AppLanguage = LocalizationManager.currentLanguage,
        asSavedTemplate: Boolean = false
    ): WorkoutProgram {
        val trainingDaysByIdx = template.trainingDays.associateBy { it.dayIndex }
        val restDayIndices = (0..6).filter { it !in trainingDaysByIdx }.toSet()
        val dayEnvironments = (0..6).associateWith { idx ->
            trainingDaysByIdx[idx]?.environment ?: template.environment.let {
                if (it == TrainingEnvironment.HYBRID) TrainingEnvironment.HOME else it
            }
        }
        val dayMuscleFocus = trainingDaysByIdx.mapValues { (_, day) -> day.focusMuscles.toSet() }

        val resolvedInventory = userInventory.copy(
            environment = template.environment,
            homeEquipment = if (template.environment == TrainingEnvironment.HOME || template.environment == TrainingEnvironment.HYBRID) {
                template.homeEquipmentPreset
            } else {
                userInventory.homeEquipment
            },
            gymEquipment = if (template.environment == TrainingEnvironment.GYM || template.environment == TrainingEnvironment.HYBRID) {
                template.equipmentPreset
            } else {
                userInventory.gymEquipment
            },
            dayEnvironments = dayEnvironments,
            restDayIndices = restDayIndices,
            dayMuscleFocus = dayMuscleFocus
        )

        val baseDays = (0..6).map { dayIdx ->
            val dayTemplate = trainingDaysByIdx[dayIdx]
            if (dayTemplate == null) {
                PlannedWorkoutDay(
                    dayIndex = dayIdx,
                    titleTr = "Dinlenme & Toparlanma",
                    titleEn = "Rest & Recovery",
                    isRestDay = true,
                    environment = dayEnvironments[dayIdx] ?: TrainingEnvironment.HOME,
                    exercises = emptyList()
                )
            } else {
                val plannedExercises = dayTemplate.exercises.mapNotNull { spec ->
                    val def = ExerciseCatalog.byId(spec.exerciseId) ?: return@mapNotNull null
                    val initial = buildInitialPlannedExercise(
                        def = def,
                        goal = template.goal,
                        level = template.level,
                        dayEnv = dayTemplate.environment,
                        inventory = resolvedInventory,
                        lastWeightsKg = lastWeightsKg,
                        biometrics = biometrics
                    )
                    initial.copy(
                        sets = spec.sets ?: initial.sets,
                        reps = spec.reps ?: initial.reps,
                        restSeconds = spec.restSeconds ?: initial.restSeconds
                    )
                }
                PlannedWorkoutDay(
                    dayIndex = dayIdx,
                    titleTr = dayTemplate.titleTr,
                    titleEn = dayTemplate.titleEn,
                    isRestDay = false,
                    environment = dayTemplate.environment,
                    exercises = plannedExercises
                )
            }
        }

        val weekCount = duration.weekCount
        val weeks = (1..weekCount).map { weekNum ->
            val (focusTr, focusEn) = weekFocusLabels(weekNum, weekCount)
            val weekDays = if (weekNum == 1) {
                baseDays
            } else {
                baseDays.map { day ->
                    if (day.isRestDay) {
                        day
                    } else {
                        val (_, dayGear) = resolvedInventory.equipmentForDay(day.dayIndex)
                        day.copy(
                            exercises = day.exercises.map { ex ->
                                applyProgressiveOverload(
                                    planned = ex,
                                    weekNumber = weekNum,
                                    goal = template.goal,
                                    dayEnv = day.environment,
                                    dayGear = dayGear,
                                    inventory = resolvedInventory
                                )
                            }
                        )
                    }
                }
            }
            WorkoutProgramWeek(
                weekNumber = weekNum,
                focusLabelTr = focusTr,
                focusLabelEn = focusEn,
                days = weekDays
            )
        }

        val now = currentTimeMillis()
        return WorkoutProgram(
            id = Uuid.random().toString(),
            userId = userId,
            name = template.localizedTitle(language),
            duration = duration,
            creationMode = ProgramCreationMode.AI_SMART,
            splitType = template.splitType,
            goal = template.goal,
            level = template.level,
            daysPerWeek = template.daysPerWeek,
            sessionMinutes = template.sessionMinutes,
            inventory = resolvedInventory,
            weeks = weeks,
            exerciseLastWeightsKg = lastWeightsKg,
            activeWeekNumber = 1,
            isSavedTemplate = asSavedTemplate,
            createdAt = now,
            updatedAt = now
        )
    }

    /**
     * Regenerates a single day's exercises for an optional user-selected set of target muscle groups
     * (e.g., Legs-only on Thursday, Chest & Triceps on Tuesday) while respecting that day's environment,
     * equipment inventory, goal, level, session duration, and progressive overload for [weekNumber].
     */
    fun regenerateDayForFocus(
        program: WorkoutProgram,
        weekNumber: Int,
        dayIndex: Int,
        selectedMuscles: Set<MuscleCategory>,
        biometrics: UserBiometrics = UserBiometrics(),
        onlyFavorites: Boolean = false
    ): PlannedWorkoutDay {
        val existingDay = program.dayFor(weekNumber, dayIndex)
        val (dayEnv, dayGear) = program.inventory.equipmentForDay(dayIndex)
        val exerciseCount = when {
            program.sessionMinutes <= 30 -> 4
            program.sessionMinutes <= 45 -> 5
            else -> 6
        }

        val orderedMuscles = MuscleCategory.entries.filter { it in selectedMuscles }
        val effectiveMuscles = if (orderedMuscles.isNotEmpty()) {
            orderedMuscles
        } else {
            // Auto balanced mix if none explicitly selected
            listOf(
                MuscleCategory.CHEST,
                MuscleCategory.BACK,
                MuscleCategory.LEGS,
                MuscleCategory.SHOULDERS,
                MuscleCategory.CORE
            )
        }

        // Cycle slots across chosen muscles so 1 muscle fills the whole day, 2 muscles alternate evenly, etc.
        val muscleSlots = List(exerciseCount) { idx -> effectiveMuscles[idx % effectiveMuscles.size] }

        val picked = pickExercisesForDay(
            muscleSlots = muscleSlots,
            targetCount = exerciseCount,
            goal = program.goal,
            environment = dayEnv,
            availableEquipment = dayGear,
            biometrics = biometrics,
            favoriteEquipment = program.inventory.favoriteEquipment,
            onlyFavorites = onlyFavorites
        )

        val basePlanned = picked.map { def ->
            buildInitialPlannedExercise(
                def = def,
                goal = program.goal,
                level = program.level,
                dayEnv = dayEnv,
                inventory = program.inventory,
                lastWeightsKg = program.exerciseLastWeightsKg,
                biometrics = biometrics
            )
        }

        val finalExercises = if (weekNumber > 1) {
            basePlanned.map { ex ->
                applyProgressiveOverload(
                    planned = ex,
                    weekNumber = weekNumber,
                    goal = program.goal,
                    dayEnv = dayEnv,
                    dayGear = dayGear,
                    inventory = program.inventory
                )
            }
        } else {
            basePlanned
        }

        val (titleTr, titleEn) = buildDayTitleForMuscles(orderedMuscles)

        return PlannedWorkoutDay(
            dayIndex = dayIndex,
            titleTr = titleTr,
            titleEn = titleEn,
            isRestDay = false,
            environment = dayEnv,
            exercises = finalExercises,
            loggedDatesIso = existingDay?.loggedDatesIso ?: emptySet()
        )
    }

    fun buildWorkoutLogForDay(
        userId: Int,
        dateIso: String,
        userWeightKg: Double,
        day: PlannedWorkoutDay,
        programName: String,
        weekNumber: Int,
        language: AppLanguage = LocalizationManager.currentLanguage,
        biometrics: UserBiometrics? = null
    ): WorkoutLog {
        val now = currentTimeMillis()
        val durationMin = day.estimatedDurationMinutes().coerceAtLeast(2)
        val calories = day.estimatedCalories(userWeightKg, biometrics = biometrics)
        val previewItems = day.exercises.take(4).mapNotNull { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId) ?: return@mapNotNull null
            val weightText = ex.formattedWeight(language)?.let { " ($it)" } ?: ""
            val repUnit = when {
                def.id in setOf("plank", "side_plank", "wall_sit") -> trEn("sn", "s", language)
                def.id in setOf("incline_treadmill_walk", "elliptical_trainer", "rowing_machine", "stationary_bike", "jump_rope") ->
                    trEn("dk", "m", language)
                else -> ""
            }
            "${def.localizedName(language)} ${ex.sets}×${ex.reps}$repUnit$weightText"
        }
        val extraCount = (day.exercises.size - previewItems.size).coerceAtLeast(0)
        val extraSuffix = if (extraCount > 0) " +$extraCount" else ""
        val dayTitle = day.localizedTitle(language)
        val rawSummary = if (previewItems.isNotEmpty()) {
            "$dayTitle: ${previewItems.joinToString(", ")}$extraSuffix"
        } else {
            dayTitle
        }
        val analysisTag = trEnFmt("{0} • Hafta {1} • {2} hareket", "{0} • Week {1} • {2} exercises", programName, weekNumber, day.exercises.size, lang = language)
        return WorkoutLog(
            id = Uuid.random().toString(),
            userId = userId,
            date = dateIso,
            rawText = rawSummary,
            caloriesBurned = calories,
            durationMinutes = durationMin,
            aiAnalysis = analysisTag,
            createdAt = now,
            updatedAt = now,
            syncStatus = SyncStatus.PENDING
        )
    }

    fun buildWorkoutLogForExercises(
        userId: Int,
        dateIso: String,
        userWeightKg: Double,
        day: PlannedWorkoutDay,
        selectedExercises: List<PlannedExercise>,
        programName: String,
        weekNumber: Int,
        language: AppLanguage = LocalizationManager.currentLanguage,
        biometrics: UserBiometrics? = null
    ): WorkoutLog {
        val subsetDay = day.copy(
            isRestDay = false,
            exercises = selectedExercises
        )
        return buildWorkoutLogForDay(
            userId = userId,
            dateIso = dateIso,
            userWeightKg = userWeightKg,
            day = subsetDay,
            programName = programName,
            weekNumber = weekNumber,
            language = language,
            biometrics = biometrics
        )
    }

    private fun templatesForSplit(
        split: WorkoutSplitType,
        daysPerWeek: Int,
        goal: FitnessGoal,
        biometrics: UserBiometrics = UserBiometrics()
    ): List<DayFocusTemplate> {
        val includeCardio = goal == FitnessGoal.LOSE_WEIGHT ||
            goal == FitnessGoal.BODY_RECOMP ||
            biometrics.isHighBodyFat
        return when (split) {
            WorkoutSplitType.FULL_BODY, WorkoutSplitType.HOME_SCULPT -> {
                val base = listOf(
                    DayFocusTemplate(
                        titleTr = "Tüm Vücut • İtiş & Bacak",
                        titleEn = "Full Body • Push & Legs",
                        muscleSlots = listOf(
                            MuscleCategory.CHEST,
                            MuscleCategory.LEGS,
                            MuscleCategory.BACK,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.CORE,
                            if (includeCardio) MuscleCategory.CARDIO else MuscleCategory.TRICEPS
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Tüm Vücut • Çekiş & Kalça",
                        titleEn = "Full Body • Pull & Glutes",
                        muscleSlots = listOf(
                            MuscleCategory.BACK,
                            MuscleCategory.GLUTES,
                            MuscleCategory.CHEST,
                            MuscleCategory.BICEPS,
                            MuscleCategory.CORE,
                            if (includeCardio) MuscleCategory.FULL_BODY else MuscleCategory.LEGS
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Tüm Vücut • Güç & Kondisyon",
                        titleEn = "Full Body • Strength & Conditioning",
                        muscleSlots = listOf(
                            MuscleCategory.LEGS,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.BACK,
                            MuscleCategory.CHEST,
                            MuscleCategory.TRICEPS,
                            MuscleCategory.CORE
                        )
                    )
                )
                base.take(daysPerWeek.coerceAtLeast(2))
            }

            WorkoutSplitType.UPPER_LOWER -> listOf(
                DayFocusTemplate(
                    titleTr = "Üst Vücut • Güç",
                    titleEn = "Upper Body • Strength",
                    muscleSlots = listOf(
                        MuscleCategory.CHEST,
                        MuscleCategory.BACK,
                        MuscleCategory.SHOULDERS,
                        MuscleCategory.BICEPS,
                        MuscleCategory.TRICEPS,
                        MuscleCategory.CORE
                    )
                ),
                DayFocusTemplate(
                    titleTr = "Alt Vücut & Core",
                    titleEn = "Lower Body & Core",
                    muscleSlots = listOf(
                        MuscleCategory.LEGS,
                        MuscleCategory.GLUTES,
                        MuscleCategory.LEGS,
                        MuscleCategory.CORE,
                        if (includeCardio) MuscleCategory.CARDIO else MuscleCategory.GLUTES,
                        MuscleCategory.CORE
                    )
                ),
                DayFocusTemplate(
                    titleTr = "Üst Vücut • Hipertrofi",
                    titleEn = "Upper Body • Hypertrophy",
                    muscleSlots = listOf(
                        MuscleCategory.BACK,
                        MuscleCategory.CHEST,
                        MuscleCategory.SHOULDERS,
                        MuscleCategory.TRICEPS,
                        MuscleCategory.BICEPS,
                        MuscleCategory.CORE
                    )
                ),
                DayFocusTemplate(
                    titleTr = "Alt Vücut • Kalça & Kondisyon",
                    titleEn = "Lower Body • Glutes & Conditioning",
                    muscleSlots = listOf(
                        MuscleCategory.GLUTES,
                        MuscleCategory.LEGS,
                        MuscleCategory.LEGS,
                        MuscleCategory.CORE,
                        MuscleCategory.FULL_BODY,
                        MuscleCategory.CARDIO
                    )
                )
            )

            WorkoutSplitType.PUSH_PULL_LEGS, WorkoutSplitType.CUSTOM -> {
                val basePpl = listOf(
                    DayFocusTemplate(
                        titleTr = "İtiş (Göğüs • Omuz • Triceps)",
                        titleEn = "Push (Chest • Shoulders • Triceps)",
                        muscleSlots = listOf(
                            MuscleCategory.CHEST,
                            MuscleCategory.CHEST,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.TRICEPS,
                            MuscleCategory.CORE
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Çekiş (Sırt • Arka Omuz • Biceps)",
                        titleEn = "Pull (Back • Rear Delts • Biceps)",
                        muscleSlots = listOf(
                            MuscleCategory.BACK,
                            MuscleCategory.BACK,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.BICEPS,
                            MuscleCategory.BICEPS,
                            MuscleCategory.CORE
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Bacak & Kalça & Core",
                        titleEn = "Legs • Glutes & Core",
                        muscleSlots = listOf(
                            MuscleCategory.LEGS,
                            MuscleCategory.GLUTES,
                            MuscleCategory.LEGS,
                            MuscleCategory.GLUTES,
                            MuscleCategory.CORE,
                            if (includeCardio) MuscleCategory.CARDIO else MuscleCategory.CORE
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Üst Vücut & Kol Odaklı",
                        titleEn = "Upper Body & Arms",
                        muscleSlots = listOf(
                            MuscleCategory.CHEST,
                            MuscleCategory.BACK,
                            MuscleCategory.SHOULDERS,
                            MuscleCategory.BICEPS,
                            MuscleCategory.TRICEPS,
                            MuscleCategory.CORE
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Alt Vücut & Atletik Kondisyon",
                        titleEn = "Lower Body & Conditioning",
                        muscleSlots = listOf(
                            MuscleCategory.LEGS,
                            MuscleCategory.GLUTES,
                            MuscleCategory.FULL_BODY,
                            MuscleCategory.CORE,
                            MuscleCategory.CARDIO,
                            MuscleCategory.CORE
                        )
                    ),
                    DayFocusTemplate(
                        titleTr = "Bacak & Kalça Hacim",
                        titleEn = "Legs & Glutes Volume",
                        muscleSlots = listOf(
                            MuscleCategory.GLUTES,
                            MuscleCategory.LEGS,
                            MuscleCategory.LEGS,
                            MuscleCategory.CORE,
                            MuscleCategory.CARDIO,
                            MuscleCategory.CORE
                        )
                    )
                )
                basePpl.take(daysPerWeek.coerceAtLeast(3))
            }
        }
    }

    private fun pickExercisesForDay(
        muscleSlots: List<MuscleCategory>,
        targetCount: Int,
        goal: FitnessGoal,
        environment: TrainingEnvironment,
        availableEquipment: Set<WorkoutEquipment>,
        biometrics: UserBiometrics = UserBiometrics(),
        favoriteEquipment: Set<WorkoutEquipment> = emptySet(),
        onlyFavorites: Boolean = false
    ): List<ExerciseDefinition> {
        val chosen = mutableListOf<ExerciseDefinition>()
        val usedIds = mutableSetOf<String>()
        val highImpactIds = setOf("burpees", "jumping_jacks", "jump_rope", "mountain_climbers")
        val lowImpactCardioIds = setOf("elliptical_trainer", "rowing_machine", "incline_treadmill_walk", "stationary_bike")
        val restrictToFavorites = onlyFavorites && favoriteEquipment.isNotEmpty()

        fun matchesFavorites(def: ExerciseDefinition): Boolean =
            def.requiredEquipment.any { it in favoriteEquipment }

        fun scoreExercise(def: ExerciseDefinition): Int {
            var score = 0
            // Prefer equipment-loaded movements when available over pure bodyweight
            if (WorkoutEquipment.BODYWEIGHT !in def.requiredEquipment) score += 20
            if (environment == TrainingEnvironment.GYM && def.supportedEnvironments.contains(TrainingEnvironment.GYM)) score += 10
            if (favoriteEquipment.isNotEmpty() && matchesFavorites(def)) score += 6
            if (goal == FitnessGoal.LOSE_WEIGHT && def.metValue >= 5.5) score += 8
            if (goal == FitnessGoal.BODY_RECOMP && def.metValue >= 5.5) score += 5
            if ((goal == FitnessGoal.BUILD_MUSCLE || goal == FitnessGoal.BODY_RECOMP) && def.weightMode != ExerciseWeightMode.BODYWEIGHT) score += 6
            // Biometric personalization: joint protection (age 45+ or elevated body fat/BMI)
            if (biometrics.needsJointProtection) {
                if (def.id in highImpactIds) score -= 25
                if (def.id in lowImpactCardioIds) score += 12
            }
            // Biometric personalization: body composition bias
            if (biometrics.isLowMuscleRatio && def.weightMode != ExerciseWeightMode.BODYWEIGHT && def.weightMode != ExerciseWeightMode.DURATION_ONLY) {
                score += 8
            }
            if (biometrics.isHighBodyFat && def.metValue >= 5.5) {
                score += 5
            }
            // Prefer compound movements (have secondary muscles) first
            score += def.secondaryMuscles.size * 3
            return score
        }

        fun compatiblePool(muscleFilter: MuscleCategory? = null): List<ExerciseDefinition> {
            val base = ExerciseCatalog.compatibleWith(
                availableEquipment = availableEquipment,
                environment = environment,
                muscleFilter = muscleFilter
            )
            return if (restrictToFavorites) {
                base.filter(::matchesFavorites)
            } else {
                base
            }
        }

        for (slotMuscle in muscleSlots) {
            if (chosen.size >= targetCount) break
            val slotPool = compatiblePool(muscleFilter = slotMuscle)
            val candidates = slotPool
                .filter { it.id !in usedIds && it.primaryMuscle == slotMuscle }
                .sortedByDescending { scoreExercise(it) }

            val picked = candidates.firstOrNull()
                ?: slotPool.firstOrNull { it.id !in usedIds }

            if (picked != null) {
                chosen.add(picked)
                usedIds.add(picked.id)
            }
        }

        // Fallback fill if targetCount wasn't reached: prefer exercises matching requested muscles first
        if (chosen.size < targetCount) {
            val targetSet = muscleSlots.toSet()
            val muscleMatchedFallback = compatiblePool(muscleFilter = null)
                .filter { it.id !in usedIds && (it.primaryMuscle in targetSet || it.secondaryMuscles.any { s -> s in targetSet }) }
                .sortedByDescending { scoreExercise(it) }
            for (item in muscleMatchedFallback) {
                if (chosen.size >= targetCount) break
                chosen.add(item)
                usedIds.add(item.id)
            }
        }
        if (chosen.size < targetCount) {
            val fallbackPool = compatiblePool(muscleFilter = null)
                .filter { it.id !in usedIds }
                .sortedByDescending { scoreExercise(it) }
            for (item in fallbackPool) {
                if (chosen.size >= targetCount) break
                chosen.add(item)
                usedIds.add(item.id)
            }
        }

        // Safety net: if strict favorites yielded 0 exercises for this environment, fall back to available gear
        if (chosen.isEmpty() && restrictToFavorites) {
            val safetyPool = ExerciseCatalog.compatibleWith(
                availableEquipment = availableEquipment,
                environment = environment
            ).sortedByDescending { scoreExercise(it) }
            for (item in safetyPool) {
                if (chosen.size >= targetCount) break
                chosen.add(item)
                usedIds.add(item.id)
            }
        }
        return chosen
    }

    private fun buildInitialPlannedExercise(
        def: ExerciseDefinition,
        goal: FitnessGoal,
        level: WorkoutExperienceLevel,
        dayEnv: TrainingEnvironment,
        inventory: EquipmentInventory,
        lastWeightsKg: Map<String, Double>,
        biometrics: UserBiometrics = UserBiometrics()
    ): PlannedExercise {
        val sets = (def.defaultSets + level.setsBonus).coerceIn(1, 5)
        val reps = when {
            def.weightMode == ExerciseWeightMode.DURATION_ONLY -> def.defaultReps
            goal == FitnessGoal.LOSE_WEIGHT -> (def.defaultReps + 2).coerceAtMost(20)
            goal == FitnessGoal.BUILD_MUSCLE -> def.defaultReps
            else -> def.defaultReps
        }
        val bodyWeightScale = (biometrics.safeWeightKg / 75.0).coerceIn(0.65, 1.35)
        val genderScale = if (biometrics.isFemale) 0.72 else 1.0
        val ageScale = when {
            biometrics.safeAge >= 55 -> 0.85
            biometrics.safeAge >= 45 -> 0.92
            else -> 1.0
        }
        val biometricWeightFactor = (bodyWeightScale * genderScale * ageScale).coerceIn(0.45, 1.35)

        val equipmentSavedWeight = def.requiredEquipment
            .firstOrNull { it.supportsWeightKg }
            ?.let { inventory.equipmentWeightsKg[it.id] }
        val rawWeight = lastWeightsKg[def.id]
            ?: equipmentSavedWeight
            ?: def.defaultStartingWeightKg?.let { base ->
                val scaled = base * level.weightMultiplier * biometricWeightFactor
                val step = stepFor(def)
                roundToStep(scaled, step).coerceAtLeast(step)
            }

        val finalWeight = if (rawWeight != null && dayEnv == TrainingEnvironment.HOME &&
            (def.weightMode == ExerciseWeightMode.DUMBBELL_EACH || WorkoutEquipment.KETTLEBELL in def.requiredEquipment)
        ) {
            inventory.snapHomeWeight(rawWeight, def.requiredEquipment)
        } else {
            rawWeight
        }

        val baseRest = if (goal == FitnessGoal.LOSE_WEIGHT) {
            (def.defaultRestSeconds - 15).coerceAtLeast(30)
        } else {
            def.defaultRestSeconds
        }
        val rest = if (biometrics.safeAge >= 45 && def.weightMode != ExerciseWeightMode.DURATION_ONLY) {
            (baseRest + 10).coerceAtMost(120)
        } else {
            baseRest
        }

        return PlannedExercise(
            id = Uuid.random().toString(),
            exerciseId = def.id,
            sets = sets,
            reps = reps,
            weightKg = finalWeight,
            restSeconds = rest
        )
    }

    private fun applyProgressiveOverload(
        planned: PlannedExercise,
        weekNumber: Int,
        goal: FitnessGoal,
        dayEnv: TrainingEnvironment,
        dayGear: Set<WorkoutEquipment>,
        inventory: EquipmentInventory
    ): PlannedExercise {
        val def = ExerciseCatalog.byId(planned.exerciseId) ?: return planned
        if (def.weightMode == ExerciseWeightMode.DURATION_ONLY) {
            val delta = when (weekNumber) {
                2 -> if (def.id == "plank") 5 else 2
                3 -> if (def.id == "plank") 10 else 5
                else -> if (def.id == "plank") 15 else 5
            }
            return planned.copy(id = Uuid.random().toString(), reps = planned.reps + delta)
        }

        val step = stepFor(def)
        val currentWeight = planned.weightKg

        if (weekNumber == 2) {
            // Volume bump (+1..2 reps)
            val repAdd = if (goal == FitnessGoal.BUILD_MUSCLE || goal == FitnessGoal.BODY_RECOMP) 1 else 2
            return planned.copy(
                id = Uuid.random().toString(),
                reps = (planned.reps + repAdd).coerceAtMost(25)
            )
        }

        if (weekNumber >= 3 && currentWeight != null) {
            if (dayEnv == TrainingEnvironment.HOME &&
                (def.weightMode == ExerciseWeightMode.DUMBBELL_EACH || WorkoutEquipment.KETTLEBELL in def.requiredEquipment)
            ) {
                val pool = if (WorkoutEquipment.KETTLEBELL in def.requiredEquipment && WorkoutEquipment.DUMBBELL !in def.requiredEquipment) {
                    inventory.homeKettlebellWeightsKg
                } else {
                    inventory.homeDumbbellWeightsKg
                }.sorted()
                val nextHigher = pool.firstOrNull { it > currentWeight + 0.05 }
                return if (nextHigher != null && weekNumber == 3) {
                    planned.copy(id = Uuid.random().toString(), weightKg = nextHigher)
                } else if (nextHigher != null && weekNumber == 4) {
                    planned.copy(id = Uuid.random().toString(), weightKg = nextHigher, reps = planned.reps + 1)
                } else {
                    // Fixed home weights maxed out -> increase reps & set volume safely
                    planned.copy(
                        id = Uuid.random().toString(),
                        reps = (planned.reps + (weekNumber - 1) * 2).coerceAtMost(24),
                        sets = if (weekNumber == 4) (planned.sets + 1).coerceAtMost(5) else planned.sets
                    )
                }
            } else {
                // Gym machine / barbell progression
                val weightMultiplierSteps = if (weekNumber == 3) 1 else 2
                val progressedWeight = roundToStep(currentWeight + step * weightMultiplierSteps, step)
                return planned.copy(
                    id = Uuid.random().toString(),
                    weightKg = progressedWeight,
                    sets = if (weekNumber == 4 && (goal == FitnessGoal.BUILD_MUSCLE || goal == FitnessGoal.BODY_RECOMP)) (planned.sets + 1).coerceAtMost(5) else planned.sets
                )
            }
        }

        // Bodyweight / Band progression
        val repDelta = when (weekNumber) {
            3 -> 3
            4 -> 4
            else -> 2
        }
        return planned.copy(
            id = Uuid.random().toString(),
            reps = (planned.reps + repDelta).coerceAtMost(35),
            sets = if (weekNumber == 4) (planned.sets + 1).coerceAtMost(5) else planned.sets
        )
    }

    private fun stepFor(def: ExerciseDefinition): Double {
        val gearStep = def.requiredEquipment
            .filter { it.supportsWeightKg && it.defaultWeightStepKg > 0.0 }
            .maxOfOrNull { it.defaultWeightStepKg }
        return gearStep ?: 2.5
    }

    private fun roundToStep(value: Double, step: Double): Double {
        if (step <= 0.0) return (round(value * 10.0) / 10.0).coerceAtLeast(1.0)
        val rounded = round(value / step) * step
        return (round(rounded * 10.0) / 10.0).coerceAtLeast(step)
    }

    private fun weekFocusLabels(weekNumber: Int, totalWeeks: Int): Pair<String, String> {
        if (totalWeeks <= 1) {
            return "Haftalık Program" to "Weekly Program"
        }
        return when (weekNumber) {
            1 -> "Hafta 1 • Adaptasyon & Form" to "Week 1 • Adaptation & Form"
            2 -> "Hafta 2 • Hacim Artışı" to "Week 2 • Volume Build"
            3 -> "Hafta 3 • Güç & Ağırlık Artışı" to "Week 3 • Progressive Overload"
            else -> "Hafta 4 • Zirve & Konsolidasyon" to "Week 4 • Peak & Consolidation"
        }
    }

    private fun defaultProgramName(
        duration: WorkoutProgramDuration,
        split: WorkoutSplitType,
        environment: TrainingEnvironment
    ): String {
        val envTagTr = when (environment) {
            TrainingEnvironment.GYM -> "Salon"
            TrainingEnvironment.HOME -> "Ev"
            TrainingEnvironment.HYBRID -> "Hibrit"
        }
        val envTagEn = when (environment) {
            TrainingEnvironment.GYM -> "Gym"
            TrainingEnvironment.HOME -> "Home"
            TrainingEnvironment.HYBRID -> "Hybrid"
        }
        val durTr = if (duration == WorkoutProgramDuration.MONTHLY) "4 Haftalık" else "Haftalık"
        val durEn = if (duration == WorkoutProgramDuration.MONTHLY) "4-Week" else "Weekly"
        return trEn(
            "$durTr $envTagTr • ${split.labelTr}",
            "$durEn $envTagEn • ${split.labelEn}"
        )
    }
}
