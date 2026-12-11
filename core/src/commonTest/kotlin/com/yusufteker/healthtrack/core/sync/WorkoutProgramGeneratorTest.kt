package com.yusufteker.healthtrack.core.sync

import com.russhwolf.settings.MapSettings
import com.yusufteker.healthtrack.core.database.HealthDatabase
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.model.BreathingPattern
import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
import com.yusufteker.healthtrack.core.model.ReadyProgramCategory
import com.yusufteker.healthtrack.core.model.ReadyWorkoutCatalog
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutProgramGeneratorTest {

    @Test
    fun all27EquipmentAnd92ExercisesHaveCategoriesBreathingAndPaths() {
        assertEquals(27, WorkoutEquipment.entries.size)
        WorkoutEquipment.entries.forEach { eq ->
            assertTrue(eq.targetMuscles.isNotEmpty(), "Equipment ${eq.id} must have targetMuscles")
            assertTrue(eq.imagePath.startsWith("equipment/eq_"), "Equipment ${eq.id} invalid path: ${eq.imagePath}")
            assertTrue(eq.imagePath.endsWith(".webp"))
            if (eq != WorkoutEquipment.EXERCISE_MAT) {
                assertTrue(
                    ExerciseCatalog.all.any { eq in it.requiredEquipment },
                    "Equipment ${eq.id} has no matching exercise in ExerciseCatalog"
                )
            }
        }

        assertEquals(92, ExerciseCatalog.all.size)
        ExerciseCatalog.all.forEach { ex ->
            assertTrue(ex.allMuscles.isNotEmpty(), "Exercise ${ex.id} must have muscles")
            assertTrue(ex.spritePath == "exercises/ex_${ex.id}.webp", "Exercise ${ex.id} spritePath mismatch")
            assertTrue(ex.startPoseLabelTr.isNotBlank() && ex.midPoseLabelTr.isNotBlank() && ex.peakPoseLabelTr.isNotBlank())
            assertTrue(ex.startPoseLabelEn.isNotBlank() && ex.midPoseLabelEn.isNotBlank() && ex.peakPoseLabelEn.isNotBlank())
            assertTrue(ex.metValue > 2.0)
            assertTrue(
                ex.inhaleDurationMs in 1400..3500,
                "Exercise ${ex.id} inhaleDurationMs out of range: ${ex.inhaleDurationMs}"
            )
            assertTrue(
                ex.exhaleDurationMs in 1200..3500,
                "Exercise ${ex.id} exhaleDurationMs out of range: ${ex.exhaleDurationMs}"
            )
            assertEquals(ex.inhaleDurationMs + ex.exhaleDurationMs, ex.repCycleDurationMs)
        }

        MuscleCategory.entries.forEach { muscle ->
            assertTrue(
                ExerciseCatalog.byMuscle(muscle).isNotEmpty(),
                "No exercises found for muscle category $muscle"
            )
        }

        assertEquals(
            BreathingPattern.INHALE_TO_PEAK_EXHALE_RETURN,
            ExerciseCatalog.byId("barbell_back_squat")?.breathingPattern
        )
        assertEquals(
            BreathingPattern.EXHALE_TO_PEAK_INHALE_RETURN,
            ExerciseCatalog.byId("lat_pulldown")?.breathingPattern
        )
        assertEquals(
            BreathingPattern.STEADY_RHYTHMIC,
            ExerciseCatalog.byId("plank")?.breathingPattern
        )
    }

    @Test
    fun ibbGymPresetGeneratesRichGymPrograms() {
        val inventory = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 5,
            sessionMinutes = 60,
            inventory = inventory
        )
        val activeDays = program.weeks.first().days.filter { !it.isRestDay }
        assertEquals(5, activeDays.size)
        activeDays.forEach { day ->
            assertTrue(day.exercises.size >= 5, "Expected >=5 exercises per 60min gym session")
        }
    }

    @Test
    fun homeBodyweightOnlyProgramNeverSelectsGymOrDumbbellExercises() {
        val inventory = EquipmentInventory(
            environment = TrainingEnvironment.HOME,
            homeEquipment = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT),
            homeDumbbellWeightsKg = emptyList()
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.LOSE_WEIGHT,
            level = WorkoutExperienceLevel.BEGINNER,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 30,
            inventory = inventory
        )

        assertEquals(1, program.weeks.size)
        val activeDays = program.weeks.first().days.filter { !it.isRestDay }
        assertEquals(3, activeDays.size)

        activeDays.forEach { day ->
            assertEquals(TrainingEnvironment.HOME, day.environment)
            assertTrue(day.exercises.isNotEmpty(), "Home bodyweight day should never be empty")
            day.exercises.forEach { planned ->
                val def = ExerciseCatalog.byId(planned.exerciseId)!!
                assertTrue(
                    def.isCompatibleWith(setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT), TrainingEnvironment.HOME),
                    "Incompatible exercise ${def.id} picked for bodyweight-only home"
                )
            }
        }
    }

    @Test
    fun hybridEnvironmentRespectsPerDayEquipment() {
        val inventory = EquipmentInventory(
            environment = TrainingEnvironment.HYBRID,
            homeEquipment = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.DUMBBELL),
            gymEquipment = WorkoutEquipment.defaultGymEquipment,
            homeDumbbellWeightsKg = listOf(5.0, 10.0),
            dayEnvironments = mapOf(
                0 to TrainingEnvironment.GYM,
                2 to TrainingEnvironment.GYM,
                4 to TrainingEnvironment.HOME
            )
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = inventory
        )

        val friday = program.dayFor(1, 4)!!
        assertFalse(friday.isRestDay)
        assertEquals(TrainingEnvironment.HOME, friday.environment)
        friday.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)!!
            assertTrue(
                def.isCompatibleWith(inventory.homeEquipment, TrainingEnvironment.HOME),
                "Home day in hybrid plan selected non-home exercise: ${def.id}"
            )
            if (ex.weightKg != null) {
                assertTrue(
                    ex.weightKg in listOf(5.0, 10.0),
                    "Home dumbbell weight ${ex.weightKg} not snapped to user weights"
                )
            }
        }
    }

    @Test
    fun hybridCustomRestDaysAreRespectedExactly() {
        val inventory = EquipmentInventory(
            environment = TrainingEnvironment.HYBRID,
            homeEquipment = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.DUMBBELL),
            gymEquipment = WorkoutEquipment.fullGymEquipment,
            dayEnvironments = mapOf(
                1 to TrainingEnvironment.GYM,
                3 to TrainingEnvironment.HOME,
                5 to TrainingEnvironment.GYM
            ),
            restDayIndices = setOf(0, 2, 4, 6)
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = inventory
        )

        val week1 = program.weeks.first()
        assertEquals(listOf(1, 3, 5), week1.days.filterNot { it.isRestDay }.map { it.dayIndex })
        assertEquals(listOf(0, 2, 4, 6), week1.days.filter { it.isRestDay }.map { it.dayIndex })
        assertEquals(TrainingEnvironment.GYM, program.dayFor(1, 1)!!.environment)
        assertEquals(TrainingEnvironment.HOME, program.dayFor(1, 3)!!.environment)
        assertEquals(TrainingEnvironment.GYM, program.dayFor(1, 5)!!.environment)
    }

    @Test
    fun monthlyProgramAppliesProgressiveOverloadAcrossFourWeeks() {
        val inventory = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.defaultGymEquipment
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.MONTHLY,
            daysPerWeek = 4,
            sessionMinutes = 45,
            inventory = inventory
        )

        assertEquals(4, program.weeks.size)
        val week1Day0 = program.dayFor(1, 0)!!
        val week3Day0 = program.dayFor(3, 0)!!
        val weightedIndices = week1Day0.exercises.mapIndexedNotNull { index, ex ->
            if (ex.weightKg != null) index else null
        }
        assertTrue(weightedIndices.isNotEmpty(), "Gym day should have weighted exercises")
        val idx = weightedIndices.first()
        val w1 = week1Day0.exercises[idx].weightKg!!
        val w3 = week3Day0.exercises[idx].weightKg!!
        assertTrue(w3 > w1, "Expected week 3 weight ($w3) > week 1 weight ($w1)")
    }

    @Test
    fun buildWorkoutLogForDayProducesValidCaloriesAndDuration() {
        val inventory = EquipmentInventory(environment = TrainingEnvironment.GYM)
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 7,
            goal = FitnessGoal.MAINTAIN,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 4,
            sessionMinutes = 45,
            inventory = inventory
        )
        val monday = program.dayFor(1, 0)!!
        val log = WorkoutProgramGenerator.buildWorkoutLogForDay(
            userId = 7,
            dateIso = "2026-12-07",
            userWeightKg = 80.0,
            day = monday,
            programName = program.name,
            weekNumber = 1
        )
        assertEquals(7, log.userId)
        assertEquals("2026-12-07", log.date)
        assertTrue(log.durationMinutes >= 15)
        assertTrue(log.caloriesBurned >= 45)
        assertTrue(log.rawText.isNotBlank())
    }

    @Test
    fun homeEllipticalAndRowingMachineAreSupportedInHomeEnvironment() {
        val homeEllipticalExercises = ExerciseCatalog.compatibleWith(
            availableEquipment = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.ELLIPTICAL_ROWER),
            environment = TrainingEnvironment.HOME,
            muscleFilter = MuscleCategory.CARDIO
        )
        assertTrue(homeEllipticalExercises.any { it.id == "elliptical_trainer" })

        val homeRowingExercises = ExerciseCatalog.compatibleWith(
            availableEquipment = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.ROWING_MACHINE),
            environment = TrainingEnvironment.HOME,
            muscleFilter = MuscleCategory.FULL_BODY
        )
        assertTrue(homeRowingExercises.any { it.id == "rowing_machine" })

        val recompProgram = WorkoutProgramGenerator.generateSmartProgram(
            userId = 2,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = EquipmentInventory(
                environment = TrainingEnvironment.HOME,
                homeEquipment = setOf(
                    WorkoutEquipment.BODYWEIGHT,
                    WorkoutEquipment.DUMBBELL,
                    WorkoutEquipment.ROWING_MACHINE,
                    WorkoutEquipment.ELLIPTICAL_ROWER
                )
            )
        )
        assertEquals(FitnessGoal.BODY_RECOMP, recompProgram.goal)
        assertTrue(recompProgram.weeks.first().days.any { !it.isRestDay && it.exercises.isNotEmpty() })
    }

    @Test
    fun biometricPersonalizationAdjustsStartingWeightsAndCalorieBurn() {
        val gymInventory = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment
        )
        val lightFemale = UserBiometrics(weightKg = 56.0, heightCm = 164.0, age = 29, gender = "FEMALE", bodyFatPercent = 24.0)
        val heavyMale = UserBiometrics(weightKg = 96.0, heightCm = 184.0, age = 29, gender = "MALE", bodyFatPercent = 16.0)

        val femaleProgram = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = gymInventory,
            biometrics = lightFemale
        )
        val maleProgram = WorkoutProgramGenerator.generateSmartProgram(
            userId = 2,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = gymInventory,
            biometrics = heavyMale
        )

        val femaleAvgLoad = femaleProgram.weeks.first().days.flatMap { it.exercises }.mapNotNull { it.weightKg }.average()
        val maleAvgLoad = maleProgram.weeks.first().days.flatMap { it.exercises }.mapNotNull { it.weightKg }.average()
        assertTrue(maleAvgLoad > femaleAvgLoad, "96kg male avg load ($maleAvgLoad) should exceed 56kg female avg load ($femaleAvgLoad)")

        // Same day & body weight: heavier lifted weights and leaner body composition burn more calories
        val sampleDay = maleProgram.weeks.first().days.first { !it.isRestDay }
        val lighterDay = sampleDay.copy(
            exercises = sampleDay.exercises.map { ex -> ex.copy(weightKg = ex.weightKg?.times(0.5)) }
        )
        val leanBio = UserBiometrics(weightKg = 85.0, bodyFatPercent = 14.0, age = 30)
        val higherFatBio = UserBiometrics(weightKg = 85.0, bodyFatPercent = 32.0, age = 30)

        val heavyBurn = sampleDay.estimatedCalories(85.0, biometrics = leanBio)
        val lightBurn = lighterDay.estimatedCalories(85.0, biometrics = leanBio)
        val highFatBurn = sampleDay.estimatedCalories(85.0, biometrics = higherFatBio)
        assertTrue(heavyBurn > lightBurn, "Heavier load ($heavyBurn kcal) should burn more than lighter load ($lightBurn kcal)")
        assertTrue(heavyBurn > highFatBurn, "Leaner 85kg athlete ($heavyBurn kcal) should burn more than 32% fat 85kg ($highFatBurn kcal)")

        // Reducing a single exercise's weight (including heavy >1.25xBW and moderate loads) visibly reduces estimatedCalories
        val heavySingleDay = PlannedWorkoutDay(
            dayIndex = 0,
            titleTr = "Bacak & Kol",
            titleEn = "Legs & Arms",
            environment = TrainingEnvironment.GYM,
            exercises = listOf(
                PlannedExercise(
                    id = "1",
                    exerciseId = "leg_press",
                    sets = 4,
                    reps = 10,
                    weightKg = 140.0,
                    restSeconds = 90
                ),
                PlannedExercise(
                    id = "2",
                    exerciseId = "dumbbell_curl",
                    sets = 3,
                    reps = 12,
                    weightKg = 20.0,
                    restSeconds = 60
                )
            )
        )
        val reducedHeavyDay = heavySingleDay.copy(
            exercises = listOf(
                heavySingleDay.exercises[0].copy(weightKg = 100.0),
                heavySingleDay.exercises[1]
            )
        )
        val reducedModerateDay = heavySingleDay.copy(
            exercises = listOf(
                heavySingleDay.exercises[0],
                heavySingleDay.exercises[1].copy(weightKg = 10.0)
            )
        )
        val baseSingleKcal = heavySingleDay.estimatedCalories(80.0)
        val afterHeavyDropKcal = reducedHeavyDay.estimatedCalories(80.0)
        val afterModerateDropKcal = reducedModerateDay.estimatedCalories(80.0)
        assertTrue(afterHeavyDropKcal < baseSingleKcal, "Reducing leg press 140->100kg should drop calories ($baseSingleKcal -> $afterHeavyDropKcal)")
        assertTrue(afterModerateDropKcal < baseSingleKcal, "Reducing dumbbell curl 20->10kg should drop calories ($baseSingleKcal -> $afterModerateDropKcal)")
    }

    @Test
    fun customSelectedDaysAreRespectedInGymAndHomeEnvironments() {
        val customRest = setOf(0, 2, 4, 6) // Active: Tue (1), Thu (3), Sat (5)
        val gymInv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment,
            restDayIndices = customRest
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = gymInv
        )
        val weekDays = program.weeks.first().days
        val activeIndices = weekDays.filterNot { it.isRestDay }.map { it.dayIndex }
        val restIndices = weekDays.filter { it.isRestDay }.map { it.dayIndex }.toSet()
        assertEquals(listOf(1, 3, 5), activeIndices)
        assertEquals(customRest, restIndices)
    }

    @Test
    fun smartProgramOnlyFavoritesRestrictsToFavoriteEquipment() {
        val favGear = setOf(WorkoutEquipment.DUMBBELL, WorkoutEquipment.ADJUSTABLE_BENCH)
        val gymInv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment,
            favoriteEquipment = favGear
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = gymInv,
            onlyFavorites = true
        )
        val allPlanned = program.weeks.first().days.flatMap { it.exercises }
        assertTrue(allPlanned.isNotEmpty(), "Favorites-only smart program should generate exercises")
        allPlanned.forEach { planned ->
            val def = ExerciseCatalog.byId(planned.exerciseId)
            assertTrue(
                def != null && def.requiredEquipment.any { it in favGear },
                "Exercise ${planned.exerciseId} should use at least one favorite equipment"
            )
        }
    }

    @Test
    fun savedWorkoutTemplatesStaySeparateFromActiveProgram() = runTest {
        val db = HealthDatabase(MapSettings())
        val active = WorkoutProgramGenerator.generateSmartProgram(
            userId = 7,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = EquipmentInventory(),
            programName = "Aktif Haftam"
        )
        val savedTemplate = active.copy(
            id = "saved_tpl_1",
            name = "Kayıtlı Favori Haftam",
            isSavedTemplate = true
        )
        db.saveWorkoutProgram(active)
        db.saveWorkoutProgram(savedTemplate)

        assertEquals(active.id, db.getActiveWorkoutProgramSync(7)?.id)
        val savedList = db.getSavedWorkoutProgramsSync(7)
        assertEquals(1, savedList.size)
        assertEquals("Kayıtlı Favori Haftam", savedList.first().name)
    }

    @Test
    fun regenerateDayForFocusBuildsLegsOnlyOrChestOnlyOnChosenDay() {
        val gymInv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 4,
            sessionMinutes = 45,
            inventory = gymInv
        )

        // Thursday (3) -> Legs only
        val legsDay = WorkoutProgramGenerator.regenerateDayForFocus(
            program = program,
            weekNumber = 1,
            dayIndex = 3,
            selectedMuscles = setOf(MuscleCategory.LEGS)
        )
        assertFalse(legsDay.isRestDay)
        assertEquals("Bacak Odaklı", legsDay.titleTr)
        assertEquals(5, legsDay.exercises.size)
        legsDay.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)
            assertTrue(
                def != null && (def.primaryMuscle == MuscleCategory.LEGS || MuscleCategory.LEGS in def.secondaryMuscles),
                "Expected leg exercise, got ${ex.exerciseId}"
            )
        }

        // Tuesday (1) -> Chest + Triceps
        val chestTriDay = WorkoutProgramGenerator.regenerateDayForFocus(
            program = program,
            weekNumber = 1,
            dayIndex = 1,
            selectedMuscles = setOf(MuscleCategory.CHEST, MuscleCategory.TRICEPS)
        )
        assertEquals("${MuscleCategory.CHEST.labelTr} & ${MuscleCategory.TRICEPS.labelTr}", chestTriDay.titleTr)
        assertEquals(5, chestTriDay.exercises.size)
        chestTriDay.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)
            assertTrue(
                def != null && (def.primaryMuscle == MuscleCategory.CHEST || def.primaryMuscle == MuscleCategory.TRICEPS),
                "Expected chest or triceps exercise, got ${ex.exerciseId}"
            )
        }
    }

    @Test
    fun customPerDayMuscleFocusGeneratesRequestedMusclesPerDay() {
        val customFocus = mapOf(
            1 to setOf(MuscleCategory.SHOULDERS), // Tue
            3 to setOf(MuscleCategory.LEGS),      // Thu
            5 to setOf(MuscleCategory.CHEST, MuscleCategory.TRICEPS), // Sat
            6 to setOf(MuscleCategory.FULL_BODY)  // Sun
        )
        val gymInv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            gymEquipment = WorkoutEquipment.fullGymEquipment,
            restDayIndices = setOf(0, 2, 4),
            dayMuscleFocus = customFocus
        )
        val program = WorkoutProgramGenerator.generateSmartProgram(
            userId = 1,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 4,
            sessionMinutes = 45,
            inventory = gymInv
        )

        val tue = program.dayFor(1, 1)!!
        assertFalse(tue.isRestDay)
        assertEquals("Omuz Odaklı", tue.titleTr)
        assertTrue(tue.exercises.isNotEmpty())
        tue.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)!!
            assertTrue(
                def.primaryMuscle == MuscleCategory.SHOULDERS || MuscleCategory.SHOULDERS in def.secondaryMuscles,
                "Expected shoulder exercise on Tue, got ${ex.exerciseId}"
            )
        }

        val thu = program.dayFor(1, 3)!!
        assertFalse(thu.isRestDay)
        assertEquals("Bacak Odaklı", thu.titleTr)
        thu.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)!!
            assertTrue(
                def.primaryMuscle == MuscleCategory.LEGS || MuscleCategory.LEGS in def.secondaryMuscles,
                "Expected leg exercise on Thu, got ${ex.exerciseId}"
            )
        }

        val sat = program.dayFor(1, 5)!!
        assertFalse(sat.isRestDay)
        assertEquals("${MuscleCategory.CHEST.labelTr} & ${MuscleCategory.TRICEPS.labelTr}", sat.titleTr)
        sat.exercises.forEach { ex ->
            val def = ExerciseCatalog.byId(ex.exerciseId)!!
            assertTrue(
                def.primaryMuscle == MuscleCategory.CHEST || def.primaryMuscle == MuscleCategory.TRICEPS,
                "Expected chest or triceps exercise on Sat, got ${ex.exerciseId}"
            )
        }

        val sun = program.dayFor(1, 6)!!
        assertFalse(sun.isRestDay)
        assertEquals("Tüm Vücut", sun.titleTr)
        assertTrue(sun.exercises.isNotEmpty())
    }

    @Test
    fun blankManualProgramAppliesCustomDayFocusTitles() {
        val customFocus = mapOf(
            1 to setOf(MuscleCategory.SHOULDERS),
            3 to setOf(MuscleCategory.LEGS),
            5 to setOf(MuscleCategory.CHEST)
        )
        val inv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            restDayIndices = setOf(0, 2, 4, 6),
            dayMuscleFocus = customFocus
        )
        val program = WorkoutProgramGenerator.createBlankManualProgram(
            userId = 1,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = inv,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE
        )

        assertEquals("Omuz Odaklı", program.dayFor(1, 1)!!.titleTr)
        assertEquals("Bacak Odaklı", program.dayFor(1, 3)!!.titleTr)
        assertEquals("Göğüs Odaklı", program.dayFor(1, 5)!!.titleTr)
        assertTrue(program.dayFor(1, 0)!!.isRestDay)
    }

    @Test
    fun blankManualProgramWithoutDayFocusUsesFullBodyWorkoutTitle() {
        val inv = EquipmentInventory(
            environment = TrainingEnvironment.GYM,
            restDayIndices = setOf(0, 2, 4, 6)
        )
        val program = WorkoutProgramGenerator.createBlankManualProgram(
            userId = 1,
            duration = WorkoutProgramDuration.WEEKLY,
            daysPerWeek = 3,
            sessionMinutes = 45,
            inventory = inv,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE
        )

        val activeDay = program.dayFor(1, 1)!!
        assertFalse(activeDay.isRestDay)
        assertEquals("Tüm Vücut Antrenmanı", activeDay.titleTr)
        assertEquals("Full Body Workout", activeDay.titleEn)
    }

    @Test
    fun plannedWorkoutDayDisplayTitleReplacesLegacyGenericTitles() {
        val restDay = PlannedWorkoutDay(
            dayIndex = 0,
            titleTr = "Dinlenme & Toparlanma",
            titleEn = "Rest & Recovery",
            isRestDay = true
        )
        assertEquals("Dinlenme & Toparlanma", restDay.displayTitle(language = AppLanguage.TR))

        val legacyDay = PlannedWorkoutDay(
            dayIndex = 1,
            titleTr = "Antrenman Günü 2",
            titleEn = "Workout Day 2",
            isRestDay = false
        )
        assertEquals(
            "${MuscleCategory.SHOULDERS.labelTr} ve ${MuscleCategory.BICEPS.labelTr}",
            legacyDay.displayTitle(
                dayMuscleFocus = setOf(MuscleCategory.SHOULDERS, MuscleCategory.BICEPS),
                language = AppLanguage.TR
            )
        )
        assertEquals(
            "${MuscleCategory.SHOULDERS.labelEn} & ${MuscleCategory.BICEPS.labelEn}",
            legacyDay.displayTitle(
                dayMuscleFocus = setOf(MuscleCategory.SHOULDERS, MuscleCategory.BICEPS),
                language = AppLanguage.EN
            )
        )
        assertEquals(
            "Tüm Vücut Antrenmanı",
            legacyDay.displayTitle(dayMuscleFocus = null, language = AppLanguage.TR)
        )
        assertEquals(
            "Full Body Workout",
            legacyDay.displayTitle(dayMuscleFocus = null, language = AppLanguage.EN)
        )

        val customDay = PlannedWorkoutDay(
            dayIndex = 2,
            titleTr = "İtiş Günü (Göğüs & Omuz)",
            titleEn = "Push Day (Chest & Shoulders)",
            isRestDay = false
        )
        assertEquals(
            "İtiş Günü (Göğüs & Omuz)",
            customDay.displayTitle(
                dayMuscleFocus = setOf(MuscleCategory.BICEPS),
                language = AppLanguage.TR
            )
        )
    }

    @Test
    fun readyWorkoutCatalogAllTemplatesHaveValidExercisesAndBuildBothWeeklyAndMonthly() {
        assertEquals(10, ReadyWorkoutCatalog.all.size)
        assertEquals(10, ReadyWorkoutCatalog.all.map { it.id }.distinct().size)

        ReadyProgramCategory.entries.forEach { cat ->
            assertTrue(
                ReadyWorkoutCatalog.filterBy(cat).isNotEmpty(),
                "ReadyProgramCategory $cat should match at least 1 template"
            )
        }

        ReadyWorkoutCatalog.all.forEach { tpl ->
            assertTrue(tpl.trainingDays.isNotEmpty(), "Template ${tpl.id} must have training days")
            assertEquals(
                tpl.trainingDays.size,
                tpl.trainingDays.map { it.dayIndex }.distinct().size,
                "Template ${tpl.id} has duplicate dayIndex"
            )
            tpl.trainingDays.forEach { day ->
                assertTrue(day.dayIndex in 0..6, "Invalid dayIndex ${day.dayIndex} in ${tpl.id}")
                assertTrue(day.exercises.isNotEmpty(), "Day ${day.titleEn} in ${tpl.id} has no exercises")
                day.exercises.forEach { spec ->
                    assertTrue(
                        ExerciseCatalog.byId(spec.exerciseId) != null,
                        "Unknown exerciseId '${spec.exerciseId}' in template ${tpl.id}"
                    )
                }
            }

            val weekly = WorkoutProgramGenerator.buildFromReadyTemplate(
                userId = 42,
                template = tpl,
                duration = WorkoutProgramDuration.WEEKLY,
                userInventory = EquipmentInventory(homeDumbbellWeightsKg = listOf(5.0, 10.0, 15.0)),
                language = AppLanguage.TR
            )
            assertEquals(1, weekly.weeks.size)
            assertEquals(tpl.daysPerWeek, weekly.weeks.first().days.count { !it.isRestDay })

            val monthly = WorkoutProgramGenerator.buildFromReadyTemplate(
                userId = 42,
                template = tpl,
                duration = WorkoutProgramDuration.MONTHLY,
                userInventory = EquipmentInventory(homeDumbbellWeightsKg = listOf(5.0, 10.0, 15.0)),
                language = AppLanguage.EN
            )
            assertEquals(4, monthly.weeks.size)
            assertEquals(tpl.titleEn, monthly.name)
            monthly.weeks.forEach { week ->
                assertEquals(7, week.days.size)
                assertEquals(tpl.daysPerWeek, week.days.count { !it.isRestDay })
            }
        }
    }

    @Test
    fun deletingLoggedProgramWorkoutClearsLoggedDateFromActiveProgram() = runTest {
        val db = HealthDatabase(MapSettings())
        val userId = 99
        val dateIso = "2026-12-11"
        val template = ReadyWorkoutCatalog.all.first()
        val program = WorkoutProgramGenerator.buildFromReadyTemplate(
            userId = userId,
            template = template,
            duration = WorkoutProgramDuration.WEEKLY,
            language = AppLanguage.TR
        )
        val firstDay = program.weeks.first().days.first { !it.isRestDay }
        val log = WorkoutProgramGenerator.buildWorkoutLogForDay(
            userId = userId,
            dateIso = dateIso,
            userWeightKg = 75.0,
            day = firstDay,
            programName = program.name,
            weekNumber = 1,
            language = AppLanguage.TR
        )
        val loggedProgram = program.copy(
            weeks = program.weeks.map { week ->
                week.copy(
                    days = week.days.map { d ->
                        if (d.dayIndex == firstDay.dayIndex) d.copy(loggedDatesIso = setOf(dateIso)) else d
                    }
                )
            }
        )
        db.saveWorkoutProgram(loggedProgram)
        db.upsertWorkout(log)

        assertTrue(dateIso in db.getActiveWorkoutProgramSync(userId)!!.dayFor(1, firstDay.dayIndex)!!.loggedDatesIso)

        db.deleteWorkout(log.id)

        val updatedProgram = db.getActiveWorkoutProgramSync(userId)!!
        assertFalse(
            dateIso in updatedProgram.dayFor(1, firstDay.dayIndex)!!.loggedDatesIso,
            "Deleting workout log should clear loggedDatesIso checkmark from active program"
        )
    }
}
