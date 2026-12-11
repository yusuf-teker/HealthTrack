package com.yusufteker.healthtrack.feature.workoutplanner.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yusufteker.healthtrack.core.model.EquipmentInventory
import com.yusufteker.healthtrack.core.model.FitnessGoal
import com.yusufteker.healthtrack.core.model.FriendUserDto
import com.yusufteker.healthtrack.core.model.MuscleCategory
import com.yusufteker.healthtrack.core.model.PlannedExercise
import com.yusufteker.healthtrack.core.model.PlannedWorkoutDay
import com.yusufteker.healthtrack.core.model.ProgramCreationMode
import com.yusufteker.healthtrack.core.model.ReadyWorkoutCatalog
import com.yusufteker.healthtrack.core.model.SharedWorkoutProgramDto
import com.yusufteker.healthtrack.core.model.TrainingEnvironment
import com.yusufteker.healthtrack.core.model.UserBiometrics
import com.yusufteker.healthtrack.core.model.WorkoutEquipment
import com.yusufteker.healthtrack.core.model.WorkoutExperienceLevel
import com.yusufteker.healthtrack.core.model.WorkoutProgram
import com.yusufteker.healthtrack.core.model.WorkoutProgramDuration
import com.yusufteker.healthtrack.core.model.WorkoutProgramWeek
import com.yusufteker.healthtrack.core.model.WorkoutSplitType
import com.yusufteker.healthtrack.core.model.toShareRequest
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.ReadyProgramPreviewSheetContent
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.ShareWorkoutProgramSheetContent
import com.yusufteker.healthtrack.feature.workoutplanner.presentation.components.SharedProgramsInboxSheetContent
import com.yusufteker.healthtrack.theme.HealthTrackTheme

private val previewSampleProgram = WorkoutProgram(
    id = "preview_prog_1",
    userId = 1,
    name = "4 Haftalık Hibrit • Üst / Alt",
    duration = WorkoutProgramDuration.MONTHLY,
    creationMode = ProgramCreationMode.AI_SMART,
    splitType = WorkoutSplitType.UPPER_LOWER,
    goal = FitnessGoal.BUILD_MUSCLE,
    level = WorkoutExperienceLevel.INTERMEDIATE,
    daysPerWeek = 4,
    sessionMinutes = 45,
    inventory = EquipmentInventory(
        environment = TrainingEnvironment.HYBRID,
        homeEquipment = WorkoutEquipment.defaultHomeEquipment,
        gymEquipment = WorkoutEquipment.defaultGymEquipment,
        homeDumbbellWeightsKg = listOf(5.0, 7.5, 10.0, 15.0)
    ),
    weeks = listOf(
        WorkoutProgramWeek(
            weekNumber = 1,
            focusLabelTr = "Hafta 1 • Adaptasyon & Form",
            focusLabelEn = "Week 1 • Adaptation & Form",
            days = listOf(
                PlannedWorkoutDay(
                    dayIndex = 0,
                    titleTr = "Üst Vücut • Güç",
                    titleEn = "Upper Body • Strength",
                    isRestDay = false,
                    environment = TrainingEnvironment.GYM,
                    exercises = listOf(
                        PlannedExercise("pe1", "bench_press", 4, 8, 50.0, 90),
                        PlannedExercise("pe2", "lat_pulldown", 4, 10, 40.0, 75),
                        PlannedExercise("pe3", "overhead_dumbbell_press", 3, 10, 10.0, 75),
                        PlannedExercise("pe4", "dumbbell_bicep_curl", 3, 12, 10.0, 45),
                        PlannedExercise("pe5", "tricep_rope_pushdown", 3, 12, 20.0, 45)
                    )
                ),
                PlannedWorkoutDay(
                    dayIndex = 1,
                    titleTr = "Alt Vücut & Core",
                    titleEn = "Lower Body & Core",
                    isRestDay = false,
                    environment = TrainingEnvironment.HOME,
                    exercises = listOf(
                        PlannedExercise("pe6", "goblet_squat", 3, 12, 15.0, 60),
                        PlannedExercise("pe7", "romanian_deadlift_db", 3, 10, 15.0, 75),
                        PlannedExercise("pe8", "plank", 3, 45, null, 45)
                    )
                ),
                PlannedWorkoutDay(2, "Dinlenme", "Rest", isRestDay = true),
                PlannedWorkoutDay(3, "Üst Vücut • Hipertrofi", "Upper Hypertrophy", isRestDay = false),
                PlannedWorkoutDay(4, "Alt Vücut • Kalça", "Lower & Glutes", isRestDay = false),
                PlannedWorkoutDay(5, "Dinlenme", "Rest", isRestDay = true),
                PlannedWorkoutDay(6, "Dinlenme", "Rest", isRestDay = true)
            )
        ),
        WorkoutProgramWeek(2, "Hafta 2 • Hacim Artışı", "Week 2 • Volume Build", emptyList()),
        WorkoutProgramWeek(3, "Hafta 3 • Güç & Ağırlık Artışı", "Week 3 • Overload", emptyList()),
        WorkoutProgramWeek(4, "Hafta 4 • Zirve", "Week 4 • Peak", emptyList())
    )
)

@Preview
@Composable
fun WorkoutPlannerWizardStep1DarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                fitnessGoal = FitnessGoal.BUILD_MUSCLE
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerWizardStep1LightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                creationMode = ProgramCreationMode.MANUAL,
                fitnessGoal = FitnessGoal.BODY_RECOMP
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerWizardDayFocusDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.DAY_MUSCLE_FOCUS,
                wizardFocusedDayIndex = 1,
                inventory = EquipmentInventory(
                    environment = TrainingEnvironment.GYM,
                    restDayIndices = setOf(0, 2, 4, 6),
                    dayMuscleFocus = mapOf(
                        1 to setOf(MuscleCategory.SHOULDERS),
                        3 to setOf(MuscleCategory.LEGS),
                        5 to setOf(MuscleCategory.CHEST)
                    )
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerWizardDayFocusLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.DAY_MUSCLE_FOCUS,
                wizardFocusedDayIndex = 3,
                inventory = EquipmentInventory(
                    environment = TrainingEnvironment.HYBRID,
                    restDayIndices = setOf(0, 2, 4, 6),
                    dayMuscleFocus = mapOf(
                        1 to setOf(MuscleCategory.SHOULDERS),
                        3 to setOf(MuscleCategory.LEGS),
                        5 to setOf(MuscleCategory.CHEST, MuscleCategory.TRICEPS)
                    )
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerWizardEquipmentDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS,
                equipmentGridColumns = 3,
                inventory = EquipmentInventory(environment = TrainingEnvironment.HYBRID)
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerWizardEquipmentLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                wizardStep = WorkoutWizardStep.EQUIPMENT_AND_WEIGHTS,
                creationMode = ProgramCreationMode.MANUAL,
                equipmentGridColumns = 3,
                inventory = EquipmentInventory(environment = TrainingEnvironment.GYM)
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerDashboardDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerDashboardLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 2
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerDashboardPendingShareDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                pendingSharedCount = 2
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerDashboardPendingShareLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                pendingSharedCount = 1
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerGeneratingDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.GENERATING,
                generatingCompletedSteps = 3,
                fitnessGoal = FitnessGoal.BODY_RECOMP,
                userBiometrics = UserBiometrics(
                    weightKg = 84.0,
                    heightCm = 179.0,
                    age = 32,
                    gender = "MALE",
                    bodyFatPercent = 21.5,
                    musclePercent = 41.0
                )
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutPlannerGeneratingLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.GENERATING,
                generatingCompletedSteps = 4,
                fitnessGoal = FitnessGoal.BODY_RECOMP,
                userBiometrics = UserBiometrics(
                    weightKg = 68.0,
                    heightCm = 166.0,
                    age = 48,
                    gender = "FEMALE",
                    bodyFatPercent = 29.0,
                    musclePercent = 31.0
                )
            ),
            onIntent = {}
        )
    }
}

private val previewFriends = listOf(
    FriendUserDto(id = 10, name = "Ayşe Yılmaz", username = "aysey"),
    FriendUserDto(id = 11, name = "Mert Kaya", username = "mertk")
)

private val previewIncomingShares = listOf(
    SharedWorkoutProgramDto(
        id = "share_1",
        senderUserId = 10,
        senderName = "Ayşe Yılmaz",
        senderUsername = "aysey",
        recipientUserId = 1,
        recipientName = "Yusuf",
        programName = "4 Günlük Üst/Alt Güç Programı",
        note = "Bu hafta beraber bunu deneyelim!",
        daysPerWeek = 4,
        exerciseCount = 20,
        environment = "GYM",
        programJson = previewSampleProgram.toShareRequest(listOf(1)).programJson,
        status = "PENDING",
        createdAt = 1_700_000_000_000L
    )
)

@Preview
@Composable
fun ShareWorkoutProgramSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        ShareWorkoutProgramSheetContent(
            program = previewSampleProgram,
            friends = previewFriends,
            isLoadingFriends = false,
            selectedFriendIds = setOf(10),
            searchQuery = "",
            noteInput = "Bu haftaki programım, dene!",
            isSubmitting = false,
            errorMessage = null,
            onIntent = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun ShareWorkoutProgramSheetLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        ShareWorkoutProgramSheetContent(
            program = previewSampleProgram,
            friends = previewFriends,
            isLoadingFriends = false,
            selectedFriendIds = setOf(10, 11),
            searchQuery = "",
            noteInput = "",
            isSubmitting = false,
            errorMessage = null,
            onIntent = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun SharedProgramsInboxDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        SharedProgramsInboxSheetContent(
            incoming = previewIncomingShares,
            sent = emptyList(),
            isLoading = false,
            respondingShareId = null,
            onIntent = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun SharedProgramsInboxLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        SharedProgramsInboxSheetContent(
            incoming = emptyList(),
            sent = emptyList(),
            isLoading = false,
            respondingShareId = null,
            onIntent = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun WorkoutStudioReadyTemplatesDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                studioTab = WorkoutStudioTab.READY_PROGRAMS,
                wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                savedPrograms = listOf(previewSampleProgram)
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutStudioReadyTemplatesLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                studioTab = WorkoutStudioTab.READY_PROGRAMS,
                wizardStep = WorkoutWizardStep.MODE_AND_GOAL
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutStudioExpressSmartDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.WIZARD,
                studioTab = WorkoutStudioTab.SMART_EXPRESS,
                wizardStep = WorkoutWizardStep.MODE_AND_GOAL,
                fitnessGoal = FitnessGoal.BUILD_MUSCLE
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun ReadyProgramPreviewSheetDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        ReadyProgramPreviewSheetContent(
            template = ReadyWorkoutCatalog.all.first(),
            selectedDuration = WorkoutProgramDuration.MONTHLY,
            onDurationSelected = {},
            onStart = {},
            onSaveToLibrary = {},
            onDismiss = {}
        )
    }
}

@Preview
@Composable
fun WorkoutDashboardLiveSessionDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                isWorkoutSessionActive = true,
                sessionStartEpochMs = null,
                completedSetsByExercise = mapOf(
                    "pe1" to setOf(1, 2, 3, 4),
                    "pe2" to setOf(1, 2)
                ),
                completedExerciseIds = setOf("pe1"),
                isRestTimerRunning = true,
                restTimerRemainingSec = 52,
                restTimerTotalSec = 75,
                restTimerExerciseName = "Lat Pulldown"
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun WorkoutDashboardLiveSessionLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                isWorkoutSessionActive = true,
                sessionStartEpochMs = null,
                completedSetsByExercise = mapOf("pe1" to setOf(1, 2)),
                isRestTimerRunning = true,
                restTimerRemainingSec = 45,
                restTimerTotalSec = 90,
                restTimerExerciseName = "Bench Press"
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun GuidedWorkoutPlayerDarkPreview() {
    HealthTrackTheme(darkTheme = true) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                isWorkoutSessionActive = true,
                isFullScreenWorkoutPlayerOpen = true,
                activeWorkoutExerciseIndex = 1,
                sessionStartEpochMs = null,
                completedSetsByExercise = mapOf(
                    "pe1" to setOf(1, 2, 3, 4),
                    "pe2" to setOf(1)
                ),
                completedExerciseIds = setOf("pe1"),
                isRestTimerRunning = true,
                restTimerRemainingSec = 48,
                restTimerTotalSec = 75,
                restTimerExerciseName = "Lat Pulldown"
            ),
            onIntent = {}
        )
    }
}

@Preview
@Composable
fun GuidedWorkoutPlayerLightPreview() {
    HealthTrackTheme(darkTheme = false) {
        WorkoutPlannerScreen(
            state = WorkoutPlannerState(
                isLoading = false,
                mode = WorkoutPlannerMode.DASHBOARD,
                activeProgram = previewSampleProgram,
                selectedWeekNumber = 1,
                selectedDayIndex = 0,
                isWorkoutSessionActive = true,
                isFullScreenWorkoutPlayerOpen = true,
                activeWorkoutExerciseIndex = 0,
                sessionStartEpochMs = null,
                completedSetsByExercise = mapOf(
                    "pe1" to setOf(1, 2)
                ),
                isRestTimerRunning = false
            ),
            onIntent = {}
        )
    }
}
