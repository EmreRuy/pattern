package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.HabitDraft
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.scheduler.ReminderScheduler
import com.example.pattern.domain.time.AppClock
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CreateHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val reminderScheduler: ReminderScheduler,
    private val canAddHabit: ObserveCanAddHabitUseCase,
    private val clock: AppClock
) {
    /** Adds the habit, unless the free tier is full; see [ObserveCanAddHabitUseCase]. */
    suspend operator fun invoke(draft: HabitDraft): CreateHabitResult {
        if (!canAddHabit().first()) return CreateHabitResult.LimitReached

        val habit = draft.toHabit(id = 0, createdAt = clock.nowMillis(), startDate = clock.today())
        val id = habitRepository.upsertHabit(habit).toInt()
        reminderScheduler.schedule(habit.copy(id = id))
        return CreateHabitResult.Created
    }
}

sealed interface CreateHabitResult {
    data object Created : CreateHabitResult

    /** Adding more habits needs Pro. */
    data object LimitReached : CreateHabitResult
}
