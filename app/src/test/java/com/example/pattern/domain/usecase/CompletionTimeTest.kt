package com.example.pattern.domain.usecase

import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.testing.FakeAppClock
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime

/** When [UpdateHabitProgressUseCase] records the moment a habit was completed. */
class CompletionTimeTest {

    private val today = LocalDate.of(2026, 12, 9)
    private val clock = FakeAppClock().apply { setLocal(today, LocalTime.of(7, 30)) }

    private val habit = Habit(
        id = 1,
        name = "Read",
        type = HabitType.TASK,
        durationInMinutes = 20,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = null,
        motivation = null,
        taskCount = 2
    )

    /** The stored daily states, by date. */
    private val states = mutableMapOf<String, HabitDailyState>()

    private val habitRepository = mockk<HabitRepository> {
        coEvery { getHabitOnce(1) } returns habit
        coEvery { withTransaction(any<suspend () -> Any?>()) } coAnswers { firstArg<suspend () -> Any?>().invoke() }
    }
    private val dailyLogRepository = mockk<DailyLogRepository>(relaxed = true) {
        coEvery { getDailyStateOnce(1, any()) } answers { states[secondArg()] }
        coEvery { upsertDailyState(any()) } answers { firstArg<HabitDailyState>().let { states[it.date] = it } }
    }
    private val useCase = UpdateHabitProgressUseCase(habitRepository, dailyLogRepository, clock)

    private fun completedAt(date: LocalDate) = states.getValue(date.toString()).completedAtMs

    @Test
    fun `a habit completed on its day keeps the moment it was completed`() = runTest {
        useCase.toggleTask(1, today, completed = true)

        assertEquals(clock.nowMillis(), completedAt(today))
    }

    @Test
    fun `a day completed later keeps no time, as it is unknown when it was done`() = runTest {
        val yesterday = today.minusDays(1)

        useCase.toggleTask(1, yesterday, completed = true)

        assertNull(completedAt(yesterday))
    }

    @Test
    fun `undoing a completion forgets its time`() = runTest {
        useCase.toggleTask(1, today, completed = true)
        useCase.toggleTask(1, today, completed = false)

        assertNull(completedAt(today))
    }

    @Test
    fun `a counted habit is completed with its last count`() = runTest {
        useCase.incrementTask(1, today)
        assertNull(completedAt(today))

        useCase.incrementTask(1, today)
        assertEquals(clock.nowMillis(), completedAt(today))
    }

    @Test
    fun `a timed habit is completed when its timer is finished`() = runTest {
        useCase.startTimer(1, today)
        clock.advance(java.time.Duration.ofMinutes(20))
        useCase.finishTimer(1, today)
        assertEquals(clock.nowMillis(), completedAt(today))

        useCase.unfinishTimer(1, today)
        assertNull(completedAt(today))
    }
}
