package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.usecase.HabitSummary
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.theme.valueCaption
import com.emreuyar.pattern.ui.utils.resourceLocale

/** Sums up today's progress below the list of all habits. */
@Composable
fun HabitSummaryBar(summary: HabitSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = Spacing.extraLarge, vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            SummaryItem(stringResource(R.string.habit_list_total), summary.total.toString())
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            SummaryItem(stringResource(R.string.habit_list_done_today), summary.completed.toString())
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
            SummaryItem(stringResource(R.string.habit_list_xp_today), "+${summary.dailyXP}")
        }
    }
}

@Composable
private fun SummaryItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.emphasized()
        )
        Text(
            text = label.uppercase(resourceLocale()),
            style = MaterialTheme.typography.valueCaption,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
}
