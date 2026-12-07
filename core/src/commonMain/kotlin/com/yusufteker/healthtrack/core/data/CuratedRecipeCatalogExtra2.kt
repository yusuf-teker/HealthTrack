package com.yusufteker.healthtrack.core.data

import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.KitchenAppliance
import com.yusufteker.healthtrack.core.model.MealRecipe
import com.yusufteker.healthtrack.core.model.MealSlotType
import com.yusufteker.healthtrack.core.model.MeasurementUnit
import com.yusufteker.healthtrack.core.model.RecipeIngredient
import com.yusufteker.healthtrack.core.model.WeeklyStyleTag

/**
 * Second extended bilingual (TR/EN) curated recipe pack (+36 recipes -> 151 total)
 * expanding breakfast diversity, Turkish home dishes, airfryer/oven/pressure-cooker mains,
 * and allergen-diverse smart snacks.
 */
internal object CuratedRecipeCatalogExtra2 {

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
    // EXTRA BREAKFASTS (+12)
    // ═════════════════════════════════════════════════════════════

    private val extraBreakfasts: List<MealRecipe> = listOf(
        MealRecipe(
            id = "bf_red_pepper_herb_eggs",
            titleTr = "Kapya Biberli & Kekikli Göz Yumurta",
            titleEn = "Roasted Red Pepper & Oregano Fried Eggs",
            subtitleTr = "C vitamini zengini, süt ürünü ve gluten içermeyen sıcak kahvaltı",
            subtitleEn = "Vitamin C rich, dairy-free and gluten-free warm skillet eggs",
            imagePath = "recipes/bf_red_pepper_herb_eggs.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 7,
            caloriesPerServing = 275,
            proteinG = 16.0,
            carbsG = 9.0,
            fatG = 19.5,
            fiberG = 3.0,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Taze Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 2.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("oregano", "ing_spice", "Kekik & Pul Biber", "Oregano & Chili Flakes", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kapya biberi ince halkalar halinde doğrayıp zeytinyağlı tavada 3 dakika soteleyin.",
                "Biberlerin ortasına 2 yumurta kırıp kapağı kapalı şekilde 3-4 dakika pişirin.",
                "Kekik, pul biber ve ince kıyılmış maydanoz serpip sıcak servis edin."
            ),
            stepsEn = listOf(
                "Slice red bell pepper into rings and sauté in olive oil for 3 minutes.",
                "Crack 2 eggs over the peppers, cover, and cook 3–4 minutes until whites set.",
                "Garnish with oregano, chili flakes, and chopped parsley."
            )
        ),
        MealRecipe(
            id = "bf_honey_walnut_berry_yogurt",
            titleTr = "Ballı Cevizli & Orman Meyveli Süzme Yoğurt",
            titleEn = "Honey Walnut & Berry Strained Yogurt Bowl",
            subtitleTr = "Pişirmesiz 2 dakikada probiyotik ve antioksidan kahvaltı",
            subtitleEn = "2-minute no-cook probiotic and antioxidant protein bowl",
            imagePath = "recipes/bf_honey_walnut_berry_yogurt.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 310,
            proteinG = 19.5,
            carbsG = 24.0,
            fatG = 15.0,
            fiberG = 4.2,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 200.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("berry", "ing_berry", "Orman Meyvesi", "Mixed Berries", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 20.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("honey", "ing_honey", "Doğal Bal", "Raw Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Soğuk süzme yoğurdu geniş bir kaseye alın.",
                "Üzerine yıkanmış orman meyveleri ve iri kırılmış cevizleri yerleştirin.",
                "1 tatlı kaşığı doğal bal gezdirip hemen tüketin."
            ),
            stepsEn = listOf(
                "Spoon chilled Greek yogurt into a serving bowl.",
                "Top with fresh mixed berries and roughly chopped walnuts.",
                "Drizzle with raw honey and serve immediately."
            )
        ),
        MealRecipe(
            id = "bf_baked_avocado_egg_boats",
            titleTr = "Fırında Avokado Yatağında Yumurta",
            titleEn = "Baked Avocado Egg Boats",
            subtitleTr = "Sağlıklı tekli doymamış yağ ve proteinle uzun tokluk",
            subtitleEn = "Creamy baked avocado halves filled with protein-rich eggs",
            imagePath = "recipes/bf_baked_avocado_egg_boats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg", "avocado"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 14,
            caloriesPerServing = 360,
            proteinG = 15.5,
            carbsG = 11.0,
            fatG = 28.5,
            fiberG = 7.8,
            ingredients = listOf(
                ing("avocado", "ing_avocado", "Olgun Avokado", "Ripe Avocado", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Küçük Yumurta", "Small Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cherry_tomato", "ing_tomato", "Kiraz Domates", "Cherry Tomatoes", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("black_pepper", "ing_spice", "Karabiber & Pul Biber", "Black Pepper & Chili Flakes", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Avokadoyu ikiye kesip çekirdeğini çıkarın, çukurunu kaşıkla hafifçe genişletin.",
                "Her yarımın içine birer yumurta kırıp 190°C fırında 12-14 dakika pişirin.",
                "Yanında doğranmış kiraz domates ve baharatlarla servis edin."
            ),
            stepsEn = listOf(
                "Halve the avocado, remove the pit, and scoop out a little flesh to make room.",
                "Crack an egg into each half and bake at 190°C for 12–14 minutes.",
                "Serve with cherry tomatoes, black pepper, and chili flakes."
            )
        ),
        MealRecipe(
            id = "bf_cottage_dill_wrap",
            titleTr = "Lor Peynirli & Dereotlu Tam Buğday Dürüm",
            titleEn = "Cottage Cheese & Fresh Dill Whole Wheat Wrap",
            subtitleTr = "Yumurta pişirmeden 3 dakikada taşınabilir yüksek protein",
            subtitleEn = "No-cook 3-minute portable high-protein breakfast wrap",
            imagePath = "recipes/bf_cottage_dill_wrap.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 325,
            proteinG = 23.0,
            carbsG = 35.0,
            fatG = 9.5,
            fiberG = 5.5,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage / Curd Cheese", 120.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Dereotu & Roka", "Fresh Dill & Arugula", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Lor peynirini ince kıyılmış dereotu ve 1 çay kaşığı zeytinyağı ile karıştırın.",
                "Lavaş üzerine sürüp uzun doğranmış salatalık ve roka yapraklarını yerleştirin.",
                "Sıkıca rulo yapıp ortadan ikiye keserek tüketin."
            ),
            stepsEn = listOf(
                "Mix cottage cheese with chopped fresh dill and 1 tsp olive oil.",
                "Spread onto the whole wheat wrap and layer cucumber strips and arugula.",
                "Roll tightly, slice in half, and enjoy."
            )
        ),
        MealRecipe(
            id = "bf_cocoa_banana_oat_pancakes",
            titleTr = "Kakaolu & Muzlu Fit Yulaf Pankek",
            titleEn = "Cocoa & Banana Fit Oat Pancakes",
            subtitleTr = "Rafine şekersiz, yüksek lifli hafta sonu enerjisi",
            subtitleEn = "Refined-sugar-free fluffy cocoa oat pancakes",
            imagePath = "recipes/bf_cocoa_banana_oat_pancakes.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg", "gluten", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 8,
            caloriesPerServing = 385,
            proteinG = 19.0,
            carbsG = 53.0,
            fatG = 10.5,
            fiberG = 7.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("banana", "ing_banana", "Olgun Muz", "Ripe Banana", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("milk", "ing_milk", "Yarım Yağlı Süt", "Low-Fat Milk", 40.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("cocoa", "ing_cocoa", "Ham Kakao", "Unsweetened Cocoa", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Muzu çatalla ezip yumurta, süt, yulaf ve kakao ile pürüzsüz karışım hazırlayın.",
                "Yapışmaz tavada orta-kısık ateşte kaşık kaşık dökerek iki yüzünü 2'şer dakika pişirin.",
                "Sıcak pankekleri üst üste dizip taze meyveyle servis edin."
            ),
            stepsEn = listOf(
                "Mash the banana and whisk with eggs, milk, oats, and cocoa powder.",
                "Spoon batter onto a nonstick skillet over medium-low heat and cook 2 minutes per side.",
                "Stack warm and serve immediately."
            )
        ),
        MealRecipe(
            id = "bf_spinach_feta_crispy_toast",
            titleTr = "Ispanaklı & Beyaz Peynirli Çıtır Tost",
            titleEn = "Spinach & Feta Crispy Whole-Grain Panini",
            subtitleTr = "Tost makinesinde 5 dakikada sıcak çıtır lezzet",
            subtitleEn = "5-minute crispy pressed toast with wilted spinach and feta",
            imagePath = "recipes/bf_spinach_feta_crispy_toast.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 5,
            caloriesPerServing = 340,
            proteinG = 17.5,
            carbsG = 34.0,
            fatG = 14.5,
            fiberG = 5.4,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmeği", "Whole Wheat Bread", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("feta_cheese", "ing_cheese", "Az Tuzlu Beyaz Peynir", "Reduced-Fat Feta Cheese", 60.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("spinach", "ing_spinach", "Taze Ispanak Yaprağı", "Fresh Spinach", 50.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "İki dilim ekmeğin arasına ufalanmış beyaz peynir ve yıkanmış ıspanak yapraklarını yerleştirin.",
                "Dış yüzeyine çok hafif zeytinyağı sürüp ısınmış tost makinesinde 4-5 dakika bastırarak kızartın."
            ),
            stepsEn = listOf(
                "Layer crumbled feta and fresh spinach leaves between 2 slices of whole wheat bread.",
                "Brush lightly with olive oil and press in a preheated toaster/panini press for 4–5 minutes."
            )
        ),
        MealRecipe(
            id = "bf_airfryer_halloumi_tomato",
            titleTr = "Airfryer Izgara Hellim & Kiraz Domates Tabağı",
            titleEn = "Airfryer Crispy Halloumi & Blistered Tomatoes",
            subtitleTr = "Altın çıtırlıkta peynir ve sıcak Akdeniz tabağı",
            subtitleEn = "Golden air-fried halloumi paired with sweet blistered tomatoes",
            imagePath = "recipes/bf_airfryer_halloumi_tomato.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 8,
            caloriesPerServing = 365,
            proteinG = 21.0,
            carbsG = 12.0,
            fatG = 25.5,
            fiberG = 2.8,
            ingredients = listOf(
                ing("halloumi", "ing_cheese", "Light Hellim Peyniri", "Light Halloumi Cheese", 90.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cherry_tomato", "ing_tomato", "Kiraz Domates", "Cherry Tomatoes", 120.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive", "ing_olive", "Siyah Zeytin", "Black Olives", 8.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("oregano", "ing_spice", "Kekik", "Dried Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Dilimlenmiş hellim ve kiraz domatesleri 195°C airfryer'da 7-8 dakika kızartın.",
                "Tabağa alıp doğranmış salatalık, zeytin ve kekikle servis edin."
            ),
            stepsEn = listOf(
                "Air-fry sliced halloumi and cherry tomatoes at 195°C for 7–8 minutes until golden.",
                "Plate alongside sliced cucumber, olives, and dried oregano."
            )
        ),
        MealRecipe(
            id = "bf_peanut_berry_protein_smoothie",
            titleTr = "Fıstık Ezmeli & Orman Meyveli Protein Smoothie",
            titleEn = "Peanut Butter & Berry Protein Smoothie",
            subtitleTr = "Blender'da 2 dakikada yoğun kıvamlı sporcu içeceği",
            subtitleEn = "2-minute creamy antioxidant protein shake",
            imagePath = "recipes/bf_peanut_berry_protein_smoothie.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.BLENDER),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 345,
            proteinG = 28.0,
            carbsG = 31.0,
            fatG = 12.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("milk", "ing_milk", "Yarım Yağlı Süt", "Low-Fat Milk", 250.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("protein_powder", "ing_protein_powder", "Whey Protein Tozu", "Whey Protein Powder", 25.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("berry", "ing_berry", "Orman Meyvesi", "Mixed Berries", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("peanut_butter", "ing_peanut_butter", "Şekersiz Fıstık Ezmesi", "Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Süt, protein tozu, orman meyveleri ve fıstık ezmesini blender'a alın.",
                "30 saniye yüksek devirde pürüzsüz olana kadar çekip soğuk tüketin."
            ),
            stepsEn = listOf(
                "Combine milk, protein powder, mixed berries, and peanut butter in a blender.",
                "Blend on high for 30 seconds until velvety smooth and serve chilled."
            )
        ),
        MealRecipe(
            id = "bf_oven_veggie_egg_frittata",
            titleTr = "Fırında Sebzeli Yüksek Proteinli Frittata",
            titleEn = "Baked Mediterranean Veggie Egg Frittata",
            subtitleTr = "Kabak, biber ve maydanozla süt ürünsüz fırın omlet",
            subtitleEn = "Dairy-free oven-baked zucchini & bell pepper frittata",
            imagePath = "recipes/bf_oven_veggie_egg_frittata.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 16,
            caloriesPerServing = 295,
            proteinG = 21.0,
            carbsG = 10.0,
            fatG = 19.0,
            fiberG = 3.2,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 3.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("zucchini", "ing_zucchini", "Kabak", "Zucchini", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küçük doğranmış kabak, kapya biber ve maydanozu çırpılmış yumurtalarla karıştırın.",
                "Yağlanmış küçük fırın kabına döküp 180°C'de 15-16 dakika kabarıp kızarana kadar pişirin."
            ),
            stepsEn = listOf(
                "Whisk eggs with finely diced zucchini, red bell pepper, and chopped parsley.",
                "Pour into a lightly oiled baking dish and bake at 180°C for 15–16 minutes until set."
            )
        ),
        MealRecipe(
            id = "bf_chickpea_vegan_omelet",
            titleTr = "Nohut Unlu Sebzeli Vegan Omlet",
            titleEn = "Savory Chickpea Flour Veggie Omelet",
            subtitleTr = "Yumurta, süt ve gluten olmadan bitkisel proteinli kahvaltı",
            subtitleEn = "Egg-free, dairy-free, gluten-free savory chickpea omelet",
            imagePath = "recipes/bf_chickpea_vegan_omelet.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 290,
            proteinG = 14.0,
            carbsG = 35.0,
            fatG = 10.5,
            fiberG = 7.2,
            ingredients = listOf(
                ing("chickpea_flour", "ing_flour", "Nohut Unu", "Chickpea Flour", 55.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 50.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("turmeric", "ing_spice", "Zerdeçal & Kimyon", "Turmeric & Cumin", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Nohut ununu 100ml su, zerdeçal, kimyon ve tuzla akıcı krep hamuru kıvamında çırpın.",
                "Zeytinyağlı tavaya döküp üzerine ince doğranmış ıspanak ve domates ekleyin.",
                "İki yüzünü 3-4 dakika pişirip ikiye katlayarak servis edin."
            ),
            stepsEn = listOf(
                "Whisk chickpea flour with 100ml water, turmeric, cumin, and salt into a smooth batter.",
                "Pour into an oiled pan, scatter chopped spinach and tomato on top, and cook 3–4 minutes per side."
            )
        ),
        MealRecipe(
            id = "bf_apple_cinnamon_yogurt_oats",
            titleTr = "Elmalı & Tarçınlı Süzme Yoğurtlu Yulaf",
            titleEn = "Grated Apple & Cinnamon Yogurt Oats",
            subtitleTr = "Ferahlatıcı rendelenmiş elma ve probiyotik yoğurt birleşimi",
            subtitleEn = "Bircher-style chilled oats with crisp apple and warming cinnamon",
            imagePath = "recipes/bf_apple_cinnamon_yogurt_oats.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "gluten"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 315,
            proteinG = 16.5,
            carbsG = 48.0,
            fatG = 6.0,
            fiberG = 7.4,
            ingredients = listOf(
                ing("oats", "ing_oats", "Yulaf Ezmesi", "Rolled Oats", 45.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 120.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("apple", "ing_apple", "Yeşil veya Kırmızı Elma", "Crisp Apple", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Elmayı kabuğuyla rendeleyip süzme yoğurt ve yulaf ezmesiyle karıştırın.",
                "Bol tarçın serpip 5 dakika dinlendirdikten sonra tüketin."
            ),
            stepsEn = listOf(
                "Grate the apple and fold into Greek yogurt and rolled oats.",
                "Sprinkle generously with cinnamon, let rest 5 minutes, and serve."
            )
        ),
        MealRecipe(
            id = "bf_salmon_avocado_sourdough",
            titleTr = "Somonlu & Avokadolu Ekşi Maya Tost",
            titleEn = "Smoked Salmon & Avocado Sourdough Toast",
            subtitleTr = "Omega-3, sağlıklı yağ ve kaliteli proteinle premium kahvaltı",
            subtitleEn = "Omega-3 rich smoked salmon over smashed avocado toast",
            imagePath = "recipes/bf_salmon_avocado_sourdough.webp",
            allowedSlots = listOf(MealSlotType.BREAKFAST, MealSlotType.LUNCH),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("fish", "gluten", "avocado"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 3,
            caloriesPerServing = 370,
            proteinG = 23.0,
            carbsG = 28.0,
            fatG = 18.0,
            fiberG = 6.2,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday / Ekşi Maya Ekmek", "Sourdough / Whole Wheat Slice", 2.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("salmon", "ing_salmon", "Füme veya Pişmiş Somon", "Smoked Salmon", 80.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Dereotu", "Fresh Dill", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Ekmek dilimlerini kızartın. Yarım avokadoyu limon suyu ile ezip üzerine sürün.",
                "Somon dilimlerini ve taze dereotunu yerleştirip servis edin."
            ),
            stepsEn = listOf(
                "Toast bread slices until crisp. Mash avocado with lemon juice and spread on top.",
                "Layer smoked salmon slices and garnish with fresh dill."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // EXTRA MAINS (+12 -> LUNCH & DINNER)
    // ═════════════════════════════════════════════════════════════

    private val extraMains: List<MealRecipe> = listOf(
        MealRecipe(
            id = "main_oven_izmir_kofte",
            titleTr = "Fırında Hafif İzmir Köfte & Patates",
            titleEn = "Light Oven-Baked Izmir Meatballs & Potatoes",
            subtitleTr = "Kızartmasız fırında domates soslu klasik Türk ev yemeği",
            subtitleEn = "Classic Turkish meatballs & potato wedges baked in tomato sauce",
            imagePath = "recipes/main_oven_izmir_kofte.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("red_meat"),
            prepTimeMinutes = 12,
            cookTimeMinutes = 25,
            caloriesPerServing = 455,
            proteinG = 32.0,
            carbsG = 37.0,
            fatG = 19.5,
            fiberG = 5.0,
            ingredients = listOf(
                ing("ground_beef", "ing_beef", "Yağsız Dana Kıyma", "Lean Ground Beef", 140.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("potato", "ing_potato", "Patates", "Potato", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("green_pepper", "ing_pepper", "Yeşil Biber", "Green Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("cumin", "ing_spice", "Kimyon & Kekik", "Cumin & Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kıymayı kimyon ve karabiberle yoğurup parmak köfte şekli verin.",
                "Elma dilim patates, biber ve köfteleri fırın kabına dizip sulandırılmış salçalı sosu gezdirin.",
                "200°C fırında 25 dakika pişirip sıcak servis edin."
            ),
            stepsEn = listOf(
                "Season lean beef with cumin and pepper, then shape into oblong meatballs.",
                "Arrange potato wedges, green pepper, and meatballs in a baking dish; pour diluted tomato paste sauce over top.",
                "Bake at 200°C for 25 minutes until tender and browned."
            )
        ),
        MealRecipe(
            id = "main_curry_chicken_basmati",
            titleTr = "Köri Soslu Tavuk & Basmati Pilav",
            titleEn = "Light Yogurt-Curry Chicken & Basmati Rice",
            subtitleTr = "Krema yerine yoğurtla hafifletilmiş yüksek proteinli tabak",
            subtitleEn = "High-protein curry chicken lightened with yogurt and fragrant rice",
            imagePath = "recipes/main_curry_chicken_basmati.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "chicken",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.QUICK),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "dairy"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 14,
            caloriesPerServing = 475,
            proteinG = 42.0,
            carbsG = 48.0,
            fatG = 12.0,
            fiberG = 2.8,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 170.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 60.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("yogurt", "ing_yogurt", "Yoğurt", "Plain Yogurt", 60.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("curry_spice", "ing_spice", "Köri & Zerdeçal", "Curry Powder & Turmeric", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Basmati pirinci sıcak suda 12 dakika haşlayıp süzün.",
                "Küp tavukları doğranmış soğan ve köri baharatıyla tavada soteleyin.",
                "Ocaktan almadan hemen önce yoğurdu ekleyip 1 dakika karıştırın ve pilavla servis edin."
            ),
            stepsEn = listOf(
                "Simmer basmati rice until fluffy and drain excess water.",
                "Sauté diced chicken breast with onion and curry powder until cooked through.",
                "Stir in yogurt off low heat for 1 minute to form a light sauce and serve over rice."
            )
        ),
        MealRecipe(
            id = "main_fit_stuffed_peppers",
            titleTr = "Kıymalı Bulgurlu Fit Biber Dolması",
            titleEn = "Lean Beef & Bulgur Stuffed Bell Peppers",
            subtitleTr = "Pirinç yerine bulgurla yüksek lifli geleneksel tencere yemeği",
            subtitleEn = "High-fiber Turkish stuffed peppers with bulgur and lean beef",
            imagePath = "recipes/main_fit_stuffed_peppers.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "gluten"),
            prepTimeMinutes = 12,
            cookTimeMinutes = 25,
            caloriesPerServing = 420,
            proteinG = 28.5,
            carbsG = 42.0,
            fatG = 15.0,
            fiberG = 8.4,
            ingredients = listOf(
                ing("bell_pepper", "ing_pepper", "Dolmalık Biber", "Stuffing Peppers", 3.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("ground_beef", "ing_beef", "Yağsız Dana Kıyma", "Lean Ground Beef", 110.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("bulgur", "ing_bulgur", "Köftelik Bulgur", "Fine Bulgur", 45.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Domates", "Tomato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz & Nane", "Parsley & Mint", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kıyma, bulgur, rendelenmiş domates, maydanoz ve baharatları harmanlayın.",
                "İçini temizlediğiniz biberlere harcı doldurup tencereye dizin.",
                "Yarısına gelecek kadar sıcak su ekleyip kısık ateşte 25 dakika pişirin."
            ),
            stepsEn = listOf(
                "Mix lean ground beef, bulgur, grated tomato, herbs, and spices.",
                "Stuff the mixture into cored bell peppers and arrange upright in a pot.",
                "Add hot water halfway up the peppers, cover, and simmer 25 minutes."
            )
        ),
        MealRecipe(
            id = "main_airfryer_herb_seabass",
            titleTr = "Airfryer Kekikli Levrek & Roka Salatası",
            titleEn = "Airfryer Herb Sea Bass & Arugula Salad",
            subtitleTr = "Kokusuz ve zahmetsiz 12 dakikada omega-3 akşam yemeği",
            subtitleEn = "Odor-free crispy herb sea bass fillet in 12 minutes",
            imagePath = "recipes/main_airfryer_herb_seabass.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 11,
            caloriesPerServing = 345,
            proteinG = 35.0,
            carbsG = 7.0,
            fatG = 19.5,
            fiberG = 2.6,
            ingredients = listOf(
                ing("white_fish", "ing_white_fish", "Levrek Fileto", "Sea Bass Fillet", 180.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("lettuce", "ing_lettuce", "Taze Roka", "Fresh Arugula", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("cherry_tomato", "ing_tomato", "Kiraz Domates", "Cherry Tomatoes", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("oregano", "ing_spice", "Kekik", "Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Levrek filetoları zeytinyağı, limon suyu ve kekikle harmanlayın.",
                "190°C airfryer'da 10-11 dakika dışı hafif çıtır kalacak şekilde pişirin.",
                "Roka ve kiraz domates salatası eşliğinde servis edin."
            ),
            stepsEn = listOf(
                "Coat sea bass fillets with olive oil, lemon juice, and dried oregano.",
                "Air-fry at 190°C for 10–11 minutes until flaky and lightly crisp.",
                "Serve alongside fresh arugula and cherry tomatoes."
            )
        ),
        MealRecipe(
            id = "main_fit_ali_nazik",
            titleTr = "Patlıcan Söğürmeli Fit Ali Nazik",
            titleEn = "Fit Roasted Eggplant Ali Nazik with Lean Beef",
            subtitleTr = "Köz patlıcanlı yoğurt yatağında yağsız dana kavurma",
            subtitleEn = "Smoky roasted eggplant yogurt bed topped with lean spiced beef",
            imagePath = "recipes/main_fit_ali_nazik.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "red_meat",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = listOf(KitchenAppliance.OVEN, KitchenAppliance.STOVETOP),
            allergenKeys = listOf("red_meat", "dairy"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 22,
            caloriesPerServing = 415,
            proteinG = 35.0,
            carbsG = 19.0,
            fatG = 22.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("eggplant", "ing_eggplant", "Patlıcan", "Eggplant", 220.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("ground_beef", "ing_beef", "Yağsız Dana Kıyma", "Lean Ground Beef", 130.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 140.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Patlıcanları fırında 20 dakika közleyip kabuklarını soyun ve ince doğrayın.",
                "Köz patlıcanı sarımsaklı süzme yoğurtla karıştırıp tabağa yayın.",
                "Tavada kapya biberle sotelenmiş kıymayı yoğurtlu tabanın üzerine alıp servis edin."
            ),
            stepsEn = listOf(
                "Roast eggplants in the oven for 20 minutes, peel, and finely chop the smoky flesh.",
                "Fold chopped eggplant into garlicky Greek yogurt and spread onto a plate.",
                "Sauté lean beef with diced red bell pepper and spoon hot over the eggplant yogurt."
            )
        ),
        MealRecipe(
            id = "main_turkey_meatball_pasta",
            titleTr = "Hindi Köfteli Domates Soslu Kepekli Makarna",
            titleEn = "Turkey Meatballs & Tomato Sauce Whole-Wheat Pasta",
            subtitleTr = "Antrenman sonrası temiz karbonhidrat ve yüksek protein",
            subtitleEn = "High-protein turkey meatballs tossed in rich marinara pasta",
            imagePath = "recipes/main_turkey_meatball_pasta.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "pasta_grains",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.HOME_COOKING),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten"),
            prepTimeMinutes = 10,
            cookTimeMinutes = 15,
            caloriesPerServing = 490,
            proteinG = 37.0,
            carbsG = 56.0,
            fatG = 12.5,
            fiberG = 7.0,
            ingredients = listOf(
                ing("turkey", "ing_turkey", "Hindi Kıyma", "Ground Turkey", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("pasta", "ing_pasta", "Tam Buğday Makarna", "Whole-Wheat Pasta", 70.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("tomato", "ing_tomato", "Rendelenmiş Domates", "Crushed Tomatoes", 150.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("oregano", "ing_spice", "Fesleğen & Kekik", "Basil & Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Hindi kıymayı baharatlarla yoğurup mini köfteler hazırlayın ve tavada mühürleyin.",
                "Sarımsak ve rendelenmiş domatesi ekleyip sos kıvamına gelene kadar 8 dakika pişirin.",
                "Haşlanmış tam buğday makarnayla harmanlayıp sıcak servis edin."
            ),
            stepsEn = listOf(
                "Form seasoned ground turkey into mini meatballs and sear in a pan.",
                "Add minced garlic and crushed tomatoes; simmer 8 minutes into a rich sauce.",
                "Toss with boiled whole-wheat pasta and serve hot."
            )
        ),
        MealRecipe(
            id = "main_olive_oil_peas_carrot",
            titleTr = "Zeytinyağlı Havuçlu & Patatesli Taze Bezelye",
            titleEn = "Turkish Olive Oil Green Peas with Carrots & Potatoes",
            subtitleTr = "Bitkisel lif ve hafif Akdeniz zeytinyağlısı",
            subtitleEn = "Hearty plant-based Mediterranean stew simmered in olive oil",
            imagePath = "recipes/main_olive_oil_peas_carrot.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("legumes"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 20,
            caloriesPerServing = 340,
            proteinG = 12.5,
            carbsG = 48.0,
            fatG = 10.5,
            fiberG = 11.2,
            ingredients = listOf(
                ing("peas", "ing_peas", "Taze / Dondurulmuş Bezelye", "Green Peas", 160.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("carrot", "ing_carrot", "Havuç", "Carrot", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("potato", "ing_potato", "Patates", "Potato", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Dereotu", "Fresh Dill", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 2.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Doğranmış soğan, küp havuç ve patatesi zeytinyağında 3 dakika kavurun.",
                "Bezelye ve yarım bardak sıcak suyu ekleyip kısık ateşte 18 dakika pişirin.",
                "Üzerine ince kıyılmış dereotu serperek ılık servis edin."
            ),
            stepsEn = listOf(
                "Sauté diced onion, carrot, and potato cubes in olive oil for 3 minutes.",
                "Add green peas and half a cup of hot water; cover and simmer 18 minutes.",
                "Finish with chopped fresh dill."
            )
        ),
        MealRecipe(
            id = "main_shrimp_avocado_quinoa",
            titleTr = "Sarımsaklı Karidesli Avokado Kinoa Kasesi",
            titleEn = "Garlic Shrimp, Avocado & Quinoa Power Bowl",
            subtitleTr = "Hızlı pişen deniz ürünü proteini ve süper tahıl kinoa",
            subtitleEn = "Fast-seared garlic shrimp paired with creamy avocado and quinoa",
            imagePath = "recipes/main_shrimp_avocado_quinoa.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "fish_seafood",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.MEDITERRANEAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("fish", "avocado"),
            prepTimeMinutes = 7,
            cookTimeMinutes = 12,
            caloriesPerServing = 435,
            proteinG = 33.0,
            carbsG = 38.0,
            fatG = 17.0,
            fiberG = 7.6,
            ingredients = listOf(
                ing("shrimp", "ing_shrimp", "Temizlenmiş Karides", "Peeled Shrimp", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("quinoa", "ing_quinoa", "Kinoa", "Quinoa", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("garlic", "ing_garlic", "Sarımsak", "Garlic", 1.0, MeasurementUnit.CLOVE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kinoayı 12 dakika haşlayıp süzün ve kaseye alın.",
                "Karidesleri sarımsak ve zeytinyağında yüksek ateşte 3-4 dakika soteleyin.",
                "Dilimlenmiş avokado ve taze limon suyu ekleyerek tamamlayın."
            ),
            stepsEn = listOf(
                "Simmer quinoa for 12 minutes, drain, and transfer to a bowl.",
                "Sear shrimp with minced garlic in olive oil for 3–4 minutes.",
                "Top with sliced avocado and fresh lemon juice."
            )
        ),
        MealRecipe(
            id = "main_baked_lentil_patties_yogurt",
            titleTr = "Fırında Çıtır Kırmızı Mercimek Köftesi & Yoğurt",
            titleEn = "Baked Crispy Red Lentil Patties & Yogurt Dip",
            subtitleTr = "Et içermeyen yüksek bitkisel proteinli fırın köftesi",
            subtitleEn = "Meatless high-protein oven-baked red lentil patties",
            imagePath = "recipes/main_baked_lentil_patties_yogurt.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.OVEN),
            allergenKeys = listOf("legumes", "dairy"),
            prepTimeMinutes = 12,
            cookTimeMinutes = 18,
            caloriesPerServing = 395,
            proteinG = 23.0,
            carbsG = 52.0,
            fatG = 10.5,
            fiberG = 12.5,
            ingredients = listOf(
                ing("lentil", "ing_lentil", "Kırmızı Mercimek", "Red Lentils", 85.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Fresh Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 100.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("cumin", "ing_spice", "Kimyon & Pul Biber", "Cumin & Chili Flakes", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yumuşayana kadar haşlanıp suyu süzülmüş mercimeği rendelenmiş soğan, maydanoz ve kimyonla yoğurun.",
                "Köfte şekli verip yağlı kağıda dizin ve 200°C fırında 18 dakika kızartın.",
                "Yanında süzme yoğurt ile servis edin."
            ),
            stepsEn = listOf(
                "Knead boiled drained red lentils with grated onion, parsley, and cumin.",
                "Shape into patties on parchment paper and bake at 200°C for 18 minutes.",
                "Serve warm with cool Greek yogurt dip."
            )
        ),
        MealRecipe(
            id = "main_chicken_fajita_wrap",
            titleTr = "Tavuk Fajita Tam Buğday Dürüm",
            titleEn = "Sizzling Chicken Fajita Whole-Wheat Wrap",
            subtitleTr = "Renkli biberler ve baharatlı tavukla 12 dakikada dolu dürüm",
            subtitleEn = "Spiced chicken strips & bell peppers wrapped in 12 minutes",
            imagePath = "recipes/main_chicken_fajita_wrap.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("chicken", "gluten"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 8,
            caloriesPerServing = 425,
            proteinG = 38.0,
            carbsG = 39.0,
            fatG = 13.0,
            fiberG = 6.0,
            ingredients = listOf(
                ing("chicken_breast", "ing_chicken", "Tavuk Göğsü", "Chicken Breast", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole-Wheat Tortilla", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("red_pepper", "ing_red_pepper", "Kapya Biber", "Red Bell Pepper", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("cumin", "ing_spice", "Fajita Baharatı / Kimyon", "Fajita Spice / Cumin", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Jülyen doğranmış tavuk, kapya biber ve soğanı baharatlarla yüksek ateşte 7 dakika soteleyin.",
                "Sıcak harcı tam buğday lavaşa sarıp ikiye bölerek servis edin."
            ),
            stepsEn = listOf(
                "Stir-fry sliced chicken, red bell pepper, and onion with fajita spices over high heat for 7 minutes.",
                "Wrap tightly in a warm whole-wheat tortilla and serve."
            )
        ),
        MealRecipe(
            id = "main_mushroom_spinach_tofu",
            titleTr = "Mantarlı & Ispanaklı Sote Tofu Kasesi",
            titleEn = "Garlic Mushroom & Spinach Tofu Rice Bowl",
            subtitleTr = "Bitkisel proteinli, süt ve et içermeyen hafif akşam kasesi",
            subtitleEn = "Plant-based protein bowl with seared tofu, mushrooms, and greens",
            imagePath = "recipes/main_mushroom_spinach_tofu.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "olive_oil_veggies",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("soy", "mushroom"),
            prepTimeMinutes = 6,
            cookTimeMinutes = 12,
            caloriesPerServing = 385,
            proteinG = 23.5,
            carbsG = 37.0,
            fatG = 16.0,
            fiberG = 5.5,
            ingredients = listOf(
                ing("tofu", "ing_tofu", "Sert Tofu", "Firm Tofu", 150.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("mushroom", "ing_mushroom", "Kültür Mantarı", "Mushrooms", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("spinach", "ing_spinach", "Taze Ispanak", "Fresh Spinach", 70.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("rice", "ing_rice", "Basmati Pirinç", "Basmati Rice", 45.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("sauce", "ing_sauce", "Az Tuzlu Soya Sosu", "Low-Sodium Soy Sauce", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Küp tofuları yapışmaz tavada hafifçe kızartın, dilimlenmiş mantarları ekleyip 4 dakika soteleyin.",
                "Ispanak ve soya sosunu ekleyip 1 dakika çevirdikten sonra haşlanmış pirinçle servis edin."
            ),
            stepsEn = listOf(
                "Pan-sear cubed tofu until golden, then add sliced mushrooms for 4 minutes.",
                "Toss in spinach and soy sauce until wilted and serve over steamed rice."
            )
        ),
        MealRecipe(
            id = "main_pressure_white_beans_bulgur",
            titleTr = "Düdüklüde Fit Kuru Fasulye & Bulgur",
            titleEn = "Pressure-Cooked White Beans & Bulgur Pilaf",
            subtitleTr = "Yüksek lifli, ekonomik ve besleyici geleneksel ikili",
            subtitleEn = "Hearty plant-protein pressure-cooked white beans with bulgur",
            imagePath = "recipes/main_pressure_white_beans_bulgur.webp",
            allowedSlots = listOf(MealSlotType.LUNCH, MealSlotType.DINNER),
            swipeCategoryId = "legumes_soups",
            styleTags = listOf(WeeklyStyleTag.HOME_COOKING, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.PRESSURE_COOKER),
            allergenKeys = listOf("legumes", "gluten"),
            prepTimeMinutes = 8,
            cookTimeMinutes = 22,
            caloriesPerServing = 445,
            proteinG = 21.0,
            carbsG = 72.0,
            fatG = 8.0,
            fiberG = 16.5,
            ingredients = listOf(
                ing("white_beans", "ing_beans", "Kuru Fasulye (Haşlanmış/Islatılmış)", "White Beans", 160.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("bulgur", "ing_bulgur", "Pilavlık Bulgur", "Coarse Bulgur", 45.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("onion", "ing_onion", "Kuru Soğan", "Onion", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("tomato_paste", "ing_tomato_paste", "Domates Salçası", "Tomato Paste", 1.0, MeasurementUnit.TBSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.5, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Düdüklü tencerede soğan ve salçayı zeytinyağında 2 dakika kavurun.",
                "Fasulye ve sıcak suyu ekleyip düdüklüde 18 dakika pişirin; yanında haşlanmış bulgur pilavıyla servis edin."
            ),
            stepsEn = listOf(
                "Sauté diced onion and tomato paste in olive oil inside the pressure cooker.",
                "Add soaked white beans and water, pressure cook 18 minutes, and serve alongside bulgur pilaf."
            )
        )
    )

    // ═════════════════════════════════════════════════════════════
    // EXTRA SNACKS (+12)
    // ═════════════════════════════════════════════════════════════

    private val extraSnacks: List<MealRecipe> = listOf(
        MealRecipe(
            id = "snk_almond_cinnamon_apple",
            titleTr = "Çiğ Badem & Tarçınlı Yeşil Elma Dilimleri",
            titleEn = "Raw Almonds & Cinnamon Green Apple Slices",
            subtitleTr = "Ofiste veya yolda 1 dakikada hazır lifli ara öğün",
            subtitleEn = "1-minute crunchy fiber & healthy-fat snack on the go",
            imagePath = "recipes/snk_almond_cinnamon_apple.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 195,
            proteinG = 5.0,
            carbsG = 24.0,
            fatG = 9.5,
            fiberG = 6.2,
            ingredients = listOf(
                ing("apple", "ing_apple", "Yeşil Elma", "Green Apple", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("almond", "ing_almond", "Çiğ Badem", "Raw Almonds", 18.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Elmayı ince dilimleyip üzerine tarçın serpin.",
                "Yanında çiğ badem ile birlikte tüketin."
            ),
            stepsEn = listOf(
                "Slice the green apple and dust lightly with cinnamon.",
                "Pair with raw almonds."
            )
        ),
        MealRecipe(
            id = "snk_turkey_cucumber_rollups",
            titleTr = "Hindi Füme & Peynirli Salatalık Ruloları",
            titleEn = "Smoked Turkey & Cream Cheese Cucumber Roll-Ups",
            subtitleTr = "Düşük kalorili, yüksek proteinli tuzlu atıştırmalık",
            subtitleEn = "Crisp low-carb high-protein savory roll-ups",
            imagePath = "recipes/snk_turkey_cucumber_rollups.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("chicken", "dairy"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 165,
            proteinG = 19.0,
            carbsG = 5.0,
            fatG = 7.5,
            fiberG = 1.2,
            ingredients = listOf(
                ing("turkey", "ing_turkey", "Hindi Füme", "Smoked Turkey Slices", 80.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("cheese", "ing_cheese", "Labne / Krem Peynir", "Light Cream Cheese", 30.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("cucumber", "ing_cucumber", "Salatalık", "Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Hindi füme dilimlerinin üzerine ince bir kat labne sürün.",
                "Uzun dilimlenmiş salatalık şeritlerini ortaya koyup rulo yapın."
            ),
            stepsEn = listOf(
                "Spread a thin layer of light cream cheese over smoked turkey slices.",
                "Place cucumber strips inside and roll up tightly."
            )
        ),
        MealRecipe(
            id = "snk_pb_oat_energy_bites",
            titleTr = "Fıstık Ezmeli & Yulaflı Enerji Topları",
            titleEn = "No-Bake Peanut Butter Oat Energy Bites",
            subtitleTr = "Antrenman öncesi pişirmesiz doğal enerji desteği",
            subtitleEn = "Chewy no-bake pre-workout peanut butter oat bites",
            imagePath = "recipes/snk_pb_oat_energy_bites.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("nuts", "gluten"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 0,
            caloriesPerServing = 240,
            proteinG = 8.5,
            carbsG = 27.0,
            fatG = 11.5,
            fiberG = 4.5,
            ingredients = listOf(
                ing("oats", "ing_oats", "İnce Yulaf Ezmesi", "Rolled Oats", 30.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("peanut_butter", "ing_peanut_butter", "Fıstık Ezmesi", "Peanut Butter", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS),
                ing("honey", "ing_honey", "Bal", "Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Yulaf, fıstık ezmesi, bal ve chia tohumunu kasede yoğurun.",
                "Ceviz büyüklüğünde 3 top yuvarlayıp hemen veya soğutarak tüketin."
            ),
            stepsEn = listOf(
                "Mix oats, peanut butter, honey, and chia seeds until a dough forms.",
                "Roll into 3 bite-sized balls and enjoy."
            )
        ),
        MealRecipe(
            id = "snk_tuna_cucumber_canapes",
            titleTr = "Ton Balıklı & Limonlu Salatalık Kanepeleri",
            titleEn = "Lemon Tuna & Yogurt Cucumber Bites",
            subtitleTr = "Ekmeksiz çıtır tabanlı yüksek proteinli ara öğün",
            subtitleEn = "Crisp cucumber rounds topped with zesty tuna salad",
            imagePath = "recipes/snk_tuna_cucumber_canapes.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "salads_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.LIGHT_FIT),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("fish"),
            prepTimeMinutes = 4,
            cookTimeMinutes = 0,
            caloriesPerServing = 155,
            proteinG = 21.0,
            carbsG = 4.5,
            fatG = 5.5,
            fiberG = 1.5,
            ingredients = listOf(
                ing("tuna", "ing_tuna", "Süzülmüş Ton Balığı", "Drained Tuna", 80.0, MeasurementUnit.G, GroceryAisle.PROTEIN),
                ing("cucumber", "ing_cucumber", "Büyük Salatalık", "Thick Cucumber", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Dereotu", "Fresh Dill", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Salatalığı kalın halkalar halinde dilimleyin.",
                "Ton balığını limon suyu ve ince kıyılmış dereotu ile karıştırıp halkaların üzerine paylaştırın."
            ),
            stepsEn = listOf(
                "Slice cucumber into thick rounds.",
                "Toss tuna with lemon juice and chopped dill, then spoon onto cucumber slices."
            )
        ),
        MealRecipe(
            id = "snk_strawberry_kefir_chia",
            titleTr = "Çilekli & Chia Tohumlu Kefir Bardağı",
            titleEn = "Strawberry & Chia Probiotic Kefir Glass",
            subtitleTr = "Bağırsak dostu ferahlatıcı probiyotik ve omega-3 ikilisi",
            subtitleEn = "Refreshing gut-friendly kefir with fresh strawberries and chia",
            imagePath = "recipes/snk_strawberry_kefir_chia.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 175,
            proteinG = 9.0,
            carbsG = 19.0,
            fatG = 6.5,
            fiberG = 5.2,
            ingredients = listOf(
                ing("kefir", "ing_kefir", "Doğal Kefir", "Plain Kefir", 200.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS),
                ing("strawberry", "ing_strawberry", "Taze Çilek", "Strawberries", 80.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("chia", "ing_chia", "Chia Tohumu", "Chia Seeds", 1.0, MeasurementUnit.TBSP, GroceryAisle.NUTS_SNACKS)
            ),
            stepsTr = listOf(
                "Bardağa kefiri döküp chia tohumuyla karıştırın.",
                "Doğranmış taze çilekleri ekleyip 3 dakika beklettikten sonra tüketin."
            ),
            stepsEn = listOf(
                "Stir chia seeds into a glass of chilled plain kefir.",
                "Top with diced fresh strawberries, let thicken 3 minutes, and enjoy."
            )
        ),
        MealRecipe(
            id = "snk_airfryer_zucchini_chips",
            titleTr = "Airfryer Çıtır Kabak Cipsi & Yoğurt Dip",
            titleEn = "Airfryer Crispy Zucchini Chips & Yogurt Dip",
            subtitleTr = "Cips isteğini bastıran hafif ve çıtır sebze atıştırmalığı",
            subtitleEn = "Guilt-free air-fried zucchini coins with cool yogurt dip",
            imagePath = "recipes/snk_airfryer_zucchini_chips.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "airfryer_crispy",
            styleTags = listOf(WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.AIRFRYER),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 5,
            cookTimeMinutes = 10,
            caloriesPerServing = 165,
            proteinG = 10.5,
            carbsG = 14.0,
            fatG = 7.5,
            fiberG = 3.5,
            ingredients = listOf(
                ing("zucchini", "ing_zucchini", "Kabak", "Zucchini", 1.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 80.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("olive_oil", "ing_olive_oil", "Zeytinyağı", "Olive Oil", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("oregano", "ing_spice", "Kekik & Sarımsak Tozu", "Oregano & Garlic Powder", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Kabağı ince halkalar halinde kesip zeytinyağı ve kekikle harmanlayın.",
                "195°C airfryer'da 10 dakika çıtırlaşana kadar pişirin ve yoğurt diple servis edin."
            ),
            stepsEn = listOf(
                "Thinly slice zucchini into coins and toss with olive oil and oregano.",
                "Air-fry at 195°C for 10 minutes until crisp and serve with Greek yogurt dip."
            )
        ),
        MealRecipe(
            id = "snk_avocado_tomato_toast",
            titleTr = "Avokadolu & Domatesli Çıtır Tost Dilimi",
            titleEn = "Avocado & Tomato Crisp Whole-Wheat Toast",
            subtitleTr = "Tek dilimle doyurucu kalp dostu öğleden sonra atıştırmalığı",
            subtitleEn = "Heart-healthy single-slice avocado tomato toast",
            imagePath = "recipes/snk_avocado_tomato_toast.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.TOASTER),
            allergenKeys = listOf("gluten", "avocado"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 2,
            caloriesPerServing = 210,
            proteinG = 5.5,
            carbsG = 21.0,
            fatG = 12.0,
            fiberG = 6.5,
            ingredients = listOf(
                ing("whole_wheat_bread", "ing_bread", "Tam Buğday Ekmeği", "Whole-Wheat Bread", 1.0, MeasurementUnit.SLICE, GroceryAisle.GRAINS_LEGUMES),
                ing("avocado", "ing_avocado", "Avokado", "Avocado", 0.5, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("cherry_tomato", "ing_tomato", "Kiraz Domates", "Cherry Tomatoes", 60.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("lemon", "ing_lemon", "Limon", "Lemon", 0.25, MeasurementUnit.PIECE, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Tam buğday ekmeğini kızartıp üzerine limonlu ezilmiş avokado sürün.",
                "Dilimlenmiş kiraz domates ve karabiber serperek servis edin."
            ),
            stepsEn = listOf(
                "Toast the whole-wheat slice and spread with lemon-mashed avocado.",
                "Top with halved cherry tomatoes and cracked black pepper."
            )
        ),
        MealRecipe(
            id = "snk_microwave_protein_mug_cake",
            titleTr = "Mikrodalgada 2 Dk Kakaolu Protein Kek",
            titleEn = "2-Min Microwave Cocoa Protein Mug Cake",
            subtitleTr = "Tatlı krizine yüksek proteinli sıcak fincan kek",
            subtitleEn = "Warm single-serve high-protein chocolate mug cake in 2 minutes",
            imagePath = "recipes/snk_microwave_protein_mug_cake.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.MICROWAVE),
            allergenKeys = listOf("egg", "dairy", "gluten"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 2,
            caloriesPerServing = 225,
            proteinG = 21.0,
            carbsG = 18.0,
            fatG = 7.5,
            fiberG = 3.5,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Egg", 1.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("protein_powder", "ing_protein_powder", "Çikolatalı Protein Tozu", "Chocolate Protein Powder", 20.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("oats", "ing_oats", "Yulaf Unu / Ezmesi", "Oat Flour", 15.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("cocoa", "ing_cocoa", "Kakao", "Cocoa Powder", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("milk", "ing_milk", "Süt", "Milk", 30.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS)
            ),
            stepsTr = listOf(
                "Tüm malzemeleri mikrodalgaya uygun büyük bir kupada pürüzsüz olana kadar çırpın.",
                "Mikrodalgada 75-90 saniye pişirip sıcak tüketin."
            ),
            stepsEn = listOf(
                "Whisk all ingredients directly inside a microwave-safe mug until smooth.",
                "Microwave on high for 75–90 seconds until puffed and cooked through."
            )
        ),
        MealRecipe(
            id = "snk_walnut_honey_cottage",
            titleTr = "Cevizli & Ballı Lor Peyniri Kasesi",
            titleEn = "Walnut & Honey Cottage Cheese Cup",
            subtitleTr = "Kazein proteini ve sağlıklı yağlarla geceye kadar tokluk",
            subtitleEn = "Slow-digesting cottage cheese protein with crunchy walnuts",
            imagePath = "recipes/snk_walnut_honey_cottage.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "fit_snacks",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("dairy", "nuts"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 215,
            proteinG = 18.0,
            carbsG = 11.0,
            fatG = 11.5,
            fiberG = 1.5,
            ingredients = listOf(
                ing("cottage_cheese", "ing_cheese", "Lor Peyniri", "Cottage Cheese", 130.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("walnut", "ing_walnut", "Ceviz İçi", "Walnuts", 15.0, MeasurementUnit.G, GroceryAisle.NUTS_SNACKS),
                ing("honey", "ing_honey", "Bal", "Honey", 1.0, MeasurementUnit.TSP, GroceryAisle.PANTRY_SPICES, staple = true),
                ing("cinnamon", "ing_spice", "Tarçın", "Cinnamon", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Lor peynirini kaseye alıp üzerine ceviz içi serpin.",
                "1 tatlı kaşığı bal ve tarçın gezdirerek tüketin."
            ),
            stepsEn = listOf(
                "Spoon cottage cheese into a small bowl and top with chopped walnuts.",
                "Drizzle with honey and a pinch of cinnamon."
            )
        ),
        MealRecipe(
            id = "snk_hummus_olive_mini_wraps",
            titleTr = "Humuslu & Zeytinli Mini Lavaş Dilimleri",
            titleEn = "Hummus & Olive Pinwheel Wrap Bites",
            subtitleTr = "Süt ürünü ve kuruyemiş içermeyen Akdeniz atıştırmalığı",
            subtitleEn = "Dairy-free and nut-free Mediterranean hummus wrap pinwheels",
            imagePath = "recipes/snk_hummus_olive_mini_wraps.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "wraps_toasts",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.MEDITERRANEAN, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = emptyList(),
            allergenKeys = listOf("legumes", "gluten"),
            prepTimeMinutes = 3,
            cookTimeMinutes = 0,
            caloriesPerServing = 215,
            proteinG = 7.5,
            carbsG = 28.0,
            fatG = 8.0,
            fiberG = 5.2,
            ingredients = listOf(
                ing("whole_wheat_wrap", "ing_wrap", "Tam Buğday Lavaş", "Whole-Wheat Wrap", 1.0, MeasurementUnit.PIECE, GroceryAisle.GRAINS_LEGUMES),
                ing("chickpea", "ing_chickpea", "Humus", "Hummus", 50.0, MeasurementUnit.G, GroceryAisle.GRAINS_LEGUMES),
                ing("olive", "ing_olive", "Dilimlenmiş Zeytin", "Sliced Olives", 6.0, MeasurementUnit.PIECE, GroceryAisle.PRODUCE),
                ing("parsley", "ing_parsley", "Maydanoz", "Parsley", 1.0, MeasurementUnit.BUNCH, GroceryAisle.PRODUCE)
            ),
            stepsTr = listOf(
                "Lavaşın üzerine humusu ince bir tabaka halinde yayın.",
                "Zeytin dilimleri ve maydanoz ekleyip rulo sarın, dilimleyerek servis edin."
            ),
            stepsEn = listOf(
                "Spread hummus evenly over the whole-wheat wrap.",
                "Scatter sliced olives and parsley, roll tightly, and slice into pinwheels."
            )
        ),
        MealRecipe(
            id = "snk_berry_yogurt_smoothie",
            titleTr = "Orman Meyveli & Yoğurtlu Hızlı Smoothie",
            titleEn = "Berry & Greek Yogurt Refresh Smoothie",
            subtitleTr = "Blender'da 1 dakikada serinletici antioksidan ara öğün",
            subtitleEn = "1-minute chilled antioxidant berry yogurt smoothie",
            imagePath = "recipes/snk_berry_yogurt_smoothie.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "oats_bowls",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.LIGHT_FIT, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.BLENDER),
            allergenKeys = listOf("dairy"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 0,
            caloriesPerServing = 175,
            proteinG = 14.5,
            carbsG = 21.0,
            fatG = 3.5,
            fiberG = 3.8,
            ingredients = listOf(
                ing("greek_yogurt", "ing_yogurt", "Süzme Yoğurt", "Greek Yogurt", 130.0, MeasurementUnit.G, GroceryAisle.DAIRY_EGGS),
                ing("berry", "ing_berry", "Orman Meyvesi", "Mixed Berries", 90.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("milk", "ing_milk", "Soğuk Süt veya Su", "Cold Milk", 80.0, MeasurementUnit.ML, GroceryAisle.DAIRY_EGGS)
            ),
            stepsTr = listOf(
                "Süzme yoğurt, orman meyveleri ve sütü blender'da 25 saniye çekin.",
                "Bardağa döküp soğuk olarak hemen için."
            ),
            stepsEn = listOf(
                "Blend Greek yogurt, mixed berries, and cold milk for 25 seconds.",
                "Pour into a glass and enjoy chilled."
            )
        ),
        MealRecipe(
            id = "snk_spiced_eggs_cherry_tomato",
            titleTr = "Baharatlı Haşlanmış Yumurta & Kiraz Domates",
            titleEn = "Spiced Boiled Eggs & Cherry Tomatoes",
            subtitleTr = "Süt, gluten ve kuruyemiş içermeyen saf protein ara öğünü",
            subtitleEn = "Pure protein snack free of dairy, gluten, and nuts",
            imagePath = "recipes/snk_spiced_eggs_cherry_tomato.webp",
            allowedSlots = listOf(MealSlotType.SNACK),
            swipeCategoryId = "eggs_breakfast",
            styleTags = listOf(WeeklyStyleTag.QUICK, WeeklyStyleTag.HIGH_PROTEIN, WeeklyStyleTag.BUDGET, WeeklyStyleTag.VEGETARIAN),
            requiredAppliances = listOf(KitchenAppliance.STOVETOP),
            allergenKeys = listOf("egg"),
            prepTimeMinutes = 2,
            cookTimeMinutes = 7,
            caloriesPerServing = 170,
            proteinG = 13.5,
            carbsG = 5.0,
            fatG = 10.5,
            fiberG = 1.6,
            ingredients = listOf(
                ing("egg", "ing_egg", "Yumurta", "Eggs", 2.0, MeasurementUnit.PIECE, GroceryAisle.DAIRY_EGGS),
                ing("cherry_tomato", "ing_tomato", "Kiraz Domates", "Cherry Tomatoes", 100.0, MeasurementUnit.G, GroceryAisle.PRODUCE),
                ing("paprika", "ing_spice", "Pul Biber & Kekik", "Paprika & Oregano", 1.0, MeasurementUnit.PINCH, GroceryAisle.PANTRY_SPICES, staple = true)
            ),
            stepsTr = listOf(
                "Yumurtaları 7 dakika kayısı/tam kıvamda haşlayıp soyun ve ikiye bölün.",
                "Üzerine pul biber ve kekik serpip kiraz domateslerle birlikte tüketin."
            ),
            stepsEn = listOf(
                "Boil eggs for 7 minutes, peel, and slice in half.",
                "Dust with paprika and oregano and pair with fresh cherry tomatoes."
            )
        )
    )
}
