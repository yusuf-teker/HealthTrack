package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

/**
 * Cloudflare R2 / CDN media configuration for Weekly Meal Planner visuals.
 * Replace [r2BaseUrl] with your public Cloudflare R2 custom domain or r2.dev bucket URL.
 */
object MealPlannerMediaConfig {
    var r2BaseUrl: String = "https://pub-74d7aa2055a34f16adfe02e89cd2684a.r2.dev"
    var mediaVersion: Int = 2

    fun resolveMediaUrl(relativePath: String): String? {
        val base = r2BaseUrl.trim().trimEnd('/')
        if (base.isEmpty() || relativePath.isBlank()) return null
        val cleanPath = relativePath.trim().trimStart('/')
        return "$base/$cleanPath?v=$mediaVersion"
    }
}

@Serializable
enum class KitchenAppliance(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val emoji: String,
    val imagePath: String
) {
    STOVETOP(
        id = "stovetop",
        labelTr = "Ocak",
        labelEn = "Stovetop",
        subtitleTr = "Tava & tencere",
        subtitleEn = "Pan & pot",
        emoji = "🍳",
        imagePath = "appliances/app_stovetop.webp"
    ),
    OVEN(
        id = "oven",
        labelTr = "Fırın",
        labelEn = "Oven",
        subtitleTr = "Fırın tepsisi",
        subtitleEn = "Baking & roasting",
        emoji = "🔥",
        imagePath = "appliances/app_oven.webp"
    ),
    AIRFRYER(
        id = "airfryer",
        labelTr = "Airfryer",
        labelEn = "Airfryer",
        subtitleTr = "Az yağlı çıtır",
        subtitleEn = "Crispy & low-oil",
        emoji = "🌀",
        imagePath = "appliances/app_airfryer.webp"
    ),
    BLENDER(
        id = "blender",
        labelTr = "Blender",
        labelEn = "Blender",
        subtitleTr = "Smoothie & çorba",
        subtitleEn = "Smoothies & soups",
        emoji = "🥤",
        imagePath = "appliances/app_blender.webp"
    ),
    TOASTER(
        id = "toaster",
        labelTr = "Tost Makinesi",
        labelEn = "Toaster / Press",
        subtitleTr = "Tost & ızgara",
        subtitleEn = "Toasts & panini",
        emoji = "🥪",
        imagePath = "appliances/app_toaster.webp"
    ),
    MICROWAVE(
        id = "microwave",
        labelTr = "Mikrodalga",
        labelEn = "Microwave",
        subtitleTr = "Hızlı ısıtma",
        subtitleEn = "Quick heat & cook",
        emoji = "📡",
        imagePath = "appliances/app_microwave.webp"
    ),
    GRILL_PAN(
        id = "grill_pan",
        labelTr = "Izgara Tava",
        labelEn = "Grill Pan",
        subtitleTr = "Döküm & mühürleme",
        subtitleEn = "Cast iron searing",
        emoji = "🥩",
        imagePath = "appliances/app_grill_pan.webp"
    ),
    PRESSURE_COOKER(
        id = "pressure_cooker",
        labelTr = "Düdüklü",
        labelEn = "Pressure Cooker",
        subtitleTr = "Hızlı bakliyat & et",
        subtitleEn = "Fast legumes & stews",
        emoji = "🍲",
        imagePath = "appliances/app_pressure_cooker.webp"
    ),
    STEAMER(
        id = "steamer",
        labelTr = "Buharlı Pişirici",
        labelEn = "Steamer",
        subtitleTr = "Vitamin koruyan",
        subtitleEn = "Gentle steaming",
        emoji = "♨️",
        imagePath = "appliances/app_steamer.webp"
    ),
    FOOD_PROCESSOR(
        id = "food_processor",
        labelTr = "Rondo / Doğrayıcı",
        labelEn = "Food Processor",
        subtitleTr = "Humus & sos hazırlık",
        subtitleEn = "Chopping & dips",
        emoji = "⚙️",
        imagePath = "appliances/app_food_processor.webp"
    ),
    WAFFLE_MAKER(
        id = "waffle_maker",
        labelTr = "Waffle / Pankek",
        labelEn = "Waffle Maker",
        subtitleTr = "Fit waffle & krep",
        subtitleEn = "Fit waffles & crepes",
        emoji = "🧇",
        imagePath = "appliances/app_waffle_maker.webp"
    ),
    ELECTRIC_KETTLE(
        id = "kettle",
        labelTr = "Su Isıtıcı / Kettle",
        labelEn = "Electric Kettle",
        subtitleTr = "Hızlı yulaf & kuskus",
        subtitleEn = "Instant oats & couscous",
        emoji = "🫖",
        imagePath = "appliances/app_kettle.webp"
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    companion object {
        val defaultSelection: Set<KitchenAppliance> = setOf(STOVETOP, OVEN)
    }
}

@Serializable
enum class WeeklyStyleTag(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val emoji: String
) {
    QUICK("quick", "Hızlı & Pratik", "Quick & Easy", "⚡"),
    HIGH_PROTEIN("high_protein", "Yüksek Protein", "High Protein", "💪"),
    LIGHT_FIT("light_fit", "Hafif & Fit", "Light & Fit", "🌿"),
    HOME_COOKING("home_cooking", "Ev Yemeği", "Home Cooked", "🍲"),
    MEDITERRANEAN("mediterranean", "Akdeniz", "Mediterranean", "🫒"),
    BUDGET("budget", "Ekonomik", "Budget-Friendly", "💰"),
    VEGETARIAN("vegetarian", "Vejetaryen", "Vegetarian", "🌱");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
data class SwipeFoodCategory(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val examplesTr: String,
    val examplesEn: String,
    val emoji: String,
    val imagePath: String,
    val accentHex: Long,
    val relatedAllergens: List<String> = emptyList()
) {
    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    fun localizedExamples(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(examplesTr, examplesEn, language)
}

object SwipeFoodCategoryCatalog {
    val all: List<SwipeFoodCategory> = listOf(
        SwipeFoodCategory(
            id = "chicken",
            titleTr = "Izgara & Fırın Tavuklar",
            titleEn = "Grilled & Baked Chicken",
            subtitleTr = "Yüksek protein, doyurucu ana yemekler",
            subtitleEn = "High protein, satisfying mains",
            examplesTr = "Fırın tavuk şiş, Airfryer çıtır tavuk, Tavuk sote",
            examplesEn = "Baked chicken skewers, Airfryer crispy chicken, Chicken sauté",
            emoji = "🍗",
            imagePath = "swipe/swipe_chicken.webp",
            accentHex = 0xFFF59E0B,
            relatedAllergens = listOf("chicken")
        ),
        SwipeFoodCategory(
            id = "red_meat",
            titleTr = "Köfte & Kırmızı Et",
            titleEn = "Meatballs & Beef",
            subtitleTr = "Demir ve B12 zengini klasik lezzetler",
            subtitleEn = "Iron & B12 rich savory classics",
            examplesTr = "Izgara anne köftesi, Kıymalı ıspanak, Fırın sebzeli et",
            examplesEn = "Grilled meatballs, Ground beef spinach, Oven beef veggies",
            emoji = "🥩",
            imagePath = "swipe/swipe_red_meat.webp",
            accentHex = 0xFFEF4444,
            relatedAllergens = listOf("red_meat")
        ),
        SwipeFoodCategory(
            id = "fish_seafood",
            titleTr = "Somon & Deniz Ürünleri",
            titleEn = "Salmon & Seafood",
            subtitleTr = "Omega-3 deposu hafif akşamlar",
            subtitleEn = "Omega-3 packed light dinners",
            examplesTr = "Fırında limonlu somon, Ton balıklı kase, Izgara levrek",
            examplesEn = "Baked lemon salmon, Tuna bowl, Grilled sea bass",
            emoji = "🐟",
            imagePath = "swipe/swipe_fish.webp",
            accentHex = 0xFF0EA5E9,
            relatedAllergens = listOf("fish")
        ),
        SwipeFoodCategory(
            id = "eggs_breakfast",
            titleTr = "Sıcak & Yumurtalı Kahvaltı",
            titleEn = "Warm Egg Breakfasts",
            subtitleTr = "Güne güçlü proteinle başla",
            subtitleEn = "Start the day with clean protein",
            examplesTr = "Lorlu ıspanaklı omlet, Protein menemen, Avokadolu poşe",
            examplesEn = "Cottage spinach omelet, Protein menemen, Poached avocado",
            emoji = "🍳",
            imagePath = "swipe/swipe_eggs.webp",
            accentHex = 0xFFEAB308,
            relatedAllergens = listOf("egg")
        ),
        SwipeFoodCategory(
            id = "oats_bowls",
            titleTr = "Yulaf & Smoothie Kaseleri",
            titleEn = "Oats & Smoothie Bowls",
            subtitleTr = "Pratik, lifli ve tatlı krizine dost",
            subtitleEn = "Quick, fiber-rich, naturally sweet",
            examplesTr = "Chia muzlu yulaf, Yaban mersinli bowl, Fit pankek",
            examplesEn = "Chia banana oats, Blueberry bowl, Fit oat pancakes",
            emoji = "🥣",
            imagePath = "swipe/swipe_oats.webp",
            accentHex = 0xFF8B5CF6
        ),
        SwipeFoodCategory(
            id = "olive_oil_veggies",
            titleTr = "Zeytinyağlı & Sebze Yemekleri",
            titleEn = "Olive Oil & Veggie Dishes",
            subtitleTr = "Akdeniz usulü hafif ev yemekleri",
            subtitleEn = "Mediterranean home-style greens",
            examplesTr = "Fırında kabak mücver, Zeytinyağlı taze fasulye, Sebze güveç",
            examplesEn = "Baked zucchini fritters, Olive oil green beans, Veggie stew",
            emoji = "🥦",
            imagePath = "swipe/swipe_veggies.webp",
            accentHex = 0xFF10B981
        ),
        SwipeFoodCategory(
            id = "legumes_soups",
            titleTr = "Bakliyat & Besleyici Çorbalar",
            titleEn = "Legumes & Nourishing Soups",
            subtitleTr = "Bitkisel protein, uzun süre tokluk",
            subtitleEn = "Plant protein & lasting satiety",
            examplesTr = "Kırmızı mercimek çorbası, Nohutlu kase, Yeşil mercimek yemeği",
            examplesEn = "Red lentil soup, Spiced chickpea bowl, Green lentil stew",
            emoji = "🍲",
            imagePath = "swipe/swipe_legumes.webp",
            accentHex = 0xFFD97706,
            relatedAllergens = listOf("legumes")
        ),
        SwipeFoodCategory(
            id = "salads_bowls",
            titleTr = "Fit Bowl & Protein Salatalar",
            titleEn = "Fit Bowls & Protein Salads",
            subtitleTr = "Renkli, taze ve makroları dengeli",
            subtitleEn = "Colorful, fresh & macro-balanced",
            examplesTr = "Kinoalı tavuk kasesi, Akdeniz hellimli salata, Falafel bowl",
            examplesEn = "Quinoa chicken bowl, Halloumi salad, Crispy falafel bowl",
            emoji = "🥗",
            imagePath = "swipe/swipe_bowls.webp",
            accentHex = 0xFF22C55E
        ),
        SwipeFoodCategory(
            id = "pasta_grains",
            titleTr = "Sağlıklı Makarna & Tahıllar",
            titleEn = "Wholesome Pasta & Grains",
            subtitleTr = "Spor sonrası temiz karbonhidrat",
            subtitleEn = "Clean post-workout complex carbs",
            examplesTr = "Tavuklu pesto penne, Basmati pirinçli et, Sebzeli bulgur pilavı",
            examplesEn = "Chicken pesto penne, Basmati beef bowl, Veggie bulgur pilaf",
            emoji = "🍝",
            imagePath = "swipe/swipe_pasta.webp",
            accentHex = 0xFFF97316
        ),
        SwipeFoodCategory(
            id = "wraps_toasts",
            titleTr = "Dürüm, Tost & Sandviçler",
            titleEn = "Wraps, Toasts & Sandwiches",
            subtitleTr = "5 dakikada hazır pratik öğünler",
            subtitleEn = "5-minute grab-and-go meals",
            examplesTr = "Tam buğday tavuk dürüm, Kaşarlı avokadolu tost, Tonlu wrap",
            examplesEn = "Whole-wheat chicken wrap, Avocado toast, Tuna wrap",
            emoji = "🌯",
            imagePath = "swipe/swipe_wraps.webp",
            accentHex = 0xFF14B8A6
        ),
        SwipeFoodCategory(
            id = "airfryer_crispy",
            titleTr = "Airfryer & Fırın Çıtırları",
            titleEn = "Airfryer & Oven Crisps",
            subtitleTr = "Az yağla dışarıda yemiş hissi",
            subtitleEn = "Guilt-free crispy favorites",
            examplesTr = "Baharatlı patates & tavuk, Çıtır karnabahar, Fırın somon küp",
            examplesEn = "Spiced chicken & wedges, Crispy cauliflower, Salmon bites",
            emoji = "🍟",
            imagePath = "swipe/swipe_airfryer.webp",
            accentHex = 0xFFEC4899
        ),
        SwipeFoodCategory(
            id = "fit_snacks",
            titleTr = "Fit Tatlı & Ara Öğünler",
            titleEn = "Fit Sweets & Snacks",
            subtitleTr = "Şekersiz, doyurucu ara öğünler",
            subtitleEn = "No-added-sugar smart snacks",
            examplesTr = "Süzme yoğurt parfesi, Fıstık ezmeli muz, Kakaolu chia puding",
            examplesEn = "Greek yogurt parfait, Peanut butter banana, Cocoa chia pudding",
            emoji = "🍓",
            imagePath = "swipe/swipe_snacks.webp",
            accentHex = 0xFFA855F7
        )
    )
}

@Serializable
enum class MeasurementUnit(
    val labelTr: String,
    val labelEn: String
) {
    G("g", "g"),
    ML("ml", "ml"),
    PIECE("adet", "pcs"),
    TBSP("yemek kaşığı", "tbsp"),
    TSP("tatlı kaşığı", "tsp"),
    CUP("su bardağı", "cup"),
    SLICE("dilim", "slice"),
    CLOVE("diş", "clove"),
    BUNCH("tutam", "handful"),
    PINCH("çay kaşığı", "pinch");

    fun formatAmount(amount: Double, language: AppLanguage = LocalizationManager.currentLanguage): String {
        val safe = amount.coerceAtLeast(0.0)
        return when (this) {
            G -> if (safe >= 1000.0) {
                "${formatCompactNumber(safe / 1000.0)} kg"
            } else {
                "${formatCompactNumber(safe)} g"
            }
            ML -> if (safe >= 1000.0) {
                "${formatCompactNumber(safe / 1000.0)} L"
            } else {
                "${formatCompactNumber(safe)} ml"
            }
            else -> "${formatCompactNumber(safe)} ${trEn(labelTr, labelEn, language)}"
        }
    }

    companion object {
        fun formatCompactNumber(value: Double): String {
            val roundedHalf = round(value * 2.0) / 2.0
            val roundedOne = round(value * 10.0) / 10.0
            val display = if (value >= 10.0) round(value) else if (abs(value - roundedHalf) < 0.08) roundedHalf else roundedOne
            val asInt = display.roundToInt()
            return if (abs(display - asInt.toDouble()) < 0.01) {
                asInt.toString()
            } else {
                display.toString()
            }
        }
    }
}

@Serializable
enum class GroceryAisle(
    val labelTr: String,
    val labelEn: String,
    val emoji: String,
    val sortOrder: Int
) {
    PRODUCE("Sebze & Meyve", "Produce", "🥬", 0),
    PROTEIN("Et, Tavuk & Balık", "Meat & Seafood", "🥩", 1),
    DAIRY_EGGS("Süt, Peynir & Yumurta", "Dairy & Eggs", "🧀", 2),
    GRAINS_LEGUMES("Tahıl & Bakliyat", "Grains & Legumes", "🌾", 3),
    PANTRY_SPICES("Konserve, Yağ & Baharat", "Pantry & Spices", "🧂", 4),
    NUTS_SNACKS("Kuruyemiş & Diğer", "Nuts & Other", "🥜", 5);

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

@Serializable
data class RecipeIngredient(
    val canonicalId: String,
    val iconKey: String,
    val displayNameTr: String,
    val displayNameEn: String,
    val amountPerServing: Double,
    val unit: MeasurementUnit,
    val aisle: GroceryAisle,
    val isPantryStaple: Boolean = false
) {
    fun localizedName(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(displayNameTr, displayNameEn, language)

    fun formattedAmount(
        servingsMultiplier: Double = 1.0,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String = unit.formatAmount(amountPerServing * servingsMultiplier, language)
}

@Serializable
data class MealRecipe(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val subtitleTr: String,
    val subtitleEn: String,
    val imagePath: String,
    val allowedSlots: List<MealSlotType>,
    val swipeCategoryId: String,
    val styleTags: List<WeeklyStyleTag>,
    val requiredAppliances: List<KitchenAppliance> = emptyList(),
    val allergenKeys: List<String> = emptyList(),
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val caloriesPerServing: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val ingredients: List<RecipeIngredient>,
    val stepsTr: List<String>,
    val stepsEn: List<String>,
    val tipTr: String = "",
    val tipEn: String = ""
) {
    val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    fun localizedSubtitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(subtitleTr, subtitleEn, language)

    fun localizedSteps(language: AppLanguage = LocalizationManager.currentLanguage): List<String> =
        if (language == AppLanguage.TR) stepsTr else stepsEn

    fun localizedTip(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(tipTr, tipEn, language)

    fun toFoodItem(
        slot: MealSlotType,
        portionMultiplier: Double = 1.0,
        language: AppLanguage = LocalizationManager.currentLanguage,
        loggedAt: Long? = null
    ): FoodItem {
        val m = portionMultiplier.coerceIn(0.25, 4.0)
        val portionLabel = if (abs(m - 1.0) < 0.01) {
            trEn("1 porsiyon", "1 serving", language)
        } else {
            "${MeasurementUnit.formatCompactNumber(m)} ${trEn("porsiyon", "servings", language)}"
        }
        return FoodItem(
            name = localizedTitle(language),
            formattedPortion = portionLabel,
            calories = (caloriesPerServing * m).roundToInt().coerceAtLeast(1),
            proteinG = round(proteinG * m * 10.0) / 10.0,
            carbsG = round(carbsG * m * 10.0) / 10.0,
            fatG = round(fatG * m * 10.0) / 10.0,
            fiberG = round(fiberG * m * 10.0) / 10.0,
            iconKey = slot.iconKey,
            mealSlot = slot,
            loggedAt = loggedAt
        )
    }
}

@Serializable
data class MealPlannerPreferences(
    val userId: Int,
    val servingsCount: Int = 1,
    val selectedSlots: List<MealSlotType> = listOf(
        MealSlotType.BREAKFAST,
        MealSlotType.LUNCH,
        MealSlotType.DINNER,
        MealSlotType.SNACK
    ),
    val selectedStyles: List<WeeklyStyleTag> = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
    val likedCategoryIds: List<String> = emptyList(),
    val dislikedCategoryIds: List<String> = emptyList(),
    val selectedAppliances: List<KitchenAppliance> = KitchenAppliance.defaultSelection.toList(),
    val hasCompletedSwipe: Boolean = false,
    val favoriteRecipeIds: List<String> = emptyList(),
    val preferSeasonalProduce: Boolean = false,
    val updatedAt: Long = 0L
)

@Serializable
data class PlannedMealSlot(
    val slot: MealSlotType,
    val recipeId: String,
    val portionMultiplier: Double = 1.0,
    val isLoggedToDiary: Boolean = false
)

@Serializable
data class PlannedDay(
    val dayIndex: Int, // 0 = Monday .. 6 = Sunday
    val dateIso: String,
    val meals: List<PlannedMealSlot>
)

@Serializable
data class WeeklyMealPlan(
    val id: String,
    val userId: Int,
    val weekStartIso: String,
    val servingsCount: Int,
    val selectedSlots: List<MealSlotType>,
    val fitnessGoal: FitnessGoal,
    val dailyCalorieTarget: Int,
    val dailyProteinTargetG: Double,
    val selectedAppliances: List<KitchenAppliance>,
    val days: List<PlannedDay>,
    val checkedGroceryKeys: Set<String> = emptySet(),
    val ownedGroceryAmounts: Map<String, Double> = emptyMap(),
    val customGroceryItems: List<String> = emptyList(),
    val preferSeasonalProduce: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    val totalPlannedMeals: Int
        get() = days.sumOf { it.meals.size }
}

data class WeeklyGroceryItem(
    val key: String,
    val canonicalId: String,
    val iconKey: String,
    val displayName: String,
    val totalAmount: Double,
    val unit: MeasurementUnit,
    val formattedAmount: String,
    val aisle: GroceryAisle,
    val usedOnDays: List<String>,
    val isPantryStaple: Boolean,
    val isChecked: Boolean,
    val ownedAmount: Double = 0.0,
    val remainingAmount: Double = totalAmount,
    val formattedOwnedAmount: String = "",
    val formattedRemainingAmount: String = formattedAmount
) {
    val isFullyOwned: Boolean
        get() = totalAmount > 0.0 && remainingAmount <= 0.001

    val isReady: Boolean
        get() = isChecked || isFullyOwned
}

enum class MealPlannerQuotaAction {
    NEW_PLAN,
    SWAP_MEAL,
    INFO
}

@Serializable
data class MealPlannerWeeklyQuota(
    val isPremium: Boolean = false,
    val weekStartMondayIso: String = "",
    val nextResetDateIso: String = "",
    val plansUsedThisWeek: Int = 0,
    val weeklyPlanLimit: Int = FREE_WEEKLY_PLAN_LIMIT,
    val swapsUsedThisWeek: Int = 0,
    val weeklySwapLimit: Int = FREE_WEEKLY_SWAP_LIMIT
) {
    val plansRemaining: Int
        get() = if (isPremium) Int.MAX_VALUE else (weeklyPlanLimit - plansUsedThisWeek).coerceAtLeast(0)

    val swapsRemaining: Int
        get() = if (isPremium) Int.MAX_VALUE else (weeklySwapLimit - swapsUsedThisWeek).coerceAtLeast(0)

    val canCreateNewPlan: Boolean
        get() = isPremium || plansRemaining > 0

    val canSwapMeal: Boolean
        get() = isPremium || swapsRemaining > 0

    companion object {
        const val FREE_WEEKLY_PLAN_LIMIT = 1
        const val FREE_WEEKLY_SWAP_LIMIT = 1
    }
}
