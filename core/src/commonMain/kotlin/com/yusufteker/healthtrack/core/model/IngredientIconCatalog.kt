package com.yusufteker.healthtrack.core.model

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn

/**
 * Canonical visual metadata for an ingredient icon.
 * Maps variants (e.g. diced tomato, canned tomato, cherry tomato) to a single compact visual asset.
 */
data class IngredientVisualMeta(
    val iconKey: String,
    val labelTr: String,
    val labelEn: String,
    val emoji: String,
    val accentHex: Long,
    val aisle: GroceryAisle,
    val r2RelativePath: String = "ingredients/$iconKey.webp"
) {
    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

object IngredientIconCatalog {

    val items: Map<String, IngredientVisualMeta> = listOf(
        // ── Produce (Vegetables & Fruits) ──
        IngredientVisualMeta("ing_tomato", "Domates", "Tomato", "🍅", 0xFFEF4444, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pepper", "Biber", "Bell Pepper", "🫑", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_red_pepper", "Kapya Biber", "Red Pepper", "🌶️", 0xFFDC2626, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cucumber", "Salatalık", "Cucumber", "🥒", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_onion", "Soğan", "Onion", "🧅", 0xFFD97706, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_garlic", "Sarımsak", "Garlic", "🧄", 0xFFE5E7EB, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_spinach", "Ispanak", "Spinach", "🥬", 0xFF15803D, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_lettuce", "Yeşillik / Marul", "Greens / Lettuce", "🥗", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_arugula", "Roka / Semizotu", "Arugula", "🥬", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_parsley", "Maydanoz / Dereotu", "Parsley / Herbs", "🌿", 0xFF10B981, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_broccoli", "Brokoli", "Broccoli", "🥦", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cauliflower", "Karnabahar", "Cauliflower", "🥦", 0xFFF3F4F6, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_zucchini", "Kabak", "Zucchini", "🥒", 0xFF65A30D, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pumpkin", "Balkabağı", "Pumpkin", "🎃", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_eggplant", "Patlıcan", "Eggplant", "🍆", 0xFF7E22CE, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_carrot", "Havuç", "Carrot", "🥕", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_potato", "Patates", "Potato", "🥔", 0xFFB45309, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_sweet_potato", "Tatlı Patates", "Sweet Potato", "🍠", 0xFFEA580C, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_mashed_potato", "Patates Püresi", "Mashed Potatoes", "🥔", 0xFFFDE047, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_mushroom", "Mantar", "Mushroom", "🍄", 0xFFA16207, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_green_bean", "Taze Fasulye", "Green Beans", "🫛", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_okra", "Bamya", "Okra", "🫛", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_peas", "Bezelye", "Peas", "🫛", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_corn", "Mısır", "Corn", "🌽", 0xFFEAB308, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_avocado", "Avokado", "Avocado", "🥑", 0xFF4D7C0F, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cabbage", "Lahana", "Cabbage", "🥬", 0xFF84CC16, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_red_cabbage", "Mor Lahana", "Red Cabbage", "🥬", 0xFF9333EA, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_radish", "Turp / Pancar", "Radish / Beetroot", "🥗", 0xFFEF4444, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_leek", "Pırasa / Taze Soğan", "Leek / Scallion", "🧅", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_artichoke", "Enginar", "Artichoke", "🥬", 0xFF4D7C0F, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_olive", "Zeytin", "Olives", "🫒", 0xFF4D7C0F, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_lemon", "Limon", "Lemon", "🍋", 0xFFFACC15, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_banana", "Muz", "Banana", "🍌", 0xFFEAB308, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_apple", "Elma", "Apple", "🍏", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pear", "Armut", "Pear", "🍐", 0xFF84CC16, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_peach", "Şeftali / Kayısı", "Peach / Apricot", "🍑", 0xFFFB923C, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_berry", "Orman Meyvesi", "Berries", "🫐", 0xFF6366F1, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_strawberry", "Çilek", "Strawberry", "🍓", 0xFFF43F5E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cherry", "Kiraz / Vişne", "Cherries", "🍒", 0xFFDC2626, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_orange", "Portakal", "Orange", "🍊", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_watermelon", "Karpuz", "Watermelon", "🍉", 0xFFEF4444, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_melon", "Kavun", "Melon", "🍈", 0xFFFACC15, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_grape", "Üzüm", "Grapes", "🍇", 0xFF8B5CF6, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pomegranate", "Nar", "Pomegranate", "🍎", 0xFFDC2626, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_kiwi", "Kivi", "Kiwi", "🥝", 0xFF65A30D, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pineapple", "Ananas", "Pineapple", "🍍", 0xFFEAB308, GroceryAisle.PRODUCE),

        // ── Meat, Poultry & Seafood ──
        IngredientVisualMeta("ing_chicken", "Tavuk Göğsü / But", "Chicken", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_grilled_chicken", "Izgara Tavuk", "Grilled Chicken", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_turkey", "Hindi Eti", "Turkey", "🍗", 0xFFD97706, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_beef", "Dana Kıyma / Et", "Beef", "🥩", 0xFFDC2626, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_steak", "Izgara Et / Biftek", "Grilled Steak", "🥩", 0xFFDC2626, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_kebab", "Döner / Kebap", "Doner Kebab", "🥙", 0xFFB45309, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_sausage", "Sucuk / Sosis", "Sucuk / Sausage", "🌭", 0xFFDC2626, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_salmon", "Somon", "Salmon", "🐟", 0xFFFB7185, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_tuna", "Ton Balığı", "Tuna", "🐟", 0xFF0EA5E9, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_white_fish", "Levrek / Çipura", "White Fish", "🐠", 0xFF38BDF8, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_shrimp", "Karides", "Shrimp", "🦐", 0xFFF97316, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_sushi", "Sushi", "Sushi", "🍣", 0xFFFB7185, GroceryAisle.PROTEIN),

        // ── Dairy & Eggs ──
        IngredientVisualMeta("ing_egg", "Yumurta", "Egg", "🥚", 0xFFFBBF24, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_omelet", "Omlet / Menemen", "Omelet", "🍳", 0xFFFBBF24, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_yogurt", "Yoğurt / Süzme", "Yogurt", "🥣", 0xFF38BDF8, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_cacik", "Cacık", "Cacik / Tzatziki", "🥒", 0xFF10B981, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_tarator", "Havuç Tarator / Meze", "Carrot Yogurt Dip", "🥕", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_ayran", "Ayran", "Ayran", "🥛", 0xFF93C5FD, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_milk", "Süt / Badem Sütü", "Milk", "🥛", 0xFF60A5FA, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_cheese", "Kaşar / Cheddar", "Cheese", "🧀", 0xFFFACC15, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_feta", "Beyaz Peynir / Lor", "Feta Cheese", "🧀", 0xFFE2E8F0, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_butter", "Tereyağı", "Butter", "🧈", 0xFFFDE047, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_kefir", "Kefir", "Kefir", "🥛", 0xFF93C5FD, GroceryAisle.DAIRY_EGGS),

        // ── Grains, Breads, Legumes & Dishes ──
        IngredientVisualMeta("ing_rice", "Pirinç / Pilav", "Rice Pilaf", "🍚", 0xFFE2E8F0, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_bulgur", "Bulgur", "Bulgur", "🌾", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_couscous", "Kuskus / Şehriye", "Couscous / Orzo", "🌾", 0xFFEAB308, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_quinoa", "Kinoa", "Quinoa", "🌾", 0xFFCA8A04, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_oats", "Yulaf Ezmesi", "Rolled Oats", "🌾", 0xFFB45309, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_granola", "Granola / Müsli", "Granola / Muesli", "🥣", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_pasta", "Makarna", "Pasta", "🍝", 0xFFF59E0B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_noodle", "Noodle / Erişte", "Noodles", "🍜", 0xFFF59E0B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_manti", "Mantı", "Turkish Manti", "🥟", 0xFFF59E0B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", "🍞", 0xFFB45309, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_simit", "Simit", "Turkish Simit", "🥯", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_borek", "Börek / Poğaça", "Borek Pastry", "🥐", 0xFFF59E0B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_pide", "Pide / Lahmacun", "Turkish Pide", "🫓", 0xFFEA580C, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", "🫓", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_sandwich", "Tost / Sandviç", "Toast / Sandwich", "🥪", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_pizza", "Pizza", "Pizza", "🍕", 0xFFEF4444, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_burger", "Hamburger", "Burger", "🍔", 0xFFF59E0B, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_flour", "Un / Yulaf Unu", "Flour", "🌾", 0xFFF3F4F6, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_lentil", "Mercimek", "Lentils", "🫘", 0xFFEA580C, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_chickpea", "Nohut", "Chickpeas", "🫘", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_hummus", "Humus", "Hummus", "🥣", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_beans", "Fasulye / Barbunya", "Beans", "🫘", 0xFF991B1B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_salad", "Salata / Çoban Salata", "Fresh Salad", "🥗", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_sarma", "Yaprak Sarma / Dolma", "Stuffed Grape Leaves", "🫒", 0xFF15803D, GroceryAisle.PRODUCE),

        // ── Pantry, Oils, Sauces & Spices ──
        IngredientVisualMeta("ing_olive_oil", "Zeytinyağı", "Olive Oil", "🫒", 0xFF84CC16, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_tomato_paste", "Domates Salçası", "Tomato Paste", "🍅", 0xFFB91C1C, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_spice", "Baharat", "Spices", "🧂", 0xFFF59E0B, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_sauce", "Sos / Pesto", "Pesto / Sauce", "🥫", 0xFF10B981, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_ketchup", "Ketçap", "Ketchup", "🍅", 0xFFDC2626, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_mayo", "Mayonez / Ranch", "Mayonnaise", "🥣", 0xFFF3F4F6, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_mustard", "Hardal", "Mustard", "🟡", 0xFFEAB308, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_soy_sauce", "Soya Sosu / BBQ", "Soy / BBQ Sauce", "🥫", 0xFF78350F, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_honey", "Bal / Pekmez", "Honey", "🍯", 0xFFF59E0B, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_jam", "Reçel / Marmelat", "Jam", "🍓", 0xFFDC2626, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_cocoa", "Kakao / Bitter", "Cocoa / Chocolate", "🍫", 0xFF78350F, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_tahini", "Tahin", "Tahini", "🫙", 0xFFD97706, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_vinegar", "Sirke / Nar Ekşisi", "Vinegar", "🍾", 0xFF9333EA, GroceryAisle.PANTRY_SPICES),

        // ── Nuts, Seeds & Other ──
        IngredientVisualMeta("ing_walnut", "Ceviz", "Walnuts", "🌰", 0xFF92400E, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_almond", "Badem", "Almonds", "🥜", 0xFFB45309, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_hazelnut", "Fındık", "Hazelnuts", "🌰", 0xFFB45309, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_pistachio", "Antep Fıstığı", "Pistachios", "🥜", 0xFF65A30D, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_peanut", "Yer Fıstığı / Kaju", "Peanuts / Cashews", "🥜", 0xFFD97706, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_peanut_butter", "Fıstık Ezmesi", "Peanut Butter", "🥜", 0xFFD97706, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_dates", "Hurma / İncir", "Dates / Figs", "🌴", 0xFF92400E, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_chia", "Chia / Keten Tohumu", "Chia / Flax Seeds", "🌱", 0xFF4B5563, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_tofu", "Tofu", "Tofu", "🧊", 0xFFF3F4F6, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_protein_powder", "Protein Tozu", "Protein Powder", "💪", 0xFF6366F1, GroceryAisle.NUTS_SNACKS),

        // ── Photo Scan & Common Meal Breakdown Visuals (R2 Studio WebP) ──
        IngredientVisualMeta("ing_burger_bun", "Hamburger Ekmeği", "Burger Bun", "🍔", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_patty", "Köfte / Burger Köftesi", "Beef Patty", "🥩", 0xFFB91C1C, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_bacon", "Bacon / Pastırma", "Bacon", "🥓", 0xFFEF4444, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_fries", "Patates Kızartması", "French Fries", "🍟", 0xFFF59E0B, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_pickle", "Turşu", "Pickles", "🥒", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cream", "Krema", "Heavy Cream", "🥛", 0xFF93C5FD, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_coffee", "Kahve", "Coffee", "☕", 0xFF78350F, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_tea", "Çay", "Tea", "🍵", 0xFF10B981, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_soup", "Çorba", "Soup", "🍲", 0xFFF97316, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_dessert", "Tatlı / Pasta", "Dessert / Cake", "🍰", 0xFFEC4899, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_ice_cream", "Dondurma", "Ice Cream", "🍨", 0xFFF472B6, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_drink", "İçecek", "Drink", "🥤", 0xFF0EA5E9, GroceryAisle.PANTRY_SPICES)
    ).associateBy { it.iconKey }

    private val fallbackProduce = IngredientVisualMeta("ing_veg_generic", "Sebze", "Produce", "🥬", 0xFF10B981, GroceryAisle.PRODUCE, r2RelativePath = "")
    private val fallbackProtein = IngredientVisualMeta("ing_protein_generic", "Protein", "Protein", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN, r2RelativePath = "")
    private val fallbackDairy = IngredientVisualMeta("ing_dairy_generic", "Süt Ürünü", "Dairy", "🥛", 0xFF38BDF8, GroceryAisle.DAIRY_EGGS, r2RelativePath = "")
    private val fallbackGrain = IngredientVisualMeta("ing_grain_generic", "Tahıl", "Grain", "🌾", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES, r2RelativePath = "")
    private val fallbackPantry = IngredientVisualMeta("ing_pantry_generic", "Kiler", "Pantry", "🧂", 0xFF94A3B8, GroceryAisle.PANTRY_SPICES, r2RelativePath = "")
    private val fallbackNuts = IngredientVisualMeta("ing_nuts_generic", "Kuruyemiş", "Nuts", "🥜", 0xFFB45309, GroceryAisle.NUTS_SNACKS, r2RelativePath = "")
    private val fallbackMeal = IngredientVisualMeta("ing_meal_generic", "Malzeme", "Ingredient", "🍽️", 0xFF14B8A6, GroceryAisle.PANTRY_SPICES, r2RelativePath = "")

    fun resolve(iconKey: String, aisle: GroceryAisle = GroceryAisle.PANTRY_SPICES): IngredientVisualMeta {
        return items[iconKey] ?: when (aisle) {
            GroceryAisle.PRODUCE -> fallbackProduce
            GroceryAisle.PROTEIN -> fallbackProtein
            GroceryAisle.DAIRY_EGGS -> fallbackDairy
            GroceryAisle.GRAINS_LEGUMES -> fallbackGrain
            GroceryAisle.PANTRY_SPICES -> fallbackPantry
            GroceryAisle.NUTS_SNACKS -> fallbackNuts
        }
    }

    /**
     * Resolves an arbitrary Turkish or English food/ingredient name (from AI photo breakdown or logs)
     * into its closest R2 studio visual or dedicated emoji badge.
     *
     * Turkish adjectival modifiers (e.g. "Zeytinyağlı Taze Fasulye", "Tereyağlı Pilav",
     * "Salçalı Makarna", "Yoğurtlu Havuç") are handled by checking composite dishes,
     * starches, proteins, and primary produce BEFORE standalone oils, pastes, sauces, and dairy.
     */
    fun resolveByName(itemName: String, iconKey: String? = null): IngredientVisualMeta {
        if (!iconKey.isNullOrBlank()) {
            items[iconKey]?.let { return it }
        }
        val normalized = normalizeTurkishSearch(itemName)
        if (normalized.isBlank()) return fallbackMeal

        val tokens = normalized.split(' ', ',', '/', '-', '(', ')').filter { it.isNotBlank() }
        fun hasAny(vararg keywords: String): Boolean = keywords.any { normalized.contains(it) }
        fun hasToken(vararg words: String): Boolean = words.any { w -> tokens.any { it == w } }

        // 1. Specific composite dishes, mezzes, soups, sweets & drinks
        if (hasAny("corba", "soup")) {
            return items["ing_soup"] ?: fallbackPantry
        }
        if (hasAny("cacik", "cacig", "tzatziki", "haydari")) {
            return items["ing_cacik"] ?: fallbackDairy
        }
        if (hasAny("tarator", "yogurtlu havuc", "havuc meze", "havuc dip", "meze")) {
            return items["ing_tarator"] ?: fallbackProduce
        }
        if (hasAny("humus", "hummus")) {
            return items["ing_hummus"] ?: fallbackGrain
        }
        if (hasAny("sarma", "dolma")) {
            return items["ing_sarma"] ?: fallbackProduce
        }
        if (hasAny("manti")) {
            return items["ing_manti"] ?: fallbackGrain
        }
        if (hasAny("borek", "boreg", "pogaca", "gozleme", "acma", "katmer")) {
            return items["ing_borek"] ?: fallbackGrain
        }
        if (hasAny("pide", "lahmacun", "cantik")) {
            return items["ing_pide"] ?: fallbackGrain
        }
        if (hasAny("simit", "simid")) {
            return items["ing_simit"] ?: fallbackGrain
        }
        if (hasAny("sushi", "maki", "nigiri", "sashimi", "california roll")) {
            return items["ing_sushi"] ?: fallbackProtein
        }
        if (hasAny("hamburger ekmeg", "burger ekmeg", "brioche", "burger bun") || hasToken("bun", "buns")) {
            return items["ing_burger_bun"] ?: items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("kofte", "patty", "burger et", "meatball")) {
            return items["ing_patty"] ?: items["ing_beef"] ?: fallbackProtein
        }
        if (hasAny("hamburger", "cheeseburger", "burger")) {
            return items["ing_burger"] ?: fallbackProtein
        }
        if (hasAny("pizza")) {
            return items["ing_pizza"] ?: fallbackGrain
        }
        if (hasAny("tost ekmeg", "sandvic ekmeg")) {
            return items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("tost", "sandvic", "panini", "sandwich", "toast")) {
            return items["ing_sandwich"] ?: items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("omlet", "menemen", "sahanda", "cilbir", "shakshuka", "omelet", "omelette", "frittata", "scrambled egg")) {
            return items["ing_omelet"] ?: items["ing_egg"] ?: fallbackDairy
        }
        if (hasAny("patates kizartma", "kizarmis patates", "parmak patates", "elma dilim patates", "fries", "french fries", "cips", "chips")) {
            return items["ing_fries"] ?: fallbackProduce
        }
        if (hasAny("patates pure", "mashed potato") || hasToken("pure", "puresi")) {
            return items["ing_mashed_potato"] ?: items["ing_potato"] ?: fallbackProduce
        }
        if (hasAny("tatli patates", "sweet potato")) {
            return items["ing_sweet_potato"] ?: fallbackProduce
        }
        if (hasAny("dondurma", "ice cream", "gelato", "sorbe")) {
            return items["ing_ice_cream"] ?: fallbackNuts
        }
        if (hasAny("kek", "kurabiye", "baklava", "tatli", "waffle", "pankek", "pancake", "brownie", "cheesecake", "tiramisu", "sutlac", "kazandibi", "kunefe", "profiterol", "magnolia", "yas pasta", "cikolatali pasta", "meyveli pasta", "cake", "cookie", "dessert")) {
            return items["ing_dessert"] ?: fallbackNuts
        }
        if (hasAny("ayran")) {
            return items["ing_ayran"] ?: fallbackDairy
        }
        if (hasAny("kefir")) {
            return items["ing_kefir"] ?: fallbackDairy
        }
        if (hasAny("kahve", "latte", "espresso", "americano", "cappuccino", "mocha", "coffee")) {
            return items["ing_coffee"] ?: fallbackPantry
        }
        if (hasAny("cay", "tea", "matcha", "ihlamur")) {
            return items["ing_tea"] ?: fallbackPantry
        }
        if (hasAny("kola", "gazoz", "meyve suy", "soda", "icecek", "limonata", "smoothie", "salgam", "komposto", "hosaf", "cola", "juice", "drink", "lemonade")) {
            return items["ing_drink"] ?: fallbackPantry
        }

        // 2. Named mixed salads (before raw single vegetables)
        if (hasAny("coban salata", "mevsim salata", "akdeniz salata", "yesil salata", "sezar salata", "caesar", "greek salad", "garden salad", "mixed salad")) {
            return items["ing_salad"] ?: fallbackProduce
        }

        // 3. Primary starches, grains, pastas & legumes (before oil/butter/tomato-paste/sauce modifiers)
        if (hasAny("noodle", "ramen", "eriste", "udon", "pad thai")) {
            return items["ing_noodle"] ?: fallbackGrain
        }
        if (hasAny("makarna", "spagetti", "penne", "fettuccine", "lazanya", "ravioli", "macaroni", "pasta")) {
            return items["ing_pasta"] ?: fallbackGrain
        }
        if (hasAny("pilav", "pirinc", "risotto", "rice")) {
            return items["ing_rice"] ?: fallbackGrain
        }
        if (hasAny("bulgur", "kisir")) {
            return items["ing_bulgur"] ?: fallbackGrain
        }
        if (hasAny("kuskus", "sehriye", "couscous", "orzo")) {
            return items["ing_couscous"] ?: fallbackGrain
        }
        if (hasAny("kinoa", "quinoa")) {
            return items["ing_quinoa"] ?: fallbackGrain
        }
        if (hasAny("granola", "musli", "muesli", "misir gevreg", "cornflakes", "cereal")) {
            return items["ing_granola"] ?: fallbackGrain
        }
        if (hasAny("yulaf", "oat", "porridge")) {
            return items["ing_oats"] ?: fallbackGrain
        }
        if (hasAny("mercimek", "mercimeg", "lentil")) {
            return items["ing_lentil"] ?: fallbackGrain
        }
        if (hasAny("nohut", "falafel", "chickpea")) {
            return items["ing_chickpea"] ?: fallbackGrain
        }
        if (hasAny("taze fasulye", "green bean")) {
            return items["ing_green_bean"] ?: fallbackProduce
        }
        if (hasAny("fasulye", "barbunya", "borulce", "bakla", "bean")) {
            return items["ing_beans"] ?: fallbackGrain
        }

        // 4. Meat, Poultry, Seafood & Plant Protein
        if (hasAny("sucuk", "sucug", "sosis", "salam", "sausage", "hot dog")) {
            return items["ing_sausage"] ?: fallbackProtein
        }
        if (hasAny("bacon", "pastirma", "jambon", "fume et") || hasToken("ham")) {
            return items["ing_bacon"] ?: fallbackProtein
        }
        if (hasAny("doner", "kebap", "kebab", "iskender", "adana", "urfa", "tantuni", "kokorec", "shawarma", "gyros")) {
            return items["ing_kebab"] ?: fallbackProtein
        }
        if (hasAny("izgara tavuk", "tavuk sis", "tavuk sote", "tavuk kanat", "tavuk nugget", "grilled chicken", "roast chicken", "fried chicken", "nugget", "schnitzel", "snitzel", "kanat")) {
            return items["ing_grilled_chicken"] ?: items["ing_chicken"] ?: fallbackProtein
        }
        if (hasAny("tavuk", "tavug", "pilic", "chicken")) {
            return items["ing_chicken"] ?: fallbackProtein
        }
        if (hasAny("hindi", "turkey")) {
            return items["ing_turkey"] ?: fallbackProtein
        }
        if (hasAny("biftek", "bonfile", "antrikot", "pirzola", "izgara et", "kavurma", "et sote", "steak")) {
            return items["ing_steak"] ?: items["ing_beef"] ?: fallbackProtein
        }
        if (hasAny("dana", "kiyma", "kuzu", "beef", "lamb", "pork") || hasToken("et", "eti", "meat")) {
            return items["ing_beef"] ?: fallbackProtein
        }
        if (hasAny("somon", "salmon")) {
            return items["ing_salmon"] ?: fallbackProtein
        }
        if (hasAny("ton balig", "tuna")) {
            return items["ing_tuna"] ?: fallbackProtein
        }
        if (hasAny("karides", "shrimp", "prawn", "kalamar", "midye")) {
            return items["ing_shrimp"] ?: fallbackProtein
        }
        if (hasAny("balik", "balig", "levrek", "cipura", "hamsi", "uskumru", "alabalik", "palamut", "istavrit", "fish", "cod", "sea bass")) {
            return items["ing_white_fish"] ?: fallbackProtein
        }
        if (hasAny("tofu")) {
            return items["ing_tofu"] ?: fallbackProtein
        }
        if (hasAny("yumurta", "egg")) {
            return items["ing_egg"] ?: fallbackDairy
        }

        // 5. Breads & Wraps
        if (hasAny("ekmek", "ekmegi", "baget", "bagel", "kruvasan", "croissant", "bread", "crouton", "galeta", "kraker")) {
            return items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("lavas", "tortilla", "durum", "yufka", "bazlama", "wrap", "flatbread")) {
            return items["ing_wrap"] ?: fallbackGrain
        }

        // 6. Standalone Dairy Drinks/Yogurt before garlic/almond modifiers ("Sarımsaklı Yoğurt", "Badem Sütü")
        if (hasAny("yogurt", "yogurd", "suzme yogurt")) {
            return items["ing_yogurt"] ?: fallbackDairy
        }
        if (hasAny("sut", "milk")) {
            return items["ing_milk"] ?: fallbackDairy
        }

        // 7. Standalone Tomato Paste, Vinegar, Spices before Tomato/Pepper/Pomegranate
        if (hasAny("salca", "tomato paste")) {
            return items["ing_tomato_paste"] ?: fallbackPantry
        }
        if (hasAny("sirke", "nar eksisi", "vinegar", "balsamic")) {
            return items["ing_vinegar"] ?: fallbackPantry
        }
        if (hasAny("karabiber", "pul biber", "toz biber", "baharat", "kimyon", "kori", "paprika", "tarcin", "zerdecal", "sumak", "spice", "seasoning") || hasToken("tuz", "salt")) {
            return items["ing_spice"] ?: fallbackPantry
        }

        // 8. Vegetables
        if (hasAny("mor lahana", "kirmizi lahana", "red cabbage")) {
            return items["ing_red_cabbage"] ?: fallbackProduce
        }
        if (hasAny("lahana", "coleslaw", "cabbage")) {
            return items["ing_cabbage"] ?: fallbackProduce
        }
        if (hasAny("havuc", "carrot")) {
            return items["ing_carrot"] ?: fallbackProduce
        }
        if (hasAny("balkabag", "bal kabag", "pumpkin", "squash", "butternut")) {
            return items["ing_pumpkin"] ?: fallbackProduce
        }
        if (hasAny("kabak", "kabag", "mucver", "zucchini", "courgette")) {
            return items["ing_zucchini"] ?: fallbackProduce
        }
        if (hasAny("patlican", "karniyarik", "imambayildi", "eggplant", "aubergine")) {
            return items["ing_eggplant"] ?: fallbackProduce
        }
        if (hasAny("enginar", "kuskonmaz", "artichoke", "asparagus")) {
            return items["ing_artichoke"] ?: fallbackProduce
        }
        if (hasAny("bamya", "okra")) {
            return items["ing_okra"] ?: fallbackProduce
        }
        if (hasAny("turp", "pancar", "radish", "beet", "beetroot")) {
            return items["ing_radish"] ?: fallbackProduce
        }
        if (hasAny("pirasa", "taze sogan", "yesil sogan", "kereviz", "leek", "scallion", "spring onion", "celery")) {
            return items["ing_leek"] ?: fallbackProduce
        }
        if (hasAny("roka", "semizotu", "arugula", "rocket")) {
            return items["ing_arugula"] ?: fallbackProduce
        }
        if (hasAny("tursu", "kornison", "pickle", "gherkin")) {
            return items["ing_pickle"] ?: items["ing_cucumber"] ?: fallbackProduce
        }
        if (hasAny("salatalik", "salatalig", "hiyar", "cucumber")) {
            return items["ing_cucumber"] ?: fallbackProduce
        }
        if (hasAny("domates", "ceri", "tomato")) {
            return items["ing_tomato"] ?: fallbackProduce
        }
        if (hasAny("patates", "potato")) {
            return items["ing_potato"] ?: fallbackProduce
        }
        if (hasAny("mantar", "mushroom")) {
            return items["ing_mushroom"] ?: fallbackProduce
        }
        if (hasAny("kapya", "kirmizi biber", "aci biber", "jalapeno", "chili", "red pepper")) {
            return items["ing_red_pepper"] ?: fallbackProduce
        }
        if (hasAny("biber", "pepper")) {
            return items["ing_pepper"] ?: fallbackProduce
        }
        if (hasAny("avokado", "guacamole", "avocado")) {
            return items["ing_avocado"] ?: fallbackProduce
        }
        if (hasAny("ispanak", "ispanag", "pazi", "spinach")) {
            return items["ing_spinach"] ?: fallbackProduce
        }
        if (hasAny("brokoli", "broccoli")) {
            return items["ing_broccoli"] ?: fallbackProduce
        }
        if (hasAny("karnabahar", "cauliflower")) {
            return items["ing_cauliflower"] ?: fallbackProduce
        }
        if (hasAny("bezelye", "peas", "pea")) {
            return items["ing_peas"] ?: fallbackProduce
        }
        if (hasAny("misir", "corn")) {
            return items["ing_corn"] ?: fallbackProduce
        }
        if (hasAny("sogan", "onion", "arpacik")) {
            return items["ing_onion"] ?: fallbackProduce
        }
        if (hasAny("sarimsak", "garlic")) {
            return items["ing_garlic"] ?: fallbackProduce
        }
        if (hasAny("salata", "salad")) {
            return items["ing_salad"] ?: fallbackProduce
        }
        if (hasAny("marul", "yesillik", "kivircik", "gobek", "lettuce", "greens")) {
            return items["ing_lettuce"] ?: fallbackProduce
        }
        if (hasAny("maydanoz", "dereotu", "feslegen", "nane", "kekik", "kisnis", "biberiye", "parsley", "basil", "mint", "dill", "herb")) {
            return items["ing_parsley"] ?: fallbackProduce
        }

        // 9. Fruits
        if (hasAny("karpuz", "watermelon")) {
            return items["ing_watermelon"] ?: fallbackProduce
        }
        if (hasAny("kavun", "melon", "cantaloupe", "honeydew")) {
            return items["ing_melon"] ?: fallbackProduce
        }
        if (hasAny("uzum", "grape", "raisin")) {
            return items["ing_grape"] ?: fallbackProduce
        }
        if (hasToken("nar", "nari") || hasAny("nar tane", "narli", "pomegranate")) {
            return items["ing_pomegranate"] ?: fallbackProduce
        }
        if (hasAny("armut", "armud", "pear")) {
            return items["ing_pear"] ?: fallbackProduce
        }
        if (hasAny("seftali", "kayisi", "nektarin", "erik", "peach", "apricot", "nectarine", "plum")) {
            return items["ing_peach"] ?: fallbackProduce
        }
        if (hasAny("kiraz", "visne", "cherry", "cherries")) {
            return items["ing_cherry"] ?: fallbackProduce
        }
        if (hasAny("kivi", "kiwi")) {
            return items["ing_kiwi"] ?: fallbackProduce
        }
        if (hasAny("ananas", "pineapple")) {
            return items["ing_pineapple"] ?: fallbackProduce
        }
        if (hasAny("hurma", "incir", "kuru meyve", "dates", "fig", "figs") || hasToken("date")) {
            return items["ing_dates"] ?: fallbackNuts
        }
        if (hasAny("cilek", "cileg", "strawberry")) {
            return items["ing_strawberry"] ?: fallbackProduce
        }
        if (hasAny("yaban mersin", "bogurtlen", "ahududu", "orman meyve", "dut", "berry", "blueberry", "raspberry", "blackberry")) {
            return items["ing_berry"] ?: fallbackProduce
        }
        if (hasAny("limon", "lemon", "lime")) {
            return items["ing_lemon"] ?: fallbackProduce
        }
        if (hasAny("muz", "banana")) {
            return items["ing_banana"] ?: fallbackProduce
        }
        if (hasAny("elma", "apple")) {
            return items["ing_apple"] ?: fallbackProduce
        }
        if (hasAny("portakal", "mandalina", "greyfurt", "orange", "tangerine", "grapefruit")) {
            return items["ing_orange"] ?: fallbackProduce
        }

        // 10. Cheese, Butter, Cream (after dishes & vegetables)
        if (hasAny("beyaz peynir", "lor", "suzme peynir", "labne", "tulum", "cokelek", "feta", "cottage cheese", "ricotta", "cream cheese")) {
            return items["ing_feta"] ?: items["ing_cheese"] ?: fallbackDairy
        }
        if (hasAny("peynir", "cheddar", "kasar", "mozzarella", "parmesan", "hellim", "gouda", "cheese")) {
            return items["ing_cheese"] ?: fallbackDairy
        }
        if (hasAny("tereyag", "margarin", "butter")) {
            return items["ing_butter"] ?: fallbackDairy
        }
        if (hasAny("krema", "kaymak", "cream")) {
            return items["ing_cream"] ?: items["ing_milk"] ?: fallbackDairy
        }
        if (hasAny("suzme")) {
            return items["ing_yogurt"] ?: fallbackDairy
        }

        // 11. Oils, Olives, Sauces, Sweeteners, Nuts & Supplements
        if (hasAny("zeytinyag", "sivi yag", "aycicek", "kanola", "hindistan cevizi yag", "olive oil", "vegetable oil", "yag")) {
            return items["ing_olive_oil"] ?: fallbackPantry
        }
        if (hasAny("zeytin", "olive")) {
            return items["ing_olive"] ?: fallbackProduce
        }
        if (hasAny("ketcap", "ketchup")) {
            return items["ing_ketchup"] ?: fallbackPantry
        }
        if (hasAny("mayonez", "ranch", "aioli", "mayo", "mayonnaise")) {
            return items["ing_mayo"] ?: fallbackPantry
        }
        if (hasAny("hardal", "mustard")) {
            return items["ing_mustard"] ?: fallbackPantry
        }
        if (hasAny("soya", "barbeku", "bbq", "teriyaki", "soy sauce")) {
            return items["ing_soy_sauce"] ?: fallbackPantry
        }
        if (hasAny("sos", "pesto", "sriracha", "sauce", "dressing", "relish")) {
            return items["ing_sauce"] ?: fallbackPantry
        }
        if (hasAny("fistik ezme", "badem ezme", "peanut butter", "almond butter")) {
            return items["ing_peanut_butter"] ?: fallbackNuts
        }
        if (hasAny("antep fistig", "sam fistig", "pistachio")) {
            return items["ing_pistachio"] ?: fallbackNuts
        }
        if (hasAny("findik", "findig", "hazelnut")) {
            return items["ing_hazelnut"] ?: fallbackNuts
        }
        if (hasAny("yer fistig", "kaju", "leblebi", "peanut", "cashew")) {
            return items["ing_peanut"] ?: fallbackNuts
        }
        if (hasAny("ceviz", "walnut")) {
            return items["ing_walnut"] ?: fallbackNuts
        }
        if (hasAny("badem", "fistik", "kuruyemis", "almond", "nut", "nuts")) {
            return items["ing_almond"] ?: fallbackNuts
        }
        if (hasAny("chia", "keten", "susam", "kabak cekirdeg", "ay cekirdeg", "corek otu", "seed", "sesame")) {
            return items["ing_chia"] ?: fallbackNuts
        }
        if (hasAny("protein toz", "whey", "casein", "protein powder")) {
            return items["ing_protein_powder"] ?: fallbackNuts
        }
        if (hasAny("recel", "marmelat", "jam", "marmalade")) {
            return items["ing_jam"] ?: fallbackPantry
        }
        if (hasAny("bal", "pekmez", "akcaagac", "honey", "syrup")) {
            return items["ing_honey"] ?: fallbackPantry
        }
        if (hasAny("tahin", "tahini")) {
            return items["ing_tahini"] ?: fallbackPantry
        }
        if (hasAny("cikolata", "kakao", "bitter", "nutella", "chocolate", "cocoa")) {
            return items["ing_cocoa"] ?: fallbackPantry
        }
        if (hasAny("flour", "unu") || hasToken("un")) {
            return items["ing_flour"] ?: fallbackGrain
        }

        return fallbackMeal
    }

    private fun normalizeTurkishSearch(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw.trim()) {
            val mapped = when (ch) {
                'Ç', 'ç' -> 'c'
                'Ğ', 'ğ' -> 'g'
                'İ', 'I', 'ı' -> 'i'
                'Ö', 'ö' -> 'o'
                'Ş', 'ş' -> 's'
                'Ü', 'ü' -> 'u'
                else -> ch.lowercaseChar()
            }
            sb.append(mapped)
        }
        return sb.toString()
    }
}
