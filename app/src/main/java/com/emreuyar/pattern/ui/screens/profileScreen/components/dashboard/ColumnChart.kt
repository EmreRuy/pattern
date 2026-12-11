package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.supportingText

private val ChartHeight = 140.dp
private val ColumnWidth = 10.dp

/**
 * A column of a [ColumnChart], filled to [fraction] between 0 and 1. The [isBest] columns are the
 * only ones in the app's accent, and an [isEmphasized] label is set in ink and bold.
 */
@Immutable
internal data class ChartColumn(
    val label: String,
    val fraction: Float,
    val isBest: Boolean,
    val isEmphasized: Boolean = false
)

/**
 * Neutral columns side by side, of which only the best are drawn in the app's accent, so that the
 * eye goes to what went well.
 */
@Composable
internal fun ColumnChart(columns: List<ChartColumn>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(ChartHeight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        columns.forEach { column -> ChartColumnItem(column, Modifier.weight(1f)) }
    }
}

@Composable
private fun ChartColumnItem(column: ChartColumn, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val accent = AppTheme.extendedColors.accent
    val fillColor = if (column.isBest) accent.deep else colors.outlineVariant
    val labelColor = when {
        column.isBest -> accent.content
        column.isEmphasized -> colors.onSurface
        else -> colors.supportingText
    }
    val fraction by animateFloatAsState(
        targetValue = column.fraction,
        animationSpec = tween(durationMillis = 1000),
        label = "ColumnHeight"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .width(ColumnWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colors.onSurface.copy(alpha = 0.05f))
            )
            Box(
                modifier = Modifier
                    .width(ColumnWidth)
                    // A sliver stays visible, so that an empty column still reads as a column.
                    .fillMaxHeight(fraction.coerceIn(0.05f, 1f))
                    .clip(CircleShape)
                    .background(fillColor)
            )
        }
        Spacer(Modifier.height(Spacing.medium))
        Text(
            text = column.label,
            style = MaterialTheme.typography.labelMedium.emphasized(column.isEmphasized),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
