package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.listTitle
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.ui.utils.habitFrequencyText
import com.emreuyar.pattern.utils.toFullDisplayName
import java.time.DayOfWeek
import java.time.format.TextStyle
import kotlinx.collections.immutable.ImmutableList

/** Keeps the days from growing out of proportion on wide screens. */
private val MaxDaySize = 44.dp

/** Chooses the days a habit is scheduled on, and sums them up or asks for one if there are none. */
@Composable
fun DaySelector(selectedDays: ImmutableList<DayOfWeek>, onDayToggle: (DayOfWeek) -> Unit) {
    CardGroup(title = stringResource(R.string.add_days_label)) {
        Surface(shape = MaterialTheme.shapes.extraSmall, color = AppTheme.extendedColors.card) {
            Column(
                modifier = Modifier.padding(vertical = Spacing.large),
                verticalArrangement = Arrangement.spacedBy(Spacing.large)
            ) {
                ScheduleSummary(selectedDays)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.medium)
                ) {
                    DayOfWeek.entries.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = Spacing.extraSmall),
                            contentAlignment = Alignment.Center
                        ) {
                            DayToggle(
                                day = day,
                                isSelected = day in selectedDays,
                                onToggle = { onDayToggle(day) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleSummary(selectedDays: ImmutableList<DayOfWeek>) {
    val isMissing = selectedDays.isEmpty()
    Text(
        text = if (isMissing) stringResource(R.string.add_error_days) else habitFrequencyText(selectedDays),
        modifier = Modifier.padding(horizontal = Spacing.content),
        style = MaterialTheme.typography.listTitle,
        color = with(MaterialTheme.colorScheme) { if (isMissing) error else onSurface }
    )
}

/**
 * A day that is selected is filled in ink, the monochrome way of showing a choice. The app's accent
 * is kept for progress, so that a selected day is never mistaken for a completed one.
 */
@Composable
private fun DayToggle(day: DayOfWeek, isSelected: Boolean, onToggle: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val locale = currentLocale()
    val fullName = day.toFullDisplayName(locale)
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.surfaceVariant.copy(alpha = 0.5f),
        label = "dayContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
        label = "dayContent"
    )

    Box(
        modifier = Modifier
            .widthIn(max = MaxDaySize)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(containerColor)
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = fullName },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.getDisplayName(TextStyle.NARROW, locale),
            // The full name is read instead.
            modifier = Modifier.clearAndSetSemantics { },
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
