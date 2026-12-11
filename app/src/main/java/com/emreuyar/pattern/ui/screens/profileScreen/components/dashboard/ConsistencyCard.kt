package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.utils.percentText
import kotlinx.collections.immutable.persistentListOf

/**
 * The habits completed most reliably in the last 30 days, ranked by how often they were done when
 * scheduled, so that new habits compete with old ones. The last item opens the consistency page:
 * the most consistent habits and those that need attention, in a period the user picks.
 */
@Composable
fun ConsistencyCard(
    uiState: ConsistencyUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_ranking_title)) {
        // Until a habit was done, none of them is consistent yet.
        if (uiState.topHabits.isEmpty()) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_consistency_card_empty)) }
        } else {
            uiState.topHabits.forEach { habit -> HabitConsistencyItem(habit) }
        }
        InsightLink(onClick = onClick)
    }
}

/** A habit with its consistency rate, as an item of a group. */
@Composable
internal fun HabitConsistencyItem(habit: HabitConsistency) {
    HabitInsightItem(
        name = habit.name,
        iconCode = habit.iconCode,
        colorHex = habit.colorHex,
        value = percentText(habit.rate)
    )
}

private val PreviewState = ConsistencyUiState(
    topHabits = persistentListOf(
        HabitConsistency(1, "Drink water", "💧", HabitPalette.SKY, completed = 28, scheduled = 30),
        HabitConsistency(2, "Read 20 pages", "📚", HabitPalette.BLUE, completed = 26, scheduled = 30),
        HabitConsistency(3, "Morning walk", "🚶", HabitPalette.SAGE, completed = 23, scheduled = 30)
    )
)

@Preview(name = "Consistency")
@Composable
private fun ConsistencyCardPreview() = AppTheme(darkTheme = false) {
    ConsistencyCard(PreviewState, onClick = {})
}

@Preview(name = "Consistency, dark")
@Composable
private fun ConsistencyCardDarkPreview() = AppTheme(darkTheme = true) {
    ConsistencyCard(PreviewState, onClick = {})
}

@Preview(name = "Consistency, empty")
@Composable
private fun ConsistencyCardEmptyPreview() = AppTheme(darkTheme = false) {
    ConsistencyCard(ConsistencyUiState(), onClick = {})
}
