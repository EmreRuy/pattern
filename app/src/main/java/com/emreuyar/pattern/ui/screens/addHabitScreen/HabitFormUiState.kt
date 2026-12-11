package com.emreuyar.pattern.ui.screens.addHabitScreen

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.EmojiCategory
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDraft
import com.emreuyar.pattern.domain.model.HabitEmoji
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.ui.theme.HabitPalette
import java.time.DayOfWeek
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet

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
    /** Set when what the user wants needs Pro, so that the Pro page opens once. */
    val isProRequested: Boolean = false,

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

    val isPro: Boolean = false,
    /** The color of the habit being edited, which it keeps without Pro. */
    val storedColor: String? = null,
    /** The colors that cannot be picked without Pro. */
    val lockedColors: ImmutableSet<String> = lockedColors(isPro = false, storedColor = null),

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

    fun withPro(isPro: Boolean) = copy(isPro = isPro, lockedColors = lockedColors(isPro, storedColor))

    fun withStoredColor(color: String) = copy(storedColor = color, lockedColors = lockedColors(isPro, color))

    /** Fills the form with the [habit], keeping the defaults for what its type does not use. */
    fun withHabit(habit: Habit) = copy(
        habitName = habit.name,
        habitType = habit.type,
        emoji = habit.iconCode,
        selectedColor = habit.accentColorHex,
        motivation = habit.motivation.orEmpty(),
        scheduledDays = DayOfWeek.entries
            .filter { it in habit.scheduledDays }
            .toImmutableList(),
        durationHours = habit.durationInMinutes?.div(60) ?: durationHours,
        durationMinutes = habit.durationInMinutes?.rem(60) ?: durationMinutes,
        taskCount = habit.taskCount ?: taskCount,
        reminderEnabled = habit.reminderTime != null,
        reminderTime = habit.reminderTime ?: reminderTime
    )
}

/** Every color but the free ones needs Pro; a habit keeps its [storedColor] when Pro ends. */
private fun lockedColors(isPro: Boolean, storedColor: String?): ImmutableSet<String> =
    if (isPro) {
        persistentSetOf()
    } else {
        HabitPalette.colors.filterNot { it in HabitPalette.freeColors || it == storedColor }.toImmutableSet()
    }
