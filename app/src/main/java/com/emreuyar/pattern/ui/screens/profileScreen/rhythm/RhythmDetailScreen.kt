package com.emreuyar.pattern.ui.screens.profileScreen.rhythm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import com.emreuyar.pattern.domain.model.DayCompletionRate
import com.emreuyar.pattern.domain.model.Rhythm
import com.emreuyar.pattern.domain.model.TimeOfDayAnalysis
import com.emreuyar.pattern.ui.components.PageTopBar
import com.emreuyar.pattern.ui.screens.profileScreen.components.ActiveDaysAnalysisCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.TimeOfDayCard
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
fun RhythmDetailScreen(
    onBack: () -> Unit,
    viewModel: RhythmDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RhythmDetailContent(uiState = uiState, onBack = onBack)
}

/** The time of day and the days of the week habits get done best on, one chart each. */
@Composable
private fun RhythmDetailContent(uiState: RhythmDetailUiState, onBack: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(title = stringResource(R.string.insights_rhythm_title), onBack = onBack) }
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
            // Without data the charts would first be empty and then grow.
            if (!uiState.isLoading) {
                item(key = "time_of_day") { TimeOfDayCard(uiState.rhythm.timeOfDay) }
                item(key = "days") { ActiveDaysAnalysisCard(uiState.rhythm.days) }
            }
        }
    }
}

private val PreviewState = RhythmDetailUiState(
    rhythm = Rhythm(
        days = ActiveDaysAnalysis(
            dailyRates = listOf(0.7f, 0.8f, 0.75f, 0.9f, 0.6f, 0.5f, 0.65f)
                .mapIndexed { index, rate -> DayCompletionRate(dayOfWeek = index + 1, rate = rate) }
                .toImmutableList(),
            worstDay = 6,
            worstDayGapPercent = 21
        ),
        timeOfDay = TimeOfDayAnalysis(persistentListOf(15, 8, 10, 3))
    ),
    isLoading = false
)

@Preview(name = "Rhythm details")
@Composable
private fun RhythmDetailPreview() = AppTheme(darkTheme = false) {
    RhythmDetailContent(PreviewState, onBack = {})
}

@Preview(name = "Rhythm details, dark")
@Composable
private fun RhythmDetailDarkPreview() = AppTheme(darkTheme = true) {
    RhythmDetailContent(PreviewState, onBack = {})
}
