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
        IngredientVisualMeta("ing_drink", "İçecek", "Drink", "🥤", 0xFF0EA5E9, GroceryAisle.PANTRY_SPICES)
    ).associateBy { it.iconKey }

    private val fallbackProduce = IngredientVisualMeta("ing_veg_generic", "Sebze", "Produce", "🥬", 0xFF10B981, GroceryAisle.PRODUCE, r2RelativePath = "")
    private val fallbackProtein = IngredientVisualMeta("ing_protein_generic", "Protein", "Protein", "🍗", 0xFFF59E0B, GroceryAisle.PROTEIN, r2RelativePath = "")
    private val fallbackDairy = IngredientVisualMeta("ing_dairy_generic", "Süt Ürünü", "Dairy", "🥛", 0xFF38BDF8, GroceryAisle.DAIRY_EGGS, r2RelativePath = "")
    private val fallbackGrain = IngredientVisualMeta("ing_grain_generic", "Tahıl", "Grain", "🌾", 0xFFD97706, GroceryAisle.GRAINS_LEGUMES, r2RelativePath = "")
    private val fallbackPantry = IngredientVisualMeta("ing_pantry_generic", "Kiler", "Pantry", "🧂", 0xFF94A3B8, GroceryAisle.PANTRY_SPICES, r2RelativePath = "")
    private val fallbackNuts = IngredientVisualMeta("ing_nuts_generic", "Kuruyemiş", "Nuts", "🥜", 0xFFB45309, GroceryAisle.NUTS_SNACKS, r2RelativePath = "")
    private val fallbackMeal = IngredientVisualMeta("ing_meal_generic", "Malzeme", "Ingredient", "🍽️", 0xFF14B8A6, GroceryAisle.PANTRY_SPICES, r2RelativePath = "")

    // Emoji-only fallbacks for composite dishes without a dedicated ingredient asset
    private val visualBurger = IngredientVisualMeta("ing_burger", "Hamburger", "Burger", "🍔", 0xFFF59E0B, GroceryAisle.PROTEIN, r2RelativePath = "")
    private val visualPizza = IngredientVisualMeta("ing_pizza", "Pizza", "Pizza", "🍕", 0xFFEF4444, GroceryAisle.GRAINS_LEGUMES, r2RelativePath = "")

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

        // 1. Specific composite dishes/drinks that contain ingredient substrings
        //    (e.g. "Mercimek Çorbası" -> soup, "Çikolatalı Kek" -> dessert, "Limonata" -> drink)
        if (hasAny("corba", "soup")) {
            return items["ing_soup"] ?: fallbackPantry
        }
        if (hasAny("tatli patates", "sweet potato")) {
            return items["ing_sweet_potato"] ?: fallbackProduce
        }
        if (hasAny("kek", "kurabiye", "dondurma", "baklava", "tatli", "waffle", "pankek", "pancake", "brownie", "cheesecake", "tiramisu", "cake", "cookie", "dessert")) {
            return items["ing_dessert"] ?: fallbackNuts
        }
        if (hasAny("kahve", "latte", "espresso", "americano", "cappuccino", "mocha", "coffee")) {
            return items["ing_coffee"] ?: fallbackPantry
        }
        if (hasAny("cay", "tea", "matcha")) {
            return items["ing_tea"] ?: fallbackPantry
        }
        if (hasAny("kola", "gazoz", "meyve suy", "soda", "icecek", "limonata", "smoothie", "cola", "juice", "drink", "lemonade")) {
            return items["ing_drink"] ?: fallbackPantry
        }

        // 2. Specific cured meats / bacon (check before generic beef/dana)
        if (hasAny("bacon", "pastirma", "sucuk", "sosis", "salam", "jambon", "sausage", "fume et") || hasToken("ham")) {
            return items["ing_bacon"] ?: fallbackProtein
        }
        // 2. Burger buns vs generic bread & wraps (check before burger/hamburger so "Hamburger Ekmeği" gets burger bun)
        if (hasAny("hamburger ekmeg", "burger ekmeg", "brioche", "burger bun", "sandvic ekmeg") || hasToken("bun", "buns")) {
            return items["ing_burger_bun"] ?: items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("ekmek", "ekmegi", "baget", "simit", "tost", "sandvic", "bread", "toast", "crouton", "galeta", "kraker")) {
            return items["ing_bread"] ?: fallbackGrain
        }
        if (hasAny("lavas", "tortilla", "durum", "yufka", "pide", "bazlama", "wrap", "flatbread")) {
            return items["ing_wrap"] ?: fallbackGrain
        }
        // 3. Grilled burger patty / meatballs vs raw/sliced beef
        if (hasAny("kofte", "patty", "burger et", "meatball")) {
            return items["ing_patty"] ?: items["ing_beef"] ?: fallbackProtein
        }
        if (hasAny("dana", "kiyma", "biftek", "bonfile", "antrikot", "kuzu", "doner", "kebap", "kavurma", "beef", "steak", "lamb", "pork") || hasToken("et", "eti", "meat")) {
            return items["ing_beef"] ?: fallbackProtein
        }
        // 4. Fries vs sweet potato vs regular potato
        if (hasAny("patates kizartma", "kizarmis patates", "parmak patates", "elma dilim patates", "fries", "french fries", "cips", "chips")) {
            return items["ing_fries"] ?: fallbackProduce
        }
        if (hasAny("tatli patates", "sweet potato")) {
            return items["ing_sweet_potato"] ?: fallbackProduce
        }
        if (hasAny("patates", "potato", "pure")) {
            return items["ing_potato"] ?: fallbackProduce
        }
        // 5. Poultry & Seafood
        if (hasAny("tavuk", "pilic", "chicken", "nugget", "kanat", "schnitzel", "snitzel")) {
            return items["ing_chicken"] ?: fallbackProtein
        }
        if (hasAny("hindi", "turkey")) {
            return items["ing_turkey"] ?: fallbackProtein
        }
        if (hasAny("somon", "salmon")) {
            return items["ing_salmon"] ?: fallbackProtein
        }
        if (hasAny("ton balig", "tuna")) {
            return items["ing_tuna"] ?: fallbackProtein
        }
        if (hasAny("karides", "shrimp", "prawn", "kalamar")) {
            return items["ing_shrimp"] ?: fallbackProtein
        }
        if (hasAny("balik", "levrek", "cipura", "hamsi", "uskumru", "alabalik", "fish", "cod", "sea bass")) {
            return items["ing_white_fish"] ?: fallbackProtein
        }
        if (hasAny("tofu")) {
            return items["ing_tofu"] ?: fallbackProtein
        }
        // 6. Dairy & Eggs
        if (hasAny("yumurta", "omlet", "menemen", "sahanda", "egg")) {
            return items["ing_egg"] ?: fallbackDairy
        }
        if (hasAny("peynir", "cheddar", "kasar", "mozzarella", "parmesan", "lor", "hellim", "labne", "tulum", "cheese", "feta", "gouda", "cream cheese")) {
            return items["ing_cheese"] ?: fallbackDairy
        }
        if (hasAny("tereyag", "margarin", "butter")) {
            return items["ing_butter"] ?: fallbackDairy
        }
        if (hasAny("yogurt", "cacik", "suzme", "tzatziki")) {
            return items["ing_yogurt"] ?: fallbackDairy
        }
        if (hasAny("kefir", "ayran")) {
            return items["ing_kefir"] ?: fallbackDairy
        }
        if (hasAny("krema", "kaymak", "cream")) {
            return items["ing_cream"] ?: items["ing_milk"] ?: fallbackDairy
        }
        if (hasAny("sut", "milk")) {
            return items["ing_milk"] ?: fallbackDairy
        }
        // 7. Oils, Sauces & Spices (check olive oil before olive, tomato paste before tomato, black pepper before pepper)
        if (hasAny("zeytinyag", "sivi yag", "aycicek", "kanola", "hindistan cevizi yag", "olive oil", "vegetable oil", "yag")) {
            return items["ing_olive_oil"] ?: fallbackPantry
        }
        if (hasAny("salca", "tomato paste")) {
            return items["ing_tomato_paste"] ?: fallbackPantry
        }
        if (hasAny("sos", "mayonez", "ketcap", "hardal", "barbeku", "bbq", "ranch", "pesto", "soya", "sriracha", "sauce", "mayo", "ketchup", "mustard", "dressing", "aioli", "relish")) {
            return items["ing_sauce"] ?: fallbackPantry
        }
        if (hasAny("sirke", "nar eksisi", "vinegar", "balsamic")) {
            return items["ing_vinegar"] ?: fallbackPantry
        }
        if (hasAny("karabiber", "pul biber", "baharat", "tuz", "kimyon", "kori", "paprika", "spice", "salt", "seasoning")) {
            return items["ing_spice"] ?: fallbackPantry
        }
        // 8. Vegetables
        if (hasAny("domates", "ceri", "tomato")) {
            return items["ing_tomato"] ?: fallbackProduce
        }
        if (hasAny("marul", "yesillik", "roka", "kivircik", "gobek", "salata", "lettuce", "salad", "greens", "arugula")) {
            return items["ing_lettuce"] ?: fallbackProduce
        }
        if (hasAny("sogan", "onion", "arpack")) {
            return items["ing_onion"] ?: fallbackProduce
        }
        if (hasAny("tursu", "kornison", "pickle", "gherkin")) {
            return items["ing_pickle"] ?: items["ing_cucumber"] ?: fallbackProduce
        }
        if (hasAny("salatalik", "cucumber")) {
            return items["ing_cucumber"] ?: fallbackProduce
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
        if (hasAny("sarimsak", "garlic")) {
            return items["ing_garlic"] ?: fallbackProduce
        }
        if (hasAny("ispanak", "spinach")) {
            return items["ing_spinach"] ?: fallbackProduce
        }
        if (hasAny("brokoli", "broccoli")) {
            return items["ing_broccoli"] ?: fallbackProduce
        }
        if (hasAny("karnabahar", "cauliflower")) {
            return items["ing_cauliflower"] ?: fallbackProduce
        }
        if (hasAny("kabak", "zucchini", "courgette")) {
            return items["ing_zucchini"] ?: fallbackProduce
        }
        if (hasAny("patlican", "eggplant", "aubergine")) {
            return items["ing_eggplant"] ?: fallbackProduce
        }
        if (hasAny("havuc", "carrot")) {
            return items["ing_carrot"] ?: fallbackProduce
        }
        if (hasAny("taze fasulye", "green bean")) {
            return items["ing_green_bean"] ?: fallbackProduce
        }
        if (hasAny("bezelye", "peas", "pea")) {
            return items["ing_peas"] ?: fallbackProduce
        }
        if (hasAny("misir", "corn")) {
            return items["ing_corn"] ?: fallbackProduce
        }
        if (hasAny("lahana", "coleslaw", "cabbage")) {
            return items["ing_cabbage"] ?: fallbackProduce
        }
        if (hasAny("zeytin", "olive")) {
            return items["ing_olive"] ?: fallbackProduce
        }
        if (hasAny("maydanoz", "dereotu", "feslegen", "nane", "kekik", "kisnis", "parsley", "basil", "mint", "dill", "herb")) {
            return items["ing_parsley"] ?: fallbackProduce
        }
        // 9. Fruits
        if (hasAny("limon", "lemon", "lime")) {
            return items["ing_lemon"] ?: fallbackProduce
        }
        if (hasAny("muz", "banana")) {
            return items["ing_banana"] ?: fallbackProduce
        }
        if (hasAny("elma", "apple")) {
            return items["ing_apple"] ?: fallbackProduce
        }
        if (hasAny("cilek", "strawberry")) {
            return items["ing_strawberry"] ?: fallbackProduce
        }
        if (hasAny("yaban mersin", "bogurtlen", "ahududu", "orman meyve", "berry", "blueberry", "raspberry")) {
            return items["ing_berry"] ?: fallbackProduce
        }
        if (hasAny("portakal", "mandalina", "greyfurt", "orange")) {
            return items["ing_orange"] ?: fallbackProduce
        }
        // 10. Grains & Legumes
        if (hasAny("pilav", "pirinc", "risotto", "sushi", "rice")) {
            return items["ing_rice"] ?: fallbackGrain
        }
        if (hasAny("bulgur", "kisir")) {
            return items["ing_bulgur"] ?: fallbackGrain
        }
        if (hasAny("kinoa", "quinoa")) {
            return items["ing_quinoa"] ?: fallbackGrain
        }
        if (hasAny("yulaf", "oat", "granola", "musli")) {
            return items["ing_oats"] ?: fallbackGrain
        }
        if (hasAny("makarna", "spagetti", "penne", "fettuccine", "noodle", "eriste", "manti", "lazanya", "pasta")) {
            return items["ing_pasta"] ?: fallbackGrain
        }
        if (hasAny("mercimek", "lentil")) {
            return items["ing_lentil"] ?: fallbackGrain
        }
        if (hasAny("nohut", "humus", "falafel", "chickpea", "hummus")) {
            return items["ing_chickpea"] ?: fallbackGrain
        }
        if (hasAny("fasulye", "barbunya", "borulce", "bean")) {
            return items["ing_beans"] ?: fallbackGrain
        }
        if (hasAny("flour", "unu") || hasToken("un")) {
            return items["ing_flour"] ?: fallbackGrain
        }
        // 11. Nuts, Sweets & Supplements
        if (hasAny("fistik ezme", "peanut butter")) {
            return items["ing_peanut_butter"] ?: fallbackNuts
        }
        if (hasAny("ceviz", "walnut")) {
            return items["ing_walnut"] ?: fallbackNuts
        }
        if (hasAny("badem", "findik", "fistik", "kaju", "kuruyemis", "almond", "hazelnut", "cashew", "nut")) {
            return items["ing_almond"] ?: fallbackNuts
        }
        if (hasAny("chia", "keten", "susam", "kabak cekirdeg", "seed", "sesame")) {
            return items["ing_chia"] ?: fallbackNuts
        }
        if (hasAny("protein toz", "whey", "casein", "protein powder")) {
            return items["ing_protein_powder"] ?: fallbackNuts
        }
        if (hasAny("bal", "pekmez", "recel", "akcaagac", "honey", "syrup", "jam")) {
            return items["ing_honey"] ?: fallbackPantry
        }
        if (hasAny("tahin", "tahini")) {
            return items["ing_tahini"] ?: fallbackPantry
        }
        if (hasAny("cikolata", "kakao", "bitter", "nutella", "chocolate", "cocoa")) {
            return items["ing_cocoa"] ?: fallbackPantry
        }
        // 12. Remaining composite dishes
        if (hasAny("hamburger", "burger", "cheeseburger")) {
            return visualBurger
        }
        if (hasAny("pizza", "lahmacun")) {
            return visualPizza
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
