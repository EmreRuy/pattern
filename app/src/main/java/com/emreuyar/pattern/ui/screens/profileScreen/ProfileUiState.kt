package com.emreuyar.pattern.ui.screens.profileScreen

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.XPDistribution
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ConsistencyUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.RhythmUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.SuccessScoreUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.TimeInvestedUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummaryUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ProfileUiState(
    val successScore: SuccessScoreUiState = SuccessScoreUiState(),
    val consistency: ConsistencyUiState = ConsistencyUiState(),
    /** The longest streaks, the longest first, each with where its habit stands now. */
    val bestStreaks: ImmutableList<StreakRecordUi> = persistentListOf(),
    /** What the longest of the [bestStreaks] means, or null without one. */
    val streakInsight: StreakInsightUi? = null,
    val timeInvested: TimeInvestedUiState = TimeInvestedUiState(),
    val xpDistribution: XPDistribution = XPDistribution(),
    val rhythm: RhythmUiState = RhythmUiState(),
    val lastWeek: WeekSummaryUiState = WeekSummaryUiState(),
    /** Whether any habit was added. Without one, the page has nothing to tell yet. */
    val hasHabits: Boolean = false,
    /** Insights are part of Pro: without it they are shown only blurred. */
    val isLocked: Boolean = false,
    val isLoading: Boolean = false
) {
    /** Whether the page asks to add a first habit instead of showing empty insights. */
    val isEmpty: Boolean get() = !isLoading && !hasHabits
}
