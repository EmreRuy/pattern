package com.emreuyar.pattern.ui.screens.profileScreen.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardNoteText
import com.emreuyar.pattern.ui.screens.profileScreen.StreakInsightUi
import com.emreuyar.pattern.ui.screens.profileScreen.StreakRecordUi
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.HabitInsightItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import kotlinx.collections.immutable.persistentListOf

/**
 * The records: the longest streaks of all time, as items like the habits of the consistency above,
 * and a note on what the longest one means. Where consistency tells how regular the last 30 days
 * were, these tell how far each habit has ever gone.
 */
@Composable
fun StreakPerformanceCard(
    bestStreaks: List<StreakRecordUi>,
    modifier: Modifier = Modifier,
    insight: StreakInsightUi? = null
) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_streak_title)) {
        if (bestStreaks.isEmpty()) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_streak_empty)) }
            return@CardGroup
        }
        bestStreaks.forEach { record ->
            HabitInsightItem(
                name = record.name,
                iconCode = record.iconCode,
                colorHex = record.colorHex,
                value = pluralStringResource(R.plurals.insights_streak_days, record.recordDays, record.recordDays)
            )
        }
        if (insight != null) StreakNote(insight)
    }
}

/** What the longest streak says about its habit. */
@Composable
private fun StreakNote(insight: StreakInsightUi) {
    val text = when (insight) {
        is StreakInsightUi.BeforeMilestone -> stringResource(insight.milestone.message, insight.habitName)
        is StreakInsightUi.Automatic -> stringResource(R.string.insights_streak_automatic, insight.habitName)
    }
    CardGroupItem { CardNoteText(text) }
}

private val PreviewStreaks = persistentListOf(
    StreakRecordUi("Drink water", "💧", HabitPalette.SKY, recordDays = 800),
    StreakRecordUi("Morning walk", "🚶", HabitPalette.SAGE, recordDays = 442),
    StreakRecordUi("No sugar", "🍬", HabitPalette.BLUE, recordDays = 370)
)

@Preview(name = "Longest streaks")
@Composable
private fun StreakPerformanceCardPreview() = AppTheme(darkTheme = false) {
    StreakPerformanceCard(
        bestStreaks = PreviewStreaks,
        insight = StreakInsightUi.Automatic(habitName = "Drink water")
    )
}

@Preview(name = "Longest streaks, dark")
@Composable
private fun StreakPerformanceCardDarkPreview() = AppTheme(darkTheme = true) {
    StreakPerformanceCard(
        bestStreaks = PreviewStreaks,
        insight = StreakInsightUi.Automatic(habitName = "Drink water")
    )
}

@Preview(name = "Longest streaks, empty")
@Composable
private fun StreakPerformanceCardEmptyPreview() = AppTheme(darkTheme = false) {
    StreakPerformanceCard(persistentListOf())
}
