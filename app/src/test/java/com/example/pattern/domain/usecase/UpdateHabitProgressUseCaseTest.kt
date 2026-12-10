package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.testing.FakeAppClock
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate

class UpdateHabitProgressUseCaseTest {

    private val today = LocalDate.of(2026, 1, 5)
    private val clock = FakeAppClock().apply { setLocal(today) }

    private var habit = habit(HabitType.TASK)

    /** The days the use case wrote, by date, as the database would keep them. */
    private val days = mutableMapOf<String, HabitDailyState>()

    private val habitRepository = mockk<HabitRepository>()
    private val dailyLogRepository = mockk<DailyLogRepository>()
    private val useCase = UpdateHabitProgressUseCase(habitRepository, dailyLogRepository, clock)

    private fun habit(type: HabitType, durationInMinutes: Int? = null, taskCount: Int? = null) = Habit(
        id = 1,
        name = "Habit",
        type = type,
        durationInMinutes = durationInMinutes,
        taskCount = taskCount,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "⭐",
        isCompleted = false,
        createdAt = 0L,
        accentColorHex = "#264653",
        reminderTime = null,
        motivation = null,
        startDate = today.minusDays(30)
    )

    private fun day(date: LocalDate = today) = days.getValue(date.toString())

    @BeforeEach
    fun setup() {
        coEvery { habitRepository.withTransaction(any<suspend () -> Any?>()) } coAnswers {
            firstArg<suspend () -> Any?>().invoke()
        }
        coEvery { habitRepository.getHabitOnce(1) } answers { habit }
        coEvery { dailyLogRepository.getDailyStateOnce(1, any()) } answers { days[secondArg()] }
        coEvery { dailyLogRepository.upsertDailyState(any()) } answers {
            val state = firstArg<HabitDailyState>()
            days[state.date] = state
        }
    }

    @Test
    fun `completing a task earns its XP with the completion`() = runTest {
        useCase.toggleTask(1, today, completed = true)

        assertTrue(day().isCompleted)
        assertEquals(15, day().xpEarned)
    }

    @Test
    fun `uncompleting a task takes its XP back`() = runTest {
        useCase.toggleTask(1, today, completed = true)
        useCase.toggleTask(1, today, completed = false)

        assertFalse(day().isCompleted)
        assertEquals(0, day().xpEarned)
        assertNull(day().completedAtMs)
    }

    @Test
    fun `toggling a task again and again earns its XP only once`() = runTest {
        repeat(5) {
            useCase.toggleTask(1, today, completed = true)
            useCase.toggleTask(1, today, completed = false)
        }
        useCase.toggleTask(1, today, completed = true)

        assertEquals(15, days.values.sumOf { it.xpEarned })
    }

    @Test
    fun `a task with steps earns its XP only when the last step is done`() = runTest {
        habit = habit(HabitType.TASK, taskCount = 2)

        useCase.incrementTask(1, today)
        assertEquals(0, day().xpEarned)
        assertFalse(day().isCompleted)

        useCase.incrementTask(1, today)
        assertEquals(15, day().xpEarned)
        assertTrue(day().isCompleted)
    }

    @Test
    fun `finishing a Grow habit earns more the longer it lasts, and unfinishing takes it back`() = runTest {
        habit = habit(HabitType.BUILD, durationInMinutes = 30)

        useCase.finishTimer(1, today)
        assertEquals(10 + 2 * 5, day().xpEarned)

        useCase.unfinishTimer(1, today)
        assertEquals(0, day().xpEarned)
        assertFalse(day().isCompleted)
    }

    @Test
    fun `a later change to the habit does not rewrite the XP already earned`() = runTest {
        habit = habit(HabitType.BUILD, durationInMinutes = 30)
        useCase.finishTimer(1, today.minusDays(1))

        habit = habit(HabitType.BUILD, durationInMinutes = 60)
        useCase.finishTimer(1, today)

        assertEquals(20, day(today.minusDays(1)).xpEarned)
        assertEquals(30, day(today).xpEarned)
    }

    @Test
    fun `a day caught up on later earns XP without a completion time`() = runTest {
        useCase.toggleTask(1, today.minusDays(2), completed = true)

        assertEquals(15, day(today.minusDays(2)).xpEarned)
        assertNull(day(today.minusDays(2)).completedAtMs)
    }
}
