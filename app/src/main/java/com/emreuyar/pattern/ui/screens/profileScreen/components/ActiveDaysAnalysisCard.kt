package com.emreuyar.pattern.ui.screens.profileScreen.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ChartColumn
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ColumnChart
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.ui.utils.resourceLocale
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * How reliably habits are completed on each day of the week, with a note on how the week holds up.
 * The bars stay neutral and only the best days are drawn in the app's accent, so that the eye goes
 * to what went well. The weakest day is named in the note instead of being marked in red.
 */
@Composable
fun ActiveDaysAnalysisCard(
    analysis: ActiveDaysAnalysis,
    modifier: Modifier = Modifier
) {
    val locale = currentLocale()

    CardGroup(modifier = modifier, title = stringResource(R.string.insights_active_days_title)) {
        CardGroupItem {
            ColumnChart(
                columns = analysis.dailyRates.map { day ->
                    ChartColumn(
                        label = DayOfWeek.of(day.dayOfWeek).getDisplayName(TextStyle.NARROW, locale),
                        fraction = day.rate,
                        isBest = day.dayOfWeek in analysis.bestDays,
                        // Only a weak day that stands out is set apart, the one the note below names.
                        isEmphasized = day.dayOfWeek == analysis.worstDay && analysis.worstDayGapPercent != null
                    )
                }
            )
        }
        CardGroupText(noteText(ActiveDaysNote.of(analysis)))
    }
}

@Composable
private fun noteText(note: ActiveDaysNote): String = when (note) {
    // Without it, empty columns would leave the user guessing what they are waiting for.
    ActiveDaysNote.Collecting -> stringResource(R.string.insights_active_days_none)
    is ActiveDaysNote.WeakDay -> weakDayText(note.day, note.gapPoints)
    ActiveDaysNote.Balanced -> stringResource(R.string.insights_active_days_balanced)
}

/** Names the weakest [day] and how many percentage points it falls below the week's average. */
@Composable
internal fun weakDayText(day: DayOfWeek, gapPoints: Int): String = stringResource(
    R.string.insights_active_days_message,
    day.getDisplayName(TextStyle.FULL, resourceLocale()),
    gapPoints
)
