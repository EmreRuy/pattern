package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.ZoneId

class ConsistencyRankingTest {

    private val today = LocalDate.of(2026, 12, 9)
    private val longAgo = today.minusYears(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun habit(id: Int, days: Set<DayOfWeek> = DayOfWeek.entries.toSet()) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.BUILD,
        durationInMinutes = 20,
        scheduledDays = days.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = longAgo,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    /** Completions on the [daysAgo] days before today. */
    private fun done(vararg daysAgo: Long) = daysAgo.map { today.minusDays(it) }.toSet()

    @Test
    fun `only the days of the period count`() {
        val ranking = rankAllByConsistency(
            habits = listOf(habit(1)),
            completedDates = mapOf(1 to done(1, 2, 3, 10)),
            days = 7,
            today = today
        )

        assertEquals(3, ranking.single().completed)
        // Today is still open, so the six days before it are scheduled.
        assertEquals(6, ranking.single().scheduled)
    }

    @Test
    fun `all habits are ranked, the most reliable first and then the one done more often`() {
        val ranking = rankAllByConsistency(
            habits = listOf(habit(1), habit(2), habit(3), habit(4)),
            completedDates = mapOf(1 to done(1), 2 to done(1, 2, 3, 4, 5, 6), 4 to done(1, 2, 3)),
            days = 7,
            today = today
        )

        assertEquals(listOf(2, 4, 1, 3), ranking.map { it.habitId })
    }

    @Test
    fun `habits not scheduled in the period are left out`() {
        val neverScheduled = habit(2, days = emptySet())

        val ranking = rankAllByConsistency(listOf(habit(1), neverScheduled), emptyMap(), days = 7, today = today)

        assertEquals(listOf(1), ranking.map { it.habitId })
    }
}
