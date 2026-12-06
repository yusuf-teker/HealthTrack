package com.yusufteker.healthtrack.core.data

import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.MeasurementUnit
import com.yusufteker.healthtrack.core.model.RecipeIngredient
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag

/**
 * Extended bilingual (TR/EN) curated recipe pack (+42 recipes -> 112 total)
 * expanding Turkish home dishes, Airfryer/Grill/Oven options, Waffle Maker, Food Processor,
 * and Electric Kettle quick recipes.
 */
internal object CuratedRecipeCatalogExtra {

    private fun ing(
        canonicalId: String,
        iconKey: String,
        tr: String,
        en: String,
        amount: Double,
        unit: MeasurementUnit,
        aisle: GroceryAisle,
        staple: Boolean = false
    ) = RecipeIngredient(
        canonicalId = canonicalId,
        iconKey = iconKey,
        displayNameTr = tr,
        displayNameEn = en,
        amountPerServing = amount,
        unit = unit,
        aisle = aisle,
        isPantryStaple = staple
    )

    val allExtraRecipes: List<MealRecipe> by lazy {
        extraBreakfasts + extraMains + extraSnacks
    }

    // ═════════════════════════════════════════════════════════════
    // EXTRA BREAKFASTS (+10 -> 26 TOTAL)
    // ═════════════════════════════════════════════════════════════

    private val extraBreakfasts: List<MealRecipe> = listOf(
        MealRecipe(
            id = "bf_turkish_cilbir",
            titleTr = "Sarımsaklı Yoğurtlu Fit Çılbır",
            titleEn = "Turkish Fit Çılbır (Poached Eggs & Yogurt)",
            subtitleTr = "Osmanlı mutfağından yüksek proteinli efsane kahvaltı",
            subtitleEn = "High-protein classic poached eggs over garlicky Greek yogurt",
            imagePath = "recipes/bf_turkish_cilbir.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "dairy"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 6,
            caloriesPerServing = 345,
            proteinG = 26.0,
            carbsG = 11.0,
            fatG = 21.5,
            fiberG = 1.0,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 160.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Pul Biber & Dereotu", "Aleppo Pepper & Dill", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Süzme yoğurdu ezilmiş sarımsakla karıştırıp tabağa yayın.",
                "Yumurtaları kaynayan suda 3 dakika poşe edip yoğurdun üzerine alın.",
                "Zeytinyağında hafifçe ısıtılmış pul biber gezdirerek servis edin."
            ),
            stepsEn = listOf(
                "Mix Greek yogurt with minced garlic and spread onto a shallow plate.",
                "Poach eggs in simmering water for 3 minutes and place over yogurt.",
                "Finish with warm paprika-infused olive oil."
            )
        ),
        MealRecipe(
            id = "bf_protein_oat_waffle",
            titleTr = "Şekersiz Yulaflı Protein Waffle",
            titleEn = "Sugar-Free Oat Protein Waffle",
            subtitleTr = "Waffle makinesinde 6 dakikada çıtır fit kahvaltı",
            subtitleEn = "Crispy flourless protein waffle in 6 minutes",
            imagePath = "recipes/bf_protein_oat_waffle.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.WAFFLE_MAKER),
            allergenKeys = listOf("egg", "gluten", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 6,
            caloriesPerServing = 370,
            proteinG = 23.0,
            carbsG = 44.0,
            fatG = 11.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Unu / Ezmesi", "Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("egg", "ing_egg", "Yumurta", "Egg", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 60.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("strawberry", "ing_strawberry", "Taze Çilek", "Strawberries", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yulaf, yumurta, yoğurt ve tarçını çırpıp akışkan hamur elde edin.",
                "Isınmış waffle makinesinde 5-6 dakika çıtırlaşana kadar pişirin.",
                "Taze çilek dilimleriyle servis edin."
            ),
            stepsEn = listOf(
                "Whisk oats, eggs, Greek yogurt, and cinnamon into a smooth batter.",
                "Cook in a preheated waffle maker for 5–6 minutes until golden crisp.",
                "Top with sliced fresh strawberries."
            )
        ),
        MealRecipe(
            id = "bf_kettle_cinnamon_oats",
            titleTr = "Kettle ile 3 Dk Tarçınlı Muzlu Yulaf",
            titleEn = "3-Min Electric Kettle Banana Oats",
            subtitleTr = "Sadece sıcak suyla ocaksız anında kahvaltı",
            subtitleEn = "No-stove instant warm oatmeal with just hot kettle water",
            imagePath = "recipes/bf_kettle_cinnamon_oats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.ELECTRIC_KETTLE),
            allergenKeys = listOf("gluten", "nuts"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 2,
            caloriesPerServing = 340,
            proteinG = 10.5,
            carbsG = 52.0,
            fatG = 10.5,
            fiberG = 8.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "İnce Yulaf Ezmesi", "Quick Rolled Oats", 55.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yulafı kaseye alın, kettle'da kaynamış 1 su bardağı sıcak suyu ekleyip kapağını 3 dakika kapatın.",
                "Üzerine dilimlenmiş muz, ceviz ve tarçın ekleyip karıştırın."
            ),
            stepsEn = listOf(
                "Pour 1 cup boiling kettle water over oats in a bowl, cover for 3 minutes.",
                "Top with sliced banana, walnuts, and cinnamon."
            )
        ),
        MealRecipe(
            id = "bf_feta_shakshuka",
            titleTr = "Beyaz Peynirli Akdeniz Şakşuka",
            titleEn = "Mediterranean Feta Shakshuka",
            subtitleTr = "Domates, biber ve peynirin fırın tadında uyumu",
            subtitleEn = "Spiced tomato pepper skillet with baked eggs & feta",
            imagePath = "recipes/bf_feta_shakshuka.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.DINNER),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "dairy"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 12,
            caloriesPerServing = 365,
            proteinG = 23.5,
            carbsG = 16.0,
            fatG = 23.0,
            fiberG = 4.0,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 180.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 40.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kapya biber ve sarımsağı zeytinyağında 3 dakika soteleyin, doğranmış domates ve kimyonu ekleyin.",
                "Sos koyulaşınca 2 yuva açıp yumurtaları kırın, etrafına beyaz peynir ufalayın.",
                "Kapağı kapalı 5 dakika pişirip sıcak servis edin."
            ),
            stepsEn = listOf(
                "Sauté red pepper and garlic, then simmer diced tomatoes with cumin for 6 minutes.",
                "Make two wells, crack in eggs, and crumble feta around them.",
                "Cover and cook 5 minutes until egg whites set."
            )
        ),
        MealRecipe(
            id = "bf_smoked_turkey_omelet",
            titleTr = "Hindi Fümeli & Kaşarlı Protein Omlet",
            titleEn = "Turkey & Cheese High-Protein Omelet",
            subtitleTr = "32g proteinle spor günlerine güçlü başlangıç",
            subtitleEn = "32g protein power omelet for training mornings",
            imagePath = "recipes/bf_smoked_turkey_omelet.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "dairy", "chicken"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 6,
            caloriesPerServing = 355,
            proteinG = 32.0,
            carbsG = 4.5,
            fatG = 23.0,
            fiberG = 1.5,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 3.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("turkey_breast", "ing_turkey", "Hindi Füme / Dilim", "Sliced Turkey Breast", 50.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("cheese", "ing_cheese", "Kaşar Peyniri", "Kashar Cheese", 25.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "İnce doğranmış hindi dilimlerini tavada 1 dakika ısıtın.",
                "Çırpılmış yumurtaları dökün, peynir ve maydanoz ekleyip katlayarak pişirin."
            ),
            stepsEn = listOf(
                "Warm diced turkey strips in a non-stick pan for 1 minute.",
                "Pour in whisked eggs, sprinkle cheese and parsley, fold and serve."
            )
        ),
        MealRecipe(
            id = "bf_tahini_banana_toast",
            titleTr = "Tahinli & Muzlu Tam Buğday Tost",
            titleEn = "Tahini, Banana & Honey Whole-Wheat Toast",
            subtitleTr = "Sütsüz, yumurtasız doğal kalsiyum ve enerji kaynağı",
            subtitleEn = "Dairy-free, egg-free natural calcium & energy toast",
            imagePath = "recipes/bf_tahini_banana_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 3,
            caloriesPerServing = 365,
            proteinG = 11.0,
            carbsG = 53.0,
            fatG = 12.5,
            fiberG = 7.5,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("tahini", "ing_tahini", "Susam Tahini", "Tahini", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("honey", "ing_honey", "Bal / Pekmez", "Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf(
                "Ekmekleri kızartıp üzerine tahin sürün.",
                "Dilimlenmiş muz yerleştirip incecik bal ve tarçın gezdirin."
            ),
            stepsEn = listOf(
                "Toast whole wheat slices and spread with creamy tahini.",
                "Top with banana slices and a light drizzle of honey."
            )
        ),
        MealRecipe(
            id = "bf_baked_berry_oatmeal",
            titleTr = "Fırında Orman Meyveli Kek Tadında Yulaf",
            titleEn = "Baked Berry Cake-Style Oatmeal",
            subtitleTr = "Sıcak kek hissi veren yüksek lifli fırın kasesi",
            subtitleEn = "Warm cake-like high-fiber baked oats",
            imagePath = "recipes/bf_baked_berry_oatmeal.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("gluten", "egg", "dairy"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 20,
            caloriesPerServing = 350,
            proteinG = 15.0,
            carbsG = 50.0,
            fatG = 9.5,
            fiberG = 8.0,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("egg", "ing_egg", "Yumurta", "Egg", 1.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("milk", "ing_milk", "Süt", "Milk", 120.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("berries", "ing_berry", "Yaban Mersini", "Blueberries", 75.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("banana", "ing_banana", "Yarım Muz", "Half Banana", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Muzu ezip yumurta, süt, yulaf ve yaban mersiniyle küçük fırın kabında karıştırın.",
                "180°C fırında 20 dakika üzeri kızarana kadar pişirin."
            ),
            stepsEn = listOf(
                "Mash half banana and stir with egg, milk, oats, and berries in a ramekin.",
                "Bake at 180°C for 20 minutes until golden and set."
            )
        ),
        MealRecipe(
            id = "bf_lor_berry_toast",
            titleTr = "Lor Peynirli & Çilekli Fit Ekmek Üstü",
            titleEn = "Cottage Cheese & Strawberry Open Toast",
            subtitleTr = "Tatlı-tuzlu dengesiyle 3 dakikada protein kahvaltısı",
            subtitleEn = "3-minute sweet-savory high-protein toast",
            imagePath = "recipes/bf_lor_berry_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 310,
            proteinG = 21.0,
            carbsG = 37.0,
            fatG = 8.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("strawberry", "ing_strawberry", "Çilek", "Strawberries", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Ekmeklerin üzerine lor peynirini yayın.",
                "Dilimlenmiş çilek ve chia tohumu serpip servis edin."
            ),
            stepsEn = listOf(
                "Spread cottage cheese generously over whole-wheat slices.",
                "Top with sliced strawberries and a sprinkle of chia seeds."
            )
        ),
        MealRecipe(
            id = "bf_feta_olive_wrap",
            titleTr = "Peynirli, Zeytinli & Yeşillikli Kahvaltı Dürümü",
            titleEn = "Feta, Olive & Greens Breakfast Wrap",
            subtitleTr = "Evden çıkarken 4 dakikada hazırlanır, pişirme yok",
            subtitleEn = "4-minute no-cook Mediterranean grab-and-go wrap",
            imagePath = "recipes/bf_feta_olive_wrap.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 345,
            proteinG = 15.0,
            carbsG = 37.0,
            fatG = 15.0,
            fiberG = 6.0,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 55.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("olive", "ing_olive", "Dilimlenmiş Zeytin", "Sliced Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lettuce", "ing_lettuce", "Roka & Yeşillik", "Arugula & Greens", 35.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Lavaşa beyaz peynir, dilim zeytin, domates ve rokayı dizip sıkıca sarın."
            ),
            stepsEn = listOf(
                "Layer crumbled feta, olives, sliced tomato, and arugula in the wrap and roll tightly."
            )
        ),
        MealRecipe(
            id = "bf_cocoa_overnight_oats",
            titleTr = "Kakaolu & Fıstık Ezmeli Gece Yulafı",
            titleEn = "Chocolate Peanut Butter Overnight Oats",
            subtitleTr = "Sütsüz (su/bitkisel süt) veya sütle tatlı tadında sabah",
            subtitleEn = "Dessert-like high-fiber chocolate peanut oats",
            imagePath = "recipes/bf_cocoa_overnight_oats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("gluten", "nuts", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 375,
            proteinG = 15.0,
            carbsG = 48.0,
            fatG = 13.5,
            fiberG = 9.0,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("milk", "ing_milk", "Süt", "Milk", 180.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Raw Cocoa", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("peanut_butter", "ing_peanut_butter", "Fıstık Ezmesi", "Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Yulaf, süt ve kakaoyu kavanozda çalkalayıp geceden dolapta bekletin.",
                "Sabah üzerine 1 yemek kaşığı şekersiz fıstık ezmesi ekleyerek servis edin."
            ),
            stepsEn = listOf(
                "Shake oats, milk, and cocoa in a jar and refrigerate overnight.",
                "Swirl in 1 tbsp unsweetened peanut butter before eating."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // EXTRA LUNCH & DINNER MAINS (+22 -> 64 TOTAL MAINS)
    // ═════════════════════════════════════════════════════════════

    private val extraMains: List<MealRecipe> = listOf(
        MealRecipe(
            id = "main_oven_kofte_veggie_tray",
            titleTr = "Fırında Patatesli & Biberli Köfte Tepsi",
            titleEn = "Oven Sheet-Pan Turkish Meatballs & Veggies",
            subtitleTr = "Tek tepside zahmetsiz, ailece sevilen ev klasiği",
            subtitleEn = "One-tray family-favorite baked meatballs & veggies",
            imagePath = "recipes/main_oven_kofte_veggie_tray.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 25,
            caloriesPerServing = 510,
            proteinG = 35.0,
            carbsG = 38.0,
            fatG = 24.0,
            fiberG = 6.0,
            ingredients = listOf(
                ing("ground_beef", "ing_beef", "Dana Kıyma", "Lean Ground Beef", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("potato", "ing_potato", "Patates", "Potatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Salça (Sosu için)", "Tomato Paste", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf(
                "Kıymayı rendelenmiş soğan ve baharatla yoğurup yassı köfteler yapın.",
                "Dilimlenmiş patates, biber ve domatesle tepsiye dizip sulandırılmış salça gezdirin.",
                "200°C fırında 25 dakika kızarana kadar pişirin."
            ),
            stepsEn = listOf(
                "Season ground beef with grated onion and cumin; shape into patties.",
                "Arrange with potato wedges, pepper, and tomato; drizzle thinned tomato paste.",
                "Bake at 200°C for 25 minutes until golden."
            )
        ),
        MealRecipe(
            id = "main_chicken_noodle_soup",
            titleTr = "Limonlu & Bol Tavuklu Şifa Çorbası",
            titleEn = "Lemon & Shredded Chicken Healing Soup",
            subtitleTr = "Bağışıklık dostu, yüksek proteinli sıcak tencere",
            subtitleEn = "Immunity-boosting high-protein Turkish chicken soup",
            imagePath = "recipes/main_chicken_noodle_soup.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 20,
            caloriesPerServing = 380,
            proteinG = 38.0,
            carbsG = 34.0,
            fatG = 9.0,
            fiberG = 3.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("pasta", "ing_pasta", "Arpa Şehriye / Erişte", "Orzo / Noodles", 35.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Rendelenmiş Havuç", "Grated Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tavuk göğsünü havuçla birlikte 3 su bardağı suda 14 dakika haşlayıp didikleyin.",
                "Suyuna arpa şehriye ekleyip 6 dakika daha kaynatın.",
                "Bol limon ve taze maydanozla sıcak servis edin."
            ),
            stepsEn = listOf(
                "Simmer chicken breast and grated carrot in 3 cups water for 14 minutes; shred chicken.",
                "Add orzo/noodles and boil 6 more minutes until tender.",
                "Finish with fresh lemon juice and chopped parsley."
            )
        ),
        MealRecipe(
            id = "main_salmon_quinoa_power",
            titleTr = "Izgara Somon & Kinoalı Yeşil Kase",
            titleEn = "Seared Salmon & Quinoa Green Power Bowl",
            subtitleTr = "Omega-3 ve tam tahılla beyin & kas dostu akşam",
            subtitleEn = "Omega-3 & complete-grain recovery dinner bowl",
            imagePath = "recipes/main_salmon_quinoa_power.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.GRILL_PAN, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("fish", "avocado"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 14,
            caloriesPerServing = 530,
            proteinG = 39.0,
            carbsG = 36.0,
            fatG = 26.0,
            fiberG = 8.0,
            ingredients = listOf(
                ing("salmon", "ing_salmon", "Somon Fileto", "Salmon Fillet", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("quinoa", "ing_quinoa", "Kinoa", "Quinoa", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kinoayı 12 dakika haşlayıp süzün.",
                "Somonu döküm tavada derisi alta gelecek şekilde 4 dakika, çevirip 3 dakika mühürleyin.",
                "Kasede kinoa, avokado, salatalık ve limonla servis edin."
            ),
            stepsEn = listOf(
                "Boil quinoa for 12 minutes and drain.",
                "Sear salmon fillet on a hot grill pan 4 minutes skin-side down, flip 3 minutes.",
                "Assemble with quinoa, avocado, cucumber, and fresh lemon."
            )
        ),
        MealRecipe(
            id = "main_mercimek_koftesi",
            titleTr = "Ev Yapımı Fit Mercimek Köftesi Tabağı",
            titleEn = "Turkish Red Lentil & Bulgur Kofte Plate",
            subtitleTr = "Bitkisel proteinli, serin ve çok doyurucu Türk klasiği",
            subtitleEn = "Plant-based savory Turkish lentil patties with crisp lettuce",
            imagePath = "recipes/main_mercimek_koftesi.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.BUDGET, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes", "gluten"),
            prepTimeMinutes = 12,
            cookTimeMinutes = 16,
            caloriesPerServing = 445,
            proteinG = 21.0,
            carbsG = 68.0,
            fatG = 9.0,
            fiberG = 14.5,
            ingredients = listOf(
                ing("red_lentil", "ing_lentil", "Kırmızı Mercimek", "Red Lentils", 75.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("bulgur", "ing_bulgur", "İnce Köftelik Bulgur", "Fine Bulgur", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("lettuce", "ing_lettuce", "Marul Yaprakları", "Crisp Lettuce Leaves", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Mercimeği 15 dakika haşlayıp suyunu çekince ince bulguru içine ekleyip 10 dakika demlendirin.",
                "Zeytinyağında kavrulmuş soğan-salça karışımı, kimyon ve maydanozla yoğurup şekil verin.",
                "Taze marul yaprakları ve limonla servis edin."
            ),
            stepsEn = listOf(
                "Simmer red lentils 15 minutes; stir in fine bulgur off-heat and steam 10 minutes.",
                "Knead with sautéed onion, tomato paste, cumin, and parsley; shape into bites.",
                "Serve tucked inside crisp lettuce leaves with lemon."
            )
        ),
        MealRecipe(
            id = "main_fit_chicken_caesar",
            titleTr = "Yoğurt Soslu Fit Tavuklu Sezar Salata",
            titleEn = "Light Yogurt-Dressed Chicken Caesar Salad",
            subtitleTr = "Mayonezsiz, çıtır krutonlu ve 44g proteinli",
            subtitleEn = "Mayo-free creamy yogurt Caesar with 44g protein",
            imagePath = "recipes/main_fit_chicken_caesar.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "dairy", "gluten"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 8,
            caloriesPerServing = 435,
            proteinG = 44.0,
            carbsG = 28.0,
            fatG = 15.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("lettuce", "ing_lettuce", "Yedikule / Marul", "Romaine Lettuce", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt (Sos)", "Greek Yogurt", 60.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("whole_wheat_bread", "ing_bread", "Küp Kızarmış Ekmek", "Whole Wheat Croutons", 1.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("cheese", "ing_cheese", "Rendelenmiş Eski Kaşar", "Grated Aged Cheese", 20.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tavuk göğsünü baharatla tavada 8 dakika pişirip dilimleyin.",
                "Süzme yoğurt, sarımsak, limon suyu ve rendelenmiş peyniri çırpıp sos yapın.",
                "Marul, kızarmış ekmek küpleri ve sıcak tavukla harmanlayın."
            ),
            stepsEn = listOf(
                "Pan-sear seasoned chicken breast for 8 minutes and slice.",
                "Whisk Greek yogurt, minced garlic, lemon juice, and grated cheese for dressing.",
                "Toss romaine, toasted bread cubes, and chicken with the light Caesar dressing."
            )
        ),
        MealRecipe(
            id = "main_airfryer_chicken_zucchini_skewer",
            titleTr = "Airfryer Kabaklı & Kapya Biberli Tavuk Şiş",
            titleEn = "Airfryer Chicken, Zucchini & Pepper Skewers",
            subtitleTr = "12 dakikada düşük karbonhidratlı ızgara tadı",
            subtitleEn = "Low-carb grill flavor in 12 airfryer minutes",
            imagePath = "recipes/main_airfryer_chicken_zucchini_skewer.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("chicken"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 12,
            caloriesPerServing = 385,
            proteinG = 44.0,
            carbsG = 16.0,
            fatG = 15.0,
            fiberG = 4.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Kuşbaşı Tavuk", "Cubed Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("zucchini", "ing_zucchini", "Kabak", "Zucchini", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("oregano", "ing_spice", "Kekik & Pul Biber", "Oregano & Chili", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tavuk, halka kabak ve kapya biberleri zeytinyağı ve kekikle harmanlayın.",
                "190°C airfryer'da 12 dakika (ortasında karıştırarak) pişirin."
            ),
            stepsEn = listOf(
                "Toss cubed chicken, zucchini coins, and red pepper with olive oil and oregano.",
                "Air-fry at 190°C for 12 minutes, shaking halfway through."
            )
        ),
        MealRecipe(
            id = "main_olive_oil_barbunya",
            titleTr = "Zeytinyağlı Havuçlu & Patatesli Barbunya",
            titleEn = "Mediterranean Olive Oil Borlotti Beans",
            subtitleTr = "Bitkisel protein ve lif zengini soğuk/ılık meze-yemek",
            subtitleEn = "High-fiber Turkish olive oil borlotti bean classic",
            imagePath = "recipes/main_olive_oil_barbunya.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 410,
            proteinG = 16.5,
            carbsG = 58.0,
            fatG = 11.5,
            fiberG = 14.0,
            ingredients = listOf(
                ing("white_beans", "ing_beans", "Haşlanmış Barbunya", "Cooked Borlotti Beans", 160.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("potato", "ing_potato", "Patates", "Potato", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Rendelenmiş Domates", "Grated Tomato", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Sızma Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğan, küp havuç ve patatesi zeytinyağında 4 dakika çevirin.",
                "Domates, barbunya ve 1 su bardağı sıcak su ekleyip 20 dakika yumuşayana kadar pişirin."
            ),
            stepsEn = listOf(
                "Sauté diced onion, carrot, and potato in olive oil for 4 minutes.",
                "Add grated tomato, beans, and 1 cup water; simmer 20 minutes until tender."
            )
        ),
        MealRecipe(
            id = "main_baked_garlic_chicken_mushroom",
            titleTr = "Fırında Sarımsaklı Mantarlı Tavuk Güveç",
            titleEn = "Oven Garlic Mushroom Chicken Bake",
            subtitleTr = "Kremasız, kendi suyunda lokum gibi pişen tavuk",
            subtitleEn = "Cream-free juicy garlic mushroom baked chicken",
            imagePath = "recipes/main_baked_garlic_chicken_mushroom.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("chicken", "mushroom"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 405,
            proteinG = 46.0,
            carbsG = 14.0,
            fatG = 17.5,
            fiberG = 3.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 190.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("mushroom", "ing_mushroom", "Kültür Mantarı", "Mushrooms", 140.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 3.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tavuk, doğranmış mantar, bütün sarımsak dişleri ve çeri domatesleri fırın kabına dizin.",
                "Zeytinyağı, kekik ve karabiber gezdirip 195°C fırında 25 dakika pişirin."
            ),
            stepsEn = listOf(
                "Arrange chicken, sliced mushrooms, garlic cloves, and cherry tomatoes in a baking dish.",
                "Drizzle olive oil and thyme; roast at 195°C for 25 minutes."
            )
        ),
        MealRecipe(
            id = "main_tuna_pasta_salad",
            titleTr = "Ton Balıklı & Mısırlı Soğuk Makarna Salatası",
            titleEn = "Mediterranean Tuna & Corn Pasta Salad",
            subtitleTr = "İş veya okul için saklama kabına en uygun öğün",
            subtitleEn = "Meal-prep friendly chilled tuna pasta bowl",
            imagePath = "recipes/main_tuna_pasta_salad.webp",
            allowedSlots = listOf(MealSlotType.LUNCH),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("fish", "gluten"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 495,
            proteinG = 35.0,
            carbsG = 58.0,
            fatG = 12.5,
            fiberG = 7.5,
            ingredients = listOf(
                ing("pasta", "ing_pasta", "Tam Buğday Burgu Makarna", "Whole Wheat Fusilli", 70.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tuna", "ing_tuna", "Light Ton Balığı", "Light Canned Tuna", 120.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("corn", "ing_corn", "Mısır", "Sweet Corn", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı & Limon", "Olive Oil & Lemon", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Makarnayı haşlayıp soğuk sudan geçirin.",
                "Ton balığı, mısır, küp salatalık, çeri domates ve limon-zeytinyağıyla harmanlayın."
            ),
            stepsEn = listOf(
                "Boil whole-wheat pasta and rinse under cool water.",
                "Toss with drained tuna, corn, diced cucumber, cherry tomatoes, and lemon-olive oil."
            )
        ),
        MealRecipe(
            id = "main_beef_fajita_skillet",
            titleTr = "Renkli Biberli Dana Et Fajita Tava",
            titleEn = "Sizzling Pepper & Beef Fajita Skillet",
            subtitleTr = "Yüksek ateşte 12 dakikada yüksek proteinli Meksika esintisi",
            subtitleEn = "12-minute sizzling high-protein beef & pepper skillet",
            imagePath = "recipes/main_beef_fajita_skillet.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 10,
            caloriesPerServing = 460,
            proteinG = 40.0,
            carbsG = 22.0,
            fatG = 23.0,
            fiberG = 5.0,
            ingredients = listOf(
                ing("beef_steak", "ing_beef", "Jülyen Dana Et", "Sliced Lean Beef", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Kimyon & Toz Biber", "Cumin & Paprika", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Jülyen doğranmış etleri baharatla harmanlayıp çok kızgın tavada 5 dakika mühürleyin.",
                "Şerit doğranmış biberleri ve soğanı ekleyip 5 dakika daha diri kalacak şekilde soteleyin."
            ),
            stepsEn = listOf(
                "Sear spiced beef strips in a very hot skillet for 5 minutes.",
                "Toss in sliced peppers and onion; cook 5 more minutes until tender-crisp."
            )
        ),
        MealRecipe(
            id = "main_hummus_roasted_veggie_bowl",
            titleTr = "Ev Yapımı Humus & Fırın Sebze Kasesi",
            titleEn = "Homemade Hummus & Roasted Veggie Bowl",
            subtitleTr = "Rondoda 2 dk humus üzerinde karamelize sebzeler",
            subtitleEn = "2-min food processor hummus topped with caramelized veggies",
            imagePath = "recipes/main_hummus_roasted_veggie_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.FOOD_PROCESSOR, KitchenAppliance.OVEN),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 20,
            caloriesPerServing = 440,
            proteinG = 16.0,
            carbsG = 52.0,
            fatG = 18.0,
            fiberG = 13.0,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 140.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tahini", "ing_tahini", "Tahin", "Tahini", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("zucchini", "ing_zucchini", "Kabak", "Zucchini", 110.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kabak, havuç ve biberi 200°C fırında 20 dakika közleyin.",
                "Nohut, tahin, limon suyu ve az suyu rondoda pürüzsüz humus olana kadar çekin.",
                "Kaseye humusu yayıp sıcak fırın sebzelerini üzerine yerleştirin."
            ),
            stepsEn = listOf(
                "Roast diced zucchini, carrot, and red pepper at 200°C for 20 minutes.",
                "Blend chickpeas, tahini, lemon juice, and water in a food processor until silky.",
                "Spread hummus in a bowl and pile roasted veggies on top."
            )
        ),
        MealRecipe(
            id = "main_grilled_seabass_arugula",
            titleTr = "Izgara Levrek & Limonlu Roka Salatası",
            titleEn = "Char-Grilled Sea Bass & Arugula Salad",
            subtitleTr = "Düşük kalorili, hafif ve ferah sahil akşamı",
            subtitleEn = "Low-calorie, clean-protein coastal dinner",
            imagePath = "recipes/main_grilled_seabass_arugula.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.GRILL_PAN),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 355,
            proteinG = 38.0,
            carbsG = 10.0,
            fatG = 17.5,
            fiberG = 3.0,
            ingredients = listOf(
                ing("sea_bass", "ing_white_fish", "Levrek Fileto", "Sea Bass Fillet", 190.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("lettuce", "ing_lettuce", "Taze Roka", "Fresh Arugula", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Levrek filetoyu hafif zeytinyağlayıp kızgın ızgara tavada 4'er dakika pişirin.",
                "Bol limonlu roka ve çeri domates salatası eşliğinde servis edin."
            ),
            stepsEn = listOf(
                "Brush sea bass lightly with olive oil and grill 4 minutes per side.",
                "Serve alongside lemon-dressed arugula and cherry tomatoes."
            )
        ),
        MealRecipe(
            id = "main_homemade_pesto_turkey",
            titleTr = "Rondo Ev Yapımı Pesto Soslu Hindi & Pirinç",
            titleEn = "Fresh Processor-Pesto Turkey & Basmati",
            subtitleTr = "Katkısız taze fesleğen/maydanoz sosuyla şef tabağı",
            subtitleEn = "Additive-free fresh herb pesto with lean turkey",
            imagePath = "recipes/main_homemade_pesto_turkey.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.FOOD_PROCESSOR, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "nuts"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 14,
            caloriesPerServing = 520,
            proteinG = 45.0,
            carbsG = 49.0,
            fatG = 15.5,
            fiberG = 4.0,
            ingredients = listOf(
                ing("turkey_breast", "ing_turkey", "Hindi Göğsü", "Turkey Breast", 175.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("parsley", "ing_parsley", "Taze Maydanoz / Fesleğen", "Fresh Parsley / Basil", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yeşillik, ceviz, sarımsak ve zeytinyağını rondoda 20 saniye çekip taze pesto hazırlayın.",
                "Hindi dilimlerini tavada 8 dakika pişirip pirinç üzerinde pesto sosla servis edin."
            ),
            stepsEn = listOf(
                "Pulse fresh herbs, walnuts, garlic, and olive oil in a food processor for fresh pesto.",
                "Pan-sear turkey strips for 8 minutes and spoon pesto over turkey and basmati."
            )
        ),
        MealRecipe(
            id = "main_baked_cauliflower_gratin",
            titleTr = "Fırında Yoğurt & Kaşarlı Karnabahar Graten",
            titleEn = "Light Oven Cauliflower & Cheese Bake",
            subtitleTr = "Beşamel sossuz, yoğurtla hafifletilmiş fırın lezzeti",
            subtitleEn = "No-béchamel yogurt-lightened golden cauliflower bake",
            imagePath = "recipes/main_baked_cauliflower_gratin.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("dairy", "egg"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 355,
            proteinG = 23.0,
            carbsG = 22.0,
            fatG = 19.5,
            fiberG = 7.0,
            ingredients = listOf(
                ing("cauliflower", "ing_cauliflower", "Karnabahar", "Cauliflower", 240.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Yoğurt", "Greek Yogurt", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("egg", "ing_egg", "Yumurta", "Egg", 1.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cheese", "ing_cheese", "Rendelenmiş Kaşar", "Shredded Cheese", 35.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS)
            ),
            stepsTr = listOf(
                "Karnabahar çiçeklerini hafif haşlayıp fırın kabına alın.",
                "Yoğurt ve yumurtayı çırpıp üzerine dökün, kaşar serpip 195°C fırında 22 dakika kızartın."
            ),
            stepsEn = listOf(
                "Parboil cauliflower florets and place in a baking dish.",
                "Pour whisked yogurt and egg over top, sprinkle cheese, and bake at 195°C for 22 min."
            )
        ),
        MealRecipe(
            id = "main_kettle_couscous_chicken",
            titleTr = "Kettle Kuskuslu & Izgara Tavuklu Pratik Kase",
            titleEn = "5-Min Kettle Couscous & Chicken Bowl",
            subtitleTr = "Kettle ile 5 dakikada şişen kuskus ve sulu tavuk",
            subtitleEn = "5-minute kettle-steamed couscous with seared chicken",
            imagePath = "recipes/main_kettle_couscous_chicken.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.ELECTRIC_KETTLE, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 8,
            caloriesPerServing = 490,
            proteinG = 43.0,
            carbsG = 53.0,
            fatG = 11.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("bulgur", "ing_bulgur", "İnce Kuskus / İnce Bulgur", "Couscous / Fine Bulgur", 65.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kuskus/ince bulgurun üzerine kettle'dan sıcak su ekleyip 5 dakika kapağını kapalı demlendirin.",
                "Tavukları tavada 7 dakika pişirip domates, salatalık ve maydanozla kasede buluşturun."
            ),
            stepsEn = listOf(
                "Steep couscous/fine bulgur with boiling kettle water covered for 5 minutes.",
                "Pan-sear chicken for 7 minutes and toss with chopped tomato, cucumber, and parsley."
            )
        ),
        MealRecipe(
            id = "main_beef_zucchini_stew",
            titleTr = "Kıymalı & Dereotlu Kabak Yemeği",
            titleEn = "Turkish Ground Beef & Zucchini Stew",
            subtitleTr = "Düşük kalorili, ödem attıran hafif tencere yemeği",
            subtitleEn = "Low-calorie, light Turkish zucchini skillet with beef",
            imagePath = "recipes/main_beef_zucchini_stew.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "dairy"),
            prepTimeMinutes = 7,
            cookTimeMinutes = 18,
            caloriesPerServing = 385,
            proteinG = 30.0,
            carbsG = 21.0,
            fatG = 19.5,
            fiberG = 5.5,
            ingredients = listOf(
                ing("zucchini", "ing_zucchini", "Yeşil Kabak", "Zucchini", 240.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("ground_beef", "ing_beef", "Az Yağlı Kıyma", "Lean Ground Beef", 120.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomato", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Yoğurt (Üzerine)", "Yogurt", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("parsley", "ing_parsley", "Dereotu", "Fresh Dill", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Soğan ve kıymayı tencerede kavurun, küp kabak ve domatesi ekleyin.",
                "Kendi suyunda kısık ateşte 15 dakika pişirin, dereotu ve yoğurtla servis edin."
            ),
            stepsEn = listOf(
                "Brown onion and lean beef, then add cubed zucchini and diced tomatoes.",
                "Simmer covered for 15 minutes; serve with fresh dill and yogurt."
            )
        ),
        MealRecipe(
            id = "main_lentil_spinach_soup",
            titleTr = "Ispanaklı Yeşil Mercimek Çorbası",
            titleEn = "Iron-Rich Spinach & Green Lentil Soup",
            subtitleTr = "Bitkisel demir ve C vitamini sinerjisi",
            subtitleEn = "Plant iron & vitamin C synergy soup",
            imagePath = "recipes/main_lentil_spinach_soup.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 22,
            caloriesPerServing = 355,
            proteinG = 21.0,
            carbsG = 48.0,
            fatG = 8.0,
            fiberG = 14.0,
            ingredients = listOf(
                ing("green_lentil", "ing_lentil", "Yeşil Mercimek", "Green Lentils", 80.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğanı kavurup yeşil mercimek ve 3 su bardağı sıcak suyla 20 dakika kaynatın.",
                "Son 2 dakikada doğranmış ıspanakları ekleyip bol limonla servis edin."
            ),
            stepsEn = listOf(
                "Sauté onion, add green lentils and 3 cups hot water, simmer 20 minutes.",
                "Fold in fresh spinach for the final 2 minutes and finish with lemon."
            )
        ),
        MealRecipe(
            id = "main_airfryer_meatball_wedges",
            titleTr = "Airfryer Baharatlı Köfte & Tatlı Patates",
            titleEn = "Airfryer Spiced Meatballs & Sweet Potato",
            subtitleTr = "14 dakikada duman kokusu olmadan çıtır köfte keyfi",
            subtitleEn = "Smoke-free 14-minute crispy meatballs & sweet potato",
            imagePath = "recipes/main_airfryer_meatball_wedges.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 14,
            caloriesPerServing = 515,
            proteinG = 35.0,
            carbsG = 40.0,
            fatG = 23.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("ground_beef", "ing_beef", "Az Yağlı Dana Kıyma", "Lean Ground Beef", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("sweet_potato", "ing_sweet_potato", "Tatlı Patates", "Sweet Potato", 160.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Soğan", "Onion", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tatlı patates dilimlerini 195°C airfryer'da 6 dakika önden pişirin.",
                "Baharatlı yuvarlak köfteleri sepete ekleyip 8-9 dakika daha pişirin."
            ),
            stepsEn = listOf(
                "Air-fry sweet potato wedges at 195°C for 6 minutes first.",
                "Add seasoned meatballs to the basket and cook 8–9 more minutes."
            )
        ),
        MealRecipe(
            id = "main_cheese_veggie_quesadilla",
            titleTr = "Tost Makinesinde Sebzeli & Kaşarlı Quesadilla",
            titleEn = "Pressed Veggie & Cheese Whole-Wheat Quesadilla",
            subtitleTr = "7 dakikada çıtır, eriyen peynirli vejetaryen öğün",
            subtitleEn = "7-minute crispy pressed vegetarian quesadilla",
            imagePath = "recipes/main_cheese_veggie_quesadilla.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 5,
            caloriesPerServing = 435,
            proteinG = 22.0,
            carbsG = 44.0,
            fatG = 19.0,
            fiberG = 7.0,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Tortilla", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("cheese", "ing_cheese", "Kaşar Peyniri", "Kashar Cheese", 55.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("red_pepper", "ing_red_pepper", "İnce Kapya Biber", "Diced Red Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("corn", "ing_corn", "Mısır", "Sweet Corn", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Ispanak", "Spinach", 35.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Lavaşın yarısına peynir, ince biber, mısır ve ıspanağı yayın; ikiye katlayın.",
                "Tost makinesinde 4-5 dakika dışı çıtır, içi eriyene kadar bastırın."
            ),
            stepsEn = listOf(
                "Fill half the tortilla with cheese, diced red pepper, corn, and spinach; fold over.",
                "Press in the toaster for 4–5 minutes until crisp and melty."
            )
        ),
        MealRecipe(
            id = "main_eggplant_chickpea_curry",
            titleTr = "Körili Patlıcanlı & Nohutlu Tencere",
            titleEn = "Spiced Eggplant & Chickpea Skillet",
            subtitleTr = "Aromatik baharatlarla %100 bitkisel doyurucu akşam",
            subtitleEn = "Aromatic plant-based spiced eggplant & chickpea dinner",
            imagePath = "recipes/main_eggplant_chickpea_curry.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 20,
            caloriesPerServing = 405,
            proteinG = 15.5,
            carbsG = 52.0,
            fatG = 14.5,
            fiberG = 14.0,
            ingredients = listOf(
                ing("eggplant", "ing_eggplant", "Küp Patlıcan", "Cubed Eggplant", 180.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 140.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 2.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Köri & Kimyon", "Curry & Cumin", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küp patlıcan ve sarımsağı zeytinyağında 6 dakika soteleyin.",
                "Domates, nohut ve baharatları ekleyip 14 dakika kısık ateşte pişirin."
            ),
            stepsEn = listOf(
                "Sauté cubed eggplant and garlic in olive oil for 6 minutes.",
                "Stir in diced tomatoes, chickpeas, and curry spice; simmer 14 minutes."
            )
        ),
        MealRecipe(
            id = "main_chicken_avocado_bowl",
            titleTr = "Avokadolu, Mısırlı & Tavuklu Meksika Kasesi",
            titleEn = "Chicken, Avocado & Corn Burrito Bowl",
            subtitleTr = "Glutensiz, sütsüz, renkli ve makro şampiyonu kase",
            subtitleEn = "Gluten-free, dairy-free colorful macro-champion bowl",
            imagePath = "recipes/main_chicken_avocado_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "avocado"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 14,
            caloriesPerServing = 525,
            proteinG = 43.0,
            carbsG = 48.0,
            fatG = 18.0,
            fiberG = 9.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("corn", "ing_corn", "Mısır", "Sweet Corn", 45.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Basmati pirinci pişirin; küp tavukları kimyon ve toz biberle tavada 8 dakika mühürleyin.",
                "Kasede pirinç, mısır, küp domates, avokado ve sıcak tavuğu limonla birleştirin."
            ),
            stepsEn = listOf(
                "Cook basmati rice and sear spiced diced chicken in a pan for 8 minutes.",
                "Assemble rice, sweet corn, diced tomato, avocado, and chicken with fresh lemon."
            )
        ),
        MealRecipe(
            id = "main_baked_tofu_sweet_potato",
            titleTr = "Fırında Çıtır Tofu & Tatlı Patates Tepsisi",
            titleEn = "Oven-Crispy Tofu & Sweet Potato Tray",
            subtitleTr = "Glutensiz, sütsüz yüksek bitkisel proteinli akşam",
            subtitleEn = "Gluten-free, dairy-free crispy plant-protein tray",
            imagePath = "recipes/main_baked_tofu_sweet_potato.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("soy", "broccoli"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 24,
            caloriesPerServing = 445,
            proteinG = 25.0,
            carbsG = 46.0,
            fatG = 17.5,
            fiberG = 8.5,
            ingredients = listOf(
                ing("tofu", "ing_tofu", "Sert Tofu", "Firm Tofu", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("sweet_potato", "ing_sweet_potato", "Tatlı Patates", "Sweet Potato", 160.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küp tofu ve tatlı patatesi zeytinyağı ve baharatla harmanlayıp 200°C fırında 16 dakika pişirin.",
                "Brokoli çiçeklerini ekleyip 8 dakika daha çıtırlaşana kadar fırınlayın."
            ),
            stepsEn = listOf(
                "Toss cubed firm tofu and sweet potato with olive oil and spices; roast at 200°C for 16 min.",
                "Add broccoli florets and bake 8 more minutes until golden."
            )
        ),
        MealRecipe(
            id = "main_steamed_salmon_broccoli",
            titleTr = "Buharda Limonlu Somon & Tatlı Patates",
            titleEn = "Steamed Lemon Salmon & Sweet Potato",
            subtitleTr = "Sıfır ilave yağ ile omega-3 deposu hafif akşam",
            subtitleEn = "Zero added oil omega-3 rich gentle dinner",
            imagePath = "recipes/main_steamed_salmon_broccoli.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STEAMER),
            allergenKeys = listOf("fish", "broccoli"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 15,
            caloriesPerServing = 455,
            proteinG = 37.0,
            carbsG = 34.0,
            fatG = 19.0,
            fiberG = 7.0,
            ingredients = listOf(
                ing("salmon", "ing_salmon", "Somon Fileto", "Salmon Fillet", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("sweet_potato", "ing_sweet_potato", "Dilim Tatlı Patates", "Sliced Sweet Potato", 130.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tatlı patates dilimlerini buharlı pişiricide 6 dakika önden pişirin.",
                "Somon ve brokoliyi ekleyip 9 dakika daha buharda pişirin, limonla servis edin."
            ),
            stepsEn = listOf(
                "Steam sliced sweet potatoes for 6 minutes first.",
                "Add salmon and broccoli and steam 9 more minutes; serve with fresh lemon."
            )
        ),
        MealRecipe(
            id = "main_pressure_chicken_chickpea",
            titleTr = "Düdüklüde Tavuklu & Nohutlu Ev Yemeği",
            titleEn = "Pressure-Cooked Chicken & Chickpea Stew",
            subtitleTr = "20 dakikada lokum gibi yüksek proteinli tencere",
            subtitleEn = "20-minute tender high-protein comfort stew",
            imagePath = "recipes/main_pressure_chicken_chickpea.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.PRESSURE_COOKER),
            allergenKeys = listOf("chicken", "legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 18,
            caloriesPerServing = 485,
            proteinG = 45.0,
            carbsG = 44.0,
            fatG = 13.0,
            fiberG = 10.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Kuşbaşı Tavuk", "Cubed Chicken", 165.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 120.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Soğan, havuç ve tavuğu düdüklüde 3 dakika çevirin.",
                "Domates, nohut ve 1.5 su bardağı su ekleyip kapağını kapatın, 15 dakika pişirin."
            ),
            stepsEn = listOf(
                "Sauté onion, carrot, and cubed chicken in the pressure cooker for 3 minutes.",
                "Add tomatoes, chickpeas, and 1.5 cups water; seal and pressure-cook 15 minutes."
            )
        ),
        MealRecipe(
            id = "main_creamy_yogurt_pasta_spinach",
            titleTr = "Ispanaklı & Sarımsaklı Yoğurtlu Mantı Tadında Makarna",
            titleEn = "Turkish Yogurt & Spinach Garlic Pasta",
            subtitleTr = "Pratik, ekonomik ve mantı keyfinde hafif akşam",
            subtitleEn = "Cozy Turkish-style garlic yogurt pasta with spinach",
            imagePath = "recipes/main_creamy_yogurt_pasta_spinach.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.QUICK, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("gluten", "dairy"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 12,
            caloriesPerServing = 445,
            proteinG = 21.0,
            carbsG = 63.0,
            fatG = 11.5,
            fiberG = 8.0,
            ingredients = listOf(
                ing("pasta", "ing_pasta", "Tam Buğday Makarna", "Whole Wheat Pasta", 80.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı & Pul Biber", "Olive Oil & Paprika", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Makarnayı haşlayın, son 1 dakikada ıspanakları içine atıp birlikte süzün.",
                "Üzerine sarımsaklı yoğurt ve pul biberli zeytinyağı gezdirip servis edin."
            ),
            stepsEn = listOf(
                "Boil pasta and toss spinach in for the final 60 seconds, then drain.",
                "Top with garlicky Greek yogurt and warm paprika olive oil."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // EXTRA SNACKS (+10 -> 22 TOTAL SNACKS)
    // ═════════════════════════════════════════════════════════════

    private val extraSnacks: List<MealRecipe> = listOf(
        MealRecipe(
            id = "snk_tahini_banana_bites",
            titleTr = "Tahin & Tarçınlı Muz Dilimleri",
            titleEn = "Tahini & Cinnamon Banana Bites",
            subtitleTr = "Kuruyemişsiz, sütsüz tatlı krizine 1 dakikalık çözüm",
            subtitleEn = "Nut-free, dairy-free 1-minute sweet energy bite",
            imagePath = "recipes/snk_tahini_banana_bites.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = emptyList(),
            allergenKeys = emptyList(),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 195,
            proteinG = 4.0,
            carbsG = 30.0,
            fatG = 7.5,
            fiberG = 4.0,
            ingredients = listOf(
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tahini", "ing_tahini", "Tahin", "Tahini", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf("Muzu dilimleyip üzerine tahin ve tarçın gezdirerek tüketin."),
            stepsEn = listOf("Slice banana, drizzle with tahini, and dust with cinnamon.")
        ),
        MealRecipe(
            id = "snk_baked_apple_chips",
            titleTr = "Airfryer Tarçınlı Çıtır Elma Cipsi",
            titleEn = "Airfryer Cinnamon Crispy Apple Chips",
            subtitleTr = "Sadece 105 kcal, sıfır şeker çıtır atıştırmalık",
            subtitleEn = "Only 105 kcal zero-sugar crunchy snack",
            imagePath = "recipes/snk_baked_apple_chips.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = emptyList(),
            prepTimeMinutes = 3,
            cookTimeMinutes = 12,
            caloriesPerServing = 105,
            proteinG = 0.5,
            carbsG = 26.0,
            fatG = 0.5,
            fiberG = 4.5,
            ingredients = listOf(
                ing("apple", "ing_apple", "Elma", "Apple", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Elmayı çok ince dilimleyip tarçınla harmanlayın.",
                "160°C airfryer'da 12 dakika çıtırlaşana kadar kurutun."
            ),
            stepsEn = listOf(
                "Thinly slice an apple and dust evenly with cinnamon.",
                "Air-fry at 160°C for 12 minutes until crisp."
            )
        ),
        MealRecipe(
            id = "snk_yogurt_mint_cucumber_dip",
            titleTr = "Naneli Süzme Yoğurt & Renkli Biber Çubukları",
            titleEn = "Mint Greek Yogurt Dip & Pepper Sticks",
            subtitleTr = "C vitamini ve probiyotik zengini serin ara öğün",
            subtitleEn = "Vitamin C & probiotic refreshing crunch snack",
            imagePath = "recipes/snk_yogurt_mint_cucumber_dip.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 165,
            proteinG = 14.0,
            carbsG = 13.0,
            fatG = 6.0,
            fiberG = 3.0,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Süzme yoğurdu kuru nane ve kekikle karıştırın, şerit biber ve salatalıkla tüketin."),
            stepsEn = listOf("Stir dried mint into Greek yogurt and dip fresh red pepper and cucumber sticks.")
        ),
        MealRecipe(
            id = "snk_cottage_cherry_tomato",
            titleTr = "Zeytinyağlı Lor Peyniri & Çeri Domates Kasesi",
            titleEn = "Olive Oil Cottage Cheese & Cherry Tomato Cup",
            subtitleTr = "Tuzlu atıştırmalık sevenler için 19g protein",
            subtitleEn = "19g protein savory Mediterranean snack cup",
            imagePath = "recipes/snk_cottage_cherry_tomato.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 185,
            proteinG = 19.0,
            carbsG = 8.0,
            fatG = 8.5,
            fiberG = 2.0,
            ingredients = listOf(
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 110.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf("Lor peynirini ikiye bölünmüş çeri domates, kekik ve 1 tatlı kaşığı zeytinyağıyla karıştırın."),
            stepsEn = listOf("Combine cottage cheese, halved cherry tomatoes, oregano, and 1 tsp olive oil.")
        ),
        MealRecipe(
            id = "snk_strawberry_almond_plate",
            titleTr = "Taze Çilek & Çiğ Badem Tabağı",
            titleEn = "Fresh Strawberries & Raw Almonds",
            subtitleTr = "Antioksidan ve E vitamini deposu hafif ara öğün",
            subtitleEn = "Antioxidant & vitamin E light afternoon plate",
            imagePath = "recipes/snk_strawberry_almond_plate.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 170,
            proteinG = 5.0,
            carbsG = 15.0,
            fatG = 10.5,
            fiberG = 5.0,
            ingredients = listOf(
                ing("strawberry", "ing_strawberry", "Taze Çilek", "Fresh Strawberries", 140.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("almond", "ing_almond", "Çiğ Badem", "Raw Almonds", 20.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf("Çilekleri yıkayıp çiğ bademlerle birlikte taze tüketin."),
            stepsEn = listOf("Wash fresh strawberries and enjoy alongside raw almonds.")
        ),
        MealRecipe(
            id = "snk_lemon_chia_yogurt",
            titleTr = "Limon Kabuklu & Chia Tohumlu Yoğurt",
            titleEn = "Lemon Zest & Chia Seed Yogurt Cup",
            subtitleTr = "Ferahlatıcı, lifli ve sindirim dostu",
            subtitleEn = "Bright, refreshing high-fiber yogurt snack",
            imagePath = "recipes/snk_lemon_chia_yogurt.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 180,
            proteinG = 13.0,
            carbsG = 14.0,
            fatG = 8.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 140.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("lemon", "ing_lemon", "Limon Kabuğu & Suyu", "Lemon Zest & Juice", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("honey", "ing_honey", "Bal", "Honey", 0.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf("Süzme yoğurt, chia tohumu, rendelenmiş limon kabuğu ve yarım kaşık balı karıştırıp 10 dakika bekletin."),
            stepsEn = listOf("Stir chia seeds, lemon zest, and half tsp honey into Greek yogurt; rest 10 minutes.")
        ),
        MealRecipe(
            id = "snk_mini_protein_waffle",
            titleTr = "Mini Kakaolu Fit Waffle Dilimi",
            titleEn = "Mini Cocoa Fit Waffle Snack",
            subtitleTr = "Kahve yanında suçluluk duygusuz tatlı eşlikçisi",
            subtitleEn = "Guilt-free coffee companion cocoa waffle",
            imagePath = "recipes/snk_mini_protein_waffle.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.WAFFLE_MAKER),
            allergenKeys = listOf("egg", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 5,
            caloriesPerServing = 215,
            proteinG = 11.5,
            carbsG = 27.0,
            fatG = 7.0,
            fiberG = 4.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf", "Oats", 30.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("egg", "ing_egg", "Yumurta", "Egg", 1.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Raw Cocoa", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("banana", "ing_banana", "Yarım Muz", "Half Banana", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Yarım muzu ezip yumurta, yulaf ve kakaoyla karıştırın.",
                "Waffle makinesinde 5 dakika pişirip servis edin."
            ),
            stepsEn = listOf(
                "Mash half banana and mix with egg, oats, and cocoa.",
                "Cook in a waffle maker for 5 minutes until set."
            )
        ),
        MealRecipe(
            id = "snk_olive_feta_cucumber",
            titleTr = "Beyaz Peynir, Zeytin & Salatalık Çerez Tabağı",
            titleEn = "Feta, Olive & Cucumber Snack Plate",
            subtitleTr = "Sıfır şeker, Akdeniz usulü tuzlu ara öğün",
            subtitleEn = "Zero-sugar Mediterranean savory bite plate",
            imagePath = "recipes/snk_olive_feta_cucumber.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 175,
            proteinG = 10.0,
            carbsG = 6.0,
            fatG = 12.5,
            fiberG = 2.0,
            ingredients = listOf(
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 45.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("olive", "ing_olive", "Zeytin", "Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Beyaz peynir küpleri, zeytin ve dilim salatalığı tabağa alıp kekik serpin."),
            stepsEn = listOf("Arrange feta cubes, olives, and cucumber slices with a pinch of oregano.")
        ),
        MealRecipe(
            id = "snk_kefir_berry_mix",
            titleTr = "Yaban Mersinli Kefir Kasesi",
            titleEn = "Blueberry Probiotic Kefir Cup",
            subtitleTr = "2 dakikada probiyotik & antioksidan ikilisi",
            subtitleEn = "2-minute probiotic & antioxidant duo",
            imagePath = "recipes/snk_kefir_berry_mix.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 175,
            proteinG = 9.5,
            carbsG = 19.0,
            fatG = 6.5,
            fiberG = 2.5,
            ingredients = listOf(
                ing("kefir", "ing_kefir", "Sade Kefir", "Plain Kefir", 220.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("berries", "ing_berry", "Yaban Mersini", "Blueberries", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Soğuk kefiri kaseye/bardağa alıp taze yaban mersiniyle servis edin."),
            stepsEn = listOf("Pour chilled plain kefir and top with fresh blueberries.")
        ),
        MealRecipe(
            id = "snk_cocoa_almond_energy_balls",
            titleTr = "Rondoda 3 Dk Kakaolu & Yulaflı Enerji Topları",
            titleEn = "3-Min No-Bake Cocoa Oat Energy Bites",
            subtitleTr = "Pişirmesiz, rafine şekersiz ev yapımı sporcu topu",
            subtitleEn = "No-bake, refined-sugar-free energy bites",
            imagePath = "recipes/snk_cocoa_almond_energy_balls.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.FOOD_PROCESSOR),
            allergenKeys = listOf("gluten", "nuts"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 0,
            caloriesPerServing = 225,
            proteinG = 7.5,
            carbsG = 26.0,
            fatG = 10.5,
            fiberG = 4.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 25.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("peanut_butter", "ing_peanut_butter", "Fıstık Ezmesi", "Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Raw Cocoa", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("honey", "ing_honey", "Bal", "Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf(
                "Yulaf, fıstık ezmesi, kakao ve balı rondoda 30 saniye çekin.",
                "Elinizle 3 küçük top yuvarlayıp hemen veya soğuk servis edin."
            ),
            stepsEn = listOf(
                "Pulse oats, peanut butter, raw cocoa, and honey in a food processor for 30 seconds.",
                "Roll into 3 bite-sized balls and enjoy chilled."
            )
        )
    )
}
