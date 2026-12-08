package com.yusufteker.healthtrack.app

import com.russhwolf.settings.Settings
import com.yusufteker.healthtrack.HealthTab
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reorderable & optionally hideable sections on [FoodScreen].
 */
enum class FoodDashboardSection(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val isHideable: Boolean
) {
    BIO_TELEMETRY(
        id = "bio_telemetry",
        titleTr = "Vücut Pili & Uyku",
        titleEn = "Body Battery & Sleep",
        subtitleTr = "Günlük enerji ve uyku çubuğu",
        subtitleEn = "Daily energy and sleep strip",
        isHideable = true
    ),
    CALORIE_GAUGE(
        id = "calorie_gauge",
        titleTr = "Kalori & Makro Halkası",
        titleEn = "Calorie & Macro Gauge",
        subtitleTr = "Dairesel kalori ve makro özeti",
        subtitleEn = "Circular calorie and macro summary",
        isHideable = false
    ),
    MEAL_INPUT(
        id = "meal_input",
        titleTr = "Yemek Giriş Alanı",
        titleEn = "Meal Input Area",
        subtitleTr = "AI metin, ses, kamera ve hızlı ekleme",
        subtitleEn = "AI text, voice, camera and quick add",
        isHideable = false
    ),
    HYDRATION_SMART_MEAL(
        id = "hydration_smart_meal",
        titleTr = "Su & Akıllı Öğün",
        titleEn = "Hydration & Smart Meal",
        subtitleTr = "Hidrasyon takibi ve Ne Yesem kartı",
        subtitleEn = "Water tracking and What to Eat card",
        isHideable = true
    ),
    BENTO_MICROS_WEIGHT(
        id = "bento_micros_weight",
        titleTr = "Mikro Besinler & Kilo",
        titleEn = "Micronutrients & Weight",
        subtitleTr = "Lif, demir, magnezyum ve kilo grafiği",
        subtitleEn = "Fiber, iron, magnesium and weight sparkline",
        isHideable = true
    ),
    FOOD_TABLE(
        id = "food_table",
        titleTr = "Günlük Öğün Listesi",
        titleEn = "Daily Meal Log",
        subtitleTr = "Eklenen yemeklerin öğün tablosu",
        subtitleEn = "Logged meals breakdown table",
        isHideable = false
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromId(id: String): FoodDashboardSection? = entries.find { it.id == id }
    }
}

/**
 * Reorderable & optionally hideable sections on [WorkoutScreen].
 */
enum class WorkoutDashboardSection(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val isHideable: Boolean
) {
    STRAIN_HERO(
        id = "strain_hero",
        titleTr = "Egzersiz & Efor Halkası",
        titleEn = "Exercise & Effort Gauge",
        subtitleTr = "Günlük yakım, süre ve efor skoru",
        subtitleEn = "Daily burn, duration and strain score",
        isHideable = false
    ),
    WORKOUT_PROGRAM(
        id = "workout_program",
        titleTr = "Antrenman Programı",
        titleEn = "Workout Program",
        subtitleTr = "Haftalık program ve hızlı kayıt kartı",
        subtitleEn = "Weekly program and quick-log banner",
        isHideable = true
    ),
    WORKOUT_INPUT(
        id = "workout_input",
        titleTr = "Antrenman Giriş Alanı",
        titleEn = "Workout Logger",
        subtitleTr = "AI, ses ve manuel antrenman ekleme",
        subtitleEn = "AI, voice and manual workout logging",
        isHideable = false
    ),
    ACTIVITY_HISTORY(
        id = "activity_history",
        titleTr = "Antrenman Geçmişi",
        titleEn = "Activity History",
        subtitleTr = "Kaydedilen antrenmanlar ve geçmiş",
        subtitleEn = "Logged workouts and activity feed",
        isHideable = false
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromId(id: String): WorkoutDashboardSection? = entries.find { it.id == id }
    }
}

/**
 * Reorderable & optionally hideable sections on [WeightScreen].
 */
enum class WeightDashboardSection(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val isHideable: Boolean
) {
    BIOMASS_HERO(
        id = "biomass_hero",
        titleTr = "Güncel Kilo & Hedef",
        titleEn = "Current Weight & Goal",
        subtitleTr = "Kilo özeti, hedef ve hızlı ölçüm",
        subtitleEn = "Weight summary, target and quick log",
        isHideable = false
    ),
    BODY_COMPOSITION(
        id = "body_composition",
        titleTr = "Vücut Analizi",
        titleEn = "Body Composition",
        subtitleTr = "BMI, yağ, kas ve vücut skoru kartı",
        subtitleEn = "BMI, body fat, muscle and body score",
        isHideable = true
    ),
    WEIGHT_CHART(
        id = "weight_chart",
        titleTr = "Kilo Grafiği",
        titleEn = "Weight Trend Chart",
        subtitleTr = "Dönemlik kilo ve metrik trend grafiği",
        subtitleEn = "Period weight and metric trend chart",
        isHideable = true
    ),
    WEIGHT_HISTORY(
        id = "weight_history",
        titleTr = "Kilo Geçmişi",
        titleEn = "Weight History",
        subtitleTr = "Tüm tartım kayıtları listesi",
        subtitleEn = "Collapsible weigh-in history list",
        isHideable = false
    );

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        fun fromId(id: String): WeightDashboardSection? = entries.find { it.id == id }
    }
}

/**
 * Manages user-customized bottom navigation tab order (with the 1st tab acting
 * as the app's start screen) and dashboard card order / visibility across Food,
 * Workout, and Weight screens.
 */
object DashboardLayoutManager {

    private const val KEY_TAB_ORDER = "ht_bottom_tab_order"
    private const val KEY_FOOD_SECTION_ORDER = "ht_food_section_order"
    private const val KEY_HIDDEN_FOOD_SECTIONS = "ht_hidden_food_sections"
    private const val KEY_WORKOUT_SECTION_ORDER = "ht_workout_section_order"
    private const val KEY_HIDDEN_WORKOUT_SECTIONS = "ht_hidden_workout_sections"
    private const val KEY_WEIGHT_SECTION_ORDER = "ht_weight_section_order"
    private const val KEY_HIDDEN_WEIGHT_SECTIONS = "ht_hidden_weight_sections"

    private var settings: Settings? = null

    private val _tabOrder = MutableStateFlow(HealthTab.entries.toList())
    val tabOrder: StateFlow<List<HealthTab>> = _tabOrder.asStateFlow()

    private val _foodSectionOrder = MutableStateFlow(FoodDashboardSection.entries.toList())
    val foodSectionOrder: StateFlow<List<FoodDashboardSection>> = _foodSectionOrder.asStateFlow()

    private val _hiddenFoodSections = MutableStateFlow<Set<FoodDashboardSection>>(emptySet())
    val hiddenFoodSections: StateFlow<Set<FoodDashboardSection>> = _hiddenFoodSections.asStateFlow()

    private val _workoutSectionOrder = MutableStateFlow(WorkoutDashboardSection.entries.toList())
    val workoutSectionOrder: StateFlow<List<WorkoutDashboardSection>> = _workoutSectionOrder.asStateFlow()

    private val _hiddenWorkoutSections = MutableStateFlow<Set<WorkoutDashboardSection>>(emptySet())
    val hiddenWorkoutSections: StateFlow<Set<WorkoutDashboardSection>> = _hiddenWorkoutSections.asStateFlow()

    private val _weightSectionOrder = MutableStateFlow(WeightDashboardSection.entries.toList())
    val weightSectionOrder: StateFlow<List<WeightDashboardSection>> = _weightSectionOrder.asStateFlow()

    private val _hiddenWeightSections = MutableStateFlow<Set<WeightDashboardSection>>(emptySet())
    val hiddenWeightSections: StateFlow<Set<WeightDashboardSection>> = _hiddenWeightSections.asStateFlow()

    fun init(settings: Settings) {
        this.settings = settings
        _tabOrder.value = parseOrder(
            raw = settings.getStringOrNull(KEY_TAB_ORDER),
            allEntries = HealthTab.entries,
            find = { key -> HealthTab.entries.find { it.name == key } }
        )
        _foodSectionOrder.value = parseOrder(
            raw = settings.getStringOrNull(KEY_FOOD_SECTION_ORDER),
            allEntries = FoodDashboardSection.entries,
            find = FoodDashboardSection::fromId
        )
        _hiddenFoodSections.value = parseHidden(
            raw = settings.getStringOrNull(KEY_HIDDEN_FOOD_SECTIONS),
            find = FoodDashboardSection::fromId,
            isHideable = { it.isHideable }
        )
        _workoutSectionOrder.value = parseOrder(
            raw = settings.getStringOrNull(KEY_WORKOUT_SECTION_ORDER),
            allEntries = WorkoutDashboardSection.entries,
            find = WorkoutDashboardSection::fromId
        )
        _hiddenWorkoutSections.value = parseHidden(
            raw = settings.getStringOrNull(KEY_HIDDEN_WORKOUT_SECTIONS),
            find = WorkoutDashboardSection::fromId,
            isHideable = { it.isHideable }
        )
        _weightSectionOrder.value = parseOrder(
            raw = settings.getStringOrNull(KEY_WEIGHT_SECTION_ORDER),
            allEntries = WeightDashboardSection.entries,
            find = WeightDashboardSection::fromId
        )
        _hiddenWeightSections.value = parseHidden(
            raw = settings.getStringOrNull(KEY_HIDDEN_WEIGHT_SECTIONS),
            find = WeightDashboardSection::fromId,
            isHideable = { it.isHideable }
        )
    }

    fun moveTab(index: Int, delta: Int) {
        _tabOrder.value = moveItem(_tabOrder.value, index, delta)
            .also { list -> settings?.putString(KEY_TAB_ORDER, list.joinToString(",") { it.name }) }
    }

    fun moveFoodSection(index: Int, delta: Int) {
        _foodSectionOrder.value = moveItem(_foodSectionOrder.value, index, delta)
            .also { list -> settings?.putString(KEY_FOOD_SECTION_ORDER, list.joinToString(",") { it.id }) }
    }

    fun toggleFoodSectionVisibility(section: FoodDashboardSection) {
        if (!section.isHideable) return
        _hiddenFoodSections.value = toggleHidden(_hiddenFoodSections.value, section)
            .also { set -> settings?.putString(KEY_HIDDEN_FOOD_SECTIONS, set.joinToString(",") { it.id }) }
    }

    fun moveWorkoutSection(index: Int, delta: Int) {
        _workoutSectionOrder.value = moveItem(_workoutSectionOrder.value, index, delta)
            .also { list -> settings?.putString(KEY_WORKOUT_SECTION_ORDER, list.joinToString(",") { it.id }) }
    }

    fun toggleWorkoutSectionVisibility(section: WorkoutDashboardSection) {
        if (!section.isHideable) return
        _hiddenWorkoutSections.value = toggleHidden(_hiddenWorkoutSections.value, section)
            .also { set -> settings?.putString(KEY_HIDDEN_WORKOUT_SECTIONS, set.joinToString(",") { it.id }) }
    }

    fun moveWeightSection(index: Int, delta: Int) {
        _weightSectionOrder.value = moveItem(_weightSectionOrder.value, index, delta)
            .also { list -> settings?.putString(KEY_WEIGHT_SECTION_ORDER, list.joinToString(",") { it.id }) }
    }

    fun toggleWeightSectionVisibility(section: WeightDashboardSection) {
        if (!section.isHideable) return
        _hiddenWeightSections.value = toggleHidden(_hiddenWeightSections.value, section)
            .also { set -> settings?.putString(KEY_HIDDEN_WEIGHT_SECTIONS, set.joinToString(",") { it.id }) }
    }

    fun resetToDefaults() {
        _tabOrder.value = HealthTab.entries.toList()
        _foodSectionOrder.value = FoodDashboardSection.entries.toList()
        _hiddenFoodSections.value = emptySet()
        _workoutSectionOrder.value = WorkoutDashboardSection.entries.toList()
        _hiddenWorkoutSections.value = emptySet()
        _weightSectionOrder.value = WeightDashboardSection.entries.toList()
        _hiddenWeightSections.value = emptySet()
        settings?.let { prefs ->
            prefs.remove(KEY_TAB_ORDER)
            prefs.remove(KEY_FOOD_SECTION_ORDER)
            prefs.remove(KEY_HIDDEN_FOOD_SECTIONS)
            prefs.remove(KEY_WORKOUT_SECTION_ORDER)
            prefs.remove(KEY_HIDDEN_WORKOUT_SECTIONS)
            prefs.remove(KEY_WEIGHT_SECTION_ORDER)
            prefs.remove(KEY_HIDDEN_WEIGHT_SECTIONS)
        }
    }

    private fun <T> moveItem(list: List<T>, index: Int, delta: Int): List<T> {
        val targetIndex = index + delta
        if (index !in list.indices || targetIndex !in list.indices) return list
        val mutable = list.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(targetIndex, item)
        return mutable
    }

    private fun <T> toggleHidden(current: Set<T>, item: T): Set<T> {
        val mutable = current.toMutableSet()
        if (!mutable.add(item)) {
            mutable.remove(item)
        }
        return mutable
    }

    private fun <T : Any> parseOrder(
        raw: String?,
        allEntries: List<T>,
        find: (String) -> T?
    ): List<T> {
        if (raw.isNullOrBlank()) return allEntries.toList()
        val parsed = raw.split(",")
            .mapNotNull { find(it.trim()) }
            .distinct()
            .toMutableList()
        allEntries.forEach { entry ->
            if (entry !in parsed) parsed.add(entry)
        }
        return parsed
    }

    private fun <T : Any> parseHidden(
        raw: String?,
        find: (String) -> T?,
        isHideable: (T) -> Boolean
    ): Set<T> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw.split(",")
            .mapNotNull { find(it.trim()) }
            .filter(isHideable)
            .toSet()
    }
}
