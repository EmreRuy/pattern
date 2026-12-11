package com.emreuyar.pattern.ui.screens.homeScreen

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.usecase.GetHabitProjectionDataUseCase
import com.emreuyar.pattern.domain.usecase.UpdateHabitProgressUseCase
import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.time.AppClock
import com.emreuyar.pattern.ui.model.HabitCardModel
import com.emreuyar.pattern.ui.screens.homeScreen.mapper.HabitProjectionMapper
import com.emreuyar.pattern.domain.model.TimePeriod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

private const val TAG = "HomeViewModel"

/**
 * The Home screen: the selected day, the habits projected onto the calendar and the user's actions
 * on them. A running timer is not written to the database while it ticks, so the state only changes
 * when a habit or a day's progress does.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    habitRepository: HabitRepository,
    private val getHabitProjectionDataUseCase: GetHabitProjectionDataUseCase,
    private val updateHabitProgressUseCase: UpdateHabitProgressUseCase,
    private val projectionMapper: HabitProjectionMapper,
    private val savedStateHandle: SavedStateHandle,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _selectedDate = savedStateHandle.getStateFlow("selected_date", clock.today())
    private val _todayFlow = MutableStateFlow(clock.today())
    private val message = MutableStateFlow<Int?>(null)

    private val timePeriodFlow = flow {
        while (true) {
            emit(currentTimePeriod())
            delay(60_000) // Update every minute
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<HomeUiState> = combine(
        combine(_selectedDate, _todayFlow) { date, today -> date to today },
        _todayFlow.flatMapLatest { today -> getHabitProjectionDataUseCase(today) },
        timePeriodFlow,
        habitRepository.getAllHabitsStream().map { it.isNotEmpty() }.distinctUntilChanged(),
        message
    ) { dateAndToday, projectionData, timePeriod, hasHabits, userMessage ->
        val (date, today) = dateAndToday
        
        HomeUiState.Success(
            selectedDate = date,
            today = today,
            projectionData = projectionData,
            completions = projectionData.completions,
            hasAnyHabits = hasHabits,
            timePeriod = timePeriod,
            isLoading = false,
            message = userMessage
        ) as HomeUiState
    }
    .catch { e ->
        Log.e(TAG, "Failed to load habits", e)
        emit(HomeUiState.Error)
    }
    .flowOn(defaultDispatcher)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState.Success(
            selectedDate = _selectedDate.value,
            today = _todayFlow.value,
            timePeriod = currentTimePeriod(),
            isLoading = true
        )
    )

    fun project(date: LocalDate): List<HabitCardModel> {
        val state = uiState.value
        return if (state is HomeUiState.Success && state.projectionData != null) {
            projectionMapper.map(state.projectionData, date, state.today)
        } else {
            emptyList()
        }
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnResume -> {
                // Assert date validity upon screen re-entry
                refreshDateIfStale()
            }
            is HomeUiEvent.OnDateSelected -> {
                if (_selectedDate.value != event.date) {
                    savedStateHandle["selected_date"] = event.date
                }
            }
            is HomeUiEvent.OnTimerStart -> recordProgress { startTimer(event.habitId, event.date) }
            is HomeUiEvent.OnTimerPause -> recordProgress { pauseTimer(event.habitId, event.date) }
            is HomeUiEvent.OnTimerResume -> recordProgress { resumeTimer(event.habitId, event.date) }
            is HomeUiEvent.OnTimerFinish -> recordProgress { finishTimer(event.habitId, event.date) }
            is HomeUiEvent.OnTimerUnfinish -> recordProgress { unfinishTimer(event.habitId, event.date) }
            is HomeUiEvent.OnTaskToggle -> recordProgress { toggleTask(event.habitId, event.date, event.completed) }
            is HomeUiEvent.OnTaskIncrement -> recordProgress { incrementTask(event.habitId, event.date) }
            HomeUiEvent.OnMessageShown -> message.value = null
        }
    }

    /** Records progress on a habit, and tells the user if it could not be saved. */
    private fun recordProgress(action: suspend UpdateHabitProgressUseCase.() -> Unit) {
        viewModelScope.launch {
            try {
                updateHabitProgressUseCase.action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to record progress", e)
                message.value = R.string.error_generic
            }
        }
    }

    private fun currentTimePeriod(): TimePeriod =
        TimePeriod.of(clock.now().toLocalTime())

    private fun refreshDateIfStale() {
        val currentToday = clock.today()
        val oldToday = _todayFlow.value
        
        if (oldToday != currentToday) {
            _todayFlow.value = currentToday
            
            // If the user was viewing "Today" on the old date, automatically 
            // shift them to the new "Today".
            if (_selectedDate.value == oldToday) {
                savedStateHandle["selected_date"] = currentToday
            }
        }
    }
}
