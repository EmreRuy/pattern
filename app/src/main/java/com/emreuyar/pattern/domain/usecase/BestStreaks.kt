package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.StreakStat
import com.emreuyar.pattern.domain.streak.StreakCalculator
import java.time.LocalDate

/** How many of the longest streaks are listed. */
internal const val BestStreaksSize = 3

/** The habits with the longest streaks they ever had, the longest first. */
internal fun calculateBestStreaks(
    habits: List<Habit>,
    history: List<HabitDailyState>,
    today: LocalDate,
    streakCalculator: StreakCalculator
): List<StreakStat> {
    val historyByHabit = history.groupBy { it.habitId }
    return habits
        .map { habit -> habit to streakCalculator.calculate(habit, historyByHabit[habit.id].orEmpty(), today) }
        .filter { (_, streak) -> streak.longestStreak > 0 }
        .sortedByDescending { (_, streak) -> streak.longestStreak }
        .take(BestStreaksSize)
        .map { (habit, streak) ->
            StreakStat(
                name = habit.name,
                streakCount = streak.longestStreak,
                iconCode = habit.iconCode,
                colorHex = habit.accentColorHex
            )
        }
}
