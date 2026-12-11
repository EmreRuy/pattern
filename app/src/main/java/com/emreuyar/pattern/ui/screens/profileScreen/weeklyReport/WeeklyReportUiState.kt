package com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.FocusUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummaryUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * The report of the week [weeksAgo] weeks before the current one, which starts on [weekStart]:
 * its summary, each of its days, the habits that did best and worst, and the advice for this week:
 * the [focus] and the [keystone] habit, both given only with the current and the last week, as they
 * look ahead.
 */
@Immutable
data class WeeklyReportUiState(
    val weeksAgo: Int = WeeklyReportViewModel.DefaultWeeksAgo,
    val weekStart: LocalDate? = null,
    val summary: WeekSummaryUiState = WeekSummaryUiState(),
    val days: ImmutableList<WeekDayUiState> = persistentListOf(),
    val bestHabits: ImmutableList<HabitConsistency> = persistentListOf(),
    val habitToWatch: HabitConsistency? = null,
    val focus: FocusUiState? = null,
    val keystone: KeystoneUiState? = null,
    val canGoBack: Boolean = false,
    val isLoading: Boolean = true
) {
    val canGoForward: Boolean get() = weeksAgo > 0

    /** The week is empty because the habits are newer than it: the first report is still to come. */
    val isBeforeFirstWeek: Boolean get() = summary.isEmpty && !canGoBack
}

/** A day of the week with its completion [rate], between 0 and 1. */
@Immutable
data class WeekDayUiState(
    val dayOfWeek: DayOfWeek,
    val rate: Float,
    val isBest: Boolean
)
