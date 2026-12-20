package com.carlyonapps.lendrecord.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LendRecordDarkColors = darkColorScheme(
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

private val LendRecordLightColors = lightColorScheme(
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

/** LendRecord Navy theme — the default, strongest brand identity (Part 23).
 *  Additional named themes (Midnight/Slate/Ocean/Light Professional) are a
 *  Phase 4 item — see IMPLEMENTATION_STATUS.md — but plug into this same seam. */
@Composable
fun LendRecordTheme(
    useDarkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = if (useDarkTheme) LendRecordDarkColors else LendRecordLightColors
    MaterialTheme(
        colorScheme = colors,
        typography = LendRecordTypography,
        shapes = LendRecordShapes,
        content = content,
    )
}
