package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitConsistency
import com.example.pattern.domain.model.SuccessTrend
import java.time.LocalDate

/** How many days the success score and the consistency of habits look back on. */
internal const val ConsistencyWindowDays = 30L

/** How many habits each consistency ranking holds at most. */
private const val RankingSize = 3

internal data class ConsistencyReport(
    val trend: SuccessTrend,
    val mostConsistent: List<HabitConsistency>,
    val needsAttention: List<HabitConsistency>
)

/**
 * The success of the last [ConsistencyWindowDays] days compared with the same number of days
 * before, and the habits that were attended to best and worst in that time.
 */
internal fun calculateConsistency(
    habits: List<Habit>,
    completedDates: Map<Int, Set<LocalDate>>,
    today: LocalDate
): ConsistencyReport {
    val recentPeriod = today.minusDays(ConsistencyWindowDays - 1)..today
    val previousPeriod = recentPeriod.start.minusDays(ConsistencyWindowDays)..recentPeriod.start.minusDays(1)

    var recentTotal = Attendance.None
    var previousTotal = Attendance.None
    val habitConsistencies = habits.mapNotNull { habit ->
        fun attendanceIn(period: ClosedRange<LocalDate>) = countAttendance(
            createdAt = habit.createdAtLocalDate,
            selectedDays = habit.selectedDays,
            completionDates = completedDates[habit.id].orEmpty(),
            period = period,
            today = today
        )

        val recent = attendanceIn(recentPeriod)
        recentTotal += recent
        previousTotal += attendanceIn(previousPeriod)
        recent.takeIf { it.scheduled > 0 }?.let { habit.consistency(it) }
    }

    val ranking = rankConsistency(habitConsistencies)
    return ConsistencyReport(
        trend = SuccessTrend(
            completed = recentTotal.completed,
            scheduled = recentTotal.scheduled,
            previousRate = previousTotal.rate
        ),
        mostConsistent = ranking.first,
        needsAttention = ranking.second
    )
}

/**
 * The habits with the highest rates, and of the others those with the lowest ones. A habit is never
 * in both, and only habits that were missed at all need attention.
 */
internal fun rankConsistency(
    habits: List<HabitConsistency>
): Pair<List<HabitConsistency>, List<HabitConsistency>> {
    val mostConsistent = habits
        .filter { it.completed > 0 }
        .sortedWith(MostConsistentFirst)
        .take(RankingSize)
    val needsAttention = habits
        .filter { it !in mostConsistent && it.missed > 0 }
        .sortedWith(LeastConsistentFirst)
        .take(RankingSize)
    return mostConsistent to needsAttention
}

/**
 * How reliably each habit was completed in the last [days] days, the most reliable first and, of
 * equally reliable ones, the one done more often. Habits that were not scheduled then are left out.
 */
internal fun rankAllByConsistency(
    habits: List<Habit>,
    completedDates: Map<Int, Set<LocalDate>>,
    days: Long,
    today: LocalDate
): List<HabitConsistency> {
    val period = today.minusDays(days - 1)..today
    return habits
        .mapNotNull { habit ->
            countAttendance(
                createdAt = habit.createdAtLocalDate,
                selectedDays = habit.selectedDays,
                completionDates = completedDates[habit.id].orEmpty(),
                period = period,
                today = today
            ).takeIf { it.scheduled > 0 }?.let { habit.consistency(it) }
        }
        .sortedWith(MostConsistentFirst)
}

/** The most reliable first and, of equally reliable ones, the one done more often. */
internal val MostConsistentFirst =
    compareByDescending<HabitConsistency> { it.rate }.thenByDescending { it.completed }

/** The least reliable first and, of equally unreliable ones, the one missed more often. */
internal val LeastConsistentFirst =
    compareBy<HabitConsistency> { it.rate }.thenByDescending { it.missed }

private val Attendance.rate: Float?
    get() = if (scheduled > 0) completed.toFloat() / scheduled else null

internal fun Habit.consistency(attendance: Attendance) = HabitConsistency(
    habitId = id,
    name = name,
    iconCode = iconCode,
    colorHex = accentColorHex,
    completed = attendance.completed,
    scheduled = attendance.scheduled
)
