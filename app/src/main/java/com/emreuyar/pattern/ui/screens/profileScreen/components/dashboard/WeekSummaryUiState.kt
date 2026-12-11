package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Immutable

/**
 * How a week went: its [rate] and the change in points since the week before, the habits it was
 * made of, and the time and XP earned in it.
 */
@Immutable
data class WeekSummaryUiState(
    val rate: Float = 0f,
    val trendPoints: Int? = null,
    val completed: Int = 0,
    val scheduled: Int = 0,
    val minutes: Int = 0,
    val xp: Int = 0
) {
    /** Whether no habit was scheduled in the week, so that there is nothing to report. */
    val isEmpty: Boolean get() = scheduled == 0
}
