package com.emreuyar.pattern.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Faint circles behind the header and in the bottom-right corner. */
fun Modifier.detailCardBackdrop(color: Color): Modifier = drawWithCache {
    val topCenter = Offset(size.width - 75.dp.toPx(), 74.dp.toPx())
    val topRadius = 77.dp.toPx()
    val topBrush = Brush.verticalGradient(
        colors = listOf(color.copy(alpha = 0.07f), color.copy(alpha = 0f)),
        startY = 0f,
        endY = 60.dp.toPx()
    )
    val bottomCenter = Offset(size.width + 43.dp.toPx(), size.height + 27.dp.toPx())
    val bottomRadius = 104.dp.toPx()
    val bottomColor = color.copy(alpha = 0.05f)

    onDrawBehind {
        drawCircle(topBrush, topRadius, topCenter)
        drawCircle(bottomColor, bottomRadius, bottomCenter)
    }
}
