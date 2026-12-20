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

/** Status colours used consistently across dashboard cards, chips and lists (Part 5.1 / 9). */
enum class LoanStatusTone { ACTIVE, DUE_SOON, OVERDUE, RETURNED, ARCHIVED }

fun LoanStatusTone.toColor(isDark: Boolean): Color = when (this) {
    LoanStatusTone.ACTIVE -> if (isDark) LendRecordColor.ProfessionalBlue else LendRecordColor.LightAccent
    LoanStatusTone.DUE_SOON -> LendRecordColor.Warning
    LoanStatusTone.OVERDUE -> LendRecordColor.Overdue
    LoanStatusTone.RETURNED -> LendRecordColor.Success
    LoanStatusTone.ARCHIVED -> LendRecordColor.Neutral
}
