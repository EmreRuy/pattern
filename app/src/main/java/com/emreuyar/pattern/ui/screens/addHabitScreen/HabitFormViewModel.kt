package com.emreuyar.pattern.ui.screens.addHabitScreen

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.EmojiCategory
import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDraft
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.search
import com.emreuyar.pattern.domain.repository.EmojiRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.repository.ProRepository
import com.emreuyar.pattern.domain.usecase.CreateHabitResult
import com.emreuyar.pattern.domain.usecase.CreateHabitUseCase
import com.emreuyar.pattern.domain.usecase.UpdateHabitUseCase
import com.emreuyar.pattern.ui.theme.HabitPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import javax.inject.Inject

private const val TAG = "HabitFormViewModel"
private const val MaxNameLength = 20
private const val MaxMotivationLength = 200
private const val InputKey = "input"

/** Edits the habit given by the navigation argument "habitId", or creates one if there is none. */
@HiltViewModel
class HabitFormViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val emojiRepository: EmojiRepository,
    private val createHabit: CreateHabitUseCase,
    private val updateHabit: UpdateHabitUseCase,
    private val proRepository: ProRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val habitId: Int? = savedStateHandle["habitId"]

    /** What the user had entered before the process was killed, if it was. */
    private val restoredInput: HabitFormInput? = savedStateHandle.get<String>(InputKey)?.let(HabitFormInput::decode)

    // Exposed directly: text fields lose characters if their value comes back with a delay.
    private val _uiState = MutableStateFlow(
        HabitFormUiState(isEditing = habitId != null).let { blank ->
            when {
                restoredInput != null -> blank.withInput(restoredInput)
                habitId != null -> blank.copy(isLoading = true)
                else -> blank
            }
        }
    )
    val uiState: StateFlow<HabitFormUiState> = _uiState.asStateFlow()

    private var isSaving = false

    init {
        if (habitId != null) loadHabit(habitId)
        observeEmojis()
        observePro()
        keepInput()
    }

    private fun loadHabit(id: Int) {
        viewModelScope.launch {
            val habit = habitRepository.getHabitOnce(id)
            _uiState.update {
                when {
                    habit == null -> it.copy(isFinished = true)
                    // A restored form keeps the user's changes instead of the habit as it is stored.
                    restoredInput != null -> it.withStoredColor(habit.paletteColor)
                    else -> it.withHabit(habit).withStoredColor(habit.paletteColor).copy(isLoading = false)
                }
            }
        }
    }

    private fun observePro() {
        proRepository.access
            .map { it.isPro }
            .distinctUntilChanged()
            .onEach { isPro -> _uiState.update { it.withPro(isPro) } }
            .launchIn(viewModelScope)
    }

    /** Keeps the input in the saved state, once the habit being edited has been filled in. */
    private fun keepInput() {
        _uiState
            .filterNot { it.isLoading }
            .map { it.input }
            .distinctUntilChanged()
            .onEach { savedStateHandle[InputKey] = it.encode() }
            .launchIn(viewModelScope)
    }

    private fun observeEmojis() {
        combine(
            emojiRepository.getAllEmojis(),
            emojiRepository.getCategories(),
            _uiState.map { it.emojiSearchQuery }.distinctUntilChanged(),
            _uiState.map { it.selectedEmojiCategory }.distinctUntilChanged()
        ) { emojis, categories, query, category ->
            _uiState.update {
                it.copy(
                    filteredEmojis = emojis.search(query, category).toImmutableList(),
                    availableEmojiCategories = categories.toImmutableList()
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onStepChange(step: HabitFormStep) = _uiState.update { it.copy(currentStep = step) }

    fun onNameChange(name: String) = _uiState.update { it.copy(habitName = name.take(MaxNameLength)) }

    fun onTypeChange(type: HabitType) = _uiState.update { it.copy(habitType = type) }

    /** Adds or removes the [day], keeping the days in week order. */
    fun onDayToggle(day: DayOfWeek) = _uiState.update { state ->
        val days = state.scheduledDays
        state.copy(
            scheduledDays = DayOfWeek.entries
                .filter { if (it == day) it !in days else it in days }
                .toImmutableList()
        )
    }

    fun onDurationChange(hours: Int, minutes: Int) =
        _uiState.update { it.copy(durationHours = hours, durationMinutes = minutes) }

    fun onTaskCountChange(count: Int) = _uiState.update { it.copy(taskCount = count) }

    fun onMotivationChange(motivation: String) =
        _uiState.update { it.copy(motivation = motivation.take(MaxMotivationLength)) }

    /** Picks the [color], or opens the Pro page for a color that needs Pro. */
    fun onColorSelected(color: String) = _uiState.update {
        if (color in it.lockedColors) {
            it.copy(isProRequested = true)
        } else {
            it.copy(selectedColor = color, currentStep = HabitFormStep.Main)
        }
    }

    fun onEmojiSelected(emoji: String) = _uiState.update {
        it.copy(emoji = emoji, currentStep = HabitFormStep.Main, showCustomEmojiDialog = false)
    }

    fun onEmojiSearchQueryChange(query: String) = _uiState.update { it.copy(emojiSearchQuery = query) }

    fun onEmojiCategoryChange(category: EmojiCategory) =
        _uiState.update { it.copy(selectedEmojiCategory = category) }

    fun onShowCustomEmojiDialogChange(show: Boolean) = _uiState.update { it.copy(showCustomEmojiDialog = show) }

    /** Reminders can only be turned on if [canNotify], otherwise the user is asked to allow them. */
    fun onReminderEnabledChange(enabled: Boolean, canNotify: Boolean) = _uiState.update {
        if (enabled && !canNotify) it.copy(showPermissionDialog = true) else it.copy(reminderEnabled = enabled)
    }

    fun onReminderTimeClick(canNotify: Boolean) = _uiState.update {
        if (canNotify) it.copy(showTimePicker = true) else it.copy(showPermissionDialog = true)
    }

    fun onReminderTimeChange(time: String) = _uiState.update { it.copy(reminderTime = time, showTimePicker = false) }

    fun onTimePickerDismiss() = _uiState.update { it.copy(showTimePicker = false) }

    fun onPermissionDialogDismiss() = _uiState.update { it.copy(showPermissionDialog = false) }

    /** Turns on the reminder the user wanted if they come back after allowing notifications. */
    fun onResume(canNotify: Boolean) = _uiState.update {
        if (canNotify && it.showPermissionDialog) {
            it.copy(reminderEnabled = true, showPermissionDialog = false)
        } else {
            it
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    fun onProRequestHandled() = _uiState.update { it.copy(isProRequested = false) }

    fun save() {
        val state = _uiState.value
        // Still true after success, so that tapping again while the page closes adds no second habit.
        if (isSaving || state.isLoading) return
        if (!state.isValid) {
            _uiState.update { it.copy(message = state.inputErrorRes) }
            return
        }
        // Picked with Pro before the form was restored, and Pro has ended since.
        if (state.selectedColor in state.lockedColors) {
            _uiState.update { it.copy(isProRequested = true) }
            return
        }

        isSaving = true
        viewModelScope.launch {
            try {
                if (store(state.toDraft())) {
                    _uiState.update { it.copy(isFinished = true) }
                } else {
                    isSaving = false
                    _uiState.update { it.copy(isProRequested = true) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save habit", e)
                isSaving = false
                _uiState.update { it.copy(message = R.string.error_generic) }
            }
        }
    }

    /**
     * Adds or updates the habit. False if it could not be added because the free habits are used
     * up, which the add button normally prevents, but not for a form that was open before.
     */
    private suspend fun store(draft: HabitDraft): Boolean {
        if (habitId != null) {
            updateHabit(habitId, draft)
            return true
        }
        return createHabit(draft) == CreateHabitResult.Created
    }
}

/** The color the habit is shown in, which may differ from the stored one; see [HabitPalette.closestTo]. */
private val Habit.paletteColor: String get() = HabitPalette.closestTo(accentColorHex)
