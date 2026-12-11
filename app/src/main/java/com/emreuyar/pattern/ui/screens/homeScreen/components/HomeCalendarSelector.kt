package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.emreuyar.pattern.domain.model.DayCompletion
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.utils.CalendarMathProvider
import com.emreuyar.pattern.domain.model.TimePeriod
import java.time.LocalDate
import kotlinx.collections.immutable.ImmutableMap

/**
 * Shows the selected day and the progress made on each day of its week.
 * The week follows the habit pager and is not swipeable itself.
 */
@Composable
fun HomeCalendarSelector(
    pagerState: PagerState,
    selectedDate: LocalDate,
    today: LocalDate,
    timePeriod: TimePeriod,
    completions: ImmutableMap<LocalDate, DayCompletion>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HomeDateHeader(
            selectedDate = selectedDate,
            today = today,
            timePeriod = timePeriod,
            completion = completions[selectedDate],
            modifier = Modifier.padding(start = Spacing.content, end = Spacing.content, bottom = Spacing.small)
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            userScrollEnabled = false,
            beyondViewportPageCount = 1,
            key = { it }
        ) { weekIndex ->
            WeekRow(
                monday = remember(weekIndex) { CalendarMathProvider.getMondayOfWeek(weekIndex) },
                selectedDate = selectedDate,
                today = today,
                completions = completions
            )
        }
    }
}

@Composable
private fun WeekRow(
    monday: LocalDate,
    selectedDate: LocalDate,
    today: LocalDate,
    completions: ImmutableMap<LocalDate, DayCompletion>
) {
    val dates = remember(monday) { CalendarMathProvider.getDatesForWeek(monday) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.medium, top = Spacing.small, end = Spacing.medium, bottom = Spacing.large)
    ) {
        dates.forEach { date ->
            CalendarDay(
                date = date,
                isSelected = date == selectedDate,
                isToday = date == today,
                // Upcoming days and days without habits have no progress to show.
                completion = completions[date]?.takeIf { date <= today && it.hasHabits },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
