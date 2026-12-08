package com.example.pattern.domain.usecase

import com.example.pattern.domain.model.HabitDraft
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.scheduler.ReminderScheduler
import com.example.pattern.domain.time.AppClock
import javax.inject.Inject

class CreateHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: AppClock
) {
    suspend operator fun invoke(draft: HabitDraft) {
        val habit = draft.toHabit(id = 0, createdAt = clock.nowMillis(), startDate = clock.today())
        val id = habitRepository.upsertHabit(habit).toInt()
        reminderScheduler.schedule(habit.copy(id = id))
    }
}
