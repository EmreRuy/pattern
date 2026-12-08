package com.example.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.SectionHeader
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.utils.currentLocale
import java.time.DayOfWeek
import java.time.format.TextStyle
import kotlinx.collections.immutable.ImmutableList

/** Chooses the days a habit is scheduled on. */
@Composable
fun DaySelector(
    selectedDays: ImmutableList<DayOfWeek>,
    onDaysChange: (List<DayOfWeek>) -> Unit,
    modifier: Modifier = Modifier
) {
    val days = remember { DayOfWeek.entries }
    val locale = currentLocale()
    val selectedDaysSet = remember(selectedDays) { selectedDays.toSet() }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.small)) {
        SectionHeader(stringResource(R.string.add_days_label))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.small)
        ) {
            days.forEach { day ->
                val isSelected = day in selectedDaysSet
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .padding(Spacing.extraSmall)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else AppTheme.extendedColors.card
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable {
                            val updated = if (isSelected) selectedDays - day else selectedDays + day
                            onDaysChange(updated)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
