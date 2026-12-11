package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class DeleteHabitUseCaseTest {

    private val habit = Habit(
        id = 7,
        name = "Read",
        type = HabitType.TASK,
        durationInMinutes = null,
        scheduledDays = DayOfWeek.entries.toImmutableSet(),
        iconCode = "📚",
        createdAt = 0L,
        accentColorHex = "#A6BFE8",
        reminderTime = "09:00",
        motivation = null
    )

    private val habitRepository = mockk<HabitRepository>()
    private val reminderScheduler = mockk<ReminderScheduler>(relaxUnitFun = true)
    private val deleteHabit = DeleteHabitUseCase(habitRepository, reminderScheduler)

    @Test
    fun `the habit is deleted and its reminder cancelled`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns habit
        coEvery { habitRepository.deleteHabit(habit) } returns Unit

        deleteHabit(7)

        coVerify { habitRepository.deleteHabit(habit) }
        verify { reminderScheduler.cancel(7) }
    }

    @Test
    fun `a started deletion finishes even if its caller is cancelled`() = runTest {
        val deleting = CompletableDeferred<Unit>()
        coEvery { habitRepository.getHabitOnce(7) } returns habit
        coEvery { habitRepository.deleteHabit(habit) } coAnswers { deleting.await() }

        val caller = launch { deleteHabit(7) }
        testScheduler.runCurrent()
        caller.cancel()
        deleting.complete(Unit)
        caller.join()

        verify { reminderScheduler.cancel(7) }
    }

    @Test
    fun `a habit that is already gone is left alone`() = runTest {
        coEvery { habitRepository.getHabitOnce(7) } returns null

        deleteHabit(7)

        coVerify(exactly = 0) { habitRepository.deleteHabit(any()) }
        verify(exactly = 0) { reminderScheduler.cancel(any()) }
    }
}
