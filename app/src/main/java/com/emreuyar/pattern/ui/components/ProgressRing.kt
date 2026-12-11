package com.emreuyar.pattern.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/** Draws a ring along the inside of the bounds, filled clockwise from the top by [progress]. */
fun Modifier.progressRing(
    color: Color,
    trackColor: Color,
    strokeWidth: Dp,
    progress: () -> Float
): Modifier = drawBehind {
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
    val radius = (size.minDimension - stroke.width) / 2
    drawCircle(trackColor, radius = radius, style = stroke)

    // A round cap would leave a dot at zero progress.
    val sweepAngle = progress() * 360f
    if (sweepAngle > 0f) {
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = center - Offset(radius, radius),
            size = Size(radius * 2, radius * 2),
            style = stroke
        )
    }
}
