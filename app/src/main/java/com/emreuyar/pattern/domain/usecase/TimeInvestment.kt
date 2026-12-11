package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.HabitTime
import com.emreuyar.pattern.domain.model.TimeInvestment
import java.time.LocalDate
import kotlinx.collections.immutable.toImmutableList

/** How many habits the time invested lists at most. */
private const val TopHabitsSize = 3

/**
 * The time spent with the timer in the last [ConsistencyWindowDays] days, compared with the same
 * number of days before, and the habits most of it went to. Time counts on the day it was spent,
 * whether or not the habit was finished then, and a session that is still running is left out.
 */
internal fun calculateTimeInvestment(
    habits: List<Habit>,
    history: List<HabitDailyState>,
    today: LocalDate
): TimeInvestment {
    val recentPeriod = today.minusDays(ConsistencyWindowDays - 1)..today
    val previousPeriod = recentPeriod.start.minusDays(ConsistencyWindowDays)..recentPeriod.start.minusDays(1)
    val habitsById = habits.associateBy { it.id }

    val recentTimeByHabit = mutableMapOf<Int, Long>()
    var previousTotalMs = 0L
    history.forEach { state ->
        if (state.habitId !in habitsById || state.accumulatedTimeMs <= 0L) return@forEach
        val date = LocalDate.parse(state.date)
        when (date) {
            in recentPeriod -> recentTimeByHabit.merge(state.habitId, state.accumulatedTimeMs, Long::plus)
            in previousPeriod -> previousTotalMs += state.accumulatedTimeMs
        }
    }

    val topHabits = recentTimeByHabit.entries
        .sortedByDescending { it.value }
        .take(TopHabitsSize)
        .map { (habitId, timeMs) ->
            val habit = habitsById.getValue(habitId)
            HabitTime(habit.id, habit.name, habit.iconCode, habit.accentColorHex, timeMs)
        }
        .toImmutableList()

    return TimeInvestment(
        totalMs = recentTimeByHabit.values.sum(),
        previousTotalMs = previousTotalMs,
        topHabits = topHabits
    )
}
