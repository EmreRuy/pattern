package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.screens.profileScreen.components.weakDayText
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.utils.labelRes
import com.emreuyar.pattern.ui.utils.percentText
import com.emreuyar.pattern.ui.utils.resourceLocale
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * When habits get done best, in two figures side by side: the time of day and the day of the week.
 * The weakest day is named below, as on the active days it sums up, and the last item opens both
 * charts. Until neither is known, a message tells how to find them.
 */
@Composable
fun RhythmCard(
    uiState: RhythmUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_rhythm_title)) {
        if (uiState.isEmpty) {
            CardGroupItem { CardEmptyMessage(stringResource(R.string.insights_rhythm_empty)) }
        } else {
            InsightRow {
                BestTime(uiState, Modifier.weight(1f))
                BestDay(uiState, Modifier.weight(1f))
            }
            if (uiState.weakDay != null && uiState.weakDayGapPercent != null) {
                CardGroupText(weakDayText(uiState.weakDay, uiState.weakDayGapPercent))
            }
        }
        InsightLink(onClick = onClick)
    }
}

@Composable
private fun BestTime(uiState: RhythmUiState, modifier: Modifier = Modifier) {
    val bestTime = uiState.bestTime
    InsightFigure(
        label = stringResource(R.string.insights_rhythm_best_time),
        value = bestTime?.let { stringResource(it.labelRes) } ?: stringResource(R.string.insights_rhythm_unknown),
        caption = if (bestTime != null) {
            stringResource(R.string.insights_rhythm_time_share, percentText(uiState.bestTimeShare))
        } else {
            stringResource(R.string.insights_rhythm_collecting, uiState.timedCompletions, uiState.requiredCompletions)
        },
        modifier = modifier
    )
}

@Composable
private fun BestDay(uiState: RhythmUiState, modifier: Modifier = Modifier) {
    val bestDay = uiState.bestDay
    InsightFigure(
        label = stringResource(R.string.insights_rhythm_best_day),
        value = bestDay?.getDisplayName(TextStyle.FULL, resourceLocale())
            ?: stringResource(R.string.insights_rhythm_unknown),
        caption = bestDay?.let {
            stringResource(R.string.insights_rhythm_day_rate, percentText(uiState.bestDayRate))
        },
        modifier = modifier
    )
}

private val PreviewState = RhythmUiState(
    bestTime = TimePeriod.MORNING,
    bestTimeShare = 0.42f,
    timedCompletions = 36,
    requiredCompletions = 10,
    bestDay = DayOfWeek.THURSDAY,
    bestDayRate = 0.88f,
    weakDay = DayOfWeek.SATURDAY,
    weakDayGapPercent = 23
)

@Preview(name = "Rhythm")
@Composable
private fun RhythmCardPreview() = AppTheme(darkTheme = false) {
    RhythmCard(PreviewState, onClick = {})
}

@Preview(name = "Rhythm, dark")
@Composable
private fun RhythmCardDarkPreview() = AppTheme(darkTheme = true) {
    RhythmCard(PreviewState, onClick = {})
}

@Preview(name = "Rhythm, collecting")
@Composable
private fun RhythmCardCollectingPreview() = AppTheme(darkTheme = false) {
    RhythmCard(
        RhythmUiState(timedCompletions = 3, requiredCompletions = 10, bestDay = DayOfWeek.MONDAY, bestDayRate = 0.6f),
        onClick = {}
    )
}

@Preview(name = "Rhythm, empty")
@Composable
private fun RhythmCardEmptyPreview() = AppTheme(darkTheme = false) {
    RhythmCard(RhythmUiState(), onClick = {})
}
