package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.experience.ExperienceUtils
import com.emreuyar.pattern.domain.model.HabitWithHistory
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.streak.StreakCalculator
import com.emreuyar.pattern.domain.time.AppClock
import com.emreuyar.pattern.domain.usecase.DeleteHabitUseCase
import com.emreuyar.pattern.ui.theme.habitColor
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
sealed interface HabitDetailsUiState {
    data object Loading : HabitDetailsUiState

    data class Success(
        val habit: HabitDetailsUi,
        /** True once the habit has been deleted, when the page closes. */
        val isDeleted: Boolean = false,
        /** A message to show once, such as why the habit could not be deleted. */
        @param:StringRes val message: Int? = null
    ) : HabitDetailsUiState

    data object Error : HabitDetailsUiState
}

private const val TAG = "HabitDetailsViewModel"

/** Where the deletion of the habit stands. */
private enum class Deletion { NotRequested, InProgress, Done }

@HiltViewModel
class HabitDetailsViewModel @Inject constructor(
    repository: HabitRepository,
    private val deleteHabit: DeleteHabitUseCase,
    private val streakCalculator: StreakCalculator,
    private val clock: AppClock,
    @DefaultDispatcher defaultDispatcher: CoroutineDispatcher,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val habitId: Int = checkNotNull(savedStateHandle["habitId"])
    private val deletion = MutableStateFlow(Deletion.NotRequested)
    private val message = MutableStateFlow<Int?>(null)

    private val habitDetails = repository.getHabitWithHistoryStream(habitId)
        .distinctUntilChanged()
        .map { it?.toUi() }
        .flowOn(defaultDispatcher)
        // Once the user deletes it, the habit stays on the page while the page closes.
        .filterNot { it == null && deletion.value != Deletion.NotRequested }

    val uiState: StateFlow<HabitDetailsUiState> = combine(habitDetails, deletion, message) { habit, deletionStatus, userMessage ->
        if (habit == null) {
            HabitDetailsUiState.Error
        } else {
            HabitDetailsUiState.Success(habit, isDeleted = deletionStatus == Deletion.Done, message = userMessage)
        }
    }
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HabitDetailsUiState.Loading
        )

    /** Deletes the habit; the page closes once it is gone, or shows why it could not be deleted. */
    fun onDelete() {
        if (deletion.value != Deletion.NotRequested) return
        deletion.value = Deletion.InProgress
        viewModelScope.launch {
            try {
                deleteHabit(habitId)
                deletion.value = Deletion.Done
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to delete habit $habitId", e)
                deletion.value = Deletion.NotRequested
                message.value = R.string.error_generic
            }
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private fun HabitWithHistory.toUi(): HabitDetailsUi {
        val habit = this.habit
        val dailyStates = this.history
        val today = clock.today()
        val streakInfo = streakCalculator.calculate(habit, dailyStates, today)
        val totalXP = dailyStates.sumOf { it.xpEarned }
        
        return HabitDetailsUi(
            id = habit.id,
            name = habit.name,
            icon = habit.iconCode,
            accentColor = habitColor(habit.accentColorHex),
            currentStreak = streakInfo.currentStreak,
            streakTimeline = buildStreakTimeline(streakInfo.currentStreak),
            totalCompletions = streakInfo.totalCompletions,
            type = habit.type,
            durationInMinutes = habit.durationInMinutes ?: 0,
            taskCount = habit.taskCount ?: 1,
            scheduledDays = DayOfWeek.entries
                .filter { it in habit.scheduledDays }
                .toImmutableList(),
            createdOn = habit.createdAtLocalDate,
            levelInfo = ExperienceUtils.getLevelInfo(totalXP),
            activity = buildActivityPulse(
                completedDates = dailyStates.filter { it.isCompleted }.mapTo(mutableSetOf()) { it.date },
                startDate = habit.startDate,
                today = today
            ),
            reminderTime = habit.reminderTime,
            motivation = habit.motivation
        )
    }
}
