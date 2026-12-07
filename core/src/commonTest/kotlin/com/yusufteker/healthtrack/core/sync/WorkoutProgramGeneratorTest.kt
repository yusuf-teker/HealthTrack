package com.yusufteker.healthtrack.core.sync

import com.yusufteker.healthtrack.core.model.BreathingPattern
import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.ExerciseCatalog
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkoutProgramGeneratorTest {

    @Test
    fun all26EquipmentAnd92ExercisesHaveCategoriesBreathingAndPaths() {
        assertEquals(26, WorkoutEquipment.entries.size)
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
            gymEquipment = WorkoutEquipment.ibbGymEquipment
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
}
