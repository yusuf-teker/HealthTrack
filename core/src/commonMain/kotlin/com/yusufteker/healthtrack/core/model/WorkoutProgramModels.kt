package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * Cloudflare R2 / CDN media configuration for Workout Program Builder visuals.
 * Reuses [MealPlannerMediaConfig.r2BaseUrl] (`equipment/` and `exercises/` prefixes).
 */
object WorkoutMediaConfig {
    var mediaVersion: Int = 3

    fun resolveMediaUrl(relativePath: String): String? {
        val base = MealPlannerMediaConfig.r2BaseUrl.trim().trimEnd('/')
        if (base.isEmpty() || relativePath.isBlank()) return null
        val cleanPath = relativePath.trim().trimStart('/')
        return "$base/$cleanPath?v=$mediaVersion"
    }
}

@Serializable
enum class MuscleCategory(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val accentHex: Long,
    val emoji: String
) {
    CHEST(
        id = "chest",
        labelTr = "Göğüs",
        labelEn = "Chest",
        accentHex = 0xFFEF4444,
        emoji = "💪"
    ),
    BACK(
        id = "back",
        labelTr = "Sırt",
        labelEn = "Back",
        accentHex = 0xFF3B82F6,
        emoji = "🦾"
    ),
    SHOULDERS(
        id = "shoulders",
        labelTr = "Omuz",
        labelEn = "Shoulders",
        accentHex = 0xFFF59E0B,
        emoji = "🏋️"
    ),
    BICEPS(
        id = "biceps",
        labelTr = "Biceps",
        labelEn = "Biceps",
        accentHex = 0xFF10B981,
        emoji = "💪"
    ),
    TRICEPS(
        id = "triceps",
        labelTr = "Triceps",
        labelEn = "Triceps",
        accentHex = 0xFF14B8A6,
        emoji = "⚡"
    ),
    LEGS(
        id = "legs",
        labelTr = "Bacak",
        labelEn = "Legs",
        accentHex = 0xFF8B5CF6,
        emoji = "🦵"
    ),
    GLUTES(
        id = "glutes",
        labelTr = "Kalça",
        labelEn = "Glutes",
        accentHex = 0xFFEC4899,
        emoji = "🍑"
    ),
    CORE(
        id = "core",
        labelTr = "Karın & Core",
        labelEn = "Core & Abs",
        accentHex = 0xFF06B6D4,
        emoji = "🎯"
    ),
    FULL_BODY(
        id = "full_body",
        labelTr = "Tüm Vücut",
        labelEn = "Full Body",
        accentHex = 0xFF22C55E,
        emoji = "🔥"
    ),
    CARDIO(
        id = "cardio",
        labelTr = "Kardiyo",
        labelEn = "Cardio",
        accentHex = 0xFFF97316,
        emoji = "🫀"
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
enum class TrainingEnvironment(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val emoji: String
) {
    GYM(
        id = "gym",
        labelTr = "Spor Salonu",
        labelEn = "Gym",
        subtitleTr = "Makine, kablo, halter ve tam istasyonlar",
        subtitleEn = "Machines, cables, barbells & full stations",
        emoji = "🏋️"
    ),
    HOME(
        id = "home",
        labelTr = "Evde",
        labelEn = "Home",
        subtitleTr = "Vücut ağırlığı, dambıl, bant ve ev ekipmanları",
        subtitleEn = "Bodyweight, dumbbells, bands & home gear",
        emoji = "🏠"
    ),
    HYBRID(
        id = "hybrid",
        labelTr = "Karışık (Hibrit)",
        labelEn = "Hybrid (Gym + Home)",
        subtitleTr = "Haftanın bazı günleri salon, bazı günleri ev",
        subtitleEn = "Choose Gym or Home per day of the week",
        emoji = "⚡"
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)
}

@Serializable
enum class EquipmentLocation {
    HOME,
    GYM,
    BOTH
}

@Serializable
enum class WorkoutEquipment(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val emoji: String,
    val accentHex: Long,
    val location: EquipmentLocation,
    val targetMuscles: Set<MuscleCategory>,
    val supportsWeightKg: Boolean,
    val defaultWeightStepKg: Double,
    val imagePath: String
) {
    BODYWEIGHT(
        id = "bodyweight",
        labelTr = "Vücut Ağırlığı",
        labelEn = "Bodyweight",
        subtitleTr = "Ekipmansız temel",
        subtitleEn = "Zero-gear essentials",
        emoji = "🤸",
        accentHex = 0xFF10B981,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.TRICEPS,
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES,
            MuscleCategory.CORE,
            MuscleCategory.FULL_BODY
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_bodyweight.webp"
    ),
    DUMBBELL(
        id = "dumbbell",
        labelTr = "Dambıl",
        labelEn = "Dumbbells",
        subtitleTr = "Çift / tek serbest ağırlık",
        subtitleEn = "Pair or single free weights",
        emoji = "🏋️",
        accentHex = 0xFF14B8A6,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.BICEPS,
            MuscleCategory.TRICEPS,
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES,
            MuscleCategory.CORE,
            MuscleCategory.FULL_BODY
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_dumbbell.webp"
    ),
    ADJUSTABLE_BENCH(
        id = "bench",
        labelTr = "Ayarlanabilir Sehpa",
        labelEn = "Adjustable Bench",
        subtitleTr = "Düz & eğimli press",
        subtitleEn = "Flat & incline presses",
        emoji = "🛋️",
        accentHex = 0xFF38BDF8,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.SHOULDERS,
            MuscleCategory.BACK,
            MuscleCategory.TRICEPS,
            MuscleCategory.LEGS,
            MuscleCategory.CORE
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_bench.webp"
    ),
    RESISTANCE_BAND(
        id = "resistance_band",
        labelTr = "Direnç Bandı",
        labelEn = "Resistance Band",
        subtitleTr = "Evde kontrollü gerilim",
        subtitleEn = "Portable tension training",
        emoji = "🎗️",
        accentHex = 0xFFF59E0B,
        location = EquipmentLocation.HOME,
        targetMuscles = setOf(
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.BICEPS,
            MuscleCategory.TRICEPS,
            MuscleCategory.GLUTES,
            MuscleCategory.LEGS
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_resistance_band.webp"
    ),
    PULLUP_BAR(
        id = "pullup_bar",
        labelTr = "Barfiks Barı",
        labelEn = "Pull-Up Bar",
        subtitleTr = "Sırt & karın çekişi",
        subtitleEn = "Upper back & hanging core",
        emoji = "🧗",
        accentHex = 0xFF3B82F6,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.BACK,
            MuscleCategory.BICEPS,
            MuscleCategory.CORE
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_pullup_bar.webp"
    ),
    KETTLEBELL(
        id = "kettlebell",
        labelTr = "Kettlebell",
        labelEn = "Kettlebell",
        subtitleTr = "Patlayıcı kalça & kondisyon",
        subtitleEn = "Ballistic glutes & conditioning",
        emoji = "🔔",
        accentHex = 0xFFF97316,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.GLUTES,
            MuscleCategory.LEGS,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.CORE,
            MuscleCategory.FULL_BODY,
            MuscleCategory.CARDIO
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 4.0,
        imagePath = "equipment/eq_kettlebell.webp"
    ),
    EXERCISE_MAT(
        id = "mat",
        labelTr = "Egzersiz Matı",
        labelEn = "Exercise Mat",
        subtitleTr = "Core, kalça & esneme",
        subtitleEn = "Core, glute & floor work",
        emoji = "🧘",
        accentHex = 0xFF06B6D4,
        location = EquipmentLocation.HOME,
        targetMuscles = setOf(
            MuscleCategory.CORE,
            MuscleCategory.GLUTES,
            MuscleCategory.FULL_BODY
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_mat.webp"
    ),
    HOME_CARDIO(
        id = "home_cardio",
        labelTr = "Koşu Bandı / Bisiklet",
        labelEn = "Treadmill / Bike",
        subtitleTr = "Ev & salon kardiyo",
        subtitleEn = "Incline walk & cycling",
        emoji = "🏃",
        accentHex = 0xFFEF4444,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.CARDIO,
            MuscleCategory.LEGS
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_home_cardio.webp"
    ),
    BARBELL(
        id = "barbell",
        labelTr = "Halter (Barbell)",
        labelEn = "Barbell",
        subtitleTr = "Ana bileşik güç hareketleri",
        subtitleEn = "Compound strength lifts",
        emoji = "🏋️‍♂️",
        accentHex = 0xFFEF4444,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.BICEPS,
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES,
            MuscleCategory.FULL_BODY
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_barbell.webp"
    ),
    CABLE_TOWER(
        id = "cable",
        labelTr = "Cable / Makara İstasyonu",
        labelEn = "Cable Tower",
        subtitleTr = "Sabit gerilim izolasyon",
        subtitleEn = "Constant-tension isolation",
        emoji = "🔗",
        accentHex = 0xFF14B8A6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS,
            MuscleCategory.BICEPS,
            MuscleCategory.TRICEPS,
            MuscleCategory.CORE
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_cable.webp"
    ),
    SMITH_MACHINE(
        id = "smith_machine",
        labelTr = "Smith Machine",
        labelEn = "Smith Machine",
        subtitleTr = "Raylı güvenli bar",
        subtitleEn = "Guided barbell track",
        emoji = "🔩",
        accentHex = 0xFF8B5CF6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.SHOULDERS,
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_smith_machine.webp"
    ),
    LAT_PULLDOWN(
        id = "lat_pulldown",
        labelTr = "Lat Pulldown",
        labelEn = "Lat Pulldown",
        subtitleTr = "Sırt genişliği makinesi",
        subtitleEn = "Vertical back pull machine",
        emoji = "🔽",
        accentHex = 0xFF3B82F6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.BACK,
            MuscleCategory.BICEPS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_lat_pulldown.webp"
    ),
    CHEST_PRESS_MACHINE(
        id = "chest_press",
        labelTr = "Chest Press Makinesi",
        labelEn = "Chest Press Machine",
        subtitleTr = "Oturarak göğüs itişi",
        subtitleEn = "Guided chest press stack",
        emoji = "🛡️",
        accentHex = 0xFFEF4444,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.TRICEPS,
            MuscleCategory.SHOULDERS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_chest_press.webp"
    ),
    LEG_PRESS(
        id = "leg_press",
        labelTr = "Leg Press",
        labelEn = "Leg Press",
        subtitleTr = "Yüksek bacak itişi",
        subtitleEn = "Heavy quad & glute press",
        emoji = "🦵",
        accentHex = 0xFF8B5CF6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 10.0,
        imagePath = "equipment/eq_leg_press.webp"
    ),
    LEG_EXT_CURL(
        id = "leg_ext_curl",
        labelTr = "Leg Extension / Curl",
        labelEn = "Leg Extension / Curl",
        subtitleTr = "Ön & arka bacak izolasyon",
        subtitleEn = "Quad & hamstring isolation",
        emoji = "🦿",
        accentHex = 0xFFA855F7,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.LEGS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_leg_ext_curl.webp"
    ),
    SEATED_ROW_MACHINE(
        id = "seated_row",
        labelTr = "Seated Row Makinesi",
        labelEn = "Seated Row Machine",
        subtitleTr = "Orta sırt kalınlığı",
        subtitleEn = "Horizontal back row stack",
        emoji = "🚣",
        accentHex = 0xFF2563EB,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.BACK,
            MuscleCategory.BICEPS,
            MuscleCategory.SHOULDERS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_seated_row.webp"
    ),
    SHOULDER_PRESS_MACHINE(
        id = "shoulder_press",
        labelTr = "Shoulder Press Makinesi",
        labelEn = "Shoulder Press Machine",
        subtitleTr = "Omuz itiş istasyonu",
        subtitleEn = "Guided overhead shoulder press",
        emoji = "⬆️",
        accentHex = 0xFFF59E0B,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.SHOULDERS,
            MuscleCategory.TRICEPS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_shoulder_press.webp"
    ),
    SQUAT_RACK(
        id = "squat_rack",
        labelTr = "Squat Rack",
        labelEn = "Squat Rack",
        subtitleTr = "Ağır squat & rack çekişleri",
        subtitleEn = "Barbell rack & safety pins",
        emoji = "🏛️",
        accentHex = 0xFF7C3AED,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.LEGS,
            MuscleCategory.GLUTES,
            MuscleCategory.BACK,
            MuscleCategory.SHOULDERS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_squat_rack.webp"
    ),
    PEC_DECK(
        id = "pec_deck",
        labelTr = "Pec Deck (Butterfly)",
        labelEn = "Pec Deck Fly Machine",
        subtitleTr = "Göğüs sıkıştırma & arka omuz",
        subtitleEn = "Chest fly & rear delt isolation",
        emoji = "🦋",
        accentHex = 0xFFEF4444,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.SHOULDERS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_pec_deck.webp"
    ),
    HIP_ABDUCTOR_ADDUCTOR(
        id = "hip_abductor",
        labelTr = "İç / Dış Bacak Makinesi",
        labelEn = "Hip Abductor / Adductor",
        subtitleTr = "Kalça & iç bacak istasyonu",
        subtitleEn = "Outer glutes & inner thigh",
        emoji = "🍑",
        accentHex = 0xFFEC4899,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.GLUTES,
            MuscleCategory.LEGS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_hip_abductor.webp"
    ),
    CALF_MACHINE(
        id = "calf_machine",
        labelTr = "Calf Raise Makinesi",
        labelEn = "Calf Raise Machine",
        subtitleTr = "Alt bacak & baldır kuvveti",
        subtitleEn = "Standing & seated calf builder",
        emoji = "🦶",
        accentHex = 0xFF8B5CF6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.LEGS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_calf_machine.webp"
    ),
    HYPEREXTENSION_BENCH(
        id = "hyperextension",
        labelTr = "Bel & Sırt Sehpası",
        labelEn = "Hyperextension Bench",
        subtitleTr = "Alt sırt & kalça güçlendirme",
        subtitleEn = "Lower back & posterior chain",
        emoji = "🌀",
        accentHex = 0xFF3B82F6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.BACK,
            MuscleCategory.GLUTES,
            MuscleCategory.CORE
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_hyperextension.webp"
    ),
    DIP_STATION(
        id = "dip_station",
        labelTr = "Dips & Karın İstasyonu",
        labelEn = "Dip & Captain's Chair",
        subtitleTr = "Dips, destekli barfiks & bacak kaldırma",
        subtitleEn = "Dips, pull-up & leg raise tower",
        emoji = "🏗️",
        accentHex = 0xFF14B8A6,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CHEST,
            MuscleCategory.TRICEPS,
            MuscleCategory.CORE,
            MuscleCategory.BACK
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_dip_station.webp"
    ),
    EZ_BAR_PREACHER(
        id = "ez_bar",
        labelTr = "Z-Bar & Scott Sehpası",
        labelEn = "EZ-Bar & Preacher Bench",
        subtitleTr = "Bilek dostu biceps & triceps",
        subtitleEn = "Ergonomic curls & skull crushers",
        emoji = "〰️",
        accentHex = 0xFF10B981,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.BICEPS,
            MuscleCategory.TRICEPS
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 2.5,
        imagePath = "equipment/eq_ez_bar.webp"
    ),
    AB_CRUNCH_MACHINE(
        id = "ab_machine",
        labelTr = "Karın Makinesi & Mekik",
        labelEn = "Ab Crunch Machine",
        subtitleTr = "Ağırlıklı karın & mekik sehpası",
        subtitleEn = "Weighted crunch & decline bench",
        emoji = "🎯",
        accentHex = 0xFF06B6D4,
        location = EquipmentLocation.GYM,
        targetMuscles = setOf(
            MuscleCategory.CORE
        ),
        supportsWeightKg = true,
        defaultWeightStepKg = 5.0,
        imagePath = "equipment/eq_ab_machine.webp"
    ),
    ELLIPTICAL_ROWER(
        id = "elliptical_rower",
        labelTr = "Eliptik Bisiklet",
        labelEn = "Elliptical Bike",
        subtitleTr = "Eklem dostu ev & salon kardiyosu",
        subtitleEn = "Low-impact home & gym cardio",
        emoji = "🚴",
        accentHex = 0xFFF97316,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.CARDIO,
            MuscleCategory.LEGS,
            MuscleCategory.FULL_BODY
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_elliptical_rower.webp"
    ),
    ROWING_MACHINE(
        id = "rowing_machine",
        labelTr = "Kürek Makinesi",
        labelEn = "Rowing Machine",
        subtitleTr = "Tüm vücut kardiyo, sırt & bacak",
        subtitleEn = "Full-body cardio, back & legs",
        emoji = "🚣",
        accentHex = 0xFF0EA5E9,
        location = EquipmentLocation.BOTH,
        targetMuscles = setOf(
            MuscleCategory.FULL_BODY,
            MuscleCategory.CARDIO,
            MuscleCategory.BACK,
            MuscleCategory.LEGS,
            MuscleCategory.CORE
        ),
        supportsWeightKg = false,
        defaultWeightStepKg = 0.0,
        imagePath = "equipment/eq_rowing_machine.webp"
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    fun primaryTargetMuscle(): MuscleCategory = targetMuscles.firstOrNull() ?: MuscleCategory.FULL_BODY

    companion object {
        val defaultHomeEquipment: Set<WorkoutEquipment> = setOf(
            BODYWEIGHT,
            DUMBBELL,
            RESISTANCE_BAND,
            EXERCISE_MAT
        )

        val fullGymEquipment: Set<WorkoutEquipment> = setOf(
            BODYWEIGHT,
            DUMBBELL,
            ADJUSTABLE_BENCH,
            PULLUP_BAR,
            EXERCISE_MAT,
            HOME_CARDIO,
            BARBELL,
            CABLE_TOWER,
            SMITH_MACHINE,
            LAT_PULLDOWN,
            CHEST_PRESS_MACHINE,
            LEG_PRESS,
            LEG_EXT_CURL,
            SEATED_ROW_MACHINE,
            SHOULDER_PRESS_MACHINE,
            SQUAT_RACK,
            PEC_DECK,
            HIP_ABDUCTOR_ADDUCTOR,
            CALF_MACHINE,
            HYPEREXTENSION_BENCH,
            DIP_STATION,
            EZ_BAR_PREACHER,
            AB_CRUNCH_MACHINE,
            ELLIPTICAL_ROWER,
            ROWING_MACHINE
        )

        val defaultGymEquipment: Set<WorkoutEquipment> = fullGymEquipment

        val basicGymEquipment: Set<WorkoutEquipment> = setOf(
            BODYWEIGHT,
            DUMBBELL,
            ADJUSTABLE_BENCH,
            BARBELL,
            CABLE_TOWER,
            LAT_PULLDOWN,
            CHEST_PRESS_MACHINE,
            LEG_PRESS,
            SEATED_ROW_MACHINE,
            SHOULDER_PRESS_MACHINE
        )

        val defaultHybridEquipment: Set<WorkoutEquipment> =
            defaultHomeEquipment + defaultGymEquipment

        fun forEnvironment(environment: TrainingEnvironment): List<WorkoutEquipment> = when (environment) {
            TrainingEnvironment.HOME -> entries.filter {
                it.location == EquipmentLocation.HOME || it.location == EquipmentLocation.BOTH
            }
            TrainingEnvironment.GYM -> entries.toList()
            TrainingEnvironment.HYBRID -> entries.toList()
        }
    }
}

@Serializable
enum class BreathingPattern(
    val guideTr: String,
    val guideEn: String
) {
    /**
     * Eccentric lowering/stretching (Start -> Peak): INHALE (breath bar fills 0% -> 100%).
     * Concentric lifting/pushing (Peak -> Start): EXHALE (breath bar empties 100% -> 0%).
     */
    INHALE_TO_PEAK_EXHALE_RETURN(
        guideTr = "İnerken / esnerken nefes al • İterken / kalkarken nefes ver",
        guideEn = "Inhale while lowering • Exhale as you press or stand up"
    ),

    /**
     * Concentric pulling/lifting/squeezing (Start -> Peak): EXHALE (breath bar empties 100% -> 0%).
     * Eccentric lowering (Peak -> Start): INHALE (breath bar fills 0% -> 100%).
     */
    EXHALE_TO_PEAK_INHALE_RETURN(
        guideTr = "Çekerken / sıkarken nefes ver • Başlangıca dönerken nefes al",
        guideEn = "Exhale on effort/pull • Inhale slowly as you return"
    ),

    /**
     * Isometric holds and steady-state cardio: continuous smooth breathing.
     */
    STEADY_RHYTHMIC(
        guideTr = "Nefesini tutmadan ritmik ve kesintisiz al-ver",
        guideEn = "Keep a steady, rhythmic breathing flow without holding breath"
    );

    fun localizedGuide(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(guideTr, guideEn, language)
}

@Serializable
enum class ExerciseWeightMode(
    val labelTr: String,
    val labelEn: String
) {
    MACHINE_STACK("Makine kg", "Machine kg"),
    DUMBBELL_EACH("Tek dambıl kg", "Each dumbbell kg"),
    BARBELL_TOTAL("Toplam bar kg", "Total barbell kg"),
    BODYWEIGHT("Vücut ağırlığı", "Bodyweight"),
    BAND("Direnç bandı", "Resistance band"),
    DURATION_ONLY("Süre bazlı", "Time based");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
data class ExerciseDefinition(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val primaryMuscle: MuscleCategory,
    val secondaryMuscles: Set<MuscleCategory> = emptySet(),
    val supportedEnvironments: Set<TrainingEnvironment>,
    val requiredEquipment: Set<WorkoutEquipment>,
    val weightMode: ExerciseWeightMode,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultRestSeconds: Int,
    val defaultStartingWeightKg: Double? = null,
    val metValue: Double = 5.0,
    val formCueTr: String,
    val formCueEn: String,
    val startPoseLabelTr: String,
    val startPoseLabelEn: String,
    val midPoseLabelTr: String = "Geçiş",
    val midPoseLabelEn: String = "Mid Transition",
    val peakPoseLabelTr: String,
    val peakPoseLabelEn: String,
    val breathingPattern: BreathingPattern = BreathingPattern.EXHALE_TO_PEAK_INHALE_RETURN,
    val inhaleDurationMs: Int = 2500,
    val exhaleDurationMs: Int = 1900,
    val alternativeIds: List<String> = emptyList(),
    val spritePath: String = "exercises/ex_$id.webp"
) {
    val repCycleDurationMs: Int
        get() = (inhaleDurationMs + exhaleDurationMs).coerceAtLeast(1600)

    val allMuscles: Set<MuscleCategory>
        get() = secondaryMuscles + primaryMuscle

    fun localizedName(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(nameTr, nameEn, language)

    fun localizedFormCue(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(formCueTr, formCueEn, language)

    fun localizedStartPose(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(startPoseLabelTr, startPoseLabelEn, language)

    fun localizedMidPose(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(midPoseLabelTr, midPoseLabelEn, language)

    fun localizedPeakPose(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(peakPoseLabelTr, peakPoseLabelEn, language)

    fun isCompatibleWith(
        availableEquipment: Set<WorkoutEquipment>,
        environment: TrainingEnvironment
    ): Boolean {
        val envMatch = environment == TrainingEnvironment.HYBRID || environment in supportedEnvironments
        if (!envMatch) return false
        val effectiveEquipment = availableEquipment + WorkoutEquipment.BODYWEIGHT
        return requiredEquipment.all { it in effectiveEquipment }
    }
}

@Serializable
enum class WorkoutProgramDuration(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val weekCount: Int
) {
    WEEKLY("weekly", "Haftalık (1 Hafta)", "Weekly (1 Week)", 1),
    MONTHLY("monthly", "Aylık (4 Haftalık Blok)", "Monthly (4-Week Block)", 4);

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
enum class ProgramCreationMode(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val subtitleTr: String,
    val subtitleEn: String
) {
    AI_SMART(
        id = "ai_smart",
        labelTr = "Akıllı Program",
        labelEn = "Smart Builder",
        subtitleTr = "Hedef, seviye ve ekipmanına göre otomatik dengeli plan",
        subtitleEn = "Auto-balanced plan tailored to your goal, level & gear"
    ),
    MANUAL(
        id = "manual",
        labelTr = "Manuel Oluştur",
        labelEn = "Manual Builder",
        subtitleTr = "Günleri ve hareketleri sıfırdan kendin seç",
        subtitleEn = "Pick your own training days & exercises from scratch"
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)
}

@Serializable
enum class WorkoutExperienceLevel(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val setsBonus: Int,
    val weightMultiplier: Double
) {
    BEGINNER("beginner", "Başlangıç", "Beginner", 0, 0.75),
    INTERMEDIATE("intermediate", "Orta", "Intermediate", 0, 1.0),
    ADVANCED("advanced", "İleri", "Advanced", 1, 1.25);

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
enum class WorkoutSplitType(
    val id: String,
    val labelTr: String,
    val labelEn: String
) {
    FULL_BODY("full_body", "Tüm Vücut (Full Body)", "Full Body"),
    UPPER_LOWER("upper_lower", "Üst / Alt Vücut", "Upper / Lower"),
    PUSH_PULL_LEGS("ppl", "İtiş / Çekiş / Bacak", "Push / Pull / Legs"),
    HOME_SCULPT("home_sculpt", "Evde Şekillenme & Güç", "Home Sculpt & Strength"),
    CUSTOM("custom", "Özel Program", "Custom Split");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
data class EquipmentInventory(
    val environment: TrainingEnvironment = TrainingEnvironment.GYM,
    val homeEquipment: Set<WorkoutEquipment> = WorkoutEquipment.defaultHomeEquipment,
    val gymEquipment: Set<WorkoutEquipment> = WorkoutEquipment.defaultGymEquipment,
    val homeDumbbellWeightsKg: List<Double> = listOf(5.0, 7.5, 10.0, 15.0),
    val homeKettlebellWeightsKg: List<Double> = listOf(8.0, 12.0),
    val dayEnvironments: Map<Int, TrainingEnvironment> = mapOf(
        0 to TrainingEnvironment.GYM,
        1 to TrainingEnvironment.HOME,
        2 to TrainingEnvironment.GYM,
        3 to TrainingEnvironment.HOME,
        4 to TrainingEnvironment.GYM,
        5 to TrainingEnvironment.HOME,
        6 to TrainingEnvironment.HOME
    ),
    val restDayIndices: Set<Int> = emptySet(),
    val favoriteEquipment: Set<WorkoutEquipment> = emptySet(),
    val equipmentWeightsKg: Map<String, Double> = emptyMap(),
    val dayMuscleFocus: Map<Int, Set<MuscleCategory>> = emptyMap()
) {
    fun isRestDay(dayIndex: Int): Boolean = dayIndex in restDayIndices

    fun activeTrainingDayCount(): Int = (0..6).count { it !in restDayIndices }
    fun equipmentForDay(dayIndex: Int): Pair<TrainingEnvironment, Set<WorkoutEquipment>> {
        val dayEnv = when (environment) {
            TrainingEnvironment.GYM -> TrainingEnvironment.GYM
            TrainingEnvironment.HOME -> TrainingEnvironment.HOME
            TrainingEnvironment.HYBRID -> {
                val mapped = dayEnvironments[dayIndex]
                if (mapped == TrainingEnvironment.HOME || mapped == TrainingEnvironment.GYM) mapped
                else if (dayIndex % 2 == 0) TrainingEnvironment.GYM else TrainingEnvironment.HOME
            }
        }
        val rawGear = when (dayEnv) {
            TrainingEnvironment.HOME -> homeEquipment
            TrainingEnvironment.GYM -> gymEquipment
            TrainingEnvironment.HYBRID -> gymEquipment + homeEquipment
        }
        val gear = rawGear.ifEmpty { setOf(WorkoutEquipment.BODYWEIGHT) }
        return dayEnv to gear
    }

    fun combinedEquipment(): Set<WorkoutEquipment> {
        val raw = when (environment) {
            TrainingEnvironment.HOME -> homeEquipment
            TrainingEnvironment.GYM -> gymEquipment
            TrainingEnvironment.HYBRID -> homeEquipment + gymEquipment
        }
        return raw.ifEmpty { setOf(WorkoutEquipment.BODYWEIGHT) }
    }

    fun snapHomeWeight(
        targetKg: Double?,
        equipment: Set<WorkoutEquipment>
    ): Double? {
        if (targetKg == null) return null
        val pool = when {
            WorkoutEquipment.KETTLEBELL in equipment && WorkoutEquipment.DUMBBELL !in equipment ->
                homeKettlebellWeightsKg
            else -> homeDumbbellWeightsKg
        }.sorted()
        if (pool.isEmpty()) return targetKg
        return pool.minByOrNull { abs(it - targetKg) } ?: targetKg
    }
}

@Serializable
data class PlannedExercise(
    val id: String,
    val exerciseId: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double? = null,
    val restSeconds: Int = 60,
    val notes: String? = null
) {
    fun formattedWeight(language: AppLanguage = LocalizationManager.currentLanguage): String? {
        val w = weightKg ?: return null
        val formatted = if (abs(w - w.roundToInt()) < 0.05) {
            w.roundToInt().toString()
        } else {
            ((round(w * 10.0)) / 10.0).toString()
        }
        return "$formatted kg"
    }
}

private val GENERIC_WORKOUT_DAY_TR_REGEX = Regex("^Antrenman Günü\\s*\\d*$", RegexOption.IGNORE_CASE)
private val GENERIC_WORKOUT_DAY_EN_REGEX = Regex("^Workout Day\\s*\\d*$", RegexOption.IGNORE_CASE)

@Serializable
data class PlannedWorkoutDay(
    val dayIndex: Int,
    val titleTr: String,
    val titleEn: String,
    val isRestDay: Boolean = false,
    val environment: TrainingEnvironment = TrainingEnvironment.GYM,
    val exercises: List<PlannedExercise> = emptyList(),
    val loggedDatesIso: Set<String> = emptySet()
) {
    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun displayTitle(
        dayMuscleFocus: Set<MuscleCategory>? = null,
        language: AppLanguage = LocalizationManager.currentLanguage,
        catalog: ExerciseCatalog = ExerciseCatalog
    ): String {
        if (isRestDay) return localizedTitle(language)
        val isGenericFallback = titleTr.isBlank() ||
            titleTr.matches(GENERIC_WORKOUT_DAY_TR_REGEX) ||
            titleEn.isBlank() ||
            titleEn.matches(GENERIC_WORKOUT_DAY_EN_REGEX)
        if (!isGenericFallback) return localizedTitle(language)

        val resolvedMuscles = if (!dayMuscleFocus.isNullOrEmpty()) {
            MuscleCategory.entries.filter { it in dayMuscleFocus }
        } else {
            val inferred = exercises
                .mapNotNull { catalog.byId(it.exerciseId)?.primaryMuscle }
                .distinct()
                .let { distinctMuscles -> MuscleCategory.entries.filter { it in distinctMuscles } }
            if (inferred.size >= 3 || MuscleCategory.FULL_BODY in inferred) emptyList() else inferred
        }

        return when {
            resolvedMuscles.isEmpty() || MuscleCategory.FULL_BODY in resolvedMuscles ->
                trEn("Tüm Vücut Antrenmanı", "Full Body Workout", language)
            resolvedMuscles.size == 1 -> {
                val m = resolvedMuscles.first()
                trEn("${m.labelTr} Antrenmanı", "${m.labelEn} Workout", language)
            }
            resolvedMuscles.size == 2 -> {
                val m1 = resolvedMuscles[0]
                val m2 = resolvedMuscles[1]
                trEn("${m1.labelTr} ve ${m2.labelTr}", "${m1.labelEn} & ${m2.labelEn}", language)
            }
            else -> resolvedMuscles.take(3).joinToString(", ") { trEn(it.labelTr, it.labelEn, language) }
        }
    }

    fun estimatedDurationMinutes(catalog: ExerciseCatalog = ExerciseCatalog): Int {
        if (isRestDay || exercises.isEmpty()) return 0
        val totalSeconds = exercises.sumOf { planned ->
            val def = catalog.byId(planned.exerciseId)
            val workSecPerSet = when {
                def?.id in setOf(
                    "incline_treadmill_walk",
                    "elliptical_trainer",
                    "rowing_machine",
                    "stationary_bike",
                    "jump_rope"
                ) -> planned.reps.coerceAtLeast(3) * 60
                def?.weightMode == ExerciseWeightMode.DURATION_ONLY -> planned.reps.coerceAtLeast(20)
                else -> (planned.reps.coerceIn(4, 30) * 3.0).roundToInt().coerceIn(20, 60)
            }
            val sets = planned.sets.coerceAtLeast(1)
            val setupSec = if (exercises.size == 1) 30 else 45
            (sets * workSecPerSet) + ((sets - 1).coerceAtLeast(0) * planned.restSeconds.coerceIn(20, 180)) + setupSec
        }
        val warmupSeconds = when {
            exercises.size <= 1 -> 0
            exercises.size == 2 -> 60
            else -> 180
        }
        return ((totalSeconds + warmupSeconds) / 60.0).roundToInt().coerceIn(2, 180)
    }

    fun estimatedCalories(
        userWeightKg: Double,
        catalog: ExerciseCatalog = ExerciseCatalog,
        biometrics: UserBiometrics? = null
    ): Int {
        if (isRestDay || exercises.isEmpty()) return 0
        val safeWeight = biometrics?.safeWeightKg
            ?: if (userWeightKg > 30.0) userWeightKg else 75.0

        // Lean mass / body composition metabolic modifier:
        // More lean muscle tissue at the same body weight burns slightly more kcal/min.
        val leanRatio = biometrics?.leanBodyMassKg?.let { it / safeWeight }
        val compositionFactor = if (leanRatio != null) {
            (0.86 + (leanRatio - 0.65) * 0.85).coerceIn(0.90, 1.12)
        } else {
            1.0
        }

        // Gentle age metabolic modifier
        val age = biometrics?.safeAge ?: 28
        val ageFactor = when {
            age >= 60 -> 0.93
            age >= 45 -> 0.96
            else -> 1.0
        }

        var totalKcal = 0.0
        exercises.forEach { planned ->
            val def = catalog.byId(planned.exerciseId)
            val baseMet = def?.metValue ?: 5.0
            val sets = planned.sets.coerceAtLeast(1)
            val workSecPerSet = when {
                def?.id in setOf(
                    "incline_treadmill_walk",
                    "elliptical_trainer",
                    "rowing_machine",
                    "stationary_bike",
                    "jump_rope"
                ) -> planned.reps.coerceAtLeast(3) * 60
                def?.weightMode == ExerciseWeightMode.DURATION_ONLY -> planned.reps.coerceAtLeast(20)
                else -> (planned.reps.coerceIn(5, 25) * 3.2).roundToInt()
            }
            val restSecTotal = (sets - 1).coerceAtLeast(0) * planned.restSeconds.coerceIn(20, 180)
            val exerciseHours = ((sets * workSecPerSet) + restSecTotal + 45) / 3600.0

            // Lifted load intensity factor + mechanical work: lifting heavier relative to body weight increases MET
            val effectiveLoadKg = if (planned.weightKg != null && planned.weightKg > 0.0) {
                if (def?.weightMode == ExerciseWeightMode.DUMBBELL_EACH) {
                    planned.weightKg * 2.0
                } else {
                    planned.weightKg
                }
            } else {
                0.0
            }
            val loadFactor = if (effectiveLoadKg > 0.0) {
                val relativeLoad = effectiveLoadKg / safeWeight
                (0.85 + (relativeLoad * 0.35)).coerceIn(0.85, 1.55)
            } else {
                1.0
            }
            val mechanicalWorkKcal = if (effectiveLoadKg > 0.0 && def?.weightMode != ExerciseWeightMode.DURATION_ONLY) {
                sets * planned.reps.coerceIn(1, 50) * effectiveLoadKg * 0.0035
            } else {
                0.0
            }

            // Shorter rest intervals raise cardiovascular / metabolic density
            val densityFactor = when {
                def?.weightMode == ExerciseWeightMode.DURATION_ONLY -> 1.0
                planned.restSeconds <= 45 -> 1.06
                planned.restSeconds >= 105 -> 0.95
                else -> 1.0
            }

            totalKcal += (baseMet * loadFactor * densityFactor * safeWeight * exerciseHours) + mechanicalWorkKcal
        }

        val minKcalFloor = if (exercises.size <= 1) 15 else 45
        return (totalKcal * compositionFactor * ageFactor).roundToInt().coerceAtLeast(minKcalFloor)
    }
}

@Serializable
data class WorkoutProgramWeek(
    val weekNumber: Int,
    val focusLabelTr: String,
    val focusLabelEn: String,
    val days: List<PlannedWorkoutDay>
) {
    fun localizedFocusLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(focusLabelTr, focusLabelEn, language)
}

@Serializable
data class WorkoutProgram(
    val id: String,
    val userId: Int,
    val name: String,
    val duration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY,
    val creationMode: ProgramCreationMode = ProgramCreationMode.AI_SMART,
    val splitType: WorkoutSplitType = WorkoutSplitType.FULL_BODY,
    val goal: FitnessGoal = FitnessGoal.BUILD_MUSCLE,
    val level: WorkoutExperienceLevel = WorkoutExperienceLevel.INTERMEDIATE,
    val daysPerWeek: Int = 4,
    val sessionMinutes: Int = 45,
    val inventory: EquipmentInventory = EquipmentInventory(),
    val weeks: List<WorkoutProgramWeek> = emptyList(),
    val exerciseLastWeightsKg: Map<String, Double> = emptyMap(),
    val activeWeekNumber: Int = 1,
    val isSavedTemplate: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun weekFor(weekNumber: Int): WorkoutProgramWeek? =
        weeks.firstOrNull { it.weekNumber == weekNumber } ?: weeks.firstOrNull()

    fun dayFor(weekNumber: Int, dayIndex: Int): PlannedWorkoutDay? =
        weekFor(weekNumber)?.days?.firstOrNull { it.dayIndex == dayIndex }
}

@Serializable
data class WorkoutPlannerPreferences(
    val userId: Int,
    val inventory: EquipmentInventory = EquipmentInventory(),
    val defaultDaysPerWeek: Int = 4,
    val defaultSessionMinutes: Int = 45,
    val defaultLevel: WorkoutExperienceLevel = WorkoutExperienceLevel.INTERMEDIATE,
    val defaultDuration: WorkoutProgramDuration = WorkoutProgramDuration.WEEKLY,
    val exerciseLastWeightsKg: Map<String, Double> = emptyMap(),
    val favoriteEquipment: Set<WorkoutEquipment> = emptySet(),
    val equipmentWeightsKg: Map<String, Double> = emptyMap(),
    val updatedAt: Long = 0L
)
