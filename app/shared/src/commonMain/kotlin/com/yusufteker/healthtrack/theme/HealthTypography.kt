package com.yusufteker.healthtrack.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val defaultTypography = Typography()

/**
 * Calibrated bio-telemetry typography system:
 * - Tabular numerals (`tnum`) on display, headline, title, and label styles so counters align without jitter.
 * - Tighter display/headline tracking paired with breathable body line heights.
 */
val HealthTypography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    ),
    displayMedium = defaultTypography.displayMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    displaySmall = defaultTypography.displaySmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = defaultTypography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = defaultTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = defaultTypography.headlineSmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.15).sp,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = defaultTypography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.15).sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = defaultTypography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    titleSmall = defaultTypography.titleSmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = defaultTypography.bodyLarge.copy(
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = defaultTypography.bodyMedium.copy(
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = defaultTypography.bodySmall.copy(
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    ),
    labelLarge = defaultTypography.labelLarge.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = defaultTypography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = defaultTypography.labelSmall.copy(
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.25.sp,
        fontFeatureSettings = "tnum"
    )
)
