package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.progressTrack

private val MeterHeight = 8.dp
private val SegmentGap = 4.dp
private const val FillMillis = 900

/** The levels from the lowest up, with the share of the meter each of them takes. */
private val Segments = SuccessLevel.entries.reversed().zipWithNext { level, next ->
    level.minRate..next.minRate
} + (SuccessLevel.ELITE.minRate..1f)

/**
 * A bar split into the [SuccessLevel]s, as wide as the rates they span, that fills up to the
 * [rate]. It shows at a glance how far the rate is into its level and how far the next one is.
 */
@Composable
fun SuccessLevelMeter(rate: Float, modifier: Modifier = Modifier) {
    val fill = remember { Animatable(0f) }
    LaunchedEffect(rate) {
        fill.animateTo(rate.coerceIn(0f, 1f), tween(FillMillis, easing = FastOutSlowInEasing))
    }
    val trackColor = MaterialTheme.colorScheme.progressTrack
    // Deep enough to read on cards in both themes.
    val fillColor = AppTheme.extendedColors.accent.deep

    Canvas(
        modifier
            .fillMaxWidth()
            .height(MeterHeight)
    ) {
        val gap = SegmentGap.toPx()
        val usableWidth = size.width - gap * (Segments.size - 1)
        val cornerRadius = CornerRadius(size.height / 2)
        var left = 0f

        Segments.forEach { range ->
            val width = usableWidth * (range.endInclusive - range.start)
            drawRoundRect(trackColor, Offset(left, 0f), Size(width, size.height), cornerRadius)

            val filledShare = ((fill.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
            if (filledShare > 0f) {
                drawRoundRect(fillColor, Offset(left, 0f), Size(width * filledShare, size.height), cornerRadius)
            }
            left += width + gap
        }
    }
}
