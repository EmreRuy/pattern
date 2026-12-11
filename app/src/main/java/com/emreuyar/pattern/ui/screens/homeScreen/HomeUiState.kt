package com.emreuyar.pattern.ui.screens.homeScreen

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.domain.model.DayCompletion
import com.emreuyar.pattern.domain.usecase.HabitProjectionData
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import java.time.LocalDate

@Immutable
sealed interface HomeUiState {
    
    @Immutable
    data class Success(
        val selectedDate: LocalDate,
        val today: LocalDate,
        val projectionData: HabitProjectionData? = null,
        val completions: ImmutableMap<LocalDate, DayCompletion> = persistentMapOf(),
        val hasAnyHabits: Boolean = false,
        val timePeriod: TimePeriod = TimePeriod.MORNING,
        val isLoading: Boolean = false,
        /** A message to show once, such as why progress could not be saved. */
        @param:StringRes val message: Int? = null
    ) : HomeUiState {
        val isSelectedDateToday: Boolean get() = selectedDate == today
    }

    data object Error : HomeUiState
}

sealed interface HomeUiEvent {
    data object OnResume : HomeUiEvent
    data class OnDateSelected(val date: LocalDate) : HomeUiEvent
    data class OnTimerStart(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data class OnTimerPause(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data class OnTimerResume(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data class OnTimerFinish(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data class OnTimerUnfinish(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data class OnTaskToggle(val habitId: Int, val date: LocalDate, val completed: Boolean) : HomeUiEvent
    data class OnTaskIncrement(val habitId: Int, val date: LocalDate) : HomeUiEvent
    data object OnMessageShown : HomeUiEvent
}
