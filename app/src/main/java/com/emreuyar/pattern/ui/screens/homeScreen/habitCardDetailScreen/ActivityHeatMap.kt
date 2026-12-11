package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.currentLocale
import java.time.DayOfWeek
import java.time.format.TextStyle as DateTextStyle

private val CellSize = 13.dp
private val CellGap = 5.dp
private val CellPitch = CellSize + CellGap
private val CellCornerRadius = 3.5.dp
private val MonthLabelSpacing = Spacing.medium
private val WeekdayColumnWidth = 30.dp

/** Room after the last week so that a month label starting there is not cut off. */
private val MinTrailingSpace = 24.dp

private val GridHeight = CellPitch * DayOfWeek.entries.size - CellGap

/**
 * Horizontally scrollable activity grid that opens at the current week, with the weekday
 * labels pinned next to it. [contentDescription] replaces the grid for accessibility services.
 */
@Composable
fun ActivityHeatMap(
    weeks: List<ActivityWeekUi>,
    completedColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val monthLabelHeight = with(LocalDensity.current) { labelStyle().lineHeight.toDp() }
    val headerHeight = monthLabelHeight + MonthLabelSpacing
    // The initial value is clamped to the end of the content on first layout.
    val scrollState = rememberScrollState(initial = Int.MAX_VALUE)

    Row(modifier.clearAndSetSemantics { this.contentDescription = contentDescription }) {
        WeekdayLabels(Modifier.padding(top = headerHeight))
        BoxWithConstraints(Modifier.weight(1f)) {
            WeekGrid(
                weeks = weeks,
                completedColor = completedColor,
                headerHeight = headerHeight,
                trailingSpace = trailingSpaceFor(maxWidth),
                modifier = Modifier.horizontalScroll(scrollState)
            )
        }
    }
}

/** Widens the trailing space so that only whole weeks are visible at the initial position. */
private fun trailingSpaceFor(viewportWidth: Dp): Dp {
    val wholeWeeks = ((viewportWidth - MinTrailingSpace + CellGap) / CellPitch)
        .toInt()
        .coerceAtLeast(1)
    return (viewportWidth - (CellPitch * wholeWeeks - CellGap)).coerceAtLeast(MinTrailingSpace)
}

@Composable
private fun WeekdayLabels(modifier: Modifier = Modifier) {
    val locale = currentLocale()
    Column(
        modifier = modifier.widthIn(min = WeekdayColumnWidth),
        verticalArrangement = Arrangement.spacedBy(CellGap)
    ) {
        DayOfWeek.entries.forEachIndexed { index, day ->
            Box(Modifier.height(CellSize)) {
                if (index % 2 == 0) {
                    Text(
                        text = day.getDisplayName(DateTextStyle.NARROW, locale),
                        modifier = Modifier.wrapContentHeight(unbounded = true),
                        style = labelStyle()
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekGrid(
    weeks: List<ActivityWeekUi>,
    completedColor: Color,
    headerHeight: Dp,
    trailingSpace: Dp,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = labelStyle()
    val locale = currentLocale()
    val monthLabels = remember(weeks, textMeasurer, labelStyle, locale) {
        weeks.map { week ->
            week.startingMonth?.let { month ->
                val label = month.getDisplayName(DateTextStyle.SHORT, locale)
                    .removeSuffix(".")
                    .uppercase(locale)
                textMeasurer.measure(label, labelStyle)
            }
        }
    }
    val inactiveColor = lerp(MaterialTheme.colorScheme.onSurface, completedColor, 0.5f)
    val emptyColor = inactiveColor.copy(alpha = 0.1f)
    val futureColor = inactiveColor.copy(alpha = 0.04f)

    Canvas(
        modifier.size(
            width = CellPitch * weeks.size - CellGap + trailingSpace,
            height = headerHeight + GridHeight
        )
    ) {
        val pitch = CellPitch.toPx()
        val cellSize = Size(CellSize.toPx(), CellSize.toPx())
        val cornerRadius = CornerRadius(CellCornerRadius.toPx())
        val gridTop = headerHeight.toPx()

        weeks.forEachIndexed { weekIndex, week ->
            val x = weekIndex * pitch
            monthLabels[weekIndex]?.let { drawText(it, topLeft = Offset(x, 0f)) }
            week.days.forEachIndexed { dayIndex, status ->
                drawRoundRect(
                    color = when (status) {
                        ActivityDayStatus.COMPLETED -> completedColor
                        ActivityDayStatus.EMPTY -> emptyColor
                        ActivityDayStatus.FUTURE -> futureColor
                    },
                    topLeft = Offset(x, gridTop + dayIndex * pitch),
                    size = cellSize,
                    cornerRadius = cornerRadius
                )
            }
        }
    }
}

@Composable
private fun labelStyle(): TextStyle =
    MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.supportingText)
