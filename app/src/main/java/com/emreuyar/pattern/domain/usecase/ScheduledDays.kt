package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** The days a habit was scheduled within a period, and how many of them it was completed on. */
internal data class Attendance(val scheduled: Int, val completed: Int) {
    operator fun plus(other: Attendance) =
        Attendance(scheduled + other.scheduled, completed + other.completed)

    companion object {
        val None = Attendance(scheduled = 0, completed = 0)
    }
}

/**
 * The days from [startDate] to [endDate], both included, that fall on one of the [scheduledDays].
 */
internal fun countScheduledDays(startDate: LocalDate, endDate: LocalDate, scheduledDays: Set<DayOfWeek>): Int {
    if (startDate.isAfter(endDate)) return 0
    val dayCount = ChronoUnit.DAYS.between(startDate, endDate.plusDays(1)).toInt()
    val fullWeeks = dayCount / 7
    val remainingDays = dayCount % 7

    val remainingScheduled = (0 until remainingDays).count { offset ->
        startDate.plusDays(offset.toLong()).dayOfWeek in scheduledDays
    }
    return fullWeeks * scheduledDays.size + remainingScheduled
}

/**
 * How a habit scheduled from [startDate] was attended to within the [period]. Today is not over yet,
 * so it only counts once the habit is completed. A completion on a day the habit was not scheduled
 * for, or from before its start, does not count.
 */
internal fun countAttendance(
    startDate: LocalDate,
    scheduledDays: Set<DayOfWeek>,
    completionDates: Set<LocalDate>,
    period: ClosedRange<LocalDate>,
    today: LocalDate
): Attendance {
    val start = maxOf(period.start, startDate)
    val end = minOf(period.endInclusive, today)
    if (start.isAfter(end)) return Attendance.None

    val completed = completionDates.count { date ->
        !date.isBefore(start) && !date.isAfter(end) && date.dayOfWeek in scheduledDays
    }
    val isCompletedToday = end == today && today in completionDates && today.dayOfWeek in scheduledDays
    val scheduled = countScheduledDays(start, minOf(end, today.minusDays(1)), scheduledDays) +
        if (isCompletedToday) 1 else 0
    return Attendance(scheduled, completed)
}

/** Whether the habit was due on [date]: started by then and scheduled on its day of the week. */
internal fun Habit.isDueOn(date: LocalDate): Boolean = isScheduledOn(date)

/**
 * The days of the last [days] days before [today] that the habit was due on, the oldest first.
 * Today is left out, since it is not over yet.
 */
internal fun Habit.dueDaysBefore(today: LocalDate, days: Long): Sequence<LocalDate> =
    generateSequence(today.minusDays(days)) { it.plusDays(1) }
        .takeWhile { it.isBefore(today) }
        .filter(::isDueOn)
