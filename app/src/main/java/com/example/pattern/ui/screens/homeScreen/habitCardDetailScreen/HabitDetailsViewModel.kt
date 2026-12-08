package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pattern.di.DefaultDispatcher
import com.example.pattern.domain.experience.ExperienceUtils
import com.example.pattern.domain.model.HabitWithHistory
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.streak.StreakCalculator
import com.example.pattern.domain.time.AppClock
import com.example.pattern.domain.usecase.DeleteHabitUseCase
import com.example.pattern.ui.theme.habitColor
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
sealed interface HabitDetailsUiState {
    data object Loading : HabitDetailsUiState
    data class Success(val habit: HabitDetailsUi) : HabitDetailsUiState
    data object Error : HabitDetailsUiState
}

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
    private var isDeleting = false

    val uiState: StateFlow<HabitDetailsUiState> = repository.getHabitWithHistoryStream(habitId)
        .distinctUntilChanged()
        .map { habitWithHistory ->
            if (habitWithHistory == null) {
                HabitDetailsUiState.Error
            } else {
                HabitDetailsUiState.Success(habitWithHistory.toUi())
            }
        }
        .flowOn(defaultDispatcher)
        // A deleted habit stays visible while its page closes.
        .filterNot { it is HabitDetailsUiState.Error && isDeleting }
        .distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HabitDetailsUiState.Loading
        )

    fun onDelete() {
        isDeleting = true
        viewModelScope.launch { deleteHabit(habitId) }
    }

    private fun HabitWithHistory.toUi(): HabitDetailsUi {
        val habit = this.habit
        val dailyStates = this.history
        val today = clock.today()
        val streakInfo = streakCalculator.calculate(habit, dailyStates, today)
        val totalXP = dailyStates.sumOf { ExperienceUtils.calculateHabitXP(habit, it) }
        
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
                .filterIndexed { index, _ -> habit.selectedDays.getOrElse(index) { false } }
                .toImmutableList(),
            createdOn = habit.createdAtLocalDate,
            levelInfo = ExperienceUtils.getLevelInfo(totalXP),
            activity = buildActivityPulse(
                completedDates = dailyStates.filter { it.isCompleted }.mapTo(mutableSetOf()) { it.date },
                createdOn = habit.createdAtLocalDate,
                today = today
            ),
            reminderTime = habit.reminderTime,
            motivation = habit.motivation
        )
    }
}
