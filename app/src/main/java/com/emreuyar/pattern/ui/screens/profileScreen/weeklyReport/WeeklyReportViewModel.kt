package com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.domain.usecase.GetFocusUseCase
import com.emreuyar.pattern.domain.usecase.GetKeystoneHabitUseCase
import com.emreuyar.pattern.domain.usecase.GetWeeklyReportUseCase
import com.emreuyar.pattern.ui.screens.profileScreen.mapper.WeeklyReportStateMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/**
 * The report of the week the user browses to, which survives process death, and the advice for
 * this week: the focus and the keystone habit.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WeeklyReportViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    getWeeklyReport: GetWeeklyReportUseCase,
    getFocus: GetFocusUseCase,
    getKeystoneHabit: GetKeystoneHabitUseCase
) : ViewModel() {

    // Created once, so that browsing the weeks does not compute the advice again.
    private val focus = getFocus()
    private val keystone = getKeystoneHabit()

    val uiState: StateFlow<WeeklyReportUiState> = savedStateHandle
        .getStateFlow(WeeksAgoKey, DefaultWeeksAgo)
        .flatMapLatest { weeksAgo ->
            combine(getWeeklyReport(weeksAgo), focus, keystone) { report, focus, keystone ->
                WeeklyReportStateMapper.mapToUiState(report, weeksAgo, focus, keystone)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WeeklyReportUiState()
        )

    /** Goes to the week before, as long as a habit existed then. */
    fun onPreviousWeek() {
        val state = uiState.value
        if (state.canGoBack) savedStateHandle[WeeksAgoKey] = state.weeksAgo + 1
    }

    /** Goes to the week after, up to the current one. */
    fun onNextWeek() {
        val state = uiState.value
        if (state.canGoForward) savedStateHandle[WeeksAgoKey] = state.weeksAgo - 1
    }

    companion object {
        /** The last full week, the one the card of the insights reports on. */
        const val DefaultWeeksAgo = 1
        private const val WeeksAgoKey = "weeks_ago"
    }
}
