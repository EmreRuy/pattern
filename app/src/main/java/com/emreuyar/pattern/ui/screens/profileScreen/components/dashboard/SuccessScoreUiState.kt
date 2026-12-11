package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.R

/** The share of scheduled habits completed in the last 30 days, and how it changed. */
@Immutable
data class SuccessScoreUiState(
    /** Between 0 and 1. */
    val rate: Float = 0f,
    /** Null until enough days were scheduled for a level to mean anything, see [SuccessLevel.MinScheduled]. */
    val level: SuccessLevel? = null,
    /** Percentage points the rate rose or fell by since the 30 days before, if there were any. */
    val trendPoints: Int? = null,
    val completedCount: Int = 0,
    val missedCount: Int = 0
) {
    /** Whether no habit was scheduled in the last 30 days, so that there is nothing to score. */
    val isEmpty: Boolean get() = completedCount + missedCount == 0
}

/** How a success rate ranks, from the highest level down. Each level starts at its [minRate]. */
enum class SuccessLevel(@param:StringRes val title: Int, val minRate: Float) {
    ELITE(R.string.insights_status_elite, minRate = 0.9f),
    OPTIMAL(R.string.insights_status_optimal, minRate = 0.75f),
    STABLE(R.string.insights_status_stable, minRate = 0.5f),
    GAINING(R.string.insights_status_gaining, minRate = 0.25f),
    STARTING(R.string.insights_status_starting, minRate = 0f);

    companion object {
        /** How many scheduled days a rate needs before it ranks, so that one good day is not elite. */
        const val MinScheduled = 7

        fun of(rate: Float): SuccessLevel = entries.firstOrNull { rate >= it.minRate } ?: STARTING
    }
}
