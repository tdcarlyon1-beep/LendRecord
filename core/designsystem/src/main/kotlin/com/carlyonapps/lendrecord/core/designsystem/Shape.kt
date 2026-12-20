package com.carlyonapps.lendrecord.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val LendRecordShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp()),
    small = RoundedCornerShape(10.dp()),
    medium = RoundedCornerShape(14.dp()),
    large = RoundedCornerShape(20.dp()),
    extraLarge = RoundedCornerShape(28.dp()),
)

// small local helper so this file has no cross-module Dp import surprises
private fun Int.dp() = androidx.compose.ui.unit.Dp(this.toFloat())
