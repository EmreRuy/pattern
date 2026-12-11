package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.TimeOfDayAnalysis
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.utils.labelRes
import kotlinx.collections.immutable.persistentListOf

/**
 * How the completions with a known time spread over the day, in columns like those of the active
 * days, the best time of day in the app's accent. Below, a note tells how many they are or, until
 * there are enough of them, how many are still needed.
 */
@Composable
fun TimeOfDayCard(analysis: TimeOfDayAnalysis, modifier: Modifier = Modifier) {
    val bestPeriod = analysis.bestPeriod

    CardGroup(modifier = modifier, title = stringResource(R.string.insights_time_of_day_title)) {
        CardGroupItem {
            ColumnChart(
                columns = TimePeriod.entries.map { period ->
                    ChartColumn(
                        label = stringResource(period.labelRes),
                        fraction = analysis.shareOf(period),
                        isBest = period == bestPeriod
                    )
                }
            )
        }
        CardGroupText(
            if (analysis.isReliable) {
                stringResource(R.string.insights_time_of_day_caption, analysis.total)
            } else {
                stringResource(
                    R.string.insights_time_of_day_collecting,
                    TimeOfDayAnalysis.MinCompletions,
                    analysis.total
                )
            }
        )
    }
}

@Preview(name = "Time of day")
@Composable
private fun TimeOfDayCardPreview() = AppTheme(darkTheme = false) {
    TimeOfDayCard(TimeOfDayAnalysis(persistentListOf(15, 8, 10, 3)))
}

@Preview(name = "Time of day, collecting")
@Composable
private fun TimeOfDayCardCollectingPreview() = AppTheme(darkTheme = true) {
    TimeOfDayCard(TimeOfDayAnalysis(persistentListOf(2, 1, 0, 0)))
}
