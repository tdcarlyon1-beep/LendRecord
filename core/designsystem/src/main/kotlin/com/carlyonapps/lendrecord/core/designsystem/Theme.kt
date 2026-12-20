package com.carlyonapps.lendrecord.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.carlyonapps.lendrecord.domain.model.DarkModePreference
import com.carlyonapps.lendrecord.domain.model.ThemeVariant

private val NavyDarkColors = darkColorScheme(
    primary = LendRecordColor.BrandTeal,
    onPrimary = LendRecordColor.DeepNavy,
    secondary = LendRecordColor.ProfessionalBlue,
    background = LendRecordColor.DeepNavy,
    onBackground = LendRecordColor.PrimaryLightText,
    surface = LendRecordColor.SecondaryNavy,
    onSurface = LendRecordColor.PrimaryLightText,
    surfaceVariant = LendRecordColor.ElevatedSurface,
    onSurfaceVariant = LendRecordColor.SecondaryLightText,
    error = LendRecordColor.Overdue,
)

private val NavyLightColors = lightColorScheme(
    primary = LendRecordColor.LightAccent,
    onPrimary = LendRecordColor.White,
    secondary = LendRecordColor.ProfessionalBlue,
    background = LendRecordColor.LightBackground,
    onBackground = LendRecordColor.LightPrimaryText,
    surface = LendRecordColor.LightCard,
    onSurface = LendRecordColor.LightPrimaryText,
    surfaceVariant = LendRecordColor.LightBorder,
    onSurfaceVariant = LendRecordColor.LightSecondaryText,
    error = LendRecordColor.Overdue,
)

private val MidnightDarkColors = darkColorScheme(
    primary = MidnightColor.DarkPrimary,
    onPrimary = MidnightColor.DarkBackground,
    secondary = MidnightColor.DarkSecondary,
    background = MidnightColor.DarkBackground,
    onBackground = MidnightColor.DarkOnBackground,
    surface = MidnightColor.DarkSurface,
    onSurface = MidnightColor.DarkOnBackground,
    surfaceVariant = MidnightColor.DarkElevatedSurface,
    onSurfaceVariant = MidnightColor.DarkOnSurfaceVariant,
    error = LendRecordColor.Overdue,
)

private val MidnightLightColors = lightColorScheme(
    primary = MidnightColor.LightPrimary,
    onPrimary = LendRecordColor.White,
    secondary = MidnightColor.LightPrimary,
    background = MidnightColor.LightBackground,
    onBackground = MidnightColor.LightOnBackground,
    surface = MidnightColor.LightCard,
    onSurface = MidnightColor.LightOnBackground,
    surfaceVariant = MidnightColor.LightBorder,
    onSurfaceVariant = MidnightColor.LightSecondaryText,
    error = LendRecordColor.Overdue,
)

private val SlateDarkColors = darkColorScheme(
    primary = SlateColor.DarkPrimary,
    onPrimary = SlateColor.DarkBackground,
    secondary = SlateColor.DarkSecondary,
    background = SlateColor.DarkBackground,
    onBackground = SlateColor.DarkOnBackground,
    surface = SlateColor.DarkSurface,
    onSurface = SlateColor.DarkOnBackground,
    surfaceVariant = SlateColor.DarkElevatedSurface,
    onSurfaceVariant = SlateColor.DarkOnSurfaceVariant,
    error = LendRecordColor.Overdue,
)

private val SlateLightColors = lightColorScheme(
    primary = SlateColor.LightPrimary,
    onPrimary = LendRecordColor.White,
    secondary = SlateColor.LightPrimary,
    background = SlateColor.LightBackground,
    onBackground = SlateColor.LightOnBackground,
    surface = SlateColor.LightCard,
    onSurface = SlateColor.LightOnBackground,
    surfaceVariant = SlateColor.LightBorder,
    onSurfaceVariant = SlateColor.LightSecondaryText,
    error = LendRecordColor.Overdue,
)

private val OceanDarkColors = darkColorScheme(
    primary = OceanColor.DarkPrimary,
    onPrimary = OceanColor.DarkBackground,
    secondary = OceanColor.DarkSecondary,
    background = OceanColor.DarkBackground,
    onBackground = OceanColor.DarkOnBackground,
    surface = OceanColor.DarkSurface,
    onSurface = OceanColor.DarkOnBackground,
    surfaceVariant = OceanColor.DarkElevatedSurface,
    onSurfaceVariant = OceanColor.DarkOnSurfaceVariant,
    error = LendRecordColor.Overdue,
)

private val OceanLightColors = lightColorScheme(
    primary = OceanColor.LightPrimary,
    onPrimary = LendRecordColor.White,
    secondary = OceanColor.LightPrimary,
    background = OceanColor.LightBackground,
    onBackground = OceanColor.LightOnBackground,
    surface = OceanColor.LightCard,
    onSurface = OceanColor.LightOnBackground,
    surfaceVariant = OceanColor.LightBorder,
    onSurfaceVariant = OceanColor.LightSecondaryText,
    error = LendRecordColor.Overdue,
)

private val LightProfessionalDarkColors = darkColorScheme(
    primary = LightProfessionalColor.DarkPrimary,
    onPrimary = LightProfessionalColor.DarkBackground,
    secondary = LightProfessionalColor.DarkSecondary,
    background = LightProfessionalColor.DarkBackground,
    onBackground = LightProfessionalColor.DarkOnBackground,
    surface = LightProfessionalColor.DarkSurface,
    onSurface = LightProfessionalColor.DarkOnBackground,
    surfaceVariant = LightProfessionalColor.DarkElevatedSurface,
    onSurfaceVariant = LightProfessionalColor.DarkOnSurfaceVariant,
    error = LendRecordColor.Overdue,
)

private val LightProfessionalLightColors = lightColorScheme(
    primary = LightProfessionalColor.LightPrimary,
    onPrimary = LendRecordColor.White,
    secondary = LightProfessionalColor.LightPrimary,
    background = LightProfessionalColor.LightBackground,
    onBackground = LightProfessionalColor.LightOnBackground,
    surface = LightProfessionalColor.LightCard,
    onSurface = LightProfessionalColor.LightOnBackground,
    surfaceVariant = LightProfessionalColor.LightBorder,
    onSurfaceVariant = LightProfessionalColor.LightSecondaryText,
    error = LendRecordColor.Overdue,
)

private fun colorSchemeFor(variant: ThemeVariant, useDarkTheme: Boolean): ColorScheme = when (variant) {
    ThemeVariant.NAVY -> if (useDarkTheme) NavyDarkColors else NavyLightColors
    ThemeVariant.MIDNIGHT -> if (useDarkTheme) MidnightDarkColors else MidnightLightColors
    ThemeVariant.SLATE -> if (useDarkTheme) SlateDarkColors else SlateLightColors
    ThemeVariant.OCEAN -> if (useDarkTheme) OceanDarkColors else OceanLightColors
    ThemeVariant.LIGHT_PROFESSIONAL -> if (useDarkTheme) LightProfessionalDarkColors else LightProfessionalLightColors
}

/** LendRecord's theming entry point (Part 23). [themeVariant] picks the named
 *  palette (NAVY is the original brand identity and the default); [darkMode]
 *  picks light/dark/follow-system, resolved here via [isSystemInDarkTheme]
 *  when set to SYSTEM. */
@Composable
fun LendRecordTheme(
    themeVariant: ThemeVariant = ThemeVariant.NAVY,
    darkMode: DarkModePreference = DarkModePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (darkMode) {
        DarkModePreference.SYSTEM -> isSystemInDarkTheme()
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }
    MaterialTheme(
        colorScheme = colorSchemeFor(themeVariant, useDarkTheme),
        typography = LendRecordTypography,
        shapes = LendRecordShapes,
        content = content,
    )
}
