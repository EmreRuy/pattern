package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.FrequencyType
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitDraft
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.scheduler.ReminderScheduler
import com.example.pattern.testing.FakeAppClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

class UpdateHabitUseCaseTest {

    private val monday = LocalDate.of(2026, 1, 5)
    private val clock = FakeAppClock(currentZone = ZoneId.of("UTC")).apply { setLocal(monday) }
    private val draft = HabitDraft(
        name = " Read ",
        type = HabitType.BUILD,
        iconCode = "📚",
        accentColorHex = "#264653",
        scheduledDays = DayOfWeek.entries,
        durationInMinutes = 30,
        taskCount = 3,
        reminderTime = "09:00",
        motivation = " "
    )
    private val current = draft.toHabit(id = 7, createdAt = 42, startDate = monday.minusDays(30))

    private val habitRepository = mockk<HabitRepository>(relaxUnitFun = true)
    private val dailyLogRepository = mockk<DailyLogRepository>(relaxUnitFun = true)
    private val scheduler = mockk<ReminderScheduler>(relaxUnitFun = true)
    private val updateHabit = UpdateHabitUseCase(habitRepository, dailyLogRepository, scheduler, clock)

    @BeforeEach
    fun setup() {
        coEvery { habitRepository.withTransaction(any<suspend () -> Habit?>()) } coAnswers {
            firstArg<suspend () -> Habit?>().invoke()
        }
        coEvery { habitRepository.getHabitOnce(7) } returns current
    }

    private suspend fun update(draft: HabitDraft): Habit {
        val updated = slot<Habit>()
        coEvery { habitRepository.updateHabit(capture(updated)) } returns Unit
        updateHabit(7, draft)
        return updated.captured
    }

    @Test
    fun `changed days apply to the calendar`() = runTest {
        val habit = update(draft.copy(scheduledDays = listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY)))

        assertEquals(FrequencyType.WEEKLY, habit.frequencyType)
        assertTrue(habit.isScheduledOn(monday))
        assertFalse(habit.isScheduledOn(monday.plusDays(1)))
        assertTrue(habit.isScheduledOn(monday.plusDays(6)))
        assertEquals(listOf(true, false, false, false, false, false, true), habit.selectedDays)
    }

    @Test
    fun `identity is kept and input is cleaned up`() = runTest {
        val habit = update(draft.copy(durationInMinutes = 0))

        assertEquals(7, habit.id)
        assertEquals(42, habit.createdAt)
        assertEquals(current.startDate, habit.startDate)
        assertEquals("Read", habit.name)
        assertEquals(1, habit.durationInMinutes)
        assertNull(habit.taskCount)
        assertNull(habit.motivation)
        verify { scheduler.schedule(habit) }
    }

    @Test
    fun `another type resets today and takes back its XP`() = runTest {
        val today = HabitDailyState(habitId = 7, date = monday.toString(), isCompleted = true, accumulatedTimeMs = 5)
        coEvery { dailyLogRepository.getDailyStateOnce(7, monday.toString()) } returns today

        val habit = update(draft.copy(type = HabitType.TASK))

        assertEquals(3, habit.taskCount)
        assertNull(habit.durationInMinutes)
        coVerify { dailyLogRepository.upsertDailyState(HabitDailyState(habitId = 7, date = monday.toString())) }
        coVerify { dailyLogRepository.addXP(-20) }
    }

    @Test
    fun `a deleted habit is not brought back`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns null

        updateHabit(7, draft)

        coVerify(exactly = 0) { habitRepository.updateHabit(any()) }
        verify(exactly = 0) { scheduler.schedule(any()) }
    }
}
