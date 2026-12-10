package com.example.pattern.domain.usecase

import com.example.pattern.domain.experience.ExperienceUtils
import com.example.pattern.domain.model.DayAttendance
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitConsistency
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.WeeklyReport
import kotlinx.collections.immutable.toImmutableList
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** The Monday of the week [date] is in. */
internal fun weekStartOf(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/**
 * The report of the week that starts on [weekStart]. Days after [today] count as not yet
 * scheduled, so that the current week is reported as far as it went. Time and XP count on the day
 * they were earned, and only for habits that still exist. The best habits are those done most
 * reliably, all of them when they tie, and the one to watch the least reliable of the others that
 * were missed at all.
 */
internal fun calculateWeeklyReport(
    habits: List<Habit>,
    history: List<HabitDailyState>,
    completedDates: Map<Int, Set<LocalDate>>,
    weekStart: LocalDate,
    today: LocalDate
): WeeklyReport {
    val week = weekStart..weekStart.plusDays(6)
    val previousWeek = weekStart.minusWeeks(1)..weekStart.minusDays(1)

    fun Habit.attendanceIn(period: ClosedRange<LocalDate>) = countAttendance(
        createdAt = createdAtLocalDate,
        selectedDays = selectedDays,
        completionDates = completedDates[id].orEmpty(),
        period = period,
        today = today
    )

    val days = (0L..6L).map { offset ->
        val date = weekStart.plusDays(offset)
        val attendance = habits.fold(Attendance.None) { total, habit -> total + habit.attendanceIn(date..date) }
        DayAttendance(date = date, completed = attendance.completed, scheduled = attendance.scheduled)
    }
    val previous = habits.fold(Attendance.None) { total, habit -> total + habit.attendanceIn(previousWeek) }

    val consistencies = habits.mapNotNull { habit ->
        habit.attendanceIn(week).takeIf { it.scheduled > 0 }?.let { habit.consistency(it) }
    }
    val bestHabits = bestOf(consistencies.filter { it.completed > 0 })
    // Only a habit that did worse than the best ones stands out; when all did equally, none does.
    val habitToWatch = bestHabits.firstOrNull()?.let { best ->
        consistencies.filter { it.missed > 0 && it.rate < best.rate }.minWithOrNull(LeastConsistentFirst)
    }

    val habitIds = habits.mapTo(HashSet()) { it.id }
    val timeMs = history
        .filter { it.habitId in habitIds && it.accumulatedTimeMs > 0L && LocalDate.parse(it.date) in week }
        .sumOf { it.accumulatedTimeMs }
    val xp = habits.sumOf { habit ->
        val completions = completedDates[habit.id].orEmpty().count { it in week && !it.isAfter(today) }
        completions * ExperienceUtils.calculateMaxXP(habit)
    }

    return WeeklyReport(
        weekStart = weekStart,
        days = days.toImmutableList(),
        previousRate = previous.takeIf { it.scheduled > 0 }?.let { it.completed.toFloat() / it.scheduled },
        timeMs = timeMs,
        xp = xp,
        bestHabits = bestHabits.toImmutableList(),
        habitToWatch = habitToWatch,
        hasEarlierWeek = habits.any { it.createdAtLocalDate < weekStart }
    )
}

/** How many habits that tie for the best week are listed at most. */
private const val MaxBestHabits = 3

/**
 * The habits ranked first, the most reliable and, of equally reliable ones, those done most often.
 * All of those that tie are best, so that none is picked over another at random.
 */
private fun bestOf(habits: List<HabitConsistency>): List<HabitConsistency> {
    val ranked = habits.sortedWith(MostConsistentFirst)
    val best = ranked.firstOrNull() ?: return emptyList()
    return ranked.takeWhile { MostConsistentFirst.compare(it, best) == 0 }.take(MaxBestHabits)
}
