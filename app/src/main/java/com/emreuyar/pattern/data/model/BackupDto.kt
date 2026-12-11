package com.emreuyar.pattern.data.model

import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.SettingsEntity
import com.google.gson.annotations.SerializedName
import java.io.IOException

data class BackupDto(
    @SerializedName("habits")
    val habits: List<Habit>,
    @SerializedName("daily_states")
    val dailyStates: List<HabitDailyState>,
    @SerializedName("settings")
    val settings: SettingsEntity?
)

/** A backup file that could be read but holds data the app cannot use. */
class InvalidBackupException(message: String) : IOException(message)

/** At least one day, and no bit beyond Sunday: see [Habit.scheduledDays]. */
private val ValidScheduledDays = 1..0b1111111

/** Throws [InvalidBackupException] if the backup cannot be restored as it is. */
internal fun BackupDto.requireValid() {
    habits.forEach { habit ->
        if (habit.scheduledDays !in ValidScheduledDays) {
            throw InvalidBackupException("Habit ${habit.id} has invalid scheduled days: ${habit.scheduledDays}")
        }
    }
    dailyStates.forEach { state ->
        // Only a completion earns XP, and never a negative amount.
        val isValidXp = if (state.isCompleted) state.xpEarned >= 0 else state.xpEarned == 0
        if (!isValidXp) {
            throw InvalidBackupException("Day ${state.date} of habit ${state.habitId} has invalid XP: ${state.xpEarned}")
        }
    }
}
