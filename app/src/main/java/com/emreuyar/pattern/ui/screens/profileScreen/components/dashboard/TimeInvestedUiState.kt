package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * The time spent with the timer in the last 30 days, how many percent it changed by since the 30
 * days before, which is null if there is nothing to compare with, and where most of it went. Only
 * habits with a minute or more are listed.
 */
@Immutable
data class TimeInvestedUiState(
    val totalMinutes: Int = 0,
    val changePercent: Int? = null,
    val habits: ImmutableList<HabitTimeUiState> = persistentListOf()
) {
    /** Whether less than a minute was spent with the timer, which would only read as 0 minutes. */
    val isEmpty: Boolean get() = totalMinutes == 0
}

/** The time spent with the timer on a habit, in whole [minutes]. */
@Immutable
data class HabitTimeUiState(
    val habitId: Int,
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val minutes: Int
)
