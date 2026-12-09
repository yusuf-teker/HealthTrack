package com.yusufteker.healthtrack.theme

import androidx.compose.ui.graphics.Color
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn

/**
 * Available color theme presets for HealthTrack.
 */
enum class AppThemeColor(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val primary: Color,
    val primaryGlow: Color,
    val primaryVariant: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val gradient: List<Color>
) {
    TEAL(
        id = "teal",
        titleTr = "Bio Turkuaz",
        titleEn = "Bio Teal",
        primary = Color(0xFF14B8A6),
        primaryGlow = Color(0xFF2DD4BF),
        primaryVariant = Color(0xFF0D9488),
        onPrimary = Color(0xFF042F2E),
        primaryContainer = Color(0xFF115E59),
        onPrimaryContainer = Color(0xFF99F6E4),
        lightPrimaryContainer = Color(0xFFCCFBF1),
        lightOnPrimaryContainer = Color(0xFF115E59),
        gradient = listOf(Color(0xFF2DD4BF), Color(0xFF0D9488))
    ),
    OCEAN(
        id = "ocean",
        titleTr = "Okyanus Mavisi",
        titleEn = "Ocean Blue",
        primary = Color(0xFF1D6FA5),
        primaryGlow = Color(0xFF3B8AC4),
        primaryVariant = Color(0xFF15537D),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF0C4A6E),
        onPrimaryContainer = Color(0xFFBAE6FD),
        lightPrimaryContainer = Color(0xFFE0F2FE),
        lightOnPrimaryContainer = Color(0xFF0C4A6E),
        gradient = listOf(Color(0xFF3B8AC4), Color(0xFF1D6FA5))
    ),
    PURPLE(
        id = "purple",
        titleTr = "Asil Mor",
        titleEn = "Royal Purple",
        primary = Color(0xFF8B5CF6),
        primaryGlow = Color(0xFFA78BFA),
        primaryVariant = Color(0xFF7C3AED),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4C1D95),
        onPrimaryContainer = Color(0xFFEDE9FE),
        lightPrimaryContainer = Color(0xFFEDE9FE),
        lightOnPrimaryContainer = Color(0xFF4C1D95),
        gradient = listOf(Color(0xFFA78BFA), Color(0xFF7C3AED))
    ),
    CORAL(
        id = "coral",
        titleTr = "Günbatımı Mercan",
        titleEn = "Sunset Coral",
        primary = Color(0xFFE06635),
        primaryGlow = Color(0xFFF08C62),
        primaryVariant = Color(0xFFC2410C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF7C2D12),
        onPrimaryContainer = Color(0xFFFFEDD5),
        lightPrimaryContainer = Color(0xFFFFEDD5),
        lightOnPrimaryContainer = Color(0xFF7C2D12),
        gradient = listOf(Color(0xFFF08C62), Color(0xFFE06635))
    ),
    EMERALD(
        id = "emerald",
        titleTr = "Doğal Zümrüt",
        titleEn = "Natural Emerald",
        primary = Color(0xFF10966B),
        primaryGlow = Color(0xFF34B88A),
        primaryVariant = Color(0xFF047857),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF064E3B),
        onPrimaryContainer = Color(0xFFD1FAE5),
        lightPrimaryContainer = Color(0xFFD1FAE5),
        lightOnPrimaryContainer = Color(0xFF064E3B),
        gradient = listOf(Color(0xFF34B88A), Color(0xFF059669))
    );

    val title: String
        get() = localizedTitle()

    fun localizedTitle(language: AppLanguage = LocalizationManager.currentLanguage): String =
        trEn(titleTr, titleEn, language)

    companion object {
        fun fromId(id: String?): AppThemeColor {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: OCEAN
        }
    }
}

/**
 * Bio-Telemetry Luxury Wellness & Planora Health Color Palette.
 * Calibrated for calm eye comfort in both Dark and Light modes.
 */
object HealthColors {
    var currentAccent: AppThemeColor = AppThemeColor.OCEAN

    // ── Primary (Dynamically reflects selected AppThemeColor) ────
    val Primary: Color get() = currentAccent.primary
    val PrimaryGlow: Color get() = currentAccent.primaryGlow
    val PrimaryVariant: Color get() = currentAccent.primaryVariant
    val OnPrimary: Color get() = currentAccent.onPrimary
    val PrimaryContainer: Color get() = currentAccent.primaryContainer
    val OnPrimaryContainer: Color get() = currentAccent.onPrimaryContainer

    // ── Secondary (Biometric Lavender / Protein) ──────────────
    val Secondary = Color(0xFFC4B5FD)
    val SecondaryVariant = Color(0xFF7C3AED)
    val SecondaryAccent = Color(0xFF9F85F7)
    val OnSecondary = Color(0xFF2E1065)
    val SecondaryContainer = Color(0xFF4C1D95)
    val OnSecondaryContainer = Color(0xFFEDE9FE)
    val SecondaryLight = Color(0xFF6D28D9)
    val OnSecondaryLight = Color(0xFFFFFFFF)
    val SecondaryContainerLight = Color(0xFFEDE9FE)
    val OnSecondaryContainerLight = Color(0xFF4C1D95)

    // ── Tertiary (Metabolic Coral / Workout Strain / Carbs) ───
    val Tertiary = Color(0xFFF29F74)
    val TertiaryLight = Color(0xFFC2410C)
    val TertiaryVariant = Color(0xFFE06635)
    val TertiaryGlow = Color(0xFFFFCEB7)
    val OnTertiary = Color(0xFF552100)
    val OnTertiaryLight = Color(0xFFFFFFFF)
    val TertiaryContainer = Color(0xFF803500)
    val TertiaryContainerLight = Color(0xFFFFEDD5)
    val OnTertiaryContainer = Color(0xFFFFDBCA)
    val OnTertiaryContainerLight = Color(0xFF7C2D12)

    // ── Semantic Nutrient Group Colors (Softened for Light & Dark readability) ──
    val NutrientProtein = Color(0xFF9F85F7)   // Calm Lavender Violet
    val NutrientCarbs = Color(0xFFE88B5A)     // Warm Muted Coral
    val NutrientLipids = Color(0xFFD4A024)    // Warm Honey Gold
    val NutrientFiber = Color(0xFF34B88A)     // Calm Sage Emerald
    val NutrientVitC = Color(0xFF38A9DB)      // Calm Sky Blue
    val NutrientVitD = Color(0xFF2B8CC4)      // Ocean Blue
    val NutrientVitB12 = Color(0xFF7C83E6)    // Soft Indigo Violet
    val NutrientIron = Color(0xFFDB5B72)      // Muted Rose Crimson
    val NutrientCalcium = Color(0xFFA78BFA)   // Pastel Lilac
    val NutrientMagnesium = Color(0xFF2CB5A6) // Calm Deep Teal

    // ── Light Surfaces & Backgrounds ─────────────────────────
    val BackgroundLight = Color(0xFFF5F7FA)
    val OnBackgroundLight = Color(0xFF131722)
    val SurfaceLight = Color(0xFFFFFFFF)
    val OnSurfaceLight = Color(0xFF131722)
    val SurfaceVariantLight = Color(0xFFEBEEF5)
    val OnSurfaceVariantLight = Color(0xFF525A6A)
    val OutlineLight = Color(0xFFCBD2DF)
    val OutlineVariantLight = Color(0xFFE2E6EF)

    // ── Dark Surfaces (Smoked Obsidian & Neutral Slate) ──────
    val BackgroundDark = Color(0xFF0F1117)             // Deep Neutral Obsidian
    val OnBackgroundDark = Color(0xFFE6E8EE)
    val SurfaceDark = Color(0xFF0F1117)
    val OnSurfaceDark = Color(0xFFE6E8EE)
    val SurfaceContainerLowest = Color(0xFF0B0D12)
    val SurfaceContainerLow = Color(0xFF151820)
    val SurfaceContainer = Color(0xFF1A1E27)          // Card Base
    val SurfaceContainerHigh = Color(0xFF232834)
    val SurfaceContainerHighest = Color(0xFF2C3240)
    val OnSurfaceVariantDark = Color(0xFF9CA3B2)       // Neutral Cool Gray
    val OutlineDark = Color(0xFF343B4A)
    val OutlineVariantDark = Color(0xFF232834)

    // ── Error ────────────────────────────────────────────────
    val Error = Color(0xFFF29B96)
    val OnError = Color(0xFF690005)
    val ErrorContainer = Color(0xFF8C1D1D)
    val OnErrorContainer = Color(0xFFFFDAD6)
    val ErrorLight = Color(0xFFDC2626)
    val OnErrorLight = Color(0xFFFFFFFF)
    val ErrorContainerLight = Color(0xFFFEE2E2)
    val OnErrorContainerLight = Color(0xFF7F1D1D)

    // ── Gradients ────────────────────────────────────────────
    val GradientTeal = listOf(Color(0xFF2DD4BF), Color(0xFF14B8A6), Color(0xFF0D9488))
    val GradientPrimary: List<Color> get() = currentAccent.gradient
    val GradientProtein = listOf(Color(0xFF8368E8), Color(0xFF9F85F7))
    val GradientCarbs = listOf(Color(0xFFD97745), Color(0xFFE88B5A))
    val GradientLipids = listOf(Color(0xFFC28E1C), Color(0xFFD4A024))
    val GradientFiber = listOf(Color(0xFF1E9E75), Color(0xFF34B88A))
    val GradientCyan = listOf(Color(0xFF2B8CC4), Color(0xFF38A9DB))
    val GradientBurn = listOf(Color(0xFFF29F74), Color(0xFF14B8A6), Color(0xFF2DD4BF))
}
