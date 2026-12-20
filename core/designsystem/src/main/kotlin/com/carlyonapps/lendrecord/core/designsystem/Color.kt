package com.carlyonapps.lendrecord.core.designsystem

import androidx.compose.ui.graphics.Color

// LendRecord brand palette — Part 3.2 of the product spec.
object LendRecordColor {
    val DeepNavy = Color(0xFF101B2A)
    val SecondaryNavy = Color(0xFF19283B)
    val ElevatedSurface = Color(0xFF223248)
    val BrandTeal = Color(0xFF22C7B5)
    val BrightTeal = Color(0xFF36D6C2)
    val ProfessionalBlue = Color(0xFF5599E8)
    val White = Color(0xFFFFFFFF)
    val PrimaryLightText = Color(0xFFF2F5F8)
    val SecondaryLightText = Color(0xFFA9B5C4)
    val Success = Color(0xFF31B77A)
    val Warning = Color(0xFFF0AD4E)
    val Overdue = Color(0xFFE56B6F)
    val Neutral = Color(0xFF8D9AAA)

    // Light theme — designed deliberately, not an inversion of dark (Part 3.2).
    val LightBackground = Color(0xFFF4F6F9)
    val LightCard = Color(0xFFFFFFFF)
    val LightPrimaryText = Color(0xFF182333)
    val LightSecondaryText = Color(0xFF667487)
    val LightBorder = Color(0xFFE3E8EF)
    val LightAccent = Color(0xFF139F91)
}

// Additional named themes (Phase 4 / Part 23). Status colours (Success,
// Warning, Overdue, Neutral in LendRecordColor above) deliberately stay the
// same across every theme — "overdue" should always read the same colour
// regardless of which brand palette is active.

/** A cool, dramatic near-black with an indigo/violet accent. */
object MidnightColor {
    val DarkBackground = Color(0xFF0B0E1A)
    val DarkSurface = Color(0xFF141A2E)
    val DarkElevatedSurface = Color(0xFF1E2640)
    val DarkPrimary = Color(0xFF7C8CF8)
    val DarkSecondary = Color(0xFF4A5FD1)
    val DarkOnBackground = Color(0xFFEDEFFB)
    val DarkOnSurfaceVariant = Color(0xFFA6AED1)

    val LightBackground = Color(0xFFF3F4FB)
    val LightCard = Color(0xFFFFFFFF)
    val LightPrimary = Color(0xFF4A5FD1)
    val LightOnBackground = Color(0xFF1A1E33)
    val LightBorder = Color(0xFFE1E3F2)
    val LightSecondaryText = Color(0xFF5C6180)
}

/** A neutral grey-blue with a muted steel-blue accent — understated. */
object SlateColor {
    val DarkBackground = Color(0xFF16181D)
    val DarkSurface = Color(0xFF1E2127)
    val DarkElevatedSurface = Color(0xFF272B33)
    val DarkPrimary = Color(0xFF7FA6C9)
    val DarkSecondary = Color(0xFF5A7A96)
    val DarkOnBackground = Color(0xFFEAECEF)
    val DarkOnSurfaceVariant = Color(0xFF9AA3AD)

    val LightBackground = Color(0xFFF2F3F5)
    val LightCard = Color(0xFFFFFFFF)
    val LightPrimary = Color(0xFF3E6E92)
    val LightOnBackground = Color(0xFF202326)
    val LightBorder = Color(0xFFE0E3E7)
    val LightSecondaryText = Color(0xFF5F6973)
}

/** A coastal teal/aqua palette, brighter and cooler than the brand navy. */
object OceanColor {
    val DarkBackground = Color(0xFF07202A)
    val DarkSurface = Color(0xFF0E2F3C)
    val DarkElevatedSurface = Color(0xFF15404F)
    val DarkPrimary = Color(0xFF3FD7D1)
    val DarkSecondary = Color(0xFF2F9FB8)
    val DarkOnBackground = Color(0xFFE7FAFA)
    val DarkOnSurfaceVariant = Color(0xFF9BCBD2)

    val LightBackground = Color(0xFFEEFAFA)
    val LightCard = Color(0xFFFFFFFF)
    val LightPrimary = Color(0xFF0E8E93)
    val LightOnBackground = Color(0xFF0B2A2E)
    val LightBorder = Color(0xFFD7EFEF)
    val LightSecondaryText = Color(0xFF4D7679)
}

/** A light-first corporate look — its "dark" variant is a softened grey-navy
 *  dim mode rather than the dramatic brand-navy dark theme. */
object LightProfessionalColor {
    val DarkBackground = Color(0xFF20242B)
    val DarkSurface = Color(0xFF2A2F38)
    val DarkElevatedSurface = Color(0xFF343A45)
    val DarkPrimary = Color(0xFF6E96C2)
    val DarkSecondary = Color(0xFF4C6E94)
    val DarkOnBackground = Color(0xFFEDEFF2)
    val DarkOnSurfaceVariant = Color(0xFF9FA7B1)

    val LightBackground = Color(0xFFFAFAFB)
    val LightCard = Color(0xFFFFFFFF)
    val LightPrimary = Color(0xFF2F4C72)
    val LightOnBackground = Color(0xFF1D2127)
    val LightBorder = Color(0xFFE6E7EA)
    val LightSecondaryText = Color(0xFF5C6672)
}

/** Status colours used consistently across dashboard cards, chips and lists (Part 5.1 / 9). */
enum class LoanStatusTone { ACTIVE, DUE_SOON, OVERDUE, RETURNED, ARCHIVED }

fun LoanStatusTone.toColor(isDark: Boolean): Color = when (this) {
    LoanStatusTone.ACTIVE -> if (isDark) LendRecordColor.ProfessionalBlue else LendRecordColor.LightAccent
    LoanStatusTone.DUE_SOON -> LendRecordColor.Warning
    LoanStatusTone.OVERDUE -> LendRecordColor.Overdue
    LoanStatusTone.RETURNED -> LendRecordColor.Success
    LoanStatusTone.ARCHIVED -> LendRecordColor.Neutral
}
