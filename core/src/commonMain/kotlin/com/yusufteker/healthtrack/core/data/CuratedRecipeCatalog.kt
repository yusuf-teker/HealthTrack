package com.yusufteker.healthtrack.core.data

import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.MeasurementUnit
import com.yusufteker.healthtrack.core.model.RecipeIngredient
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag

/**
 * Curated bilingual (TR/EN) structured recipe catalog for the Weekly Meal Planner.
 * Every ingredient uses a canonical ID + compact iconKey for exact serving scaling
 * and weekly grocery list aggregation.
 */
object CuratedRecipeCatalog {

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

    val allRecipes: List<MealRecipe> by lazy {
        breakfastRecipes +
            mainRecipes +
            snackRecipes +
            CuratedRecipeCatalogExtra.allExtraRecipes +
            CuratedRecipeCatalogExtra2.allExtraRecipes
    }

    private val byIdMap: Map<String, MealRecipe> by lazy {
        allRecipes.associateBy { it.id }
    }

    fun getById(id: String): MealRecipe? = byIdMap[id]

    // ═════════════════════════════════════════════════════════════
    // BREAKFAST (16 RECIPES)
    // ═════════════════════════════════════════════════════════════

    private val breakfastRecipes: List<MealRecipe> = listOf(
        MealRecipe(
            id = "bf_spinach_lor_omelet",
            titleTr = "Ispanaklı Lor Peynirli Omlet",
            titleEn = "Spinach & Cottage Cheese Omelet",
            subtitleTr = "Yüksek proteinli, hafif ve uzun süre tok tutan kahvaltı",
            subtitleEn = "High-protein, light and satiating morning omelet",
            imagePath = "recipes/bf_spinach_lor_omelet.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 6,
            caloriesPerServing = 310,
            proteinG = 26.0,
            carbsG = 5.0,
            fatG = 20.0,
            fiberG = 2.5,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 60.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 50.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("black_pepper", "ing_spice", "Tuz & Karabiber", "Salt & Black Pepper", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Ispanakları yıkayıp iri doğrayın ve 1 tatlı kaşığı zeytinyağında 1 dakika soteleyin.",
                "Yumurtaları tuz ve karabiberle çırpıp tavadaki ıspanakların üzerine dökün.",
                "Altı tutunca yarısına lor peynirini serpip katlayın, 2 dakika daha pişirip servis edin."
            ),
            stepsEn = listOf(
                "Wash and roughly chop spinach; sauté in 1 tsp olive oil for 1 minute.",
                "Whisk eggs with salt and pepper and pour evenly over the spinach.",
                "Once set underneath, top half with cottage cheese, fold, cook 2 minutes, and serve."
            )
        ),
        MealRecipe(
            id = "bf_protein_menemen",
            titleTr = "Kapya Biberli Protein Menemen",
            titleEn = "Red Pepper Protein Menemen",
            subtitleTr = "Türk kahvaltısının vitamin ve protein zengini fit hali",
            subtitleEn = "Nutrient-packed Turkish scrambled eggs with peppers & tomato",
            imagePath = "recipes/bf_protein_menemen.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 335,
            proteinG = 21.0,
            carbsG = 14.0,
            fatG = 21.0,
            fiberG = 3.5,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 3.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yeşil ve kapya biberleri ince doğrayıp zeytinyağında 3 dakika yumuşatın.",
                "Doğranmış domatesleri ekleyip suyunu hafif çekene kadar 5 dakika pişirin.",
                "Yumurtaları kırıp kısık ateşte nazikçe karıştırarak kıvam aldırın."
            ),
            stepsEn = listOf(
                "Finely dice green and red peppers and sauté in olive oil for 3 minutes.",
                "Add diced tomatoes and simmer for 5 minutes until slightly thickened.",
                "Crack in the eggs and gently stir over low heat until silky and set."
            )
        ),
        MealRecipe(
            id = "bf_avocado_poached_toast",
            titleTr = "Avokadolu Poşe Yumurta Tost",
            titleEn = "Avocado & Poached Egg Toast",
            subtitleTr = "Sağlıklı yağlar, tam tahıl ve kaliteli protein dengesi",
            subtitleEn = "Healthy fats, whole grains and clean protein balance",
            imagePath = "recipes/bf_avocado_poached_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP, KitchenAppliance.TOASTER),
            allergenKeys = listOf("egg", "gluten", "avocado"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 5,
            caloriesPerServing = 390,
            proteinG = 17.5,
            carbsG = 31.0,
            fatG = 22.0,
            fiberG = 8.0,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Olgun Avokado", "Ripe Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("lemon", "ing_lemon", "Limon Suyu", "Lemon Juice", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("chili_flakes", "ing_spice", "Pul Biber & Tuz", "Chili Flakes & Salt", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tam buğday ekmek dilimlerini tost makinesinde çıtırlaştırın.",
                "Avokadoyu limon suyu ve tuzla çatalla ezip ekmeklerin üzerine sürün.",
                "Kaynayan suda 3 dakika poşe ettiğiniz (veya tavada pişirdiğiniz) yumurtaları ekleyip pul biber serpin."
            ),
            stepsEn = listOf(
                "Toast the whole wheat bread slices until golden and crisp.",
                "Mash avocado with lemon juice and salt, then spread over the toast.",
                "Top with poached eggs (3 min in simmering water) and a pinch of chili flakes."
            )
        ),
        MealRecipe(
            id = "bf_chia_banana_oats",
            titleTr = "Chia & Muzlu Gece Yulafı",
            titleEn = "Chia & Banana Overnight Oats",
            subtitleTr = "Pişirmesiz, yüksek lif ve magnezyum deposu",
            subtitleEn = "No-cook high-fiber oats loaded with magnesium",
            imagePath = "recipes/bf_chia_banana_oats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("gluten", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 345,
            proteinG = 13.5,
            carbsG = 52.0,
            fatG = 9.0,
            fiberG = 9.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("milk", "ing_milk", "Yarım Yağlı Süt", "Low-Fat Milk", 180.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yulaf, chia tohumu, süt ve tarçını kavanozda karıştırın.",
                "Buzdolabında en az 20 dakika (veya geceden) bekletin.",
                "Üzerine taze dilimlenmiş muz ekleyerek servis edin."
            ),
            stepsEn = listOf(
                "Combine oats, chia seeds, milk, and cinnamon in a jar or bowl.",
                "Chill for at least 20 minutes or overnight until creamy.",
                "Top with fresh banana slices and enjoy."
            )
        ),
        MealRecipe(
            id = "bf_berry_yogurt_bowl",
            titleTr = "Orman Meyveli Süzme Yoğurt Kasesi",
            titleEn = "Berry & Greek Yogurt Protein Bowl",
            subtitleTr = "Probiyotik, antioksidan ve 2 dakikada hazır",
            subtitleEn = "Probiotic, antioxidant-rich and ready in 2 minutes",
            imagePath = "recipes/bf_berry_yogurt_bowl.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 320,
            proteinG = 21.0,
            carbsG = 28.0,
            fatG = 13.5,
            fiberG = 5.5,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 200.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("berries", "ing_berry", "Yaban Mersini / Böğürtlen", "Mixed Berries", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Çiğ Ceviz", "Raw Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("honey", "ing_honey", "Ham Bal", "Raw Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Süzme yoğurdu kaseye alıp hafifçe çırpın.",
                "Üzerine yıkanmış orman meyvelerini, kırılmış cevizi ve chia tohumunu yerleştirin.",
                "1 tatlı kaşığı bal gezdirerek hemen tüketin."
            ),
            stepsEn = listOf(
                "Spoon Greek yogurt into a bowl and swirl gently.",
                "Top with washed berries, crushed walnuts, and chia seeds.",
                "Drizzle with 1 tsp honey and serve fresh."
            )
        ),
        MealRecipe(
            id = "bf_oat_banana_pancakes",
            titleTr = "Şekersiz Muzlu Yulaf Pankek",
            titleEn = "Sugar-Free Banana Oat Pancakes",
            subtitleTr = "Un ve rafine şeker olmadan hafta sonu keyfi",
            subtitleEn = "Flourless, no-added-sugar fluffy breakfast pancakes",
            imagePath = "recipes/bf_oat_banana_pancakes.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP, KitchenAppliance.BLENDER),
            allergenKeys = listOf("egg", "gluten"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 360,
            proteinG = 16.5,
            carbsG = 51.0,
            fatG = 10.0,
            fiberG = 7.0,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("banana", "ing_banana", "Olgun Muz", "Ripe Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cinnamon", "ing_spice", "Tarçın & Kabartma Tozu", "Cinnamon & Baking Powder", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("strawberry", "ing_strawberry", "Taze Çilek", "Fresh Strawberries", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Yulaf, muz, yumurta ve tarçını blenderda pürüzsüz olana kadar çekin.",
                "Yapışmaz tavayı çok az yağlayıp orta ateşte küçük pankekler dökün.",
                "İki yüzünü 2'şer dakika pişirip taze çilek dilimleriyle servis edin."
            ),
            stepsEn = listOf(
                "Blend oats, banana, eggs, and cinnamon until smooth.",
                "Lightly grease a non-stick skillet over medium heat and ladle small circles.",
                "Cook 2 minutes per side until golden and top with sliced strawberries."
            )
        ),
        MealRecipe(
            id = "bf_cheese_herb_toast",
            titleTr = "Kaşarlı & Domatesli Tam Buğday Tost",
            titleEn = "Whole-Wheat Herb & Cheese Panini",
            subtitleTr = "Klasik, pratik ve çıtır sabah enerjisi",
            subtitleEn = "Classic crisp whole-grain breakfast press",
            imagePath = "recipes/bf_cheese_herb_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 5,
            caloriesPerServing = 340,
            proteinG = 18.0,
            carbsG = 35.0,
            fatG = 14.0,
            fiberG = 6.0,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("cheese", "ing_cheese", "Az Yağlı Kaşar Peyniri", "Low-Fat Kashar Cheese", 45.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık (Yanında)", "Cucumber (Side)", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("oregano", "ing_spice", "Kekik", "Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Ekmek arasına kaşar peyniri, ince domates dilimleri ve kekik yerleştirin.",
                "Tost makinesinde peynir eriyip ekmek kızarana kadar 4-5 dakika bastırın.",
                "Yanında dilimlenmiş taze salatalıkla servis edin."
            ),
            stepsEn = listOf(
                "Layer cheese, thin tomato slices, and oregano between whole wheat bread.",
                "Press in the toaster for 4–5 minutes until crisp and melted.",
                "Serve alongside sliced fresh cucumber."
            )
        ),
        MealRecipe(
            id = "bf_mushroom_pepper_scramble",
            titleTr = "Mantarlı & Biberli Yumurta Sote",
            titleEn = "Mushroom & Pepper Egg Scramble",
            subtitleTr = "Düşük karbonhidrat, yüksek doyuruculuk",
            subtitleEn = "Low-carb, high-satiety savory skillet",
            imagePath = "recipes/bf_mushroom_pepper_scramble.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "mushroom"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 295,
            proteinG = 21.5,
            carbsG = 8.0,
            fatG = 19.5,
            fiberG = 2.8,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 3.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("mushroom", "ing_mushroom", "Kültür Mantarı", "Button Mushrooms", 90.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Dilimlenmiş mantar ve biberleri yüksek ateşte suyunu salıp çekene kadar 4 dakika soteleyin.",
                "Çırpılmış yumurtaları tavaya ekleyip karıştırarak pişirin.",
                "Ocaktan alınca ince kıyılmış maydanoz serpin."
            ),
            stepsEn = listOf(
                "Sauté sliced mushrooms and diced red pepper over medium-high heat for 4 minutes.",
                "Pour in whisked eggs and gently scramble until cooked through.",
                "Finish with freshly chopped parsley."
            )
        ),
        MealRecipe(
            id = "bf_turkish_fit_plate",
            titleTr = "Dengeli Fit Türk Kahvaltı Tabağı",
            titleEn = "Balanced Turkish Fit Breakfast Plate",
            subtitleTr = "Haşlanmış yumurta, beyaz peynir, zeytin ve bol yeşillik",
            subtitleEn = "Boiled eggs, feta cheese, olives and fresh Mediterranean greens",
            imagePath = "recipes/bf_turkish_fit_plate.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "dairy", "gluten"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 385,
            proteinG = 23.0,
            carbsG = 24.0,
            fatG = 21.5,
            fiberG = 5.0,
            ingredients = listOf(
                ing("egg", "ing_egg", "Haşlanmış Yumurta", "Boiled Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 40.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("olive", "ing_olive", "Zeytin", "Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 1.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES)
            ),
            stepsTr = listOf(
                "Yumurtaları 8 dakika haşlayıp soğuk sudan geçirin.",
                "Domates ve salatalığı doğrayıp peynir ve zeytinle tabağa yerleştirin.",
                "1 dilim tam buğday ekmek eşliğinde servis edin."
            ),
            stepsEn = listOf(
                "Boil eggs for 8 minutes, cool under cold water, and peel.",
                "Slice tomato and cucumber and arrange with feta cheese and olives.",
                "Serve with 1 slice of whole wheat bread."
            )
        ),
        MealRecipe(
            id = "bf_green_protein_smoothie",
            titleTr = "Ispanaklı Muzlu Protein Smoothie",
            titleEn = "Spinach Banana Protein Smoothie",
            subtitleTr = "2 dakikada içilmeye hazır yoğun sabah enerjisi",
            subtitleEn = "2-minute creamy green morning boost",
            imagePath = "recipes/bf_green_protein_smoothie.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.BLENDER),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 315,
            proteinG = 24.0,
            carbsG = 40.0,
            fatG = 6.5,
            fiberG = 6.0,
            ingredients = listOf(
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Baby Spinach", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("milk", "ing_milk", "Süt", "Milk", 150.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 25.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES)
            ),
            stepsTr = listOf(
                "Tüm malzemeleri blender haznesine ekleyin.",
                "Pürüzsüz ve kremamsı kıvam alana kadar 45 saniye yüksek devirde çekin.",
                "İsterseniz buz ekleyerek hemen servis edin."
            ),
            stepsEn = listOf(
                "Add all ingredients to the blender jar.",
                "Blend on high for 45 seconds until completely smooth and creamy.",
                "Serve chilled immediately."
            )
        ),
        MealRecipe(
            id = "bf_peanut_butter_porridge",
            titleTr = "Fıstık Ezmeli Sıcak Yulaf Lapası",
            titleEn = "Warm Peanut Butter Oat Porridge",
            subtitleTr = "Antrenman öncesi güçlü ve kremamsı karbonhidrat",
            subtitleEn = "Creamy pre-workout complex carb bowl",
            imagePath = "recipes/bf_peanut_butter_porridge.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("gluten", "nuts", "dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 5,
            caloriesPerServing = 380,
            proteinG = 14.5,
            carbsG = 48.0,
            fatG = 14.5,
            fiberG = 7.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 55.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("milk", "ing_milk", "Süt", "Milk", 200.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("peanut_butter", "ing_peanut_butter", "Şekersiz Fıstık Ezmesi", "Unsweetened Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("apple", "ing_apple", "Yeşil Elma", "Green Apple", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yulafı sütle küçük tencerede 4-5 dakika koyulaşana kadar karıştırarak pişirin.",
                "Kaseye alıp üzerine fıstık ezmesi, küp doğranmış elma ve tarçın ekleyin."
            ),
            stepsEn = listOf(
                "Simmer oats and milk in a small saucepan for 4–5 minutes until creamy.",
                "Transfer to a bowl and top with peanut butter, diced apple, and cinnamon."
            )
        ),
        MealRecipe(
            id = "bf_baked_zucchini_egg_muffin",
            titleTr = "Fırında Kabaklı Yumurta Muffin",
            titleEn = "Baked Zucchini Egg Muffins",
            subtitleTr = "Glutensiz, önceden hazırlanabilir fırın kahvaltısı",
            subtitleEn = "Gluten-free meal-prep friendly savory egg cups",
            imagePath = "recipes/bf_baked_zucchini_egg_muffin.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg", "dairy"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 18,
            caloriesPerServing = 290,
            proteinG = 22.0,
            carbsG = 7.5,
            fatG = 19.0,
            fiberG = 2.2,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("zucchini", "ing_zucchini", "Rendelenmiş Kabak", "Grated Zucchini", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 40.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("parsley", "ing_parsley", "Dereotu / Maydanoz", "Dill & Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Rendelenmiş kabağın suyunu sıkıp yumurta, ufalanmış peynir ve yeşilliklerle karıştırın.",
                "Hafif yağlanmış muffin kalıplarına paylaştırın.",
                "Önceden ısıtılmış 180°C fırında 18 dakika kızarana kadar pişirin."
            ),
            stepsEn = listOf(
                "Squeeze excess water from grated zucchini and mix with eggs, crumbled feta, and herbs.",
                "Divide into lightly oiled muffin cups.",
                "Bake at 180°C for 18 minutes until puffed and golden."
            )
        ),
        MealRecipe(
            id = "bf_hummus_avocado_toast",
            titleTr = "Humuslu & Avokadolu Ekmek Üstü",
            titleEn = "Hummus & Avocado Open Toast",
            subtitleTr = "Sütsüz, yumurtasız %100 bitkisel doyurucu kahvaltı",
            subtitleEn = "Dairy-free, egg-free plant-powered morning toast",
            imagePath = "recipes/bf_hummus_avocado_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("gluten", "legumes", "avocado"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 0,
            caloriesPerServing = 355,
            proteinG = 12.0,
            carbsG = 41.0,
            fatG = 16.5,
            fiberG = 10.5,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut (Humus)", "Cooked Chickpeas (Hummus)", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon Suyu", "Lemon Juice", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Haşlanmış nohutu limon suyu ve az suyla çatalla ezip hızlı humus yapın (veya hazır humus sürün).",
                "Ekmeklerin üzerine humus, dilimlenmiş avokado ve çeri domatesleri yerleştirin."
            ),
            stepsEn = listOf(
                "Mash chickpeas with lemon juice (or use hummus) and spread over bread.",
                "Top with sliced avocado, halved cherry tomatoes, and black pepper."
            )
        ),
        MealRecipe(
            id = "bf_airfryer_egg_wrap",
            titleTr = "Airfryer'da Peynirli Yumurta Wrap",
            titleEn = "Airfryer Egg & Cheese Breakfast Wrap",
            subtitleTr = "8 dakikada dışı çıtır, içi sıcak protein dürüm",
            subtitleEn = "Crispy outside, warm high-protein breakfast wrap in 8 min",
            imagePath = "recipes/bf_airfryer_egg_wrap.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("egg", "dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 8,
            caloriesPerServing = 370,
            proteinG = 23.0,
            carbsG = 31.0,
            fatG = 16.5,
            fiberG = 4.5,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Tortilla", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cheese", "ing_cheese", "Rendelenmiş Kaşar", "Shredded Cheese", 30.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("red_pepper", "ing_red_pepper", "Doğranmış Kapya Biber", "Diced Red Pepper", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Ispanak Yaprağı", "Spinach Leaves", 25.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Lavaşı airfryer sepetine kase gibi yerleştirin.",
                "İçine çırpılmış yumurta, ince doğranmış biber, ıspanak ve kaşarı dökün.",
                "180°C'de 8 dakika pişirip kenarlarını katlayarak sıcak servis edin."
            ),
            stepsEn = listOf(
                "Press the tortilla into the airfryer basket like a shallow bowl.",
                "Pour whisked eggs, diced red pepper, spinach, and cheese inside.",
                "Air-fry at 180°C for 8 minutes until eggs set and edges crisp."
            )
        ),
        MealRecipe(
            id = "bf_kefir_strawberry_bowl",
            titleTr = "Kefirli Çilekli Probiyotik Smoothie",
            titleEn = "Kefir & Strawberry Probiotic Smoothie",
            subtitleTr = "Bağırsak dostu, ferah ve pratik sabah içeceği",
            subtitleEn = "Gut-friendly refreshing morning smoothie",
            imagePath = "recipes/bf_kefir_strawberry_bowl.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.BLENDER),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 285,
            proteinG = 13.0,
            carbsG = 34.0,
            fatG = 10.5,
            fiberG = 5.0,
            ingredients = listOf(
                ing("kefir", "ing_kefir", "Sade Kefir", "Plain Kefir", 250.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("strawberry", "ing_strawberry", "Çilek", "Strawberries", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("banana", "ing_banana", "Yarım Muz", "Half Banana", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("almond", "ing_almond", "Çiğ Badem", "Raw Almonds", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Kefir, çilek, yarım muz ve çiğ bademi blenderda pürüzsüz olana kadar çekin.",
                "Bardağa alıp üzerine chia tohumu serperek servis edin."
            ),
            stepsEn = listOf(
                "Blend kefir, strawberries, half banana, and raw almonds until smooth.",
                "Pour into a glass and top with chia seeds."
            )
        ),
        MealRecipe(
            id = "bf_microwave_apple_oats",
            titleTr = "2 Dk Elmalı Tarçınlı Sıcak Yulaf",
            titleEn = "2-Min Microwave Apple Cinnamon Oats",
            subtitleTr = "Sütsüz ve yumurtasız, ofis veya yoğun sabahlar için ideal",
            subtitleEn = "Dairy-free, egg-free quick warm oats for busy mornings",
            imagePath = "recipes/bf_microwave_apple_oats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.MICROWAVE),
            allergenKeys = listOf("gluten", "nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 2,
            caloriesPerServing = 310,
            proteinG = 9.0,
            carbsG = 49.0,
            fatG = 9.0,
            fiberG = 8.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 55.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("apple", "ing_apple", "Küp Doğranmış Elma", "Diced Apple", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yulaf, doğranmış elma, tarçın ve 1 su bardağı suyu derin kasede karıştırın.",
                "Mikrodalgada 2 dakika ısıtın, karıştırıp ceviz ekleyerek servis edin."
            ),
            stepsEn = listOf(
                "Mix oats, diced apple, cinnamon, and 1 cup water in a microwave-safe bowl.",
                "Microwave for 2 minutes, stir well, and top with chopped walnuts."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // LUNCH & DINNER MAINS (32 RECIPES)
    // ═════════════════════════════════════════════════════════════

    private val mainRecipes: List<MealRecipe> = listOf(
        MealRecipe(
            id = "main_airfryer_chicken_bowl",
            titleTr = "Airfryer Baharatlı Tavuk & Basmati Kase",
            titleEn = "Airfryer Spiced Chicken & Basmati Bowl",
            subtitleTr = "15 dakikada yüksek proteinli çıtır tavuk ve tane pirinç",
            subtitleEn = "Crispy high-protein chicken with fluffy basmati in 15 min",
            imagePath = "recipes/main_airfryer_chicken_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 14,
            caloriesPerServing = 510,
            proteinG = 46.0,
            carbsG = 52.0,
            fatG = 11.5,
            fiberG = 4.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Toz Kırmızı Biber & Kekik", "Paprika & Oregano", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Basmati pirinci yıkayıp üzerini 2 parmak geçecek sıcak suyla 12 dakika demleyerek pişirin.",
                "Küp doğranmış tavuk ve kapya biberi zeytinyağı ve baharatlarla harmanlayın.",
                "Airfryer'da 190°C'de 12-14 dakika (ortasında sallayarak) pişirin ve kasede salatalıkla birleştirin."
            ),
            stepsEn = listOf(
                "Rinse basmati rice and simmer with water for 12 minutes until fluffy.",
                "Toss cubed chicken breast and red pepper with olive oil, paprika, and oregano.",
                "Air-fry at 190°C for 12–14 minutes, shaking halfway; assemble in a bowl with crisp cucumber."
            )
        ),
        MealRecipe(
            id = "main_baked_lemon_salmon",
            titleTr = "Fırında Limonlu Somon & Fırın Brokoli",
            titleEn = "Baked Lemon Salmon & Roasted Broccoli",
            subtitleTr = "Omega-3, D vitamini ve temiz protein şöleni",
            subtitleEn = "Omega-3, vitamin D and clean protein dinner",
            imagePath = "recipes/main_baked_lemon_salmon.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("fish", "broccoli"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 18,
            caloriesPerServing = 495,
            proteinG = 38.0,
            carbsG = 24.0,
            fatG = 27.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("salmon", "ing_salmon", "Somon Fileto", "Salmon Fillet", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli Florets", 140.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("potato", "ing_potato", "Bebek Patates", "Baby Potatoes", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Fırını 200°C'ye ısıtın. İkiye bölünmüş patatesleri ve brokoliyi zeytinyağı ve sarımsakla harmanlayıp tepsiye dizin.",
                "Somonu tepsinin ortasına yerleştirin, üzerine limon dilimleri ve karabiber ekleyin.",
                "18 dakika somon kolayca ayrılana kadar fırınlayıp sıcak servis edin."
            ),
            stepsEn = listOf(
                "Preheat oven to 200°C. Toss halved potatoes and broccoli with olive oil and garlic on a tray.",
                "Place salmon fillet in the center and top with lemon slices and black pepper.",
                "Bake for 18 minutes until salmon flakes easily."
            )
        ),
        MealRecipe(
            id = "main_grilled_meatballs_bulgur",
            titleTr = "Izgara Anne Köftesi & Sebzeli Bulgur",
            titleEn = "Grilled Turkish Meatballs & Veggie Bulgur",
            subtitleTr = "Demir ve B12 zengini klasik Türk ev sofrası",
            subtitleEn = "Iron & B12 rich Turkish grilled meatballs with bulgur pilaf",
            imagePath = "recipes/main_grilled_meatballs_bulgur.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.GRILL_PAN, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "gluten"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 15,
            caloriesPerServing = 545,
            proteinG = 37.0,
            carbsG = 46.0,
            fatG = 22.0,
            fiberG = 7.5,
            ingredients = listOf(
                ing("ground_beef", "ing_beef", "Az Yağlı Dana Kıyma", "Lean Ground Beef", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("bulgur", "ing_bulgur", "Pilavlık Bulgur", "Coarse Bulgur", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kıymayı rendelenmiş soğan, kıyılmış maydanoz, kimyon ve tuzla yoğurup şekil verin.",
                "Domates ve biberi küçük doğrayıp bulgurla birlikte 1 su bardağı sıcak suda 12 dakika pişirin.",
                "Isınmış ızgara tavada köfteleri her iki yüzü 4'er dakika mühürleyip servis edin."
            ),
            stepsEn = listOf(
                "Mix ground beef with grated onion, parsley, cumin, and salt; shape into patties.",
                "Simmer bulgur with diced tomato and green pepper in hot water for 12 minutes.",
                "Sear meatballs on a hot grill pan 4 minutes per side and serve together."
            )
        ),
        MealRecipe(
            id = "main_chicken_pepper_saute",
            titleTr = "Kapya Biberli & Mantarlı Tavuk Sote",
            titleEn = "Red Pepper & Mushroom Chicken Sauté",
            subtitleTr = "Tek tavada 15 dakikada sulu ve aromatik ana yemek",
            subtitleEn = "One-pan juicy chicken sauté ready in 15 minutes",
            imagePath = "recipes/main_chicken_pepper_saute.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "mushroom"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 12,
            caloriesPerServing = 415,
            proteinG = 45.0,
            carbsG = 18.0,
            fatG = 16.5,
            fiberG = 4.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Kuşbaşı Tavuk Göğsü", "Diced Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("mushroom", "ing_mushroom", "Kültür Mantarı", "Mushrooms", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomato", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tavukları kızgın tavada zeytinyağı ile 4 dakika yüksek ateşte mühürleyin.",
                "Doğranmış biber ve mantarları ekleyip 4 dakika daha soteleyin.",
                "Domates, kekik ve karabiberi ekleyip kapağı kapalı 4 dakika pişirin."
            ),
            stepsEn = listOf(
                "Sear diced chicken in olive oil over high heat for 4 minutes.",
                "Add sliced peppers and mushrooms and sauté for 4 more minutes.",
                "Stir in diced tomatoes, oregano, and pepper; cover and simmer 4 minutes."
            )
        ),
        MealRecipe(
            id = "main_red_lentil_soup_bowl",
            titleTr = "Zerdeçallı Kırmızı Mercimek Çorbası & Salata",
            titleEn = "Turmeric Red Lentil Soup & Crisp Salad",
            subtitleTr = "Ekonomik, bitkisel proteinli, mide dostu klasik",
            subtitleEn = "Budget-friendly plant-protein comfort soup with salad",
            imagePath = "recipes/main_red_lentil_soup_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 20,
            caloriesPerServing = 375,
            proteinG = 19.0,
            carbsG = 54.0,
            fatG = 8.5,
            fiberG = 13.0,
            ingredients = listOf(
                ing("red_lentil", "ing_lentil", "Kırmızı Mercimek", "Red Lentils", 80.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lettuce", "ing_lettuce", "Mevsim Yeşilliği", "Mixed Greens", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğan ve havucu doğrayıp zeytinyağında 2 dakika çevirin.",
                "Yıkanmış kırmızı mercimek, zerdeçal, kimyon ve 2.5 su bardağı sıcak su ekleyip 18 dakika haşlayın.",
                "Çırpıcı veya blenderla kıvam verip bol limon ve yanında yeşil salata ile servis edin."
            ),
            stepsEn = listOf(
                "Sauté diced onion and carrot in olive oil for 2 minutes.",
                "Add rinsed red lentils, turmeric, cumin, and hot water; simmer 18 minutes until tender.",
                "Blend or mash smooth, squeeze fresh lemon, and serve with crisp greens."
            )
        ),
        MealRecipe(
            id = "main_olive_oil_green_beans",
            titleTr = "Zeytinyağlı Domatesli Taze Fasulye",
            titleEn = "Mediterranean Olive Oil Green Beans",
            subtitleTr = "Hafif, lifli ve %100 glutensiz Akdeniz ev yemeği",
            subtitleEn = "Light, high-fiber gluten-free Turkish olive oil classic",
            imagePath = "recipes/main_olive_oil_green_beans.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = emptyList(),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 310,
            proteinG = 7.5,
            carbsG = 34.0,
            fatG = 15.0,
            fiberG = 10.5,
            ingredients = listOf(
                ing("green_bean", "ing_green_bean", "Taze Fasulye", "Fresh Green Beans", 220.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 2.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Sızma Zeytinyağı", "Extra Virgin Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğan ve sarımsağı zeytinyağında hafifçe pembeleştirin.",
                "Ayıklanmış taze fasulyeleri ve doğranmış domatesleri tencereye katman halinde ekleyin.",
                "Kısık ateşte kendi suyunda 25 dakika yumuşayana kadar pişirin."
            ),
            stepsEn = listOf(
                "Gently sauté sliced onion and garlic in extra virgin olive oil.",
                "Layer trimmed green beans and diced tomatoes into the pot.",
                "Cover and simmer gently in its own juices for 25 minutes until tender."
            )
        ),
        MealRecipe(
            id = "main_quinoa_chicken_salad",
            titleTr = "Kinoalı & Avokadolu Tavuk Salatası",
            titleEn = "Quinoa & Avocado Grilled Chicken Bowl",
            subtitleTr = "Tam amino asit profili, sağlıklı yağ ve taze renkler",
            subtitleEn = "Complete amino acids, healthy fats and fresh crunch",
            imagePath = "recipes/main_quinoa_chicken_salad.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "avocado"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 14,
            caloriesPerServing = 485,
            proteinG = 42.0,
            carbsG = 34.0,
            fatG = 20.0,
            fiberG = 9.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("quinoa", "ing_quinoa", "Kinoa", "Quinoa", 45.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lettuce", "ing_lettuce", "Roka & Yeşillik", "Arugula & Greens", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kinoayı bol suyla yıkayıp 12 dakika haşlayın ve süzün.",
                "Tavuk göğsünü baharatlayıp tavada 6-7 dakika pişirip şeritler halinde dilimleyin.",
                "Kasede yeşillik, kinoa, çeri domates, avokado ve tavuğu limon sosuyla birleştirin."
            ),
            stepsEn = listOf(
                "Rinse quinoa well and simmer for 12 minutes until fluffy.",
                "Season and pan-sear chicken breast for 6–7 minutes, then slice into strips.",
                "Assemble greens, quinoa, cherry tomatoes, avocado, and chicken with lemon dressing."
            )
        ),
        MealRecipe(
            id = "main_tuna_mediterranean_bowl",
            titleTr = "Ton Balıklı Akdeniz Kasesi",
            titleEn = "Mediterranean Tuna Protein Bowl",
            subtitleTr = "Pişirmesiz, 5 dakikada hazır yüksek proteinli öğle yemeği",
            subtitleEn = "No-cook 5-minute high-protein Mediterranean bowl",
            imagePath = "recipes/main_tuna_mediterranean_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 0,
            caloriesPerServing = 395,
            proteinG = 35.0,
            carbsG = 24.0,
            fatG = 17.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("tuna", "ing_tuna", "Light Ton Balığı", "Light Canned Tuna", 140.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("lettuce", "ing_lettuce", "Akdeniz Yeşilliği", "Mixed Salad Greens", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("corn", "ing_corn", "Haşlanmış Mısır", "Sweet Corn", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive", "ing_olive", "Zeytin", "Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı & Limon", "Olive Oil & Lemon", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yeşillik, salatalık ve çeri domatesleri büyük bir kaseye doğrayın.",
                "Suyu süzülmüş ton balığı, mısır ve zeytini ekleyin.",
                "Limon suyu ve zeytinyağı gezdirip harmanlayın."
            ),
            stepsEn = listOf(
                "Chop salad greens, cucumber, and cherry tomatoes into a large bowl.",
                "Top with drained tuna, sweet corn, and olives.",
                "Drizzle with fresh lemon juice and olive oil."
            )
        ),
        MealRecipe(
            id = "main_baked_zucchini_mucver",
            titleTr = "Fırında Hafif Kabak Mücver & Yoğurt",
            titleEn = "Baked Zucchini Fritters & Garlic Yogurt",
            subtitleTr = "Kızartmasız, hafif ve çıtır Türk mutfağı favorisi",
            subtitleEn = "Oil-free baked Turkish zucchini fritters with yogurt",
            imagePath = "recipes/main_baked_zucchini_mucver.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg", "dairy", "gluten"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 25,
            caloriesPerServing = 385,
            proteinG = 21.0,
            carbsG = 33.0,
            fatG = 18.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("zucchini", "ing_zucchini", "Yeşil Kabak", "Zucchini", 200.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Yumurta", "Egg", 1.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("feta_cheese", "ing_cheese", "Beyaz Peynir", "Feta Cheese", 40.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("oat_flour", "ing_flour", "Tam Buğday / Yulaf Unu", "Oat / Whole Wheat Flour", 35.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("parsley", "ing_parsley", "Dereotu & Maydanoz", "Dill & Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Kabakları rendeleyip suyunu iyice sıkın; yumurta, peynir, un ve dereotuyla karıştırın.",
                "Yağlı kağıt serili tepsiye kaşıkla şekil verip 190°C fırında 25 dakika kızartın.",
                "Yanında sarımsaklı süzme yoğurtla sıcak veya ılık servis edin."
            ),
            stepsEn = listOf(
                "Grate zucchini and squeeze completely dry; mix with egg, feta, flour, and fresh herbs.",
                "Scoop rounds onto a lined baking tray and bake at 190°C for 25 minutes until golden.",
                "Serve with cool Greek yogurt on the side."
            )
        ),
        MealRecipe(
            id = "main_chicken_pesto_pasta",
            titleTr = "Tavuklu & Çeri Domatesli Pesto Makarna",
            titleEn = "Chicken & Cherry Tomato Pesto Pasta",
            subtitleTr = "Spor sonrası ideal karbonhidrat ve yüksek protein",
            subtitleEn = "Post-workout clean carbs and high protein pasta",
            imagePath = "recipes/main_chicken_pesto_pasta.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten", "dairy", "nuts"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 14,
            caloriesPerServing = 560,
            proteinG = 44.0,
            carbsG = 56.0,
            fatG = 17.5,
            fiberG = 7.0,
            ingredients = listOf(
                ing("pasta", "ing_pasta", "Tam Buğday Makarna", "Whole Wheat Pasta", 75.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("pesto", "ing_sauce", "Fesleğen Pesto Sos", "Basil Pesto", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 30.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tam buğday makarnayı paket süresince haşlayıp yarım çay bardağı haşlama suyundan ayırın.",
                "Küp tavukları tavada pişirin, son 2 dakikada çeri domates ve ıspanağı ekleyin.",
                "Makarna, pesto sos ve az haşlama suyunu tavada harmanlayıp hemen servis edin."
            ),
            stepsEn = listOf(
                "Boil whole wheat pasta until al dente, reserving a splash of pasta water.",
                "Pan-sear diced chicken; toss in cherry tomatoes and spinach for the last 2 minutes.",
                "Combine pasta, pesto, and a splash of pasta water until glossy."
            )
        ),
        MealRecipe(
            id = "main_beef_spinach_stew",
            titleTr = "Kıymalı Ispanak & Sarımsaklı Yoğurt",
            titleEn = "Ground Beef Spinach Stew & Yogurt",
            subtitleTr = "Demir, kalsiyum ve protein zengini anne yemeği",
            subtitleEn = "Iron, calcium and protein rich Turkish home dish",
            imagePath = "recipes/main_beef_spinach_stew.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "dairy"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 18,
            caloriesPerServing = 435,
            proteinG = 33.0,
            carbsG = 24.0,
            fatG = 22.5,
            fiberG = 6.5,
            ingredients = listOf(
                ing("ground_beef", "ing_beef", "Az Yağlı Dana Kıyma", "Lean Ground Beef", 120.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 220.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("basmati_rice", "ing_rice", "Pirinç (İçine)", "Rice", 20.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("greek_yogurt", "ing_yogurt", "Yoğurt", "Yogurt", 120.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS)
            ),
            stepsTr = listOf(
                "Soğanı ve kıymayı tencerede kavurun, salçayı ekleyip 1 dakika çevirin.",
                "Yıkanıp doğranmış ıspanakları ve pirinci ekleyip kapağını kapatın.",
                "Kısık ateşte 15 dakika pişirip üzerinde sarımsaklı yoğurtla servis edin."
            ),
            stepsEn = listOf(
                "Brown diced onion and lean ground beef; stir in tomato paste for 1 minute.",
                "Add chopped fresh spinach and rice, cover the pot.",
                "Simmer on low heat for 15 minutes and serve topped with yogurt."
            )
        ),
        MealRecipe(
            id = "main_chickpea_tomato_stew",
            titleTr = "Domatesli Baharatlı Nohut & Basmati Pirinç",
            titleEn = "Spiced Tomato Chickpea Stew & Rice",
            subtitleTr = "Bitkisel protein ve yüksek lifle tam doygunluk",
            subtitleEn = "Plant protein and high-fiber hearty comfort bowl",
            imagePath = "recipes/main_chickpea_tomato_stew.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 18,
            caloriesPerServing = 470,
            proteinG = 17.5,
            carbsG = 74.0,
            fatG = 10.5,
            fiberG = 12.0,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 150.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Doğranmış Domates (Konserve/Taze)", "Diced Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğan ve sarımsağı zeytinyağında yumuşatın, kimyon ve toz biber ekleyin.",
                "Doğranmış domates ve haşlanmış nohutları ekleyip 12 dakika sos kıvam alana kadar pişirin.",
                "Ayrı tencerede demlenen basmati pirinçle birlikte servis edin."
            ),
            stepsEn = listOf(
                "Sauté onion and garlic in olive oil with cumin and paprika.",
                "Stir in diced tomatoes and cooked chickpeas; simmer 12 minutes until rich.",
                "Serve alongside steamed basmati rice."
            )
        ),
        MealRecipe(
            id = "main_airfryer_salmon_bites",
            titleTr = "Airfryer Çıtır Somon Küpleri & Brokoli",
            titleEn = "Airfryer Crispy Salmon Bites & Broccoli",
            subtitleTr = "10 dakikada dışı karamelize, içi sulu somon",
            subtitleEn = "10-minute caramelized crispy salmon cubes",
            imagePath = "recipes/main_airfryer_salmon_bites.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("fish", "broccoli"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 440,
            proteinG = 37.0,
            carbsG = 14.0,
            fatG = 26.0,
            fiberG = 5.0,
            ingredients = listOf(
                ing("salmon", "ing_salmon", "Küp Somon Fileto", "Cubed Salmon Fillet", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli Florets", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak Tozu / Diş", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Somon küplerini zeytinyağı, sarımsak, toz biber ve tuzla harmanlayın.",
                "Brokoli çiçekleriyle birlikte 195°C airfryer'da 9-10 dakika pişirin.",
                "Üzerine taze limon sıkarak hemen servis edin."
            ),
            stepsEn = listOf(
                "Toss salmon cubes with olive oil, garlic, paprika, and salt.",
                "Air-fry alongside broccoli florets at 195°C for 9–10 minutes.",
                "Squeeze fresh lemon juice on top and serve."
            )
        ),
        MealRecipe(
            id = "main_chicken_wheat_wrap",
            titleTr = "Izgara Tavuklu & Yoğurt Soslu Dürüm",
            titleEn = "Grilled Chicken & Herb Yogurt Wrap",
            subtitleTr = "Taşınabilir, pratik ve bol proteinli öğle klasiği",
            subtitleEn = "Portable, quick high-protein lunch wrap",
            imagePath = "recipes/main_chicken_wheat_wrap.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten", "dairy"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 455,
            proteinG = 40.0,
            carbsG = 41.0,
            fatG = 13.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 40.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("lettuce", "ing_lettuce", "Marul / Roka", "Lettuce / Arugula", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Şerit doğranmış tavuk ve kapya biberi tavada 7-8 dakika baharatla pişirin.",
                "Lavaşın içine süzme yoğurt sürün, yeşillik, domates ve sıcak tavukları yerleştirin.",
                "Sıkıca sarıp ortadan ikiye keserek servis edin."
            ),
            stepsEn = listOf(
                "Sear chicken strips and sliced red pepper with spices for 7–8 minutes.",
                "Spread Greek yogurt on the wrap, layer greens, tomatoes, and warm chicken.",
                "Roll tightly, slice in half, and enjoy."
            )
        ),
        MealRecipe(
            id = "main_oven_karniyarik",
            titleTr = "Fırında Hafif Kıymalı Karnıyarık",
            titleEn = "Light Oven-Baked Stuffed Eggplant",
            subtitleTr = "Kızartmadan, fırında hafifletilmiş klasik Türk yemeği",
            subtitleEn = "No-fry oven-roasted Turkish classic stuffed eggplant",
            imagePath = "recipes/main_oven_karniyarik.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 12,
            cookTimeMinutes = 30,
            caloriesPerServing = 420,
            proteinG = 31.0,
            carbsG = 22.0,
            fatG = 23.0,
            fiberG = 8.5,
            ingredients = listOf(
                ing("eggplant", "ing_eggplant", "Patlıcan", "Eggplant", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("ground_beef", "ing_beef", "Az Yağlı Dana Kıyma", "Lean Ground Beef", 130.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Patlıcanı alacalı soyup fırçayla az zeytinyağı sürün, 200°C fırında 20 dakika közleyin.",
                "Kıyma, soğan, doğranmış biber ve domatesi tavada 10 dakika kavurun.",
                "Patlıcanın ortasını yarıp kıymalı harcı doldurun, 10 dakika daha fırınlayıp servis edin."
            ),
            stepsEn = listOf(
                "Brush halved/peeled eggplant lightly with olive oil and roast at 200°C for 20 minutes.",
                "Brown ground beef with onion, green pepper, and diced tomato in a skillet.",
                "Fill the roasted eggplant with beef mixture and bake 10 more minutes."
            )
        ),
        MealRecipe(
            id = "main_green_lentil_stew",
            titleTr = "Havuçlu Yeşil Mercimek Yemeği",
            titleEn = "Hearty Green Lentil & Carrot Stew",
            subtitleTr = "Bitkisel demir, lif ve uzun süreli enerji",
            subtitleEn = "Plant iron, high fiber and steady energy",
            imagePath = "recipes/main_green_lentil_stew.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 25,
            caloriesPerServing = 390,
            proteinG = 21.0,
            carbsG = 56.0,
            fatG = 8.5,
            fiberG = 15.0,
            ingredients = listOf(
                ing("green_lentil", "ing_lentil", "Yeşil Mercimek", "Green Lentils", 85.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğan ve küp havucu zeytinyağında 3 dakika kavurun, salçayı ekleyin.",
                "Yıkanmış yeşil mercimek ve 2 su bardağı sıcak su ekleyip 22 dakika yumuşayana kadar pişirin.",
                "Üzerine nane ve pul biber serperek servis edin."
            ),
            stepsEn = listOf(
                "Sauté diced onion and carrot in olive oil for 3 minutes, then stir in tomato paste.",
                "Add rinsed green lentils and 2 cups hot water; simmer 22 minutes until tender.",
                "Finish with dried mint and chili flakes."
            )
        ),
        MealRecipe(
            id = "main_halloumi_salad",
            titleTr = "Izgara Hellimli Akdeniz Salatası",
            titleEn = "Grilled Halloumi Mediterranean Salad",
            subtitleTr = "Altın rengi sıcak hellim ve taze Akdeniz yeşillikleri",
            subtitleEn = "Golden seared halloumi over crisp Mediterranean greens",
            imagePath = "recipes/main_halloumi_salad.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 5,
            caloriesPerServing = 430,
            proteinG = 23.0,
            carbsG = 18.0,
            fatG = 30.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("halloumi", "ing_cheese", "Hellim Peyniri", "Halloumi Cheese", 80.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("lettuce", "ing_lettuce", "Roka & Akdeniz Yeşilliği", "Arugula & Greens", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı & Nar Ekşisi", "Olive Oil & Balsamic", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yeşillik, çeri domates ve salatalığı doğrayıp servis tabağına alın.",
                "Dilimlenmiş hellimleri yağsız kızgın tavada iki yüzü 2'şer dakika kızartın.",
                "Sıcak hellimleri ve cevizleri salatanın üzerine yerleştirip sos gezdirin."
            ),
            stepsEn = listOf(
                "Arrange greens, cherry tomatoes, and cucumber in a wide salad bowl.",
                "Sear halloumi slices in a dry hot pan for 2 minutes per side until golden.",
                "Top the salad with warm halloumi, walnuts, and olive oil dressing."
            )
        ),
        MealRecipe(
            id = "main_steamed_sea_bass",
            titleTr = "Buharda Limonlu Levrek & Sebzeler",
            titleEn = "Steamed Lemon Sea Bass & Vegetables",
            subtitleTr = "Minimum kalori, maksimum vitamin koruyan akşam yemeği",
            subtitleEn = "Ultra-light vitamin-preserving steamed fish dinner",
            imagePath = "recipes/main_steamed_sea_bass.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STEAMER),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 15,
            caloriesPerServing = 370,
            proteinG = 37.0,
            carbsG = 24.0,
            fatG = 13.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("sea_bass", "ing_white_fish", "Levrek Fileto", "Sea Bass Fillet", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("potato", "ing_potato", "Patates", "Potato", 110.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Sızma Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "İnce dilimlenmiş patates ve havucu buharlı pişiricinin alt katına yerleştirin.",
                "Üst kata limon dilimli levrek filetoyu koyup 15 dakika buharda pişirin.",
                "Servis ederken üzerine 1 tatlı kaşığı sızma zeytinyağı ve karabiber ekleyin."
            ),
            stepsEn = listOf(
                "Place thinly sliced potatoes and carrots in the lower steamer tray.",
                "Place lemon-topped sea bass in the upper tray and steam for 15 minutes.",
                "Drizzle with 1 tsp extra virgin olive oil and crack black pepper."
            )
        ),
        MealRecipe(
            id = "main_airfryer_crispy_cauliflower",
            titleTr = "Airfryer Baharatlı Çıtır Karnabahar & Yoğurt",
            titleEn = "Airfryer Spiced Crispy Cauliflower & Yogurt",
            subtitleTr = "Düşük kalorili, çıtır ve bağımlılık yapan sebze tabağı",
            subtitleEn = "Low-calorie spiced crispy cauliflower with cool dip",
            imagePath = "recipes/main_airfryer_crispy_cauliflower.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 15,
            caloriesPerServing = 340,
            proteinG = 19.0,
            carbsG = 34.0,
            fatG = 14.0,
            fiberG = 8.5,
            ingredients = listOf(
                ing("cauliflower", "ing_cauliflower", "Karnabahar", "Cauliflower Florets", 240.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Köri / Toz Kırmızı Biber", "Curry / Paprika", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Karnabahar çiçeklerini zeytinyağı, toz biber ve tuzla harmanlayın.",
                "195°C airfryer'da 15 dakika kenarları kızarana kadar pişirin.",
                "Sarımsaklı süzme yoğurt yatağında servis edin."
            ),
            stepsEn = listOf(
                "Toss cauliflower florets with olive oil, paprika, and salt.",
                "Air-fry at 195°C for 15 minutes until deeply golden and crispy.",
                "Serve over garlic Greek yogurt."
            )
        ),
        MealRecipe(
            id = "main_turkey_sweet_potato_tray",
            titleTr = "Fırında Biberiyeli Hindi & Tatlı Patates",
            titleEn = "Oven-Roasted Turkey & Sweet Potato Sheet Pan",
            subtitleTr = "Tek tepside temiz protein ve kompleks karbonhidrat",
            subtitleEn = "One-tray lean turkey and roasted sweet potato",
            imagePath = "recipes/main_turkey_sweet_potato_tray.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("chicken"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 24,
            caloriesPerServing = 475,
            proteinG = 44.0,
            carbsG = 45.0,
            fatG = 12.0,
            fiberG = 7.0,
            ingredients = listOf(
                ing("turkey_breast", "ing_turkey", "Hindi Göğsü", "Turkey Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("sweet_potato", "ing_sweet_potato", "Tatlı Patates", "Sweet Potato", 180.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küp doğranmış tatlı patates, hindi göğsü ve kapya biberi zeytinyağı ve kekikle harmanlayın.",
                "200°C fırında 22-24 dakika pişirip sıcak servis edin."
            ),
            stepsEn = listOf(
                "Toss cubed sweet potato, turkey breast, and red pepper with olive oil and thyme.",
                "Roast on a sheet pan at 200°C for 22–24 minutes until caramelized."
            )
        ),
        MealRecipe(
            id = "main_tuna_avocado_wrap",
            titleTr = "Ton Balıklı & Avokadolu Pratik Dürüm",
            titleEn = "No-Cook Tuna & Avocado Wrap",
            subtitleTr = "Ocak açmadan 4 dakikada omega-3 zengini öğün",
            subtitleEn = "Zero-cook 4-minute omega-3 lunch wrap",
            imagePath = "recipes/main_tuna_avocado_wrap.webp",
            allowedSlots = listOf(MealSlotType.LUNCH),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("fish", "avocado", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 445,
            proteinG = 32.0,
            carbsG = 36.0,
            fatG = 19.0,
            fiberG = 8.0,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("tuna", "ing_tuna", "Light Ton Balığı", "Light Canned Tuna", 120.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lettuce", "ing_lettuce", "Marul", "Crisp Lettuce", 35.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon Suyu", "Lemon Juice", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Avokadoyu limon ve karabiberle ezip süzülmüş ton balığıyla karıştırın.",
                "Lavaşın ortasına marul yaprakları ve ton balıklı karışımı koyup sıkıca sarın."
            ),
            stepsEn = listOf(
                "Mash avocado with lemon juice and mix with drained tuna.",
                "Spoon onto a whole-wheat wrap with crisp lettuce and roll tightly."
            )
        ),
        MealRecipe(
            id = "main_mushroom_garlic_pasta",
            titleTr = "Sarımsaklı Mantarlı Tam Buğday Makarna",
            titleEn = "Garlic Mushroom Whole-Wheat Pasta",
            subtitleTr = "Sütsüz, bitkisel ve 15 dakikada İtalyan lezzeti",
            subtitleEn = "Dairy-free savory garlic mushroom pasta in 15 min",
            imagePath = "recipes/main_mushroom_garlic_pasta.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("gluten", "mushroom"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 12,
            caloriesPerServing = 430,
            proteinG = 15.5,
            carbsG = 64.0,
            fatG = 12.5,
            fiberG = 8.5,
            ingredients = listOf(
                ing("pasta", "ing_pasta", "Tam Buğday Makarna", "Whole Wheat Pasta", 85.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("mushroom", "ing_mushroom", "Kültür Mantarı", "Mushrooms", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 2.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Makarnayı haşlayın. Ayrı tavada mantar ve sarımsağı zeytinyağında 6 dakika kızarana kadar soteleyin.",
                "Haşlanan makarnayı ve az haşlama suyunu mantarlara ekleyip kıyılmış maydanozla harmanlayın."
            ),
            stepsEn = listOf(
                "Boil pasta. Meanwhile sauté sliced mushrooms and garlic in olive oil for 6 minutes.",
                "Toss pasta with a splash of cooking water and freshly chopped parsley."
            )
        ),
        MealRecipe(
            id = "main_pressure_beef_beans",
            titleTr = "Düdüklüde Etli Kuru Fasulye & Pilav",
            titleEn = "Pressure-Cooked Beef & White Bean Stew",
            subtitleTr = "Geleneksel Türk mutfağının güçlü protein ikilisi",
            subtitleEn = "Traditional high-protein beef & bean stew with rice",
            imagePath = "recipes/main_pressure_beef_beans.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.PRESSURE_COOKER, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "legumes"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 550,
            proteinG = 35.0,
            carbsG = 66.0,
            fatG = 14.5,
            fiberG = 13.0,
            ingredients = listOf(
                ing("white_beans", "ing_beans", "Kuru Fasulye (Haşlanmış/Islatılmış)", "White Beans", 120.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("beef_cubes", "ing_beef", "Kuşbaşı Dana Eti", "Cubed Lean Beef", 100.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf(
                "Düdüklü tencerede et ve soğanı 4 dakika kavurup salçayı ekleyin.",
                "Fasulye ve sıcak suyu ekleyip kapağını kapatın, 20 dakika pişirin.",
                "Yanında sade basmati pilavı ile servis edin."
            ),
            stepsEn = listOf(
                "Sear cubed beef and onion in the pressure cooker for 4 minutes; stir in tomato paste.",
                "Add beans and hot water, seal, and pressure-cook for 20 minutes.",
                "Serve warm alongside plain steamed basmati rice."
            )
        ),
        MealRecipe(
            id = "main_grilled_chicken_broccoli",
            titleTr = "Izgara Tavuk Göğsü & Sarımsaklı Brokoli",
            titleEn = "Char-Grilled Chicken & Garlic Broccoli",
            subtitleTr = "Definasyon ve yüksek protein hedefi için en temiz tabak",
            subtitleEn = "Ultra-clean cutting & high-protein fitness plate",
            imagePath = "recipes/main_grilled_chicken_broccoli.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.GRILL_PAN),
            allergenKeys = listOf("chicken", "broccoli"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 12,
            caloriesPerServing = 395,
            proteinG = 48.0,
            carbsG = 22.0,
            fatG = 12.0,
            fiberG = 6.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 200.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli", 180.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("sweet_potato", "ing_sweet_potato", "Tatlı Patates", "Sweet Potato", 90.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tavuk göğsünü ince açıp zeytinyağı, kekik ve karabiberle marine edin.",
                "Döküm ızgara tavada tavukları ve dilimlenmiş tatlı patatesleri mühürleyin.",
                "Son 4 dakikada brokoliyi tavada çevirip limon sıkarak servis edin."
            ),
            stepsEn = listOf(
                "Butterfly chicken breast and rub with olive oil, oregano, and pepper.",
                "Sear chicken and sliced sweet potatoes on a hot grill pan.",
                "Char broccoli for the final 4 minutes and finish with fresh lemon."
            )
        ),
        MealRecipe(
            id = "main_tofu_veggie_stirfry",
            titleTr = "Sebzeli & Susamlı Tofu Sote",
            titleEn = "Crispy Veggie & Sesame Tofu Stir-Fry",
            subtitleTr = "Yüksek bitkisel proteinli, rengarenk Asya esintisi",
            subtitleEn = "High plant-protein colorful stir-fry bowl",
            imagePath = "recipes/main_tofu_veggie_stirfry.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("soy", "broccoli"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 12,
            caloriesPerServing = 440,
            proteinG = 25.0,
            carbsG = 46.0,
            fatG = 17.0,
            fiberG = 7.0,
            ingredients = listOf(
                ing("tofu", "ing_tofu", "Sert Tofu", "Firm Tofu", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("broccoli", "ing_broccoli", "Brokoli", "Broccoli", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("soy_sauce", "ing_sauce", "Az Tuzlu Soya Sosu", "Low-Sodium Soy Sauce", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf(
                "Küp doğranmış tofuyu sıcak tavada dışı kızarana kadar 6 dakika soteleyin.",
                "Brokoli ve şerit kapya biberi ekleyip 4 dakika yüksek ateşte çevirin.",
                "Soya sosunu gezdirip haşlanmış basmati pirinç üzerinde servis edin."
            ),
            stepsEn = listOf(
                "Pan-sear cubed firm tofu for 6 minutes until golden on the edges.",
                "Add broccoli and sliced red pepper; stir-fry on high heat for 4 minutes.",
                "Splash in soy sauce and serve over steamed basmati rice."
            )
        ),
        MealRecipe(
            id = "main_oven_chicken_skewers",
            titleTr = "Fırında Sebzeli Tavuk Şiş & Cacık",
            titleEn = "Oven Chicken Skewers & Cucumber Cacık",
            subtitleTr = "Yoğurt marinasyonlu yumuşacık fırın şiş keyfi",
            subtitleEn = "Tender yogurt-marinated baked chicken skewers",
            imagePath = "recipes/main_oven_chicken_skewers.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("chicken", "dairy"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 20,
            caloriesPerServing = 460,
            proteinG = 47.0,
            carbsG = 28.0,
            fatG = 16.0,
            fiberG = 5.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Kuşbaşı Tavuk Göğsü", "Cubed Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("potato", "ing_potato", "Patates", "Potato", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Yoğurt (Marinasyon & Cacık)", "Yogurt", 120.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tavukları 1 kaşık yoğurt, kekik ve kırmızı biberle harmanlayıp biberlerle şişe (veya tepsiye) dizin.",
                "Elma dilim patatesle birlikte 200°C fırında 20 dakika pişirin.",
                "Kalan yoğurt ve rendelenmiş salatalıkla hazırlanan cacık eşliğinde servis edin."
            ),
            stepsEn = listOf(
                "Toss chicken with 1 tbsp yogurt and spices; skewer with peppers.",
                "Bake alongside potato wedges at 200°C for 20 minutes.",
                "Serve with refreshing cucumber-mint yogurt cacık."
            )
        ),
        MealRecipe(
            id = "main_shrimp_garlic_bowl",
            titleTr = "Sarımsaklı Karides & Avokadolu Pirinç Kase",
            titleEn = "Garlic Shrimp & Avocado Rice Bowl",
            subtitleTr = "10 dakikada restoran kalitesinde hafif akşam",
            subtitleEn = "Restaurant-grade light dinner in 10 minutes",
            imagePath = "recipes/main_shrimp_garlic_bowl.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("fish", "avocado"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 475,
            proteinG = 35.0,
            carbsG = 48.0,
            fatG = 15.5,
            fiberG = 6.0,
            ingredients = listOf(
                ing("shrimp", "ing_shrimp", "Ayıklanmış Karides", "Peeled Shrimp", 160.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 2.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Basmati pirinci demleyerek pişirin.",
                "Karidesleri zeytinyağı ve sarımsakla yüksek ateşte pembeleşene kadar 3-4 dakika soteleyin.",
                "Kasede pirinç, avokado dilimleri, karides ve limon suyunu buluşturun."
            ),
            stepsEn = listOf(
                "Cook basmati rice until tender and fluffy.",
                "Sauté shrimp with garlic and olive oil over high heat for 3–4 minutes until pink.",
                "Assemble rice, sliced avocado, garlic shrimp, and fresh lemon juice."
            )
        ),
        MealRecipe(
            id = "main_baked_falafel_bowl",
            titleTr = "Fırında Çıtır Nohut Falafel Kasesi",
            titleEn = "Baked Crispy Chickpea Falafel Bowl",
            subtitleTr = "Kızartmasız, %100 bitkisel Orta Doğu esintisi",
            subtitleEn = "No-fry plant-based crispy falafel bowl",
            imagePath = "recipes/main_baked_falafel_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.OVEN, KitchenAppliance.BLENDER),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 20,
            caloriesPerServing = 450,
            proteinG = 17.0,
            carbsG = 56.0,
            fatG = 17.0,
            fiberG = 13.0,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 150.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("tahini", "ing_tahini", "Tahin (Sos için)", "Tahini", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("lettuce", "ing_lettuce", "Yeşillik", "Mixed Greens", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Nohut, maydanoz, sarımsak ve kimyonu blenderda iri taneli çekip köfte şekli verin.",
                "190°C fırında 20 dakika çıtırlaşana kadar pişirin.",
                "Yeşillik ve domates yatağında limonlu tahin sosuyla servis edin."
            ),
            stepsEn = listOf(
                "Pulse chickpeas, parsley, garlic, and cumin in a blender; form small patties.",
                "Bake at 190°C for 20 minutes until golden and crisp.",
                "Serve over salad greens and tomatoes with lemon-tahini drizzle."
            )
        ),
        MealRecipe(
            id = "main_steamed_chicken_rice",
            titleTr = "Buharda Zencefilli Tavuk & Basmati Pirinç",
            titleEn = "Steamed Ginger Chicken & Basmati Rice",
            subtitleTr = "Yağsız, sindirimi kolay ve yüksek proteinli",
            subtitleEn = "Oil-free, easy-to-digest clean protein meal",
            imagePath = "recipes/main_steamed_chicken_rice.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STEAMER),
            allergenKeys = listOf("chicken"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 18,
            caloriesPerServing = 445,
            proteinG = 45.0,
            carbsG = 50.0,
            fatG = 6.5,
            fiberG = 4.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("peas", "ing_peas", "Bezelye", "Green Peas", 50.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tavuk göğsünü ince dilimleyip zencefil, karabiber ve tuzla ovun.",
                "Havuç ve bezelyelerle birlikte buharlı pişiricide 18 dakika pişirin.",
                "Haşlanmış basmati pirinçle birlikte servis edin."
            ),
            stepsEn = listOf(
                "Slice chicken breast thinly and season with ginger, salt, and pepper.",
                "Steam together with sliced carrots and peas for 18 minutes.",
                "Serve alongside steamed basmati rice."
            )
        ),
        MealRecipe(
            id = "main_microwave_chickpea_bowl",
            titleTr = "5 Dk Mikrodalga Nohutlu & Mısırlı Kase",
            titleEn = "5-Min Microwave Chickpea & Corn Bowl",
            subtitleTr = "Ofiste veya yoğun akşamda sıcak bitkisel protein",
            subtitleEn = "Desk-friendly warm plant protein bowl in 5 min",
            imagePath = "recipes/main_microwave_chickpea_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET),
            requiredAppliances = listOf(KitchenAppliance.MICROWAVE),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 3,
            caloriesPerServing = 415,
            proteinG = 16.5,
            carbsG = 61.0,
            fatG = 11.5,
            fiberG = 12.5,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 160.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("corn", "ing_corn", "Mısır", "Sweet Corn", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 40.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Nohut, mısır, doğranmış domates, kimyon ve zeytinyağını kasede karıştırın.",
                "Mikrodalgada 3 dakika ısıtın, çıkarınca taze ıspanak ekleyip sıcağıyla harmanlayın."
            ),
            stepsEn = listOf(
                "Combine chickpeas, sweet corn, diced tomato, cumin, and olive oil in a bowl.",
                "Microwave for 3 minutes, then fold in fresh spinach to wilt gently."
            )
        ),
        MealRecipe(
            id = "main_grilled_steak_arugula",
            titleTr = "Izgara Dana Biftek & Roka Salatası",
            titleEn = "Seared Beef Steak & Peppery Arugula Salad",
            subtitleTr = "Yüksek biyoyararlanımlı demir ve protein ziyafeti",
            subtitleEn = "High-bioavailability iron & clean protein steak plate",
            imagePath = "recipes/main_grilled_steak_arugula.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.GRILL_PAN),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 465,
            proteinG = 43.0,
            carbsG = 14.0,
            fatG = 26.0,
            fiberG = 3.5,
            ingredients = listOf(
                ing("beef_steak", "ing_beef", "Dana Bonfile / Biftek", "Lean Beef Steak", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("lettuce", "ing_lettuce", "Taze Roka", "Fresh Arugula", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Oda sıcaklığındaki bifteği zeytinyağı ve karabiberle ovun.",
                "Çok kızgın döküm tavada her iki yüzünü 3-4 dakika mühürleyip 3 dakika dinlendirin.",
                "İnce dilimleyip limonlu roka ve çeri domates yatağında servis edin."
            ),
            stepsEn = listOf(
                "Rub room-temperature steak with olive oil, salt, and cracked black pepper.",
                "Sear on a smoking-hot grill pan 3–4 minutes per side, then rest 3 minutes.",
                "Slice thinly over lemon-dressed arugula and cherry tomatoes."
            )
        ),
        MealRecipe(
            id = "main_lentil_pasta_tomato",
            titleTr = "Kırmızı Mercimek Makarnalı Domates Sos",
            titleEn = "Red Lentil Pasta with Roasted Tomato Sauce",
            subtitleTr = "Glutensiz, %100 bitkisel ve yüksek proteinli makarna",
            subtitleEn = "Gluten-free, plant-based high-protein pasta dish",
            imagePath = "recipes/main_lentil_pasta_tomato.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 12,
            caloriesPerServing = 435,
            proteinG = 23.5,
            carbsG = 61.0,
            fatG = 9.5,
            fiberG = 11.0,
            ingredients = listOf(
                ing("lentil_pasta", "ing_pasta", "Kırmızı Mercimek Makarnası", "Red Lentil Pasta", 85.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Doğranmış Domates (Konserve)", "Crushed Tomatoes", 160.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 2.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive", "ing_olive", "Siyah Zeytin", "Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Mercimek makarnasını 8 dakika haşlayın.",
                "Sarımsak, doğranmış domates, zeytin ve fesleğeni tavada 7 dakika sos kıvamına getirin.",
                "Makarnayı sosla harmanlayıp sıcak servis edin."
            ),
            stepsEn = listOf(
                "Boil red lentil pasta for 8 minutes until tender.",
                "Simmer garlic, crushed tomatoes, olives, and basil for 7 minutes.",
                "Toss pasta into the rich tomato sauce and serve."
            )
        ),
        MealRecipe(
            id = "main_airfryer_chicken_potato_tray",
            titleTr = "Airfryer Çıtır Tavuk & Baharatlı Patates",
            titleEn = "Airfryer Crispy Chicken & Herb Wedges",
            subtitleTr = "Dışarıda yemiş hissi veren fit akşam favorisi",
            subtitleEn = "Takeout-style crispy comfort plate made healthy",
            imagePath = "recipes/main_airfryer_chicken_potato_tray.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("chicken"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 16,
            caloriesPerServing = 500,
            proteinG = 44.0,
            carbsG = 49.0,
            fatG = 13.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("potato", "ing_potato", "Patates", "Potatoes", 200.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Kırmızı Biber & Sarımsak Tozu", "Paprika & Garlic Powder", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Elma dilim patatesleri zeytinyağı ve baharatla harmanlayıp 195°C airfryer'da 8 dakika önden pişirin.",
                "Baharatlı tavuk parçalarını sepete ekleyip 10 dakika daha çıtırlaşana kadar pişirin."
            ),
            stepsEn = listOf(
                "Toss potato wedges with oil and spices; air-fry at 195°C for 8 minutes first.",
                "Add seasoned chicken pieces and air-fry 10 more minutes until golden crisp."
            )
        ),
        MealRecipe(
            id = "main_veggie_bulgur_yogurt",
            titleTr = "Sebzeli Meyhane Pilavı & Cacık",
            titleEn = "Turkish Veggie Bulgur Pilaf & Cacık",
            subtitleTr = "Ekonomik, doyurucu ve yüksek lifli geleneksel tabak",
            subtitleEn = "Budget-friendly, high-fiber traditional Turkish bulgur pilaf",
            imagePath = "recipes/main_veggie_bulgur_yogurt.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("gluten", "dairy"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 16,
            caloriesPerServing = 425,
            proteinG = 16.5,
            carbsG = 64.0,
            fatG = 11.0,
            fiberG = 10.5,
            ingredients = listOf(
                ing("bulgur", "ing_bulgur", "Pilavlık Bulgur", "Coarse Bulgur", 80.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Yoğurt (Cacık için)", "Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Soğan ve biberi soteleyip doğranmış domatesleri ekleyin.",
                "Yıkanmış bulgur ve 1.5 su bardağı sıcak suyu ekleyip kısık ateşte 14 dakika demlendirin.",
                "Yanında naneli cacık ile servis edin."
            ),
            stepsEn = listOf(
                "Sauté diced onion and green pepper, then add diced tomatoes.",
                "Stir in bulgur and 1.5 cups hot water; simmer covered for 14 minutes.",
                "Serve with cool mint-cucumber yogurt cacık."
            )
        ),
        MealRecipe(
            id = "main_chicken_toast_panini",
            titleTr = "Tost Makinesinde Izgara Tavuk & Kaşar Panini",
            titleEn = "Pressed Grilled Chicken & Cheese Panini",
            subtitleTr = "Tek aletle 10 dakikada çıtır protein sandviçi",
            subtitleEn = "Single-appliance crispy high-protein panini in 10 min",
            imagePath = "recipes/main_chicken_toast_panini.webp",
            allowedSlots = listOf(MealSlotType.LUNCH),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("chicken", "dairy", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 8,
            caloriesPerServing = 475,
            proteinG = 42.0,
            carbsG = 38.0,
            fatG = 16.5,
            fiberG = 5.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "İnce Dilim Tavuk Göğsü", "Thin Chicken Breast", 140.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("cheese", "ing_cheese", "Kaşar Peyniri", "Kashar Cheese", 30.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lettuce", "ing_lettuce", "Yeşillik", "Greens", 30.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "İnce dilim tavuğu yağlı kağıt arasında tost makinesinde 4 dakika pişirin.",
                "Tam buğday ekmek arasına pişmiş tavuk, kaşar ve domates koyup 3 dakika daha bastırın.",
                "Yanında taze yeşillikle sıcak tüketin."
            ),
            stepsEn = listOf(
                "Grill thinly sliced chicken in parchment on the press for 4 minutes.",
                "Layer chicken, cheese, and tomato between whole wheat bread and press 3 more minutes.",
                "Serve hot with fresh greens."
            )
        ),
        MealRecipe(
            id = "main_baked_ratatouille_egg",
            titleTr = "Fırında Sebze Güveç & Üzeri Yumurta",
            titleEn = "Baked Mediterranean Veggie Casserole & Eggs",
            subtitleTr = "Renkli sebzeler ve fırınlanmış yumurta uyumu",
            subtitleEn = "Vibrant roasted veggies topped with baked eggs",
            imagePath = "recipes/main_baked_ratatouille_egg.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 25,
            caloriesPerServing = 365,
            proteinG = 18.0,
            carbsG = 28.0,
            fatG = 20.0,
            fiberG = 8.5,
            ingredients = listOf(
                ing("zucchini", "ing_zucchini", "Kabak", "Zucchini", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("eggplant", "ing_eggplant", "Patlıcan", "Eggplant", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Doğranmış Domates", "Diced Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küp doğranmış kabak, patlıcan, biber ve domatesi zeytinyağı ve kekikle fırın kabına alın.",
                "195°C fırında 20 dakika yumuşayana kadar pişirin.",
                "Sebzelerin ortasına iki yuva açıp yumurtaları kırın, 6 dakika daha fırınlayıp servis edin."
            ),
            stepsEn = listOf(
                "Toss cubed zucchini, eggplant, red pepper, and diced tomatoes with olive oil in a baking dish.",
                "Roast at 195°C for 20 minutes until tender.",
                "Make two wells, crack in the eggs, and bake 6 more minutes until set."
            )
        ),
        MealRecipe(
            id = "main_cold_chickpea_avocado_salad",
            titleTr = "Avokadolu & Nohutlu Akdeniz Salatası",
            titleEn = "No-Cook Chickpea & Avocado Crunch Salad",
            subtitleTr = "Pişirmesiz, glutensiz, sütsüz tam bitkisel öğle kasesi",
            subtitleEn = "No-cook, gluten-free, dairy-free plant power salad",
            imagePath = "recipes/main_cold_chickpea_avocado_salad.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("legumes", "avocado"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 0,
            caloriesPerServing = 420,
            proteinG = 14.5,
            carbsG = 44.0,
            fatG = 21.5,
            fiberG = 13.5,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 150.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Salatalık, domates, avokado ve maydanozu küp doğrayıp kaseye alın.",
                "Haşlanmış nohut, limon suyu, zeytinyağı ve kimyon ekleyip harmanlayın."
            ),
            stepsEn = listOf(
                "Dice cucumber, tomato, avocado, and chop parsley into a bowl.",
                "Add cooked chickpeas, lemon juice, olive oil, and cumin; toss well."
            )
        ),
        MealRecipe(
            id = "main_chicken_lentil_bowl",
            titleTr = "Tavuklu & Yeşil Mercimekli Güç Kasesi",
            titleEn = "Grilled Chicken & Green Lentil Power Bowl",
            subtitleTr = "Çift protein kaynağıyla kas gelişimine özel tabak",
            subtitleEn = "Dual animal + plant protein bowl for muscle recovery",
            imagePath = "recipes/main_chicken_lentil_bowl.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 14,
            caloriesPerServing = 515,
            proteinG = 52.0,
            carbsG = 42.0,
            fatG = 14.0,
            fiberG = 11.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("green_lentil", "ing_lentil", "Haşlanmış Yeşil Mercimek", "Cooked Green Lentils", 120.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Tavuk göğsünü baharatla tavada 8 dakika pişirip dilimleyin.",
                "Haşlanmış yeşil mercimek, doğranmış kapya biber ve maydanozu limon-zeytinyağıyla harmanlayıp tavukla servis edin."
            ),
            stepsEn = listOf(
                "Season and pan-sear chicken breast for 8 minutes, then slice.",
                "Toss cooked green lentils, diced red pepper, and parsley with lemon-olive oil and top with chicken."
            )
        ),
        MealRecipe(
            id = "main_baked_cabbage_beef",
            titleTr = "Kıymalı & Pirinçli Kapuska (Hafif Tencere)",
            titleEn = "Turkish Lean Beef & Cabbage Stew",
            subtitleTr = "C vitamini ve lif deposu doyurucu kış klasiği",
            subtitleEn = "Vitamin C & fiber rich cozy Turkish cabbage stew",
            imagePath = "recipes/main_baked_cabbage_beef.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.BUDGET, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 25,
            caloriesPerServing = 390,
            proteinG = 28.0,
            carbsG = 32.0,
            fatG = 16.5,
            fiberG = 8.0,
            ingredients = listOf(
                ing("cabbage", "ing_cabbage", "Beyaz Lahana", "White Cabbage", 240.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("ground_beef", "ing_beef", "Az Yağlı Dana Kıyma", "Lean Ground Beef", 120.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Pirinç", "Rice", 25.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Soğan ve kıymayı tencerede kavurun, salça ve pul biber ekleyin.",
                "İri doğranmış lahana, yıkanmış pirinç ve 1 su bardağı sıcak su ekleyip kısık ateşte 22 dakika pişirin."
            ),
            stepsEn = listOf(
                "Brown onion and lean ground beef, then stir in tomato paste and chili flakes.",
                "Add chopped cabbage, rinsed rice, and 1 cup hot water; simmer covered for 22 minutes."
            )
        ),
        MealRecipe(
            id = "main_egg_potato_skillet",
            titleTr = "Fırında Patatesli & Biberli İspanyol Omleti",
            titleEn = "Baked Potato & Pepper Spanish Frittata",
            subtitleTr = "Glutensiz, ekonomik ve doyurucu akşam alternatifi",
            subtitleEn = "Gluten-free, budget-friendly hearty oven frittata",
            imagePath = "recipes/main_egg_potato_skillet.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 22,
            caloriesPerServing = 415,
            proteinG = 22.0,
            carbsG = 39.0,
            fatG = 19.0,
            fiberG = 5.0,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 3.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("potato", "ing_potato", "İnce Dilim Patates", "Thinly Sliced Potato", 160.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "İnce dilim patates, soğan ve biberi 1 tatlı kaşığı zeytinyağıyla fırın kabında 12 dakika ön pişirin.",
                "Çırpılmış yumurtaları üzerine döküp 190°C fırında 10 dakika daha pişirin."
            ),
            stepsEn = listOf(
                "Roast thinly sliced potato, onion, and red pepper with 1 tsp olive oil for 12 minutes.",
                "Pour whisked eggs over the veggies and bake at 190°C for 10 more minutes."
            )
        ),
        MealRecipe(
            id = "main_baked_fish_potato_med",
            titleTr = "Fırında Akdeniz Sebzeli Çipura / Levrek",
            titleEn = "Oven-Baked Mediterranean White Fish Tray",
            subtitleTr = "Hafif, temiz proteinli ve glutensiz akşam yemeği",
            subtitleEn = "Light, clean-protein gluten-free sheet pan fish",
            imagePath = "recipes/main_baked_fish_potato_med.webp",
            allowedSlots = listOf(MealSlotType.DINNER, MealSlotType.LUNCH),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 22,
            caloriesPerServing = 435,
            proteinG = 38.0,
            carbsG = 32.0,
            fatG = 17.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("sea_bass", "ing_white_fish", "Levrek / Çipura Fileto", "White Fish Fillet", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("potato", "ing_potato", "Patates", "Potatoes", 140.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Çeri Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Halka doğranmış patates ve soğanı fırın tepsisine dizip zeytinyağı gezdirin.",
                "Üzerine balık fileto, çeri domates ve limon dilimleri koyup 200°C fırında 22 dakika pişirin."
            ),
            stepsEn = listOf(
                "Arrange sliced potatoes and onions on a tray and drizzle with olive oil.",
                "Top with fish fillet, cherry tomatoes, and lemon slices; bake at 200°C for 22 minutes."
            )
        ),
        MealRecipe(
            id = "main_chicken_rice_bowl_classic",
            titleTr = "Tavuklu & Nohutlu Fit Pirinç Kasesi",
            titleEn = "Spiced Chicken, Chickpea & Rice Bowl",
            subtitleTr = "Sporcuların vazgeçilmezi dengeli makro kasesi",
            subtitleEn = "Athlete-favorite balanced macro rice bowl",
            imagePath = "recipes/main_chicken_rice_bowl_classic.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "legumes"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 16,
            caloriesPerServing = 530,
            proteinG = 46.0,
            carbsG = 58.0,
            fatG = 12.0,
            fiberG = 7.5,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("basmati_rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Basmati pirinci demleyip son 3 dakikada haşlanmış nohutları içine ekleyin.",
                "Küp tavukları karabiber ve kekikle tavada 8 dakika pişirip pirinç üzerinde servis edin."
            ),
            stepsEn = listOf(
                "Steam basmati rice and fold in cooked chickpeas for the final 3 minutes.",
                "Pan-sear seasoned chicken cubes for 8 minutes and serve over the chickpea rice."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // SNACKS (12 RECIPES)
    // ═════════════════════════════════════════════════════════════

    private val snackRecipes: List<MealRecipe> = listOf(
        MealRecipe(
            id = "snk_banana_peanut_butter",
            titleTr = "Muz & Şekersiz Fıstık Ezmesi",
            titleEn = "Banana & Unsweetened Peanut Butter",
            subtitleTr = "Potasyum, sağlıklı yağ ve anında enerji",
            subtitleEn = "Potassium, healthy fats & instant energy",
            imagePath = "recipes/snk_banana_peanut_butter.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 210,
            proteinG = 5.5,
            carbsG = 29.0,
            fatG = 8.5,
            fiberG = 4.0,
            ingredients = listOf(
                ing("banana", "ing_banana", "Muz", "Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("peanut_butter", "ing_peanut_butter", "Şekersiz Fıstık Ezmesi", "Unsweetened Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf("Muzu dilimleyip üzerine fıstık ezmesi ekleyerek hemen tüketin."),
            stepsEn = listOf("Slice the banana and enjoy with a tablespoon of unsweetened peanut butter.")
        ),
        MealRecipe(
            id = "snk_apple_walnut",
            titleTr = "Yeşil Elma & Çiğ Ceviz",
            titleEn = "Crisp Green Apple & Raw Walnuts",
            subtitleTr = "Lif, omega-3 ve öğleden sonra odaklanma ara öğünü",
            subtitleEn = "Fiber & omega-3 afternoon focus snack",
            imagePath = "recipes/snk_apple_walnut.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 185,
            proteinG = 3.5,
            carbsG = 22.0,
            fatG = 10.0,
            fiberG = 4.8,
            ingredients = listOf(
                ing("apple", "ing_apple", "Yeşil Elma", "Green Apple", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Çiğ Ceviz", "Raw Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf("Elmayı dilimleyip tarçın serpin, çiğ cevizlerle birlikte tüketin."),
            stepsEn = listOf("Slice green apple, dust with cinnamon, and pair with raw walnuts.")
        ),
        MealRecipe(
            id = "snk_greek_yogurt_honey",
            titleTr = "Ballı & Cevizli Süzme Yoğurt",
            titleEn = "Honey & Walnut Greek Yogurt Cup",
            subtitleTr = "Tatlı krizini bastıran yüksek proteinli kase",
            subtitleEn = "Sweet-craving busting high-protein yogurt cup",
            imagePath = "recipes/snk_greek_yogurt_honey.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 230,
            proteinG = 15.0,
            carbsG = 17.0,
            fatG = 11.5,
            fiberG = 1.5,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 150.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 12.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("honey", "ing_honey", "Ham Bal", "Raw Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES)
            ),
            stepsTr = listOf("Süzme yoğurdun üzerine kırılmış ceviz ve 1 tatlı kaşığı bal gezdirip servis edin."),
            stepsEn = listOf("Top Greek yogurt with crushed walnuts and a drizzle of raw honey.")
        ),
        MealRecipe(
            id = "snk_cocoa_chia_pudding",
            titleTr = "Kakaolu & Çilekli Chia Puding",
            titleEn = "Cocoa & Strawberry Chia Pudding",
            subtitleTr = "Şekersiz fit çikolatalı tatlı alternatifi",
            subtitleEn = "No-added-sugar chocolatey fit dessert snack",
            imagePath = "recipes/snk_cocoa_chia_pudding.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 215,
            proteinG = 9.5,
            carbsG = 24.0,
            fatG = 9.0,
            fiberG = 9.5,
            ingredients = listOf(
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 2.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("milk", "ing_milk", "Süt", "Milk", 150.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Raw Cocoa Powder", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("strawberry", "ing_strawberry", "Çilek", "Strawberries", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Süt, chia tohumu ve kakaoyu iyice çırpıp 20 dakika buzdolabında jelleştirin.",
                "Üzerine doğranmış taze çilek ekleyerek servis edin."
            ),
            stepsEn = listOf(
                "Whisk milk, chia seeds, and raw cocoa; chill for 20 minutes until thickened.",
                "Top with fresh diced strawberries."
            )
        ),
        MealRecipe(
            id = "snk_hummus_veggie_sticks",
            titleTr = "Humus & Çıtır Havuç-Salatalık Çubukları",
            titleEn = "Hummus & Crisp Carrot-Cucumber Sticks",
            subtitleTr = "Sütsüz, glutensiz, ferah ve lif dolu ara öğün",
            subtitleEn = "Dairy-free, gluten-free crunchy fiber snack",
            imagePath = "recipes/snk_hummus_veggie_sticks.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 195,
            proteinG = 8.0,
            carbsG = 24.0,
            fatG = 7.5,
            fiberG = 7.5,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Humus / Haşlanmış Nohut", "Hummus / Chickpeas", 75.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Havuç ve salatalığı jülyen çubuklar halinde doğrayıp humusa batırarak tüketin."),
            stepsEn = listOf("Slice carrot and cucumber into crisp sticks and dip into hummus.")
        ),
        MealRecipe(
            id = "snk_cottage_cucumber_boats",
            titleTr = "Lor Peynirli & Dereotlu Salatalık Teknesi",
            titleEn = "Cottage Cheese & Herb Cucumber Boats",
            subtitleTr = "Düşük kalorili, 18g proteinli ferah atıştırmalık",
            subtitleEn = "Low-calorie, 18g protein crisp snack",
            imagePath = "recipes/snk_cottage_cucumber_boats.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 165,
            proteinG = 18.0,
            carbsG = 7.0,
            fatG = 7.0,
            fiberG = 2.0,
            ingredients = listOf(
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Dereotu", "Fresh Dill", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Salatalığı boyuna ikiye kesip üzerine dereotuyla karıştırılmış lor peynirini doldurun."),
            stepsEn = listOf("Halve cucumber lengthwise and fill with herb-seasoned cottage cheese.")
        ),
        MealRecipe(
            id = "snk_airfryer_spiced_chickpeas",
            titleTr = "Airfryer Çıtır Baharatlı Nohut",
            titleEn = "Airfryer Crunchy Spiced Chickpeas",
            subtitleTr = "Cips yerine yüksek lifli çıtır atıştırmalık",
            subtitleEn = "High-fiber crunchy snack instead of chips",
            imagePath = "recipes/snk_airfryer_spiced_chickpeas.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 12,
            caloriesPerServing = 205,
            proteinG = 9.5,
            carbsG = 28.0,
            fatG = 6.0,
            fiberG = 8.0,
            ingredients = listOf(
                ing("chickpea", "ing_chickpea", "Haşlanmış Nohut", "Cooked Chickpeas", 110.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("paprika", "ing_spice", "Kimyon & Toz Biber", "Cumin & Paprika", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Haşlanmış nohutları kağıt havluyla kurulayıp zeytinyağı ve baharatlarla karıştırın.",
                "190°C airfryer'da 12 dakika çıtırlaşana kadar pişirin."
            ),
            stepsEn = listOf(
                "Pat chickpeas dry and toss with olive oil, cumin, and paprika.",
                "Air-fry at 190°C for 12 minutes until super crunchy."
            )
        ),
        MealRecipe(
            id = "snk_cocoa_protein_shake",
            titleTr = "Muzlu Kakaolu Protein Shake",
            titleEn = "Chocolate Banana Recovery Shake",
            subtitleTr = "Spor sonrası 60 saniyede hızlı toparlanma",
            subtitleEn = "60-second post-workout protein boost",
            imagePath = "recipes/snk_cocoa_protein_shake.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.BLENDER),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 235,
            proteinG = 24.0,
            carbsG = 26.0,
            fatG = 3.5,
            fiberG = 3.0,
            ingredients = listOf(
                ing("milk", "ing_milk", "Yarım Yağlı Süt", "Low-Fat Milk", 200.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("banana", "ing_banana", "Yarım Muz", "Half Banana", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Raw Cocoa", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS)
            ),
            stepsTr = listOf("Tüm malzemeleri buzla birlikte blenderda 30 saniye çırpıp hemen için."),
            stepsEn = listOf("Blend milk, half banana, cocoa, and Greek yogurt with ice for 30 seconds.")
        ),
        MealRecipe(
            id = "snk_almond_orange",
            titleTr = "Çiğ Badem & Dilim Portakal",
            titleEn = "Raw Almonds & Fresh Orange Slices",
            subtitleTr = "C vitamini, E vitamini ve sıfır hazırlık",
            subtitleEn = "Vitamin C + E zero-prep immunity snack",
            imagePath = "recipes/snk_almond_orange.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 195,
            proteinG = 5.5,
            carbsG = 21.0,
            fatG = 10.5,
            fiberG = 5.5,
            ingredients = listOf(
                ing("orange", "ing_orange", "Portakal", "Orange", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("almond", "ing_almond", "Çiğ Badem", "Raw Almonds", 20.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf("Portakalı soyup dilimleyin, 1 avuç çiğ bademle birlikte tüketin."),
            stepsEn = listOf("Peel and slice a fresh orange and enjoy with a handful of raw almonds.")
        ),
        MealRecipe(
            id = "snk_boiled_egg_avocado",
            titleTr = "Haşlanmış Yumurta & Avokado Dilimleri",
            titleEn = "Boiled Egg & Avocado Slices",
            subtitleTr = "Sıfır şeker, temiz protein ve uzun tokluk",
            subtitleEn = "Zero-sugar, clean protein and steady satiety",
            imagePath = "recipes/snk_boiled_egg_avocado.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "avocado"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 8,
            caloriesPerServing = 225,
            proteinG = 13.5,
            carbsG = 5.0,
            fatG = 17.0,
            fiberG = 3.5,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon & Karabiber", "Lemon & Pepper", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf("Yumurtaları 8 dakika haşlayıp avokado dilimleri ve limonla servis edin."),
            stepsEn = listOf("Boil eggs for 8 minutes and serve with sliced avocado, lemon, and black pepper.")
        ),
        MealRecipe(
            id = "snk_kefir_cinnamon",
            titleTr = "Tarçınlı Probiyotik Kefir",
            titleEn = "Cinnamon Probiotic Kefir",
            subtitleTr = "Kan şekerini dengeleyen akşam ara öğünü",
            subtitleEn = "Blood-sugar friendly calming probiotic snack",
            imagePath = "recipes/snk_kefir_cinnamon.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 1,
            cookTimeMinutes = 0,
            caloriesPerServing = 140,
            proteinG = 9.0,
            carbsG = 11.0,
            fatG = 6.5,
            fiberG = 0.5,
            ingredients = listOf(
                ing("kefir", "ing_kefir", "Sade Kefir", "Plain Kefir", 250.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf("Soğuk kefiri bardağa alıp üzerine yarım çay kaşığı tarçın ekleyerek karıştırın."),
            stepsEn = listOf("Pour chilled kefir into a glass and stir in a pinch of cinnamon.")
        ),
        MealRecipe(
            id = "snk_berry_cottage_bowl",
            titleTr = "Yaban Mersinli & Tarçınlı Lor Kasesi",
            titleEn = "Blueberry & Cinnamon Cottage Bowl",
            subtitleTr = "Kazein proteiniyle gece kas onarımına destek",
            subtitleEn = "Slow-digesting casein protein snack",
            imagePath = "recipes/snk_berry_cottage_bowl.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 190,
            proteinG = 19.0,
            carbsG = 14.0,
            fatG = 6.5,
            fiberG = 2.5,
            ingredients = listOf(
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 110.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("berries", "ing_berry", "Yaban Mersini", "Blueberries", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf("Lor peynirini kaseye alıp üzerine yaban mersini ve tarçın ekleyerek tüketin."),
            stepsEn = listOf("Spoon cottage cheese into a bowl and top with fresh blueberries and cinnamon.")
        )
    )
}
