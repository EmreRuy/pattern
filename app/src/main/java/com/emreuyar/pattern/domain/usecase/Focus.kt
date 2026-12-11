package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.TimePeriod
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

/** How many days the patterns of single habits look back on: eight weeks, so each weekday counts. */
internal const val PatternWindowDays = 56L

/** How often a day of the week has to have been due before it can be called weak. */
private const val MinDueWeekdays = 3

/** How far below the habit's own rate a day of the week has to be to be called weak. */
private const val MinWeakDayGap = 0.2f

/**
 * Advice on the habit that needs attention most, the first of [needsAttention], from its weakest
 * day and the [bestTime] of the user. The best time is only advised if the habit is not already
 * done mostly then, in the [zone] of the user. Null if there is no such habit, or nothing to base
 * advice on.
 */
internal fun calculateFocus(
    needsAttention: List<HabitConsistency>,
    habits: List<Habit>,
    history: List<HabitDailyState>,
    completedDates: Map<Int, Set<LocalDate>>,
    today: LocalDate,
    zone: ZoneId,
    bestTime: TimePeriod?
): Focus? {
    val consistency = needsAttention.firstOrNull() ?: return null
    val habit = habits.firstOrNull { it.id == consistency.habitId } ?: return null
    val weakDay = weakDayOf(habit, completedDates[habit.id].orEmpty(), today)
    val timeToTry = bestTime?.takeIf { it != calculateTimeOfDay(listOf(habit), history, zone).bestPeriod }
    if (weakDay == null && timeToTry == null) return null
    return Focus(habit = consistency, weakDay = weakDay, bestTime = timeToTry)
}

/**
 * The day of the week the habit was missed on most in the last [PatternWindowDays] days, if it
 * was due on it often enough and is clearly below the habit's own rate.
 */
internal fun weakDayOf(habit: Habit, completedDates: Set<LocalDate>, today: LocalDate): DayOfWeek? {
    val due = IntArray(DayOfWeek.entries.size)
    val done = IntArray(DayOfWeek.entries.size)
    habit.dueDaysBefore(today, PatternWindowDays).forEach { date ->
        val index = date.dayOfWeek.ordinal
        due[index]++
        if (date in completedDates) done[index]++
    }
    val totalDue = due.sum()
    if (totalDue == 0) return null

    fun rateOf(index: Int) = done[index].toFloat() / due[index]
    val weakest = due.indices
        .filter { due[it] >= MinDueWeekdays }
        .minByOrNull(::rateOf)
        ?: return null
    val overallRate = done.sum().toFloat() / totalDue
    return DayOfWeek.entries[weakest].takeIf { overallRate - rateOf(weakest) >= MinWeakDayGap }
}
