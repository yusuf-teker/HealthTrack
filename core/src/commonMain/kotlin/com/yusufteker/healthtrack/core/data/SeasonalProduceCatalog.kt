package com.yusufteker.healthtrack.core.data

import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.model.GroceryAisle
import com.yusufteker.healthtrack.core.model.MealRecipe

enum class IngredientSeasonStatus {
    IN_SEASON,
    OUT_OF_SEASON,
    YEAR_ROUND
}

enum class ProduceCategory(
    val labelTr: String,
    val labelEn: String,
    val emoji: String
) {
    FRUIT("Meyveler", "Fruits", "🍎"),
    VEGETABLE("Sebzeler", "Vegetables", "🥬");

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)
}

enum class ProduceSeason(
    val labelTr: String,
    val labelEn: String,
    val emoji: String,
    val accentHex: Long,
    val tipTr: String,
    val tipEn: String
) {
    WINTER(
        labelTr = "Kış",
        labelEn = "Winter",
        emoji = "❄️",
        accentHex = 0xFF38BDF8,
        tipTr = "Kışın C vitamini ve lif deposu narenciye ile turpgilleri sofrandan eksik etme.",
        tipEn = "Load up on vitamin-C rich citrus and hearty cruciferous greens this winter."
    ),
    SPRING(
        labelTr = "İlkbahar",
        labelEn = "Spring",
        emoji = "🌸",
        accentHex = 0xFF10B981,
        tipTr = "Bahar sebzeleri hafifliği ve yüksek folat içeriğiyle metabolizmanı tazeler.",
        tipEn = "Spring greens and tender pods bring fresh folate, fiber, and light energy."
    ),
    SUMMER(
        labelTr = "Yaz",
        labelEn = "Summer",
        emoji = "☀️",
        accentHex = 0xFFF59E0B,
        tipTr = "Yüksek su oranlı yaz meyve ve sebzeleri sıcak havalarda hidrasyonu destekler.",
        tipEn = "Hydrating summer fruits and crisp vegetables keep electrolytes balanced."
    ),
    AUTUMN(
        labelTr = "Sonbahar",
        labelEn = "Autumn",
        emoji = "🍂",
        accentHex = 0xFFF97316,
        tipTr = "Sonbahar hasadı antioksidan ve beta-karotenle bağışıklığını kışa hazırlar.",
        tipEn = "Autumn harvests pack antioxidants and beta-carotene to support immunity."
    );

    fun localizedLabel(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(labelTr, labelEn, language)

    fun localizedTip(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(tipTr, tipEn, language)
}

data class SeasonalProduceItem(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val emoji: String,
    val category: ProduceCategory,
    val benefitTr: String,
    val benefitEn: String,
    val months: Set<Int>
) {
    fun localizedName(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(nameTr, nameEn, language)

    fun localizedBenefit(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(benefitTr, benefitEn, language)
}

object SeasonalProduceCatalog {

    private val monthNamesTr = listOf(
        "", "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )
    private val monthNamesEn = listOf(
        "", "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val monthShortsTr = listOf(
        "", "Oca", "Şub", "Mar", "Nis", "May", "Haz",
        "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"
    )
    private val monthShortsEn = listOf(
        "", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    val all: List<SeasonalProduceItem> = listOf(
        // ── Fruits (~20) ──
        SeasonalProduceItem(
            id = "orange",
            nameTr = "Portakal",
            nameEn = "Orange",
            emoji = "🍊",
            category = ProduceCategory.FRUIT,
            benefitTr = "C Vitamini",
            benefitEn = "Vitamin C",
            months = setOf(11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "mandarin",
            nameTr = "Mandalina",
            nameEn = "Mandarin",
            emoji = "🍊",
            category = ProduceCategory.FRUIT,
            benefitTr = "Bağışıklık Dostu",
            benefitEn = "Immunity Boost",
            months = setOf(10, 11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "pomegranate",
            nameTr = "Nar",
            nameEn = "Pomegranate",
            emoji = "🌺",
            category = ProduceCategory.FRUIT,
            benefitTr = "Güçlü Antioksidan",
            benefitEn = "Antioxidant Rich",
            months = setOf(9, 10, 11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "quince",
            nameTr = "Ayva",
            nameEn = "Quince",
            emoji = "🍐",
            category = ProduceCategory.FRUIT,
            benefitTr = "Lif & Potasyum",
            benefitEn = "Fiber & Potassium",
            months = setOf(10, 11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "kiwi",
            nameTr = "Kivi",
            nameEn = "Kiwi",
            emoji = "🥝",
            category = ProduceCategory.FRUIT,
            benefitTr = "C Vitamini & Lif",
            benefitEn = "Vitamin C & Fiber",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "grapefruit",
            nameTr = "Greyfurt",
            nameEn = "Grapefruit",
            emoji = "🍊",
            category = ProduceCategory.FRUIT,
            benefitTr = "Metabolizma Desteği",
            benefitEn = "Citrus Hydration",
            months = setOf(12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "apple",
            nameTr = "Elma",
            nameEn = "Apple",
            emoji = "🍎",
            category = ProduceCategory.FRUIT,
            benefitTr = "Pektin & Tokluk",
            benefitEn = "Pectin & Satiety",
            months = setOf(9, 10, 11, 12, 1, 2, 3, 4)
        ),
        SeasonalProduceItem(
            id = "pear",
            nameTr = "Armut",
            nameEn = "Pear",
            emoji = "🍐",
            category = ProduceCategory.FRUIT,
            benefitTr = "Sindirim Dostu",
            benefitEn = "Gut Friendly",
            months = setOf(8, 9, 10, 11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "persimmon",
            nameTr = "Trabzon Hurması",
            nameEn = "Persimmon",
            emoji = "🟠",
            category = ProduceCategory.FRUIT,
            benefitTr = "A Vitamini",
            benefitEn = "Vitamin A",
            months = setOf(10, 11, 12, 1)
        ),
        SeasonalProduceItem(
            id = "banana",
            nameTr = "Yerli Muz",
            nameEn = "Local Banana",
            emoji = "🍌",
            category = ProduceCategory.FRUIT,
            benefitTr = "Potasyum & Enerji",
            benefitEn = "Potassium & Energy",
            months = setOf(11, 12, 1, 2, 3, 4, 5)
        ),
        SeasonalProduceItem(
            id = "lemon",
            nameTr = "Limon",
            nameEn = "Lemon",
            emoji = "🍋",
            category = ProduceCategory.FRUIT,
            benefitTr = "C Vitamini & Demir Emilimi",
            benefitEn = "Vitamin C & Iron Aid",
            months = setOf(1, 2, 3, 4, 5, 10, 11, 12)
        ),
        SeasonalProduceItem(
            id = "strawberry",
            nameTr = "Çilek",
            nameEn = "Strawberry",
            emoji = "🍓",
            category = ProduceCategory.FRUIT,
            benefitTr = "Düşük Kalori",
            benefitEn = "Low Calorie",
            months = setOf(4, 5, 6, 7)
        ),
        SeasonalProduceItem(
            id = "green_almond",
            nameTr = "Çağla",
            nameEn = "Green Almond",
            emoji = "🌿",
            category = ProduceCategory.FRUIT,
            benefitTr = "E Vitamini & Lif",
            benefitEn = "Vitamin E & Fiber",
            months = setOf(3, 4, 5)
        ),
        SeasonalProduceItem(
            id = "loquat",
            nameTr = "Yeni Dünya (Malta Eriği)",
            nameEn = "Loquat",
            emoji = "🍑",
            category = ProduceCategory.FRUIT,
            benefitTr = "Beta-Karoten",
            benefitEn = "Beta-Carotene",
            months = setOf(4, 5, 6)
        ),
        SeasonalProduceItem(
            id = "green_plum",
            nameTr = "Can Erik",
            nameEn = "Green Plum",
            emoji = "🍏",
            category = ProduceCategory.FRUIT,
            benefitTr = "Ferahlatıcı Lif",
            benefitEn = "Crisp & Refreshing",
            months = setOf(4, 5, 6)
        ),
        SeasonalProduceItem(
            id = "cherry",
            nameTr = "Kiraz",
            nameEn = "Cherry",
            emoji = "🍒",
            category = ProduceCategory.FRUIT,
            benefitTr = "Toparlanma & Uyku",
            benefitEn = "Recovery & Melatonin",
            months = setOf(5, 6, 7)
        ),
        SeasonalProduceItem(
            id = "sour_cherry",
            nameTr = "Vişne",
            nameEn = "Sour Cherry",
            emoji = "🍒",
            category = ProduceCategory.FRUIT,
            benefitTr = "Kas Toparlanması",
            benefitEn = "Muscle Recovery",
            months = setOf(6, 7, 8)
        ),
        SeasonalProduceItem(
            id = "watermelon",
            nameTr = "Karpuz",
            nameEn = "Watermelon",
            emoji = "🍉",
            category = ProduceCategory.FRUIT,
            benefitTr = "%92 Su & Likopen",
            benefitEn = "92% Water & Lycopene",
            months = setOf(6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "melon",
            nameTr = "Kavun",
            nameEn = "Melon",
            emoji = "🍈",
            category = ProduceCategory.FRUIT,
            benefitTr = "Potasyum & Hidrasyon",
            benefitEn = "Potassium & Hydration",
            months = setOf(6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "peach",
            nameTr = "Şeftali",
            nameEn = "Peach",
            emoji = "🍑",
            category = ProduceCategory.FRUIT,
            benefitTr = "A & C Vitamini",
            benefitEn = "Vitamins A & C",
            months = setOf(6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "apricot",
            nameTr = "Kayısı",
            nameEn = "Apricot",
            emoji = "🍑",
            category = ProduceCategory.FRUIT,
            benefitTr = "Sindirim & Beta-Karoten",
            benefitEn = "Digestion & Carotene",
            months = setOf(6, 7, 8)
        ),
        SeasonalProduceItem(
            id = "fig",
            nameTr = "İncir",
            nameEn = "Fig",
            emoji = "🫐",
            category = ProduceCategory.FRUIT,
            benefitTr = "Doğal Lif & Kalsiyum",
            benefitEn = "Natural Fiber & Calcium",
            months = setOf(8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "grape",
            nameTr = "Üzüm",
            nameEn = "Grape",
            emoji = "🍇",
            category = ProduceCategory.FRUIT,
            benefitTr = "Resveratrol",
            benefitEn = "Resveratrol",
            months = setOf(8, 9, 10, 11)
        ),
        SeasonalProduceItem(
            id = "blackberry",
            nameTr = "Böğürtlen",
            nameEn = "Blackberry",
            emoji = "🫐",
            category = ProduceCategory.FRUIT,
            benefitTr = "Yüksek Antioksidan",
            benefitEn = "High Antioxidant",
            months = setOf(7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "damson_plum",
            nameTr = "Mürdüm Eriği",
            nameEn = "Damson Plum",
            emoji = "🟣",
            category = ProduceCategory.FRUIT,
            benefitTr = "Bağırsak Dostu",
            benefitEn = "Digestive Support",
            months = setOf(8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "avocado",
            nameTr = "Yerli Avokado",
            nameEn = "Local Avocado",
            emoji = "🥑",
            category = ProduceCategory.FRUIT,
            benefitTr = "Sağlıklı Yağ Asidi",
            benefitEn = "Healthy Monounsaturated Fat",
            months = setOf(1, 2, 3, 4, 10, 11, 12)
        ),

        // ── Vegetables (~24) ──
        SeasonalProduceItem(
            id = "broccoli",
            nameTr = "Brokoli",
            nameEn = "Broccoli",
            emoji = "🥦",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "K Vitamini & Lif",
            benefitEn = "Vitamin K & Fiber",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "cauliflower",
            nameTr = "Karnabahar",
            nameEn = "Cauliflower",
            emoji = "🥦",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Düşük Karb & Folat",
            benefitEn = "Low Carb & Folate",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "spinach",
            nameTr = "Ispanak",
            nameEn = "Spinach",
            emoji = "🥬",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Demir & Magnezyum",
            benefitEn = "Iron & Magnesium",
            months = setOf(10, 11, 12, 1, 2, 3, 4, 5)
        ),
        SeasonalProduceItem(
            id = "leek",
            nameTr = "Pırasa",
            nameEn = "Leek",
            emoji = "🧅",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Prebiyotik Lif",
            benefitEn = "Prebiotic Fiber",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "cabbage",
            nameTr = "Lahana",
            nameEn = "Cabbage",
            emoji = "🥬",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Probiyotik & C Vitamini",
            benefitEn = "Gut & Vitamin C",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "brussels_sprouts",
            nameTr = "Brüksel Lahanası",
            nameEn = "Brussels Sprouts",
            emoji = "🥬",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Yüksek Lif & Protein",
            benefitEn = "High Fiber",
            months = setOf(11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "celery_root",
            nameTr = "Kereviz",
            nameEn = "Celery Root",
            emoji = "🥗",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Ödem Atıcı",
            benefitEn = "Potassium & Light",
            months = setOf(10, 11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "pumpkin",
            nameTr = "Bal Kabağı",
            nameEn = "Pumpkin",
            emoji = "🎃",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Beta-Karoten",
            benefitEn = "Beta-Carotene",
            months = setOf(9, 10, 11, 12, 1, 2)
        ),
        SeasonalProduceItem(
            id = "carrot",
            nameTr = "Havuç",
            nameEn = "Carrot",
            emoji = "🥕",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "A Vitamini & Göz Sağlığı",
            benefitEn = "Vitamin A & Vision",
            months = setOf(1, 2, 3, 4, 9, 10, 11, 12)
        ),
        SeasonalProduceItem(
            id = "radish",
            nameTr = "Turp",
            nameEn = "Radish",
            emoji = "🫜",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Sindirim & C Vitamini",
            benefitEn = "Crisp & Vitamin C",
            months = setOf(11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "chard",
            nameTr = "Pazı",
            nameEn = "Swiss Chard",
            emoji = "🥬",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Magnezyum & K Vitamini",
            benefitEn = "Magnesium & Vitamin K",
            months = setOf(10, 11, 12, 1, 2, 3, 4)
        ),
        SeasonalProduceItem(
            id = "beetroot",
            nameTr = "Kırmızı Pancar",
            nameEn = "Beetroot",
            emoji = "🟣",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Nitrat & Dayanıklılık",
            benefitEn = "Endurance & Folate",
            months = setOf(11, 12, 1, 2, 3)
        ),
        SeasonalProduceItem(
            id = "artichoke",
            nameTr = "Enginar",
            nameEn = "Artichoke",
            emoji = "🌿",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Karaciğer Dostu",
            benefitEn = "Liver & Prebiotic Aid",
            months = setOf(3, 4, 5, 6)
        ),
        SeasonalProduceItem(
            id = "broad_beans",
            nameTr = "Taze Bakla",
            nameEn = "Broad Beans",
            emoji = "🫛",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Bitkisel Protein",
            benefitEn = "Plant Protein",
            months = setOf(3, 4, 5)
        ),
        SeasonalProduceItem(
            id = "asparagus",
            nameTr = "Kuşkonmaz",
            nameEn = "Asparagus",
            emoji = "🌿",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Folat & Hafif Ödem Atıcı",
            benefitEn = "Folate & Antioxidants",
            months = setOf(3, 4, 5, 6)
        ),
        SeasonalProduceItem(
            id = "peas",
            nameTr = "Bezelye",
            nameEn = "Green Peas",
            emoji = "🫛",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Lif & Bitkisel Protein",
            benefitEn = "Fiber & Plant Protein",
            months = setOf(4, 5, 6)
        ),
        SeasonalProduceItem(
            id = "arugula",
            nameTr = "Roka & Tere",
            nameEn = "Arugula & Cress",
            emoji = "🥗",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Kalsiyum & K Vitamini",
            benefitEn = "Calcium & Vitamin K",
            months = setOf(3, 4, 5, 9, 10, 11)
        ),
        SeasonalProduceItem(
            id = "lettuce",
            nameTr = "Körpe Marul",
            nameEn = "Crisp Lettuce",
            emoji = "🥬",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Hafif & Tok Tutucu",
            benefitEn = "Light Hydration",
            months = setOf(3, 4, 5, 6, 9, 10)
        ),
        SeasonalProduceItem(
            id = "purslane",
            nameTr = "Semizotu",
            nameEn = "Purslane",
            emoji = "🌿",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Bitkisel Omega-3",
            benefitEn = "Plant Omega-3",
            months = setOf(5, 6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "tomato",
            nameTr = "Tarla Domatesi",
            nameEn = "Field Tomato",
            emoji = "🍅",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Likopen & C Vitamini",
            benefitEn = "Lycopene & Vitamin C",
            months = setOf(6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "cucumber",
            nameTr = "Salatalık",
            nameEn = "Cucumber",
            emoji = "🥒",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Hidrasyon & Düşük Kalori",
            benefitEn = "Hydrating & Crisp",
            months = setOf(5, 6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "eggplant",
            nameTr = "Patlıcan",
            nameEn = "Eggplant",
            emoji = "🍆",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Lif & Nasunin",
            benefitEn = "Fiber & Anthocyanins",
            months = setOf(6, 7, 8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "zucchini",
            nameTr = "Sakız Kabak",
            nameEn = "Zucchini",
            emoji = "🥒",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Hafif & Sindirimi Kolay",
            benefitEn = "Light & Versatile",
            months = setOf(5, 6, 7, 8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "green_beans",
            nameTr = "Taze Fasulye",
            nameEn = "Green Beans",
            emoji = "🫛",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Lif & Folat",
            benefitEn = "Fiber & Folate",
            months = setOf(6, 7, 8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "okra",
            nameTr = "Bamya",
            nameEn = "Okra",
            emoji = "🫛",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Sindirim & Lif",
            benefitEn = "Gut-Friendly Fiber",
            months = setOf(6, 7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "bell_pepper",
            nameTr = "Yeşil & Kapya Biber",
            nameEn = "Green & Red Pepper",
            emoji = "🫑",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Yüksek C Vitamini",
            benefitEn = "Rich in Vitamin C",
            months = setOf(6, 7, 8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "corn",
            nameTr = "Taze Mısır",
            nameEn = "Sweet Corn",
            emoji = "🌽",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Lutein & Lif",
            benefitEn = "Lutein & Complex Carbs",
            months = setOf(7, 8, 9)
        ),
        SeasonalProduceItem(
            id = "borlotti_beans",
            nameTr = "Taze Barbunya",
            nameEn = "Fresh Cranberry Beans",
            emoji = "🫘",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "Bitkisel Protein & Demir",
            benefitEn = "Plant Protein & Iron",
            months = setOf(7, 8, 9, 10)
        ),
        SeasonalProduceItem(
            id = "mushroom",
            nameTr = "Kültür & Kanlıca Mantarı",
            nameEn = "Seasonal Mushrooms",
            emoji = "🍄",
            category = ProduceCategory.VEGETABLE,
            benefitTr = "B Vitamini & Selenyum",
            benefitEn = "B Vitamins & Selenium",
            months = setOf(9, 10, 11)
        )
    )

    fun forMonth(month: Int): List<SeasonalProduceItem> {
        val m = month.coerceIn(1, 12)
        return all.filter { m in it.months }
    }

    fun fruitsForMonth(month: Int): List<SeasonalProduceItem> =
        forMonth(month).filter { it.category == ProduceCategory.FRUIT }

    fun vegetablesForMonth(month: Int): List<SeasonalProduceItem> =
        forMonth(month).filter { it.category == ProduceCategory.VEGETABLE }

    fun seasonForMonth(month: Int): ProduceSeason = when (month.coerceIn(1, 12)) {
        12, 1, 2 -> ProduceSeason.WINTER
        3, 4, 5 -> ProduceSeason.SPRING
        6, 7, 8 -> ProduceSeason.SUMMER
        else -> ProduceSeason.AUTUMN
    }

    fun monthName(
        month: Int,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String {
        val m = month.coerceIn(1, 12)
        return if (language == AppLanguage.TR) monthNamesTr[m] else monthNamesEn[m]
    }

    fun monthShortName(
        month: Int,
        language: AppLanguage = LocalizationManager.currentLanguage
    ): String {
        val m = month.coerceIn(1, 12)
        return if (language == AppLanguage.TR) monthShortsTr[m] else monthShortsEn[m]
    }

    fun currentMonthFromIso(dateIso: String): Int {
        return dateIso.trim().split("-").getOrNull(1)?.toIntOrNull()?.coerceIn(1, 12) ?: 1
    }

    private val recipeIngredientSeasonMonths: Map<String, Set<Int>> = mapOf(
        "broccoli" to setOf(10, 11, 12, 1, 2, 3),
        "cauliflower" to setOf(10, 11, 12, 1, 2, 3),
        "cabbage" to setOf(10, 11, 12, 1, 2, 3),
        "spinach" to setOf(10, 11, 12, 1, 2, 3, 4, 5),
        "carrot" to setOf(1, 2, 3, 4, 9, 10, 11, 12),
        "orange" to setOf(11, 12, 1, 2, 3),
        "apple" to setOf(9, 10, 11, 12, 1, 2, 3, 4),
        "avocado" to setOf(10, 11, 12, 1, 2, 3, 4),
        "banana" to setOf(11, 12, 1, 2, 3, 4, 5),
        "sweet_potato" to setOf(9, 10, 11, 12, 1, 2),
        "mushroom" to setOf(9, 10, 11, 12, 1, 2, 3),
        "peas" to setOf(4, 5, 6),
        "strawberry" to setOf(4, 5, 6, 7),
        "tomato" to setOf(6, 7, 8, 9),
        "cherry_tomato" to setOf(6, 7, 8, 9),
        "cucumber" to setOf(5, 6, 7, 8, 9),
        "eggplant" to setOf(6, 7, 8, 9, 10),
        "green_bean" to setOf(6, 7, 8, 9, 10),
        "green_pepper" to setOf(6, 7, 8, 9, 10),
        "red_pepper" to setOf(6, 7, 8, 9, 10),
        "bell_pepper" to setOf(6, 7, 8, 9, 10),
        "zucchini" to setOf(5, 6, 7, 8, 9, 10),
        "corn" to setOf(7, 8, 9),
        "berries" to setOf(6, 7, 8, 9),
        "berry" to setOf(6, 7, 8, 9)
    )

    fun ingredientSeasonStatus(
        canonicalId: String,
        month: Int,
        displayNameTr: String = ""
    ): IngredientSeasonStatus {
        val lowerTr = displayNameTr.lowercase()
        if ("konserve" in lowerTr || "dondurulmuş" in lowerTr) {
            return IngredientSeasonStatus.YEAR_ROUND
        }
        val months = recipeIngredientSeasonMonths[canonicalId] ?: return IngredientSeasonStatus.YEAR_ROUND
        val m = month.coerceIn(1, 12)
        return if (m in months) IngredientSeasonStatus.IN_SEASON else IngredientSeasonStatus.OUT_OF_SEASON
    }

    fun scoreRecipeSeasonality(recipe: MealRecipe, month: Int): Double {
        var inSeason = 0
        var outOfSeason = 0
        for (ing in recipe.ingredients) {
            if (ing.aisle != GroceryAisle.PRODUCE) continue
            when (ingredientSeasonStatus(ing.canonicalId, month, ing.displayNameTr)) {
                IngredientSeasonStatus.IN_SEASON -> inSeason++
                IngredientSeasonStatus.OUT_OF_SEASON -> outOfSeason++
                IngredientSeasonStatus.YEAR_ROUND -> Unit
            }
        }
        return (inSeason * 14.0).coerceAtMost(28.0) - (outOfSeason * 16.0).coerceAtMost(32.0)
    }
}
