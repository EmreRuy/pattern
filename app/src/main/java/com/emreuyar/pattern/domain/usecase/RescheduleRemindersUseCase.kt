package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.scheduler.ReminderScheduler
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Sets every habit's reminder again, for when the device's alarms are gone or set for the wrong
 * time: after a reboot, a change of time or time zone, or a restore from Android's backup.
 */
class RescheduleRemindersUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val scheduler: ReminderScheduler
) {
    suspend operator fun invoke() {
        repository.getAllHabitsStream().first()
            .filter { it.reminderTime != null }
            .forEach(scheduler::schedule)
    }
}
