package com.emreuyar.pattern.ui.screens.profileScreen.consistency

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.InsightPeriod
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.components.PageTopBar
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.HabitConsistencyItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import kotlinx.collections.immutable.persistentListOf

@Composable
fun ConsistencyDetailScreen(
    onBack: () -> Unit,
    viewModel: ConsistencyDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ConsistencyDetailContent(
        uiState = uiState,
        onBack = onBack,
        onPeriodSelected = viewModel::onPeriodSelected
    )
}

/**
 * How reliably habits were completed in a period the user picks: the most consistent ones and
 * those that need attention.
 */
@Composable
private fun ConsistencyDetailContent(
    uiState: ConsistencyDetailUiState,
    onBack: () -> Unit,
    onPeriodSelected: (InsightPeriod) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(title = stringResource(R.string.insights_ranking_title), onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = Spacing.cardGap,
                end = Spacing.cardGap,
                top = Spacing.small,
                bottom = Spacing.large
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
        ) {
            item(key = "period") {
                PeriodSelector(selected = uiState.period, onSelected = onPeriodSelected)
            }
            // Without data the card would first say that nothing was scheduled.
            if (!uiState.isLoading) {
                item(key = "most_consistent") { MostConsistentCard(uiState.mostConsistent) }
                item(key = "needs_attention") { NeedsAttentionCard(uiState.needsAttention) }
            }
        }
    }
}

@Composable
private fun PeriodSelector(selected: InsightPeriod, onSelected: (InsightPeriod) -> Unit) {
    val periods = InsightPeriod.entries
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        periods.forEachIndexed { index, period ->
            SegmentedButton(
                selected = period == selected,
                onClick = { onSelected(period) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size),
                // The filled segment shows the selection, so the check mark would only crowd the label.
                icon = {}
            ) {
                Text(stringResource(period.labelRes))
            }
        }
    }
}

@get:StringRes
private val InsightPeriod.labelRes: Int
    get() = when (this) {
        InsightPeriod.WEEK -> R.string.insights_period_week
        InsightPeriod.MONTH -> R.string.insights_period_month
        InsightPeriod.QUARTER -> R.string.insights_period_quarter
    }

/** The habits completed most reliably. */
@Composable
private fun MostConsistentCard(habits: List<HabitConsistency>) {
    CardGroup(title = stringResource(R.string.insights_ranking_completed)) {
        // Until a habit was done, none of them is consistent yet.
        if (habits.isEmpty()) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_consistency_card_empty)) }
        } else {
            habits.forEach { habit -> HabitConsistencyItem(habit) }
        }
    }
}

/** The habits completed least reliably, so that they point out where to focus without judging. */
@Composable
private fun NeedsAttentionCard(habits: List<HabitConsistency>) {
    CardGroup(title = stringResource(R.string.insights_ranking_missed)) {
        if (habits.isEmpty()) {
            CardGroupText(stringResource(R.string.insights_top_missed_empty))
        } else {
            habits.forEach { habit ->
                HabitConsistencyItem(habit)
            }
        }
    }
}

private val PreviewHabits = persistentListOf(
    HabitConsistency(1, "Drink water", "💧", HabitPalette.SKY, completed = 28, scheduled = 30),
    HabitConsistency(2, "Read 20 pages", "📚", HabitPalette.BLUE, completed = 24, scheduled = 30),
    HabitConsistency(3, "Meditate", "🧘", HabitPalette.LAVENDER, completed = 8, scheduled = 17)
)

private val PreviewState = ConsistencyDetailUiState(
    mostConsistent = persistentListOf(PreviewHabits[0], PreviewHabits[1]),
    needsAttention = persistentListOf(PreviewHabits[2]),
    isLoading = false
)

@Preview(name = "Consistency details")
@Composable
private fun ConsistencyDetailPreview() = AppTheme(darkTheme = false) {
    ConsistencyDetailContent(PreviewState, onBack = {}, onPeriodSelected = {})
}

@Preview(name = "Consistency details, dark")
@Composable
private fun ConsistencyDetailDarkPreview() = AppTheme(darkTheme = true) {
    ConsistencyDetailContent(PreviewState, onBack = {}, onPeriodSelected = {})
}

@Preview(name = "Consistency details, empty")
@Composable
private fun ConsistencyDetailEmptyPreview() = AppTheme(darkTheme = false) {
    ConsistencyDetailContent(ConsistencyDetailUiState(isLoading = false), onBack = {}, onPeriodSelected = {})
}
