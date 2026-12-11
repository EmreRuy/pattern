package com.emreuyar.pattern.data.model.backup

import com.emreuyar.pattern.data.local.entity.Habit
import com.emreuyar.pattern.data.local.entity.HabitDailyState
import com.emreuyar.pattern.data.local.entity.HabitType
import com.emreuyar.pattern.data.local.entity.SettingsEntity
import java.io.IOException

/** A backup file that could be read but holds data the app cannot use. */
class InvalidBackupException(message: String) : IOException(message)

/** What a backup restores, checked and ready for the database. */
internal data class RestorableBackup(
    val habits: List<Habit>,
    val dailyStates: List<HabitDailyState>,
    val settings: SettingsEntity?
)

internal fun backupOf(habits: List<Habit>, dailyStates: List<HabitDailyState>, settings: SettingsEntity?) = BackupDto(
    habits = habits.map { it.toBackup() },
    dailyStates = dailyStates.map { it.toBackup() },
    settings = settings?.toBackup()
)

/** The backup as the database stores it; throws [InvalidBackupException] if it cannot be restored as it is. */
internal fun BackupDto.toRestorable() = RestorableBackup(
    habits = habits.orEmpty().map { it.toEntity() },
    dailyStates = dailyStates.orEmpty().map { it.toEntity() },
    settings = settings?.toEntity()
)

/** At least one day, and no bit beyond Sunday: see [Habit.scheduledDays]. */
private val ValidScheduledDays = 1..0b1111111

private fun Habit.toBackup() = HabitBackup(
    id = id,
    name = name,
    type = type.name,
    durationInMinutes = durationInMinutes,
    scheduledDays = scheduledDays,
    iconCode = iconCode,
    createdAt = createdAt,
    accentColorHex = accentColorHex,
    reminderTime = reminderTime,
    motivation = motivation,
    taskCount = taskCount,
    startDate = startDate
)

private fun HabitBackup.toEntity(): Habit {
    val id = required(id, "A habit has no id")
    val scheduledDays = required(scheduledDays, "Habit $id has no scheduled days")
    if (scheduledDays !in ValidScheduledDays) {
        throw InvalidBackupException("Habit $id has invalid scheduled days: $scheduledDays")
    }
    // The values a habit gets when a backup from an older version leaves them out.
    val defaults = Habit(name = "", type = HabitType.TASK, durationInMinutes = null, scheduledDays = 0, iconCode = "")
    return Habit(
        id = id,
        name = required(name, "Habit $id has no name"),
        type = HabitType.entries.find { it.name == type }
            ?: throw InvalidBackupException("Habit $id has an unknown type: $type"),
        durationInMinutes = durationInMinutes,
        scheduledDays = scheduledDays,
        iconCode = required(iconCode, "Habit $id has no icon"),
        createdAt = createdAt ?: defaults.createdAt,
        accentColorHex = accentColorHex ?: defaults.accentColorHex,
        reminderTime = reminderTime,
        motivation = motivation,
        taskCount = taskCount,
        startDate = startDate ?: defaults.startDate
    )
}

private fun HabitDailyState.toBackup() = DailyStateBackup(
    habitId = habitId,
    date = date,
    accumulatedTimeMs = accumulatedTimeMs,
    activeSessionStartMs = activeSessionStartMs,
    isCompleted = isCompleted,
    completedCount = completedCount,
    completedAtMs = completedAtMs,
    xpEarned = xpEarned
)

private fun DailyStateBackup.toEntity(): HabitDailyState {
    val habitId = required(habitId, "A day has no habit")
    val date = required(date, "A day of habit $habitId has no date")
    val isCompleted = isCompleted ?: false
    val xpEarned = xpEarned ?: 0
    // Only a completion earns XP, and never a negative amount.
    val isValidXp = if (isCompleted) xpEarned >= 0 else xpEarned == 0
    if (!isValidXp) throw InvalidBackupException("Day $date of habit $habitId has invalid XP: $xpEarned")
    return HabitDailyState(
        habitId = habitId,
        date = date,
        accumulatedTimeMs = accumulatedTimeMs ?: 0L,
        activeSessionStartMs = activeSessionStartMs,
        isCompleted = isCompleted,
        completedCount = completedCount ?: 0,
        completedAtMs = completedAtMs,
        xpEarned = xpEarned
    )
}

private fun SettingsEntity.toBackup() = SettingsBackup(
    id = id,
    quietHoursEnabled = quietHoursEnabled,
    startTime = startTime,
    endTime = endTime
)

private fun SettingsBackup.toEntity(): SettingsEntity {
    val defaults = SettingsEntity()
    return SettingsEntity(
        id = id ?: defaults.id,
        quietHoursEnabled = quietHoursEnabled ?: defaults.quietHoursEnabled,
        startTime = startTime ?: defaults.startTime,
        endTime = endTime ?: defaults.endTime
    )
}

private fun <T : Any> required(value: T?, message: String): T = value ?: throw InvalidBackupException(message)
