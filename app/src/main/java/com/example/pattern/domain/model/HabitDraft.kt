package com.example.pattern.domain.model

import kotlinx.collections.immutable.toImmutableList
import java.time.DayOfWeek
import java.time.LocalDate

/** What the user enters to create or edit a habit. */
data class HabitDraft(
    val name: String,
    val type: HabitType,
    val iconCode: String,
    val accentColorHex: String,
    val scheduledDays: Collection<DayOfWeek>,
    val durationInMinutes: Int,
    val taskCount: Int,
    val reminderTime: String?,
    val motivation: String
) {
    fun toHabit(id: Int, createdAt: Long, startDate: LocalDate, endDate: LocalDate? = null) = Habit(
        id = id,
        name = name.trim(),
        type = type,
        durationInMinutes = durationInMinutes.coerceAtLeast(1).takeIf { type == HabitType.BUILD },
        taskCount = taskCount.takeIf { type == HabitType.TASK },
        iconCode = iconCode,
        accentColorHex = accentColorHex,
        reminderTime = reminderTime,
        motivation = motivation.trim().ifEmpty { null },
        isCompleted = false,
        createdAt = createdAt,
        startDate = startDate,
        endDate = endDate,
        // The schedule is stored twice: as a list for statistics and as a bitmask for the calendar.
        selectedDays = DayOfWeek.entries.map { it in scheduledDays }.toImmutableList(),
        daysOfWeekBitmask = scheduledDays.fold(0) { mask, day -> mask or (1 shl day.ordinal) },
        frequencyType = if (scheduledDays.containsAll(DayOfWeek.entries)) FrequencyType.DAILY else FrequencyType.WEEKLY
    )
}
