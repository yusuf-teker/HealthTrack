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
        IngredientVisualMeta("ing_parsley", "Maydanoz / Dereotu", "Parsley / Herbs", "🌿", 0xFF10B981, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_broccoli", "Brokoli", "Broccoli", "🥦", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cauliflower", "Karnabahar", "Cauliflower", "🥦", 0xFFF3F4F6, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_zucchini", "Kabak", "Zucchini", "🥒", 0xFF65A30D, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_eggplant", "Patlıcan", "Eggplant", "🍆", 0xFF7E22CE, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_carrot", "Havuç", "Carrot", "🥕", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_potato", "Patates", "Potato", "🥔", 0xFFB45309, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_sweet_potato", "Tatlı Patates", "Sweet Potato", "🍠", 0xFFEA580C, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_mushroom", "Mantar", "Mushroom", "🍄", 0xFFA16207, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_green_bean", "Taze Fasulye", "Green Beans", "🫛", 0xFF16A34A, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_peas", "Bezelye", "Peas", "🫛", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_corn", "Mısır", "Corn", "🌽", 0xFFEAB308, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_avocado", "Avokado", "Avocado", "🥑", 0xFF4D7C0F, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_lemon", "Limon", "Lemon", "🍋", 0xFFFACC15, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_banana", "Muz", "Banana", "🍌", 0xFFEAB308, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_apple", "Elma", "Apple", "🍏", 0xFF22C55E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_berry", "Orman Meyvesi", "Berries", "🫐", 0xFF6366F1, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_strawberry", "Çilek", "Strawberry", "🍓", 0xFFF43F5E, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_orange", "Portakal", "Orange", "🍊", 0xFFF97316, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_olive", "Zeytin", "Olives", "🫒", 0xFF4D7C0F, GroceryAisle.PRODUCE),
        IngredientVisualMeta("ing_cabbage", "Lahana", "Cabbage", "🥬", 0xFF84CC16, GroceryAisle.PRODUCE),

        // ── Meat, Poultry & Seafood ──
        IngredientVisualMeta("ing_chicken", "Tavuk Göğsü / But", "Chicken", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_turkey", "Hindi Eti", "Turkey", "🍗", 0xFFD97706, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_beef", "Dana Kıyma / Et", "Beef", "🥩", 0xFFDC2626, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_salmon", "Somon", "Salmon", "🐟", 0xFFFB7185, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_tuna", "Ton Balığı", "Tuna", "🐟", 0xFF0EA5E9, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_white_fish", "Levrek / Çipura", "White Fish", "🐠", 0xFF38BDF8, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_shrimp", "Karides", "Shrimp", "🦐", 0xFFF97316, GroceryAisle.PROTEIN),

        // ── Dairy & Eggs ──
        IngredientVisualMeta("ing_egg", "Yumurta", "Egg", "🥚", 0xFFFBBF24, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_yogurt", "Yoğurt / Süzme", "Yogurt", "🥣", 0xFF38BDF8, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_milk", "Süt / Badem Sütü", "Milk", "🥛", 0xFF60A5FA, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_cheese", "Peynir / Lor / Kaşar", "Cheese", "🧀", 0xFFFACC15, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_butter", "Tereyağı", "Butter", "🧈", 0xFFFDE047, GroceryAisle.DAIRY_EGGS),
        IngredientVisualMeta("ing_kefir", "Kefir", "Kefir", "🥛", 0xFF93C5FD, GroceryAisle.DAIRY_EGGS),

        // ── Grains, Breads & Legumes ──
        IngredientVisualMeta("ing_rice", "Pirinç", "Rice", "🍚", 0xFFE2E8F0, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_bulgur", "Bulgur", "Bulgur", "🌾", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_quinoa", "Kinoa", "Quinoa", "🌾", 0xFFCA8A04, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_oats", "Yulaf Ezmesi", "Rolled Oats", "🌾", 0xFFB45309, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_pasta", "Makarna", "Pasta", "🍝", 0xFFF59E0B, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_bread", "Tam Buğday Ekmek", "Whole Wheat Bread", "🍞", 0xFFB45309, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_wrap", "Tam Buğday Lavaş", "Whole Wheat Wrap", "🫓", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_flour", "Un / Yulaf Unu", "Flour", "🌾", 0xFFF3F4F6, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_lentil", "Mercimek", "Lentils", "🫘", 0xFFEA580C, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_chickpea", "Nohut", "Chickpeas", "🫘", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES),
        IngredientVisualMeta("ing_beans", "Fasulye / Barbunya", "Beans", "🫘", 0xFF991B1B, GroceryAisle.GRAINS_LEGUMES),

        // ── Pantry, Oils & Spices ──
        IngredientVisualMeta("ing_olive_oil", "Zeytinyağı", "Olive Oil", "🫒", 0xFF84CC16, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_tomato_paste", "Domates Salçası", "Tomato Paste", "🍅", 0xFFB91C1C, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_spice", "Baharat", "Spices", "🧂", 0xFFF59E0B, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_sauce", "Sos / Pesto / Soya", "Sauce", "🥫", 0xFF10B981, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_honey", "Bal / Pekmez", "Honey", "🍯", 0xFFF59E0B, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_cocoa", "Kakao / Bitter", "Cocoa", "🍫", 0xFF78350F, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_tahini", "Tahin", "Tahini", "🫙", 0xFFD97706, GroceryAisle.PANTRY_SPICES),
        IngredientVisualMeta("ing_vinegar", "Sirke / Nar Ekşisi", "Vinegar", "🍾", 0xFF9333EA, GroceryAisle.PANTRY_SPICES),

        // ── Nuts, Seeds & Other ──
        IngredientVisualMeta("ing_walnut", "Ceviz", "Walnuts", "🌰", 0xFF92400E, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_almond", "Badem", "Almonds", "🥜", 0xFFB45309, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_peanut_butter", "Fıstık Ezmesi", "Peanut Butter", "🥜", 0xFFD97706, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_chia", "Chia / Keten Tohumu", "Chia / Flax Seeds", "🌱", 0xFF4B5563, GroceryAisle.NUTS_SNACKS),
        IngredientVisualMeta("ing_tofu", "Tofu", "Tofu", "🧊", 0xFFF3F4F6, GroceryAisle.PROTEIN),
        IngredientVisualMeta("ing_protein_powder", "Protein Tozu", "Protein Powder", "💪", 0xFF6366F1, GroceryAisle.NUTS_SNACKS)
    ).associateBy { it.iconKey }

    private val fallbackProduce = IngredientVisualMeta("ing_veg_generic", "Sebze", "Produce", "🥬", 0xFF10B981, GroceryAisle.PRODUCE)
    private val fallbackProtein = IngredientVisualMeta("ing_protein_generic", "Protein", "Protein", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN)
    private val fallbackDairy = IngredientVisualMeta("ing_dairy_generic", "Süt Ürünü", "Dairy", "🥛", 0xFF38BDF8, GroceryAisle.DAIRY_EGGS)
    private val fallbackGrain = IngredientVisualMeta("ing_grain_generic", "Tahıl", "Grain", "🌾", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES)
    private val fallbackPantry = IngredientVisualMeta("ing_pantry_generic", "Kiler", "Pantry", "🧂", 0xFF94A3B8, GroceryAisle.PANTRY_SPICES)
    private val fallbackNuts = IngredientVisualMeta("ing_nuts_generic", "Kuruyemiş", "Nuts", "🥜", 0xFFB45309, GroceryAisle.NUTS_SNACKS)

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
}
