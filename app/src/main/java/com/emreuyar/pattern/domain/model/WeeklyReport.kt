package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.time.LocalDate

/**
 * How a week from Monday to Sunday went: each of its [days], how it compares with the week before
 * through [previousRate], the time spent with the timer, the XP earned, and the habits that did
 * best and worst. [hasEarlierWeek] tells whether a habit already existed before it.
 */
@Immutable
data class WeeklyReport(
    val weekStart: LocalDate,
    val days: ImmutableList<DayAttendance> = persistentListOf(),
    val previousRate: Float? = null,
    val timeMs: Long = 0L,
    val xp: Int = 0,
    /** The habits done most reliably, more than one only when they tie. */
    val bestHabits: ImmutableList<HabitConsistency> = persistentListOf(),
    val habitToWatch: HabitConsistency? = null,
    val hasEarlierWeek: Boolean = false
) {
    val weekEnd: LocalDate get() = weekStart.plusDays(6)
    val completed: Int get() = days.sumOf { it.completed }
    val scheduled: Int get() = days.sumOf { it.scheduled }

    /** Between 0 and 1. */
    val rate: Float get() = if (scheduled > 0) completed.toFloat() / scheduled else 0f
}

/** How many habits were scheduled on a [date] and how many of them were completed. */
@Immutable
data class DayAttendance(
    val date: LocalDate,
    val completed: Int,
    val scheduled: Int
) {
    /** Between 0 and 1. */
    val rate: Float get() = if (scheduled > 0) completed.toFloat() / scheduled else 0f
}
