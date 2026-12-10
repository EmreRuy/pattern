package com.example.pattern.ui.screens.addHabitScreen

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pattern.R
import com.example.pattern.domain.model.EmojiCategory
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.search
import com.example.pattern.domain.repository.EmojiRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.usecase.CreateHabitUseCase
import com.example.pattern.domain.usecase.UpdateHabitUseCase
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
        // A restored form keeps the user's changes instead of the habit as it is stored.
        if (habitId != null && restoredInput == null) loadHabit(habitId)
        observeEmojis()
        keepInput()
    }

    private fun loadHabit(id: Int) {
        viewModelScope.launch {
            val habit = habitRepository.getHabitOnce(id)
            _uiState.update {
                if (habit == null) it.copy(isFinished = true) else it.withHabit(habit).copy(isLoading = false)
            }
        }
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

    fun onColorSelected(color: String) =
        _uiState.update { it.copy(selectedColor = color, currentStep = HabitFormStep.Main) }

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

    fun save() {
        val state = _uiState.value
        // Still true after success, so that tapping again while the page closes adds no second habit.
        if (isSaving || state.isLoading) return
        if (!state.isValid) {
            _uiState.update { it.copy(message = state.inputErrorRes) }
            return
        }

        isSaving = true
        viewModelScope.launch {
            try {
                val draft = state.toDraft()
                if (habitId == null) createHabit(draft) else updateHabit(habitId, draft)
                _uiState.update { it.copy(isFinished = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save habit", e)
                isSaving = false
                _uiState.update { it.copy(message = R.string.error_generic) }
            }
        }
    }
}
