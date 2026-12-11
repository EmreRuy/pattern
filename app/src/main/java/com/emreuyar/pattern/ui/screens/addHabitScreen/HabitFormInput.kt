package com.emreuyar.pattern.ui.screens.addHabitScreen

import com.emreuyar.pattern.domain.model.HabitType
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.DayOfWeek

/**
 * What the user has entered in the form, kept so that it survives the process being killed while
 * the app is in the background.
 */
@Serializable
data class HabitFormInput(
    val name: String,
    val type: HabitType,
    val emoji: String,
    val color: String,
    val motivation: String,
    val scheduledDays: List<DayOfWeek>,
    val durationHours: Int,
    val durationMinutes: Int,
    val taskCount: Int,
    val reminderEnabled: Boolean,
    val reminderTime: String
) {
    fun encode(): String = Json.encodeToString(this)

    companion object {
        fun decode(json: String): HabitFormInput = Json.decodeFromString(json)
    }
}

val HabitFormUiState.input: HabitFormInput
    get() = HabitFormInput(
        name = habitName,
        type = habitType,
        emoji = emoji,
        color = selectedColor,
        motivation = motivation,
        scheduledDays = scheduledDays,
        durationHours = durationHours,
        durationMinutes = durationMinutes,
        taskCount = taskCount,
        reminderEnabled = reminderEnabled,
        reminderTime = reminderTime
    )

fun HabitFormUiState.withInput(input: HabitFormInput) = copy(
    habitName = input.name,
    habitType = input.type,
    emoji = input.emoji,
    selectedColor = input.color,
    motivation = input.motivation,
    scheduledDays = input.scheduledDays.toImmutableList(),
    durationHours = input.durationHours,
    durationMinutes = input.durationMinutes,
    taskCount = input.taskCount,
    reminderEnabled = input.reminderEnabled,
    reminderTime = input.reminderTime
)
