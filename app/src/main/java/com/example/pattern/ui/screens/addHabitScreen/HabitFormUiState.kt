package com.example.pattern.ui.screens.addHabitScreen

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.pattern.R
import com.example.pattern.domain.model.EmojiCategory
import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDraft
import com.example.pattern.domain.model.HabitEmoji
import com.example.pattern.domain.model.HabitType
import com.example.pattern.ui.theme.HabitPalette
import java.time.DayOfWeek
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

enum class HabitFormStep {
    Main, Category, Color, Emoji, Motivation
}

@Immutable
data class HabitFormUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    /** Set once there is nothing left to do, so that the page closes. */
    val isFinished: Boolean = false,
    /** Shown to the user once. */
    @param:StringRes val message: Int? = null,

    val currentStep: HabitFormStep = HabitFormStep.Main,
    val showTimePicker: Boolean = false,
    val showPermissionDialog: Boolean = false,
    val showCustomEmojiDialog: Boolean = false,

    val habitName: String = "",
    val habitType: HabitType = HabitType.BUILD,
    val emoji: String = "🔥",
    val selectedColor: String = HabitPalette.DEFAULT,
    val motivation: String = "",
    val scheduledDays: ImmutableList<DayOfWeek> = DayOfWeek.entries.toImmutableList(),
    val durationHours: Int = 0,
    val durationMinutes: Int = 30,
    val taskCount: Int = 1,
    val reminderEnabled: Boolean = false,
    val reminderTime: String = "09:00",

    val emojiSearchQuery: String = "",
    val selectedEmojiCategory: EmojiCategory = EmojiCategory.ALL,
    val availableEmojiCategories: ImmutableList<EmojiCategory> = persistentListOf(EmojiCategory.ALL),
    val filteredEmojis: ImmutableList<HabitEmoji> = persistentListOf()
) {
    /** Message for the first input that has to be corrected before saving. */
    @get:StringRes
    val inputErrorRes: Int?
        get() = when {
            habitName.isBlank() -> R.string.add_error_name
            scheduledDays.isEmpty() -> R.string.add_error_days
            else -> null
        }

    val isValid: Boolean get() = inputErrorRes == null

    fun toDraft() = HabitDraft(
        name = habitName,
        type = habitType,
        iconCode = emoji,
        accentColorHex = selectedColor,
        scheduledDays = scheduledDays,
        durationInMinutes = durationHours * 60 + durationMinutes,
        taskCount = taskCount,
        reminderTime = reminderTime.takeIf { reminderEnabled },
        motivation = motivation
    )

    /** Fills the form with the [habit], keeping the defaults for what its type does not use. */
    fun withHabit(habit: Habit) = copy(
        habitName = habit.name,
        habitType = habit.type,
        emoji = habit.iconCode,
        selectedColor = habit.accentColorHex,
        motivation = habit.motivation.orEmpty(),
        scheduledDays = DayOfWeek.entries
            .filter { habit.selectedDays.getOrElse(it.ordinal) { false } }
            .toImmutableList(),
        durationHours = habit.durationInMinutes?.div(60) ?: durationHours,
        durationMinutes = habit.durationInMinutes?.rem(60) ?: durationMinutes,
        taskCount = habit.taskCount ?: taskCount,
        reminderEnabled = habit.reminderTime != null,
        reminderTime = habit.reminderTime ?: reminderTime
    )
}
