package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.HabitDraft
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import com.emreuyar.pattern.testing.FakeAppClock
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class CreateHabitUseCaseTest {

    private val draft = HabitDraft(
        name = "Read",
        type = HabitType.BUILD,
        iconCode = "📚",
        accentColorHex = "#A6BFE8",
        scheduledDays = DayOfWeek.entries,
        durationInMinutes = 30,
        taskCount = 1,
        reminderTime = "09:00",
        motivation = ""
    )

    private val canAddHabit = MutableStateFlow(true)
    private val habitRepository = mockk<HabitRepository> {
        coEvery { upsertHabit(any()) } returns 12L
    }
    private val scheduler = mockk<ReminderScheduler>(relaxUnitFun = true)
    private val createHabit = CreateHabitUseCase(
        habitRepository = habitRepository,
        reminderScheduler = scheduler,
        canAddHabit = mockk { every { this@mockk.invoke() } returns canAddHabit },
        clock = FakeAppClock()
    )

    @Test
    fun `a habit is added and its reminder set`() = runTest {
        assertEquals(CreateHabitResult.Created, createHabit(draft))

        coVerify(exactly = 1) { habitRepository.upsertHabit(any()) }
        verify { scheduler.schedule(match { it.id == 12 }) }
    }

    @Test
    fun `nothing is added once the free habits are used up`() = runTest {
        canAddHabit.value = false

        assertEquals(CreateHabitResult.LimitReached, createHabit(draft))

        coVerify(exactly = 0) { habitRepository.upsertHabit(any()) }
        verify(exactly = 0) { scheduler.schedule(any()) }
    }
}
