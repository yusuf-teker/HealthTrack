package com.yusufteker.healthtrack.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import com.yusufteker.healthtrack.core.i18n.AppLanguage
import com.yusufteker.healthtrack.core.i18n.LocalizationManager
import com.yusufteker.healthtrack.core.i18n.trEn
import com.yusufteker.healthtrack.core.i18n.trEnFmt

val LocalIsDarkTheme = compositionLocalOf { true }
val LocalThemeAccent = compositionLocalOf { AppThemeColor.OCEAN }
val LocalAppLanguage = compositionLocalOf { AppLanguage.TR }
val LocalBottomBarVisibility = compositionLocalOf<MutableState<Boolean>> { mutableStateOf(true) }

@Composable
fun str(tr: String, en: String): String =
    trEn(tr, en, LocalAppLanguage.current)

@Composable
fun strFmt(tr: String, en: String, vararg args: Any?): String =
    trEnFmt(tr, en, *args, lang = LocalAppLanguage.current)

@Composable
fun appLang(): AppLanguage = LocalAppLanguage.current

@Composable
fun HealthTrackTheme(
    darkTheme: Boolean = true,
    themeAccent: AppThemeColor = AppThemeColor.OCEAN,
    language: AppLanguage = LocalizationManager.currentLanguage,
    content: @Composable () -> Unit
) {
    HealthColors.currentAccent = themeAccent

    val lightScheme = lightColorScheme(
        primary = themeAccent.primary,
        onPrimary = themeAccent.onPrimary,
        primaryContainer = themeAccent.lightPrimaryContainer,
        onPrimaryContainer = themeAccent.lightOnPrimaryContainer,
        secondary = HealthColors.SecondaryLight,
        onSecondary = HealthColors.OnSecondaryLight,
        secondaryContainer = HealthColors.SecondaryContainerLight,
        onSecondaryContainer = HealthColors.OnSecondaryContainerLight,
        tertiary = HealthColors.TertiaryLight,
        onTertiary = HealthColors.OnTertiaryLight,
        tertiaryContainer = HealthColors.TertiaryContainerLight,
        onTertiaryContainer = HealthColors.OnTertiaryContainerLight,
        background = HealthColors.BackgroundLight,
        onBackground = HealthColors.OnBackgroundLight,
        surface = HealthColors.SurfaceLight,
        onSurface = HealthColors.OnSurfaceLight,
        surfaceVariant = HealthColors.SurfaceVariantLight,
        onSurfaceVariant = HealthColors.OnSurfaceVariantLight,
        outline = HealthColors.OutlineLight,
        outlineVariant = HealthColors.OutlineVariantLight,
        error = HealthColors.ErrorLight,
        onError = HealthColors.OnErrorLight,
        errorContainer = HealthColors.ErrorContainerLight,
        onErrorContainer = HealthColors.OnErrorContainerLight,
        inverseSurface = HealthColors.SurfaceContainer,
        inverseOnSurface = HealthColors.OnSurfaceDark,
        inversePrimary = themeAccent.primaryGlow
    )

    val darkScheme = darkColorScheme(
        primary = themeAccent.primary,
        onPrimary = themeAccent.onPrimary,
        primaryContainer = themeAccent.primaryVariant,
        onPrimaryContainer = themeAccent.primaryContainer,
        secondary = HealthColors.Secondary,
        onSecondary = HealthColors.OnSecondary,
        secondaryContainer = HealthColors.SecondaryVariant,
        onSecondaryContainer = HealthColors.SecondaryContainer,
        tertiary = HealthColors.Tertiary,
        onTertiary = HealthColors.OnTertiary,
        tertiaryContainer = HealthColors.TertiaryContainer,
        onTertiaryContainer = HealthColors.OnTertiaryContainer,
        background = HealthColors.BackgroundDark,
        onBackground = HealthColors.OnBackgroundDark,
        surface = HealthColors.SurfaceDark,
        onSurface = HealthColors.OnSurfaceDark,
        surfaceVariant = HealthColors.SurfaceContainerHighest,
        onSurfaceVariant = HealthColors.OnSurfaceVariantDark,
        outline = HealthColors.OutlineDark,
        outlineVariant = HealthColors.OutlineVariantDark,
        error = HealthColors.Error,
        onError = HealthColors.OnError,
        errorContainer = HealthColors.ErrorContainer,
        onErrorContainer = HealthColors.OnErrorContainer,
        inverseSurface = HealthColors.SurfaceContainerHigh,
        inverseOnSurface = HealthColors.OnSurfaceDark,
        inversePrimary = themeAccent.primary
    )

    val colorScheme = if (darkTheme) darkScheme else lightScheme
    SystemBarsAppearance(darkTheme = darkTheme)

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalThemeAccent provides themeAccent,
        LocalAppLanguage provides language
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HealthTypography,
            content = content
        )
    }
}
