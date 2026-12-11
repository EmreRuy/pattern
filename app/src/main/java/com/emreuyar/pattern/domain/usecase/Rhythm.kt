package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.ActiveDaysAnalysis
import com.emreuyar.pattern.domain.model.DayCompletionRate
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.Rhythm
import com.emreuyar.pattern.domain.model.TimeOfDayAnalysis
import com.emreuyar.pattern.domain.model.TimePeriod
import kotlinx.collections.immutable.toImmutableList
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/** How far below the week's average a day must be to be named as the weakest one. */
internal const val MinWeakDayGapPoints = 10

/** When habits get done: on which days of the week, and at which time of day. */
internal fun calculateRhythm(
    habits: List<Habit>,
    history: List<HabitDailyState>,
    completedDates: Map<Int, Set<LocalDate>>,
    today: LocalDate,
    zone: ZoneId
) = Rhythm(
    days = calculateActiveDays(habits, completedDates, today),
    timeOfDay = calculateTimeOfDay(habits, history, zone)
)

/**
 * How many habits were completed in each part of the day, in the [zone] of the user. Only
 * completions with a known time count, which are those made on the habit's own day.
 */
internal fun calculateTimeOfDay(
    habits: List<Habit>,
    history: List<HabitDailyState>,
    zone: ZoneId
): TimeOfDayAnalysis {
    val habitIds = habits.mapTo(HashSet()) { it.id }
    val counts = IntArray(TimePeriod.entries.size)
    history.forEach { state ->
        val completedAt = state.completedAtMs
        if (!state.isCompleted || completedAt == null || state.habitId !in habitIds) return@forEach
        val time = Instant.ofEpochMilli(completedAt).atZone(zone).toLocalTime()
        counts[TimePeriod.of(time).ordinal]++
    }
    return TimeOfDayAnalysis(counts.toList().toImmutableList())
}

/**
 * How reliably habits were completed on each day of the week since they started, and the
 * weakest day if it is at least [MinWeakDayGapPoints] percentage points below the average of the
 * whole week.
 */
internal fun calculateActiveDays(
    habits: List<Habit>,
    completedDatesMap: Map<Int, Set<LocalDate>>,
    today: LocalDate
): ActiveDaysAnalysis {
    val scheduledCounts = IntArray(7)
    val completedCounts = IntArray(7)
    
    habits.forEach { habit ->
        val startDate = habit.startDate
        
        for (dayOfWeek in 1..7) {
            val dayIdx = dayOfWeek - 1
            if (DayOfWeek.of(dayOfWeek) in habit.scheduledDays) {
                scheduledCounts[dayIdx] += countOccurrencesOfDayOfWeek(startDate, today, dayOfWeek)
            }
        }

        // Only completions on the habit's own days count, so that no day is done more often than scheduled.
        completedDatesMap[habit.id]?.forEach { date ->
            val dayIdx = date.dayOfWeek.value - 1
            if (date.dayOfWeek in habit.scheduledDays && date in startDate..today) {
                completedCounts[dayIdx]++
            }
        }
    }

    val dailyRates = (0..6).map { i ->
        val rate = if (scheduledCounts[i] > 0) {
            completedCounts[i].toFloat() / scheduledCounts[i]
        } else 0f
        DayCompletionRate(i + 1, rate)
    }

    val worstDay = dailyRates
        .filter { scheduledCounts[it.dayOfWeek - 1] > 0 }
        .minByOrNull { it.rate }
    // Weighted by how often each day was scheduled, so that a day without habits does not pull it down.
    val averageRate = scheduledCounts.sum().takeIf { it > 0 }?.let { completedCounts.sum().toFloat() / it }
    val worstDayGapPoints = if (worstDay != null && averageRate != null) {
        ((averageRate - worstDay.rate) * 100).roundToInt().takeIf { it >= MinWeakDayGapPoints }
    } else null

    return ActiveDaysAnalysis(
        dailyRates = dailyRates.toImmutableList(),
        worstDay = worstDay?.dayOfWeek,
        worstDayGapPercent = worstDayGapPoints
    )
}

private fun countOccurrencesOfDayOfWeek(start: LocalDate, end: LocalDate, dayOfWeek: Int): Int {
    if (start.isAfter(end)) return 0
    val daysBetween = ChronoUnit.DAYS.between(start, end.plusDays(1)).toInt()
    val fullWeeks = daysBetween / 7
    val remainingDays = daysBetween % 7
    var count = fullWeeks
    for (i in 0 until remainingDays) {
        if (start.plusDays(i.toLong()).dayOfWeek.value == dayOfWeek) count++
    }
    return count
}
