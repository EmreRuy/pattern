package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters

enum class ActivityDayStatus { COMPLETED, EMPTY, FUTURE }

/**
 * One Monday-to-Sunday column of the activity grid.
 * [startingMonth] is set only on the first full week of a month, where its label belongs.
 */
@Immutable
data class ActivityWeekUi(
    val startingMonth: Month?,
    val days: ImmutableList<ActivityDayStatus>
)

@Immutable
data class ActivityPulseUi(
    val weeks: ImmutableList<ActivityWeekUi>,
    val completedDays: Int
)

private const val HISTORY_WEEKS = 53

/**
 * Builds the last year of activity, oldest week first and ending with the week of [today].
 * Completions before [startDate] are ignored, matching the streak calculation.
 */
fun buildActivityPulse(
    completedDates: Set<String>,
    startDate: LocalDate,
    today: LocalDate
): ActivityPulseUi {
    val firstMonday = today
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .minusWeeks(HISTORY_WEEKS - 1L)

    fun statusOf(date: LocalDate) = when {
        date > today -> ActivityDayStatus.FUTURE
        date >= startDate && date.toString() in completedDates -> ActivityDayStatus.COMPLETED
        else -> ActivityDayStatus.EMPTY
    }

    val weeks = List(HISTORY_WEEKS) { weekIndex ->
        val monday = firstMonday.plusWeeks(weekIndex.toLong())
        ActivityWeekUi(
            startingMonth = monday.month.takeIf { monday.dayOfMonth <= DayOfWeek.entries.size },
            days = DayOfWeek.entries
                .map { day -> statusOf(monday.plusDays(day.ordinal.toLong())) }
                .toImmutableList()
        )
    }.toImmutableList()

    return ActivityPulseUi(
        weeks = weeks,
        completedDays = weeks.sumOf { week -> week.days.count { it == ActivityDayStatus.COMPLETED } }
    )
}
