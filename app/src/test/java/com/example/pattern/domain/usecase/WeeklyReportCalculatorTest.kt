package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.ZoneId

class WeeklyReportCalculatorTest {

    /** A Wednesday. */
    private val today = LocalDate.of(2026, 12, 9)
    private val lastWeek = LocalDate.of(2026, 11, 30)

    private fun habit(
        id: Int,
        createdOn: LocalDate = LocalDate.of(2026, 11, 1),
        days: Set<DayOfWeek> = DayOfWeek.entries.toSet()
    ) = Habit(
        id = id,
        name = "Habit $id",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = days.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = createdOn.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null
    )

    private fun completions(vararg pairs: Pair<Int, String>) = pairs
        .groupBy({ it.first }, { LocalDate.parse(it.second) })
        .mapValues { (_, dates) -> dates.toSet() }

    @Test
    fun `each day counts the habits scheduled and done on it`() {
        val mondaysOnly = setOf(DayOfWeek.MONDAY)
        val report = calculateWeeklyReport(
            habits = listOf(habit(1), habit(2, days = mondaysOnly)),
            history = emptyList(),
            completedDates = completions(1 to "2026-11-30", 1 to "2026-12-01", 1 to "2026-12-03", 2 to "2026-11-30"),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(listOf(2, 1, 0, 1, 0, 0, 0), report.days.map { it.completed })
        assertEquals(listOf(2, 1, 1, 1, 1, 1, 1), report.days.map { it.scheduled })
        assertEquals(0.5f, report.rate)
        assertEquals(0f, report.previousRate)
        assertEquals(listOf(2), report.bestHabits.map { it.habitId })
        assertEquals(1, report.habitToWatch?.habitId)
        assertTrue(report.hasEarlierWeek)
    }

    @Test
    fun `XP is what the week's completions earned`() {
        fun earned(habitId: Int, date: String, xp: Int) =
            HabitDailyState(habitId = habitId, date = date, isCompleted = true, xpEarned = xp)

        val report = calculateWeeklyReport(
            habits = listOf(habit(1), habit(2)),
            history = listOf(
                earned(1, "2026-11-30", 15),
                earned(2, "2026-12-06", 20),
                // The week before, the week after and a habit that is gone do not count.
                earned(1, "2026-11-29", 15),
                earned(1, "2026-12-07", 15),
                earned(9, "2026-12-01", 15)
            ),
            completedDates = emptyMap(),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(35, report.xp)
    }

    @Test
    fun `no habit stands out when none was done`() {
        val report = calculateWeeklyReport(
            habits = listOf(habit(1), habit(2)),
            history = emptyList(),
            completedDates = emptyMap(),
            weekStart = lastWeek,
            today = today
        )

        assertTrue(report.bestHabits.isEmpty())
        assertNull(report.habitToWatch)
    }

    @Test
    fun `habits that tie for the best week are all best and none needs attention`() {
        val report = calculateWeeklyReport(
            habits = listOf(habit(1), habit(2)),
            history = emptyList(),
            completedDates = completions(1 to "2026-11-30", 2 to "2026-12-01"),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(listOf(1, 2), report.bestHabits.map { it.habitId })
        assertNull(report.habitToWatch)
    }

    @Test
    fun `of the habits that tie for the best week, three are listed`() {
        val everyDay = (0L..6L).map { lastWeek.plusDays(it).toString() }
        val report = calculateWeeklyReport(
            habits = (1..4).map { habit(it) },
            history = emptyList(),
            completedDates = completions(*(1..4).flatMap { id -> everyDay.map { id to it } }.toTypedArray()),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(3, report.bestHabits.size)
    }

    @Test
    fun `a habit done as reliably but less often does not tie for the best week`() {
        val mondaysOnly = setOf(DayOfWeek.MONDAY)
        val everyDay = (0L..6L).map { lastWeek.plusDays(it).toString() }
        val report = calculateWeeklyReport(
            habits = listOf(habit(1), habit(2, days = mondaysOnly)),
            history = emptyList(),
            completedDates = completions(*(everyDay.map { 1 to it } + (2 to everyDay.first())).toTypedArray()),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(listOf(1), report.bestHabits.map { it.habitId })
    }

    @Test
    fun `the current week is reported as far as it went`() {
        val report = calculateWeeklyReport(
            habits = listOf(habit(1)),
            history = emptyList(),
            completedDates = completions(1 to "2026-12-07"),
            weekStart = LocalDate.of(2026, 12, 7),
            today = today
        )

        // Today counts once the habit is done, and the days after it not at all.
        assertEquals(listOf(1, 1, 0, 0, 0, 0, 0), report.days.map { it.scheduled })
        assertEquals(1, report.completed)
    }

    @Test
    fun `only time spent in the week on existing habits counts`() {
        fun timed(habitId: Int, date: String) = HabitDailyState(habitId, date, accumulatedTimeMs = 600_000L)

        val report = calculateWeeklyReport(
            habits = listOf(habit(1)),
            history = listOf(timed(1, "2026-12-02"), timed(1, "2026-11-29"), timed(99, "2026-12-02")),
            completedDates = emptyMap(),
            weekStart = lastWeek,
            today = today
        )

        assertEquals(600_000L, report.timeMs)
    }

    @Test
    fun `the first week has nothing to compare with and nothing before it`() {
        val report = calculateWeeklyReport(
            habits = listOf(habit(1, createdOn = lastWeek)),
            history = emptyList(),
            completedDates = emptyMap(),
            weekStart = lastWeek,
            today = today
        )

        assertNull(report.previousRate)
        assertFalse(report.hasEarlierWeek)
    }

    @Test
    fun `a week starts on Monday`() {
        assertEquals(LocalDate.of(2026, 12, 7), weekStartOf(today))
        assertEquals(LocalDate.of(2026, 12, 7), weekStartOf(LocalDate.of(2026, 12, 7)))
        assertEquals(LocalDate.of(2026, 12, 7), weekStartOf(LocalDate.of(2026, 12, 13)))
    }
}
