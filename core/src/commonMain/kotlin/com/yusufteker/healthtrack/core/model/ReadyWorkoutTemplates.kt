package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn

enum class ReadyProgramCategory(
    val id: String,
    val labelTr: String,
    val labelEn: String
) {
    ALL("all", "Tümü", "All"),
    POPULAR("popular", "Öne Çıkanlar", "Featured"),
    GYM("gym", "Salon", "Gym"),
    HOME("home", "Evde", "Home"),
    HYBRID("hybrid", "Hibrit", "Hybrid"),
    MUSCLE("muscle", "Kas İnşası", "Muscle"),
    FAT_LOSS("fat_loss", "Yağ Yakım", "Fat Loss"),
    BEGINNER("beginner", "Başlangıç", "Beginner");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

data class ReadyExerciseSpec(
    val exerciseId: String,
    val sets: Int? = null,
    val reps: Int? = null,
    val restSeconds: Int? = null
)

data class ReadyProgramDayTemplate(
    val dayIndex: Int, // 0=Mon .. 6=Sun
    val titleTr: String,
    val titleEn: String,
    val environment: TrainingEnvironment,
    val focusMuscles: List<MuscleCategory>,
    val exercises: List<ReadyExerciseSpec>
) {
    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)
}

data class ReadyWorkoutTemplate(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val taglineTr: String,
    val taglineEn: String,
    val descriptionTr: String,
    val descriptionEn: String,
    val badgeTr: String,
    val badgeEn: String,
    val isFeatured: Boolean = false,
    val accentHex: Long,
    val secondaryAccentHex: Long,
    val environment: TrainingEnvironment,
    val goal: FitnessGoal,
    val level: WorkoutExperienceLevel,
    val splitType: WorkoutSplitType,
    val sessionMinutes: Int,
    val equipmentPreset: Set<WorkoutEquipment>,
    val homeEquipmentPreset: Set<WorkoutEquipment> = WorkoutEquipment.defaultHomeEquipment,
    val focusMuscles: List<MuscleCategory>,
    val trainingDays: List<ReadyProgramDayTemplate>
) {
    val daysPerWeek: Int get() = trainingDays.size
    val totalWeeklyExercises: Int get() = trainingDays.sumOf { it.exercises.size }

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedTagline(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(taglineTr, taglineEn, language)

    fun localizedDescription(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(descriptionTr, descriptionEn, language)

    fun localizedBadge(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(badgeTr, badgeEn, language)

    fun matchesCategory(category: ReadyProgramCategory): Boolean = when (category) {
        ReadyProgramCategory.ALL -> true
        ReadyProgramCategory.POPULAR -> isFeatured
        ReadyProgramCategory.GYM -> environment == TrainingEnvironment.GYM
        ReadyProgramCategory.HOME -> environment == TrainingEnvironment.HOME
        ReadyProgramCategory.HYBRID -> environment == TrainingEnvironment.HYBRID
        ReadyProgramCategory.MUSCLE -> goal == FitnessGoal.BUILD_MUSCLE || goal == FitnessGoal.BODY_RECOMP
        ReadyProgramCategory.FAT_LOSS -> goal == FitnessGoal.LOSE_WEIGHT || goal == FitnessGoal.BODY_RECOMP
        ReadyProgramCategory.BEGINNER -> level == WorkoutExperienceLevel.BEGINNER
    }
}

/**
 * Curated library of world-class ready-made workout programs (Gym, Home, Hybrid, Fat Loss, Hypertrophy).
 * Every exercise ID references [ExerciseCatalog] with verified kinematic animations and breathing guides.
 */
object ReadyWorkoutCatalog {

    val all: List<ReadyWorkoutTemplate> = listOf(
        // 1. Classic 4-Day Upper / Lower (Most Popular All-Rounder)
        ReadyWorkoutTemplate(
            id = "ready_upper_lower_4d",
            titleTr = "Üst / Alt Vücut Güç",
            titleEn = "Upper / Lower Power",
            taglineTr = "Dengeli hipertrofi ve maksimum toparlanma",
            taglineEn = "Balanced hypertrophy & optimal recovery",
            descriptionTr = "Haftada 4 gün her kas grubunu 2 kez çalıştıran, bilimsel olarak en verimli klasik salon programı.",
            descriptionEn = "Hit every muscle group twice a week across 4 high-efficiency gym sessions for steady strength and muscle gains.",
            badgeTr = "En Popüler",
            badgeEn = "Most Popular",
            isFeatured = true,
            accentHex = 0xFF14B8A6,
            secondaryAccentHex = 0xFF0EA5E9,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            splitType = WorkoutSplitType.UPPER_LOWER,
            sessionMinutes = 50,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS, MuscleCategory.SHOULDERS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Üst Vücut • Güç",
                    titleEn = "Upper Body • Strength",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("bench_press", 4, 8, 90),
                        ReadyExerciseSpec("barbell_row", 4, 8, 90),
                        ReadyExerciseSpec("overhead_dumbbell_press", 3, 10, 75),
                        ReadyExerciseSpec("lat_pulldown", 3, 10, 75),
                        ReadyExerciseSpec("dumbbell_bicep_curl", 3, 12, 60),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Alt Vücut & Core",
                    titleEn = "Lower Body & Core",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_back_squat", 4, 8, 105),
                        ReadyExerciseSpec("romanian_deadlift_db", 3, 10, 90),
                        ReadyExerciseSpec("leg_press", 3, 12, 75),
                        ReadyExerciseSpec("leg_curl", 3, 12, 60),
                        ReadyExerciseSpec("standing_calf_raise", 3, 15, 45),
                        ReadyExerciseSpec("plank", 3, 45, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "Üst Vücut • Hipertrofi",
                    titleEn = "Upper Body • Hypertrophy",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.BICEPS, MuscleCategory.TRICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("incline_dumbbell_press", 4, 10, 75),
                        ReadyExerciseSpec("seated_cable_row", 4, 10, 75),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 3, 14, 45),
                        ReadyExerciseSpec("pec_deck_fly", 3, 12, 60),
                        ReadyExerciseSpec("hammer_curl", 3, 12, 45),
                        ReadyExerciseSpec("overhead_cable_tricep_ext", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Alt Vücut • Kalça & Bacak",
                    titleEn = "Lower Body • Glutes & Quads",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_hip_thrust", 4, 10, 90),
                        ReadyExerciseSpec("bulgarian_split_squat", 3, 10, 75),
                        ReadyExerciseSpec("leg_extension", 3, 12, 60),
                        ReadyExerciseSpec("leg_curl", 3, 12, 60),
                        ReadyExerciseSpec("hanging_leg_raise", 3, 12, 45)
                    )
                )
            )
        ),

        // 2. Push / Pull / Legs (PPL Pro 6-Day)
        ReadyWorkoutTemplate(
            id = "ready_ppl_6d",
            titleTr = "Push / Pull / Legs Pro",
            titleEn = "Push / Pull / Legs Pro",
            taglineTr = "İtiş, Çekiş ve Bacak odaklı yüksek hacim",
            taglineEn = "High-volume classic bodybuilding split",
            descriptionTr = "6 gün boyunca Göğüs-Omuz-Triceps, Sırt-Biceps ve Bacak-Kalça döngüsüyle maksimum kas gelişimi.",
            descriptionEn = "The gold-standard 6-day hypertrophy split cycling Push, Pull, and Legs twice per week.",
            badgeTr = "Pro Hipertrofi",
            badgeEn = "Pro Hypertrophy",
            isFeatured = true,
            accentHex = 0xFF8B5CF6,
            secondaryAccentHex = 0xFFEC4899,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.ADVANCED,
            splitType = WorkoutSplitType.PUSH_PULL_LEGS,
            sessionMinutes = 55,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS, MuscleCategory.SHOULDERS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "İtiş A • Göğüs & Omuz",
                    titleEn = "Push A • Chest & Shoulders",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.SHOULDERS, MuscleCategory.TRICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("bench_press", 4, 8, 90),
                        ReadyExerciseSpec("incline_dumbbell_press", 4, 10, 75),
                        ReadyExerciseSpec("overhead_dumbbell_press", 3, 10, 75),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 4, 15, 45),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Çekiş A • Sırt & Biceps",
                    titleEn = "Pull A • Back & Biceps",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BACK, MuscleCategory.BICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("lat_pulldown", 4, 10, 75),
                        ReadyExerciseSpec("barbell_row", 4, 8, 90),
                        ReadyExerciseSpec("seated_cable_row", 3, 12, 60),
                        ReadyExerciseSpec("cable_face_pull", 3, 15, 45),
                        ReadyExerciseSpec("ez_bar_standing_curl", 3, 10, 60),
                        ReadyExerciseSpec("hammer_curl", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Bacak A • Kuadriseps & Kalça",
                    titleEn = "Legs A • Quads & Glutes",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_back_squat", 4, 8, 120),
                        ReadyExerciseSpec("leg_press", 4, 12, 90),
                        ReadyExerciseSpec("romanian_deadlift_db", 3, 10, 75),
                        ReadyExerciseSpec("leg_extension", 3, 15, 60),
                        ReadyExerciseSpec("standing_calf_raise", 4, 15, 45),
                        ReadyExerciseSpec("ab_machine_crunch", 3, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "İtiş B • Üst Göğüs & Triceps",
                    titleEn = "Push B • Upper Chest & Triceps",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.SHOULDERS, MuscleCategory.TRICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("incline_barbell_press", 4, 8, 90),
                        ReadyExerciseSpec("chest_press_machine", 3, 12, 75),
                        ReadyExerciseSpec("cable_fly", 3, 14, 60),
                        ReadyExerciseSpec("cable_lateral_raise", 4, 15, 45),
                        ReadyExerciseSpec("ez_bar_skull_crusher", 3, 10, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Çekiş B • Kanat & Arka Omuz",
                    titleEn = "Pull B • Lats & Rear Delts",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BACK, MuscleCategory.BICEPS, MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("close_grip_lat_pulldown", 4, 10, 75),
                        ReadyExerciseSpec("one_arm_dumbbell_row", 4, 10, 75),
                        ReadyExerciseSpec("straight_arm_pulldown", 3, 12, 60),
                        ReadyExerciseSpec("reverse_pec_deck", 3, 15, 45),
                        ReadyExerciseSpec("incline_dumbbell_curl", 3, 12, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 5,
                    titleTr = "Bacak B • Arka Bacak & Kalça",
                    titleEn = "Legs B • Hamstrings & Glutes",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_hip_thrust", 4, 10, 90),
                        ReadyExerciseSpec("smith_squat", 3, 10, 90),
                        ReadyExerciseSpec("leg_curl", 4, 12, 60),
                        ReadyExerciseSpec("bulgarian_split_squat", 3, 10, 75),
                        ReadyExerciseSpec("standing_calf_raise", 4, 15, 45),
                        ReadyExerciseSpec("hanging_leg_raise", 3, 12, 45)
                    )
                )
            )
        ),

        // 3. Home Zero-Gear Fat Loss & Sculpt
        ReadyWorkoutTemplate(
            id = "ready_home_bodyweight_shred",
            titleTr = "Evde Ekipmansız Yağ Yakım",
            titleEn = "Zero-Gear Home Shred",
            taglineTr = "Sadece vücut ağırlığıyla yüksek kalori yakımı",
            taglineEn = "High-burn bodyweight conditioning at home",
            descriptionTr = "Hiçbir ekipman gerektirmeyen, tüm vücudu sıkılaştıran ve metabolizmayı ateşleyen 4 günlük ev programı.",
            descriptionEn = "Zero equipment needed. Torch calories and sculpt lean tone across 4 energizing bodyweight sessions.",
            badgeTr = "Ekipmansız",
            badgeEn = "No Equipment",
            isFeatured = true,
            accentHex = 0xFFF97316,
            secondaryAccentHex = 0xFFEF4444,
            environment = TrainingEnvironment.HOME,
            goal = FitnessGoal.LOSE_WEIGHT,
            level = WorkoutExperienceLevel.BEGINNER,
            splitType = WorkoutSplitType.HOME_SCULPT,
            sessionMinutes = 30,
            equipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT),
            homeEquipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT),
            focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.CORE, MuscleCategory.CARDIO, MuscleCategory.LEGS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Tüm Vücut Yağ Yakım",
                    titleEn = "Full Body Fat Burn",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.CARDIO),
                    exercises = listOf(
                        ReadyExerciseSpec("jumping_jacks", 3, 25, 30),
                        ReadyExerciseSpec("bodyweight_squat", 4, 15, 45),
                        ReadyExerciseSpec("push_up", 3, 12, 45),
                        ReadyExerciseSpec("mountain_climbers", 3, 20, 30),
                        ReadyExerciseSpec("plank", 3, 40, 30)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Alt Vücut & Kalça Ateşi",
                    titleEn = "Lower Body & Glute Burn",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("bodyweight_reverse_lunge", 3, 14, 45),
                        ReadyExerciseSpec("glute_bridge", 4, 16, 45),
                        ReadyExerciseSpec("wall_sit", 3, 40, 45),
                        ReadyExerciseSpec("single_leg_glute_bridge", 3, 12, 45),
                        ReadyExerciseSpec("bicycle_crunch", 3, 20, 30)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Üst Vücut & Karın",
                    titleEn = "Upper Body & Core",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.SHOULDERS, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("incline_push_up", 3, 14, 45),
                        ReadyExerciseSpec("pike_push_up", 3, 10, 45),
                        ReadyExerciseSpec("superman_hold", 3, 15, 30),
                        ReadyExerciseSpec("diamond_push_up", 3, 10, 45),
                        ReadyExerciseSpec("dead_bug", 3, 16, 30),
                        ReadyExerciseSpec("side_plank", 3, 30, 30)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 5,
                    titleTr = "Metabolik HIIT Akışı",
                    titleEn = "Metabolic HIIT Flow",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.CARDIO, MuscleCategory.FULL_BODY, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("burpees", 3, 10, 45),
                        ReadyExerciseSpec("bodyweight_squat", 3, 18, 30),
                        ReadyExerciseSpec("mountain_climbers", 4, 24, 30),
                        ReadyExerciseSpec("russian_twist", 3, 20, 30),
                        ReadyExerciseSpec("plank", 3, 45, 30)
                    )
                )
            )
        ),

        // 4. Beginner 3-Day Full Body (Gym)
        ReadyWorkoutTemplate(
            id = "ready_beginner_fullbody_3d",
            titleTr = "Başlangıç Tüm Vücut 3×",
            titleEn = "Beginner Full Body 3×",
            taglineTr = "Spora yeni başlayanlar için güvenli ve net temel",
            taglineEn = "Safe, structured foundation for beginners",
            descriptionTr = "Pazartesi-Çarşamba-Cuma düzeninde temel makine ve serbest ağırlıklarla form ve güç kazanımı.",
            descriptionEn = "Mon-Wed-Fri full-body sessions using intuitive machines and core lifts to build lasting confidence.",
            badgeTr = "Başlangıç Dostu",
            badgeEn = "Beginner Friendly",
            isFeatured = true,
            accentHex = 0xFF10B981,
            secondaryAccentHex = 0xFF14B8A6,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.BEGINNER,
            splitType = WorkoutSplitType.FULL_BODY,
            sessionMinutes = 40,
            equipmentPreset = WorkoutEquipment.basicGymEquipment,
            focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Tüm Vücut A",
                    titleEn = "Full Body A",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS),
                    exercises = listOf(
                        ReadyExerciseSpec("leg_press", 3, 12, 75),
                        ReadyExerciseSpec("chest_press_machine", 3, 12, 60),
                        ReadyExerciseSpec("lat_pulldown", 3, 12, 60),
                        ReadyExerciseSpec("shoulder_press_machine", 3, 12, 60),
                        ReadyExerciseSpec("plank", 3, 35, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Tüm Vücut B",
                    titleEn = "Full Body B",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.BACK, MuscleCategory.CHEST, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("goblet_squat", 3, 12, 75),
                        ReadyExerciseSpec("seated_cable_row", 3, 12, 60),
                        ReadyExerciseSpec("incline_dumbbell_press", 3, 12, 60),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 3, 12, 45),
                        ReadyExerciseSpec("bicycle_crunch", 3, 16, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Tüm Vücut C",
                    titleEn = "Full Body C",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.GLUTES, MuscleCategory.CHEST, MuscleCategory.BICEPS, MuscleCategory.TRICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("romanian_deadlift_db", 3, 12, 75),
                        ReadyExerciseSpec("chest_press_machine", 3, 12, 60),
                        ReadyExerciseSpec("lat_pulldown", 3, 12, 60),
                        ReadyExerciseSpec("dumbbell_bicep_curl", 3, 12, 45),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 45)
                    )
                )
            )
        ),

        // 5. Home Dumbbell Muscle Builder
        ReadyWorkoutTemplate(
            id = "ready_home_dumbbell_4d",
            titleTr = "Evde Dambıl Kas İnşası",
            titleEn = "Home Dumbbell Hypertrophy",
            taglineTr = "Çift dambıl ile salon kalitesinde gelişim",
            taglineEn = "Gym-grade muscle building with dumbbells only",
            descriptionTr = "Sadece dambıl ve vücut ağırlığıyla ev konforunda tüm kas gruplarını büyüten 4 günlük program.",
            descriptionEn = "Build serious muscle at home with just a pair of dumbbells across 4 focused upper/lower sessions.",
            badgeTr = "Evde Kas",
            badgeEn = "Home Muscle",
            isFeatured = true,
            accentHex = 0xFF3B82F6,
            secondaryAccentHex = 0xFF6366F1,
            environment = TrainingEnvironment.HOME,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            splitType = WorkoutSplitType.UPPER_LOWER,
            sessionMinutes = 40,
            equipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.DUMBBELL, WorkoutEquipment.EXERCISE_MAT),
            homeEquipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.DUMBBELL, WorkoutEquipment.EXERCISE_MAT),
            focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS, MuscleCategory.SHOULDERS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Üst Vücut • Dambıl İtiş",
                    titleEn = "Upper • Dumbbell Push",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.SHOULDERS, MuscleCategory.TRICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("dumbbell_floor_press", 4, 10, 75),
                        ReadyExerciseSpec("push_up", 3, 12, 60),
                        ReadyExerciseSpec("overhead_dumbbell_press", 4, 10, 75),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 3, 14, 45),
                        ReadyExerciseSpec("overhead_dumbbell_tricep_ext", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Alt Vücut • Dambıl Güç",
                    titleEn = "Lower • Dumbbell Power",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("goblet_squat", 4, 12, 75),
                        ReadyExerciseSpec("romanian_deadlift_db", 4, 10, 75),
                        ReadyExerciseSpec("dumbbell_walking_lunge", 3, 12, 60),
                        ReadyExerciseSpec("sumo_dumbbell_squat", 3, 12, 60),
                        ReadyExerciseSpec("plank", 3, 45, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "Üst Vücut • Dambıl Çekiş",
                    titleEn = "Upper • Dumbbell Pull",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.BACK, MuscleCategory.BICEPS, MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("one_arm_dumbbell_row", 4, 10, 75),
                        ReadyExerciseSpec("arnold_press", 3, 10, 75),
                        ReadyExerciseSpec("dumbbell_bicep_curl", 4, 12, 60),
                        ReadyExerciseSpec("hammer_curl", 3, 12, 45),
                        ReadyExerciseSpec("concentration_curl", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Tüm Vücut & Core Bitiriş",
                    titleEn = "Full Body & Core Finisher",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.LEGS, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("dumbbell_thruster", 4, 10, 75),
                        ReadyExerciseSpec("bulgarian_split_squat", 3, 10, 60),
                        ReadyExerciseSpec("dumbbell_farmers_walk", 3, 12, 60),
                        ReadyExerciseSpec("russian_twist", 3, 20, 45),
                        ReadyExerciseSpec("bicycle_crunch", 3, 20, 30)
                    )
                )
            )
        ),

        // 6. Hybrid 4-Day (2 Gym + 2 Home)
        ReadyWorkoutTemplate(
            id = "ready_hybrid_4d",
            titleTr = "Hibrit 4 Gün (2 Salon + 2 Ev)",
            titleEn = "Hybrid 4-Day (2 Gym + 2 Home)",
            taglineTr = "Yoğun haftalar için akıllı salon + ev dengesi",
            taglineEn = "Smart Gym + Home rhythm for busy schedules",
            descriptionTr = "Salona gidemediğin günlerde ritmini bozma: 2 ağır salon günü + 2 pratik ev antrenmanı.",
            descriptionEn = "Never miss a week: pair 2 heavy gym compound days with 2 convenient home toning sessions.",
            badgeTr = "Hibrit",
            badgeEn = "Hybrid",
            isFeatured = false,
            accentHex = 0xFF06B6D4,
            secondaryAccentHex = 0xFF3B82F6,
            environment = TrainingEnvironment.HYBRID,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            splitType = WorkoutSplitType.UPPER_LOWER,
            sessionMinutes = 45,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            homeEquipmentPreset = WorkoutEquipment.defaultHomeEquipment,
            focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.LEGS, MuscleCategory.CORE),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Salon • Üst Vücut Güç",
                    titleEn = "Gym • Upper Strength",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("bench_press", 4, 8, 90),
                        ReadyExerciseSpec("lat_pulldown", 4, 10, 75),
                        ReadyExerciseSpec("seated_cable_row", 3, 12, 60),
                        ReadyExerciseSpec("shoulder_press_machine", 3, 10, 75),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Ev • Alt Vücut & Core",
                    titleEn = "Home • Lower & Core",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("goblet_squat", 4, 12, 60),
                        ReadyExerciseSpec("romanian_deadlift_db", 3, 12, 60),
                        ReadyExerciseSpec("glute_bridge", 3, 15, 45),
                        ReadyExerciseSpec("mountain_climbers", 3, 20, 30),
                        ReadyExerciseSpec("plank", 3, 45, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Salon • Bacak & Kalça",
                    titleEn = "Gym • Legs & Glutes",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_back_squat", 4, 8, 105),
                        ReadyExerciseSpec("leg_press", 3, 12, 75),
                        ReadyExerciseSpec("leg_curl", 3, 12, 60),
                        ReadyExerciseSpec("barbell_hip_thrust", 3, 10, 90),
                        ReadyExerciseSpec("standing_calf_raise", 3, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 5,
                    titleTr = "Ev • Üst Vücut & Kol",
                    titleEn = "Home • Upper & Arms",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.BICEPS),
                    exercises = listOf(
                        ReadyExerciseSpec("push_up", 3, 14, 45),
                        ReadyExerciseSpec("one_arm_dumbbell_row", 3, 12, 60),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 3, 14, 45),
                        ReadyExerciseSpec("dumbbell_bicep_curl", 3, 12, 45),
                        ReadyExerciseSpec("bicycle_crunch", 3, 20, 30)
                    )
                )
            )
        ),

        // 7. Glute & Leg Sculpt (4-Day Gym)
        ReadyWorkoutTemplate(
            id = "ready_glute_leg_sculpt_4d",
            titleTr = "Kalça & Bacak Şekillendirme",
            titleEn = "Glute & Leg Sculpt",
            taglineTr = "Alt vücut öncelikli estetik ve sıkılaşma",
            taglineEn = "Lower-body focused sculpting & tone",
            descriptionTr = "Haftada 2 yoğun kalça/bacak günü, 1 üst vücut sıkılaşma ve 1 core & kardiyo günü ile ideal oran.",
            descriptionEn = "2 dedicated glute & leg sculpting days paired with upper-body toning and core conditioning.",
            badgeTr = "Şekillenme",
            badgeEn = "Sculpt",
            isFeatured = false,
            accentHex = 0xFFEC4899,
            secondaryAccentHex = 0xFFA855F7,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.INTERMEDIATE,
            splitType = WorkoutSplitType.CUSTOM,
            sessionMinutes = 45,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            focusMuscles = listOf(MuscleCategory.GLUTES, MuscleCategory.LEGS, MuscleCategory.CORE),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Kalça & Arka Bacak",
                    titleEn = "Glutes & Hamstrings",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.GLUTES, MuscleCategory.LEGS),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_hip_thrust", 4, 10, 90),
                        ReadyExerciseSpec("romanian_deadlift_db", 4, 10, 75),
                        ReadyExerciseSpec("cable_glute_kickback", 3, 14, 45),
                        ReadyExerciseSpec("hip_abductor_machine", 3, 16, 45),
                        ReadyExerciseSpec("leg_curl", 3, 12, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Üst Vücut Sıkılaşma",
                    titleEn = "Upper Body Tone",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BACK, MuscleCategory.SHOULDERS, MuscleCategory.CHEST),
                    exercises = listOf(
                        ReadyExerciseSpec("lat_pulldown", 3, 12, 60),
                        ReadyExerciseSpec("incline_dumbbell_press", 3, 12, 60),
                        ReadyExerciseSpec("seated_cable_row", 3, 12, 60),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 3, 14, 45),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "Bacak & Kalça Güç",
                    titleEn = "Quads & Glute Power",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES),
                    exercises = listOf(
                        ReadyExerciseSpec("smith_squat", 4, 10, 90),
                        ReadyExerciseSpec("bulgarian_split_squat", 3, 10, 75),
                        ReadyExerciseSpec("leg_press", 3, 12, 75),
                        ReadyExerciseSpec("hip_adductor_machine", 3, 15, 45),
                        ReadyExerciseSpec("hip_abductor_machine", 3, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 5,
                    titleTr = "Core, Bel & Kardiyo",
                    titleEn = "Core, Posture & Cardio",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CORE, MuscleCategory.CARDIO, MuscleCategory.GLUTES),
                    exercises = listOf(
                        ReadyExerciseSpec("incline_treadmill_walk", 1, 20, 30),
                        ReadyExerciseSpec("captains_chair_knee_raise", 3, 14, 45),
                        ReadyExerciseSpec("cable_woodchop", 3, 12, 45),
                        ReadyExerciseSpec("back_hyperextension", 3, 14, 45),
                        ReadyExerciseSpec("plank", 3, 45, 45)
                    )
                )
            )
        ),

        // 8. 30-Min Express Fit & Abs (Home)
        ReadyWorkoutTemplate(
            id = "ready_express_30m_home",
            titleTr = "30 Dk Ekspres Fit & Karın",
            titleEn = "30-Min Express Fit & Abs",
            taglineTr = "Vakti kısıtlı olanlar için kısa ve etkili",
            taglineEn = "Fast, effective workouts for busy days",
            descriptionTr = "Günde yalnızca 25-30 dakika ayırarak formda kal, core bölgesini sıkılaştır ve enerjini yükselt.",
            descriptionEn = "Stay lean, energized, and strong in just 25-30 minutes per session from your living room.",
            badgeTr = "Hızlı 30 Dk",
            badgeEn = "Quick 30 Min",
            isFeatured = false,
            accentHex = 0xFFF59E0B,
            secondaryAccentHex = 0xFFF97316,
            environment = TrainingEnvironment.HOME,
            goal = FitnessGoal.MAINTAIN,
            level = WorkoutExperienceLevel.BEGINNER,
            splitType = WorkoutSplitType.HOME_SCULPT,
            sessionMinutes = 30,
            equipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT),
            homeEquipmentPreset = setOf(WorkoutEquipment.BODYWEIGHT, WorkoutEquipment.EXERCISE_MAT),
            focusMuscles = listOf(MuscleCategory.CORE, MuscleCategory.FULL_BODY, MuscleCategory.CARDIO),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Ekspres Tüm Vücut",
                    titleEn = "Express Full Body",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("jumping_jacks", 2, 30, 30),
                        ReadyExerciseSpec("bodyweight_squat", 3, 15, 40),
                        ReadyExerciseSpec("push_up", 3, 10, 40),
                        ReadyExerciseSpec("plank", 3, 40, 30)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Ekspres Karın & Core",
                    titleEn = "Express Abs & Core",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("bicycle_crunch", 3, 20, 30),
                        ReadyExerciseSpec("dead_bug", 3, 16, 30),
                        ReadyExerciseSpec("russian_twist", 3, 20, 30),
                        ReadyExerciseSpec("side_plank", 3, 30, 30)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Ekspres Alt Vücut",
                    titleEn = "Express Lower Body",
                    environment = TrainingEnvironment.HOME,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES),
                    exercises = listOf(
                        ReadyExerciseSpec("bodyweight_reverse_lunge", 3, 12, 40),
                        ReadyExerciseSpec("glute_bridge", 3, 16, 40),
                        ReadyExerciseSpec("wall_sit", 3, 40, 40),
                        ReadyExerciseSpec("mountain_climbers", 3, 20, 30)
                    )
                )
            )
        ),

        // 9. Classic 5-Day Bro Split (Aesthetic Bodybuilding)
        ReadyWorkoutTemplate(
            id = "ready_bro_split_5d",
            titleTr = "5 Gün Estetik Bölge Split",
            titleEn = "5-Day Classic Aesthetic Split",
            taglineTr = "Her gün tek büyük bölgeye tam odaklanma",
            taglineEn = "Dedicated single-bodypart focus every day",
            descriptionTr = "Göğüs, Sırt, Omuz, Bacak ve Kol/Karın günleriyle her kas grubuna tam pompa ve detay çalışması.",
            descriptionEn = "Dedicate each training day to Chest, Back, Shoulders, Legs, and Arms & Abs for maximum detail.",
            badgeTr = "Klasik 5 Gün",
            badgeEn = "Classic 5-Day",
            isFeatured = false,
            accentHex = 0xFFEF4444,
            secondaryAccentHex = 0xFFF59E0B,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BUILD_MUSCLE,
            level = WorkoutExperienceLevel.ADVANCED,
            splitType = WorkoutSplitType.CUSTOM,
            sessionMinutes = 55,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            focusMuscles = listOf(MuscleCategory.CHEST, MuscleCategory.BACK, MuscleCategory.SHOULDERS, MuscleCategory.LEGS, MuscleCategory.BICEPS),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Göğüs Günü",
                    titleEn = "Chest Day",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CHEST),
                    exercises = listOf(
                        ReadyExerciseSpec("bench_press", 4, 8, 90),
                        ReadyExerciseSpec("incline_dumbbell_press", 4, 10, 75),
                        ReadyExerciseSpec("chest_press_machine", 3, 12, 60),
                        ReadyExerciseSpec("pec_deck_fly", 3, 14, 60),
                        ReadyExerciseSpec("cable_fly", 3, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Sırt Günü",
                    titleEn = "Back Day",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BACK),
                    exercises = listOf(
                        ReadyExerciseSpec("lat_pulldown", 4, 10, 75),
                        ReadyExerciseSpec("barbell_row", 4, 8, 90),
                        ReadyExerciseSpec("seated_cable_row", 3, 12, 60),
                        ReadyExerciseSpec("straight_arm_pulldown", 3, 14, 45),
                        ReadyExerciseSpec("back_hyperextension", 3, 12, 60)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 2,
                    titleTr = "Omuz Günü",
                    titleEn = "Shoulders Day",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_overhead_press", 4, 8, 90),
                        ReadyExerciseSpec("arnold_press", 3, 10, 75),
                        ReadyExerciseSpec("dumbbell_lateral_raise", 4, 15, 45),
                        ReadyExerciseSpec("cable_face_pull", 3, 15, 45),
                        ReadyExerciseSpec("reverse_pec_deck", 3, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "Bacak & Kalça Günü",
                    titleEn = "Legs & Glutes Day",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_back_squat", 4, 8, 120),
                        ReadyExerciseSpec("leg_press", 4, 12, 90),
                        ReadyExerciseSpec("romanian_deadlift_db", 3, 10, 75),
                        ReadyExerciseSpec("leg_extension", 3, 14, 60),
                        ReadyExerciseSpec("leg_curl", 3, 14, 60),
                        ReadyExerciseSpec("standing_calf_raise", 4, 15, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 4,
                    titleTr = "Kollar & Karın",
                    titleEn = "Arms & Abs",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BICEPS, MuscleCategory.TRICEPS, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("ez_bar_preacher_curl", 4, 10, 60),
                        ReadyExerciseSpec("ez_bar_skull_crusher", 4, 10, 60),
                        ReadyExerciseSpec("hammer_curl", 3, 12, 45),
                        ReadyExerciseSpec("tricep_rope_pushdown", 3, 12, 45),
                        ReadyExerciseSpec("hanging_leg_raise", 3, 12, 45),
                        ReadyExerciseSpec("ab_machine_crunch", 3, 15, 45)
                    )
                )
            )
        ),

        // 10. Athletic Strength & Conditioning
        ReadyWorkoutTemplate(
            id = "ready_athletic_power_4d",
            titleTr = "Atletik Güç & Kondisyon",
            titleEn = "Athletic Power & Conditioning",
            taglineTr = "Bileşik kuvvet + patlayıcı kondisyon",
            taglineEn = "Compound strength + explosive conditioning",
            descriptionTr = "Squat, Deadlift, Press gibi ana güç hareketlerini kürek ve fonksiyonel kondisyonla birleştiren atletik plan.",
            descriptionEn = "Combine heavy compound lifts (Squat, Deadlift, Press) with rowing and athletic conditioning.",
            badgeTr = "Atletik",
            badgeEn = "Athletic",
            isFeatured = false,
            accentHex = 0xFF22C55E,
            secondaryAccentHex = 0xFF0EA5E9,
            environment = TrainingEnvironment.GYM,
            goal = FitnessGoal.BODY_RECOMP,
            level = WorkoutExperienceLevel.ADVANCED,
            splitType = WorkoutSplitType.UPPER_LOWER,
            sessionMinutes = 50,
            equipmentPreset = WorkoutEquipment.fullGymEquipment,
            focusMuscles = listOf(MuscleCategory.FULL_BODY, MuscleCategory.LEGS, MuscleCategory.BACK, MuscleCategory.CARDIO),
            trainingDays = listOf(
                ReadyProgramDayTemplate(
                    dayIndex = 0,
                    titleTr = "Kuvvet A • Squat & İtiş",
                    titleEn = "Strength A • Squat & Push",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.CHEST, MuscleCategory.SHOULDERS),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_back_squat", 4, 6, 120),
                        ReadyExerciseSpec("bench_press", 4, 6, 105),
                        ReadyExerciseSpec("barbell_overhead_press", 3, 8, 90),
                        ReadyExerciseSpec("chest_dips", 3, 10, 60),
                        ReadyExerciseSpec("plank", 3, 60, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 1,
                    titleTr = "Kuvvet B • Deadlift & Çekiş",
                    titleEn = "Strength B • Deadlift & Pull",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.BACK, MuscleCategory.GLUTES, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_deadlift", 4, 5, 120),
                        ReadyExerciseSpec("pull_up", 4, 8, 90),
                        ReadyExerciseSpec("barbell_row", 3, 8, 90),
                        ReadyExerciseSpec("cable_face_pull", 3, 15, 45),
                        ReadyExerciseSpec("hanging_leg_raise", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 3,
                    titleTr = "Atletik Kondisyon & Core",
                    titleEn = "Athletic Conditioning & Core",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.CARDIO, MuscleCategory.FULL_BODY, MuscleCategory.CORE),
                    exercises = listOf(
                        ReadyExerciseSpec("rowing_machine", 1, 15, 45),
                        ReadyExerciseSpec("kettlebell_swing", 4, 15, 60),
                        ReadyExerciseSpec("dumbbell_thruster", 3, 12, 60),
                        ReadyExerciseSpec("dumbbell_farmers_walk", 3, 12, 60),
                        ReadyExerciseSpec("cable_woodchop", 3, 12, 45)
                    )
                ),
                ReadyProgramDayTemplate(
                    dayIndex = 5,
                    titleTr = "Atletik Alt Vücut & Kalça",
                    titleEn = "Athletic Lower & Posterior",
                    environment = TrainingEnvironment.GYM,
                    focusMuscles = listOf(MuscleCategory.LEGS, MuscleCategory.GLUTES, MuscleCategory.CARDIO),
                    exercises = listOf(
                        ReadyExerciseSpec("barbell_hip_thrust", 4, 8, 90),
                        ReadyExerciseSpec("bulgarian_split_squat", 3, 10, 75),
                        ReadyExerciseSpec("leg_curl", 3, 12, 60),
                        ReadyExerciseSpec("standing_calf_raise", 3, 15, 45),
                        ReadyExerciseSpec("incline_treadmill_walk", 1, 15, 30)
                    )
                )
            )
        )
    )

    fun byId(id: String): ReadyWorkoutTemplate? = all.firstOrNull { it.id == id }

    fun filterBy(category: ReadyProgramCategory): List<ReadyWorkoutTemplate> =
        all.filter { it.matchesCategory(category) }
}
