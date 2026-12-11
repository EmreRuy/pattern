package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.domain.model.DayCompletion
import com.emreuyar.pattern.ui.components.progressRing
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.progressTrack
import com.emreuyar.pattern.ui.utils.completionText
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.utils.toShortDisplayName
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val MinDaySize = 42.dp
private val RingStrokeWidth = 1.5.dp
private val RingGap = 2.5.dp

/** A day of the week strip, ringed by its [completion] unless that is null. */
@Composable
fun CalendarDay(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    completion: DayCompletion?,
    modifier: Modifier = Modifier
) {
    val locale = currentLocale()
    val spokenDate = remember(date, locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(date)
    }
    val spokenCompletion = completion?.let { completionText(it) }
    val isHighlighted = isSelected || isToday

    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = spokenDate
            selected = isSelected
            spokenCompletion?.let { stateDescription = it }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.extraSmall)
    ) {
        Text(
            text = date.dayOfWeek.toShortDisplayName(locale),
            style = MaterialTheme.typography.labelSmall.emphasized(isHighlighted),
            color = with(MaterialTheme.colorScheme) {
                if (isHighlighted) onBackground else onSurfaceVariant
            },
            maxLines = 1
        )
        DayNumber(
            dayOfMonth = date.dayOfMonth,
            isSelected = isSelected,
            completion = completion,
            isHighlighted = isHighlighted
        )
    }
}

@Composable
private fun DayNumber(
    dayOfMonth: Int,
    isSelected: Boolean,
    completion: DayCompletion?,
    isHighlighted: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val selection by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        label = "daySelection"
    )
    val progress by animateFloatAsState(
        targetValue = completion?.fraction ?: 0f,
        label = "dayProgress"
    )
    val numberColor by animateColorAsState(
        targetValue = if (isSelected) colors.onPrimary else colors.onBackground,
        label = "dayNumber"
    )
    val numberStyle = MaterialTheme.typography.bodyMedium.emphasized(isHighlighted)
    // Grows with the font size so that the number always fits inside the circle.
    val daySize = with(LocalDensity.current) { maxOf(MinDaySize, numberStyle.fontSize.toDp() * 2) }

    Box(
        modifier = Modifier
            .size(daySize)
            .selectionCircle(colors.primary) { selection }
            .then(
                if (completion != null) {
                    Modifier.progressRing(colors.primary, colors.progressTrack, RingStrokeWidth) { progress }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayOfMonth.toString(),
            style = numberStyle,
            color = numberColor,
            maxLines = 1
        )
    }
}

/** Fills the area inside the [progressRing]. */
private fun Modifier.selectionCircle(color: Color, selection: () -> Float): Modifier = drawBehind {
    val radius = size.minDimension / 2 - (RingStrokeWidth + RingGap).toPx()
    drawCircle(color, radius = radius, alpha = selection())
}
