package com.carlyonapps.lendrecord.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RoundRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * The LendRecord mark: two overlapping rounded "tags" — one lent out, one
 * borrowed in — drawn with precise geometry rather than a monogram crammed
 * into a square (Part 3.4/3.5). Reused on the splash screen, the About
 * screen, and as the basis for the exported launcher icon drawables.
 */
@Composable
fun LendRecordLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(96.dp)) {
        val tagSize = Size(size.width * 0.56f, size.height * 0.56f)
        val corner = CornerRadius(size.width * 0.16f)

        rotate(degrees = -18f, pivot = center) {
            drawRoundRect(
                color = LendRecordColor.BrandTeal,
                topLeft = Offset(center.x - tagSize.width * 0.78f, center.y - tagSize.height * 0.78f),
                size = tagSize,
                cornerRadius = corner,
            )
        }
        rotate(degrees = 18f, pivot = center) {
            drawRoundRect(
                color = LendRecordColor.BrightTeal,
                topLeft = Offset(center.x - tagSize.width * 0.22f, center.y - tagSize.height * 0.22f),
                size = tagSize,
                cornerRadius = corner,
            )
        }
    }
}
