package com.emreuyar.pattern.data.mapper

import com.emreuyar.pattern.data.local.entity.Habit as LocalHabit
import com.emreuyar.pattern.data.local.entity.HabitDailyState as LocalDailyState
import com.emreuyar.pattern.data.local.entity.SettingsEntity
import com.emreuyar.pattern.data.local.entity.HabitType as LocalHabitType
import com.emreuyar.pattern.data.local.entity.HabitWithHistory as LocalHabitWithHistory
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.HabitWithHistory
import com.emreuyar.pattern.domain.model.Settings
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.toImmutableSet
import java.time.DayOfWeek
import java.time.LocalDate

/** Mappings between the Room entities and the domain models. */

fun LocalHabitType.toDomain(): HabitType = when (this) {
    LocalHabitType.BUILD -> HabitType.BUILD
    LocalHabitType.QUIT -> HabitType.QUIT
    LocalHabitType.TASK -> HabitType.TASK
}

fun HabitType.toLocal(): LocalHabitType = when (this) {
    HabitType.BUILD -> LocalHabitType.BUILD
    HabitType.QUIT -> LocalHabitType.QUIT
    HabitType.TASK -> LocalHabitType.TASK
}

fun LocalHabit.toDomain(): Habit = Habit(
    id = id,
    name = name,
    type = type.toDomain(),
    durationInMinutes = durationInMinutes,
    scheduledDays = scheduledDays.toDaysOfWeek(),
    iconCode = iconCode,
    createdAt = createdAt,
    accentColorHex = accentColorHex,
    reminderTime = reminderTime,
    motivation = motivation,
    taskCount = taskCount,
    startDate = LocalDate.parse(startDate)
)

fun Habit.toLocal(): LocalHabit = LocalHabit(
    id = id,
    name = name,
    type = type.toLocal(),
    durationInMinutes = durationInMinutes,
    scheduledDays = scheduledDays.toBitmask(),
    iconCode = iconCode,
    createdAt = createdAt,
    accentColorHex = accentColorHex,
    reminderTime = reminderTime,
    motivation = motivation,
    taskCount = taskCount,
    startDate = startDate.toString()
)

/** The days of the week as a bitmask, one bit for each from Monday (bit 0) to Sunday (bit 6). */
internal fun Set<DayOfWeek>.toBitmask(): Int = fold(0) { mask, day -> mask or (1 shl day.ordinal) }

/** The days of the week whose bit is set in this bitmask; any other bits are ignored. */
internal fun Int.toDaysOfWeek(): ImmutableSet<DayOfWeek> =
    DayOfWeek.entries.filter { (this and (1 shl it.ordinal)) != 0 }.toImmutableSet()

fun LocalDailyState.toDomain(): HabitDailyState = HabitDailyState(
    habitId = habitId,
    date = date,
    accumulatedTimeMs = accumulatedTimeMs,
    activeSessionStartMs = activeSessionStartMs,
    isCompleted = isCompleted,
    completedCount = completedCount,
    completedAtMs = completedAtMs,
    xpEarned = xpEarned
)

fun HabitDailyState.toLocal(): LocalDailyState = LocalDailyState(
    habitId = habitId,
    date = date,
    accumulatedTimeMs = accumulatedTimeMs,
    activeSessionStartMs = activeSessionStartMs,
    isCompleted = isCompleted,
    completedCount = completedCount,
    completedAtMs = completedAtMs,
    xpEarned = xpEarned
)

fun LocalHabitWithHistory.toDomain(): HabitWithHistory = HabitWithHistory(
    habit = habit.toDomain(),
    history = history.map { it.toDomain() }
)

fun SettingsEntity.toDomain(): Settings = Settings(
    quietHoursEnabled = quietHoursEnabled,
    startTime = startTime,
    endTime = endTime
)

fun Settings.toLocal(): SettingsEntity = SettingsEntity(
    quietHoursEnabled = quietHoursEnabled,
    startTime = startTime,
    endTime = endTime
)
