package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.durationText
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.abs

/**
 * The time spent with the timer in the last 30 days, led by one large figure like the success
 * score, and the habits most of it went to, each an item of the group with its time.
 */
@Composable
fun TimeInvestedCard(uiState: TimeInvestedUiState, modifier: Modifier = Modifier) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_time_title)) {
        if (uiState.isEmpty) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_time_empty)) }
        } else {
            Total(minutes = uiState.totalMinutes, changePercent = uiState.changePercent)
            uiState.habits.forEach { habit ->
                HabitInsightItem(
                    name = habit.name,
                    iconCode = habit.iconCode,
                    colorHex = habit.colorHex,
                    value = durationText(habit.minutes)
                )
            }
        }
    }
}

@Composable
private fun Total(minutes: Int, changePercent: Int?) {
    CardGroupItem {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = durationText(minutes),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (changePercent != null) {
                InsightTrend(
                    change = changePercent,
                    text = stringResource(R.string.insights_trend_percent, signOf(changePercent), abs(changePercent))
                )
            }
        }
        Text(
            text = stringResource(R.string.insights_time_caption),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.supportingText
        )
    }
}

private fun signOf(value: Int): String = if (value < 0) "-" else "+"

private val PreviewState = TimeInvestedUiState(
    totalMinutes = 860,
    changePercent = 18,
    habits = persistentListOf(
        HabitTimeUiState(1, "Read 20 pages", "📚", HabitPalette.BLUE, minutes = 420),
        HabitTimeUiState(2, "Morning walk", "🚶", HabitPalette.SAGE, minutes = 300),
        HabitTimeUiState(3, "Meditate", "🧘", HabitPalette.LAVENDER, minutes = 140)
    )
)

@Preview(name = "Time invested")
@Composable
private fun TimeInvestedCardPreview() = AppTheme(darkTheme = false) {
    TimeInvestedCard(PreviewState)
}

@Preview(name = "Time invested, dark")
@Composable
private fun TimeInvestedCardDarkPreview() = AppTheme(darkTheme = true) {
    TimeInvestedCard(PreviewState)
}

@Preview(name = "Time invested, empty")
@Composable
private fun TimeInvestedCardEmptyPreview() = AppTheme(darkTheme = false) {
    TimeInvestedCard(TimeInvestedUiState())
}
