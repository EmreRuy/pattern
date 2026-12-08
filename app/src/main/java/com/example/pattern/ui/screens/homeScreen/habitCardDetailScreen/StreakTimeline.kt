package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

enum class StreakDayStatus { ACHIEVED, NEXT, UPCOMING }

@Immutable
data class StreakDayUi(
    val day: Int,
    val status: StreakDayStatus,
    val isMilestone: Boolean
)

private const val TIMELINE_LENGTH = 4
private const val RECURRING_MILESTONE_INTERVAL = 50
private val KEY_MILESTONES = setOf(2, 7, 14, 30, 365)

/**
 * Builds the window of streak days around [currentStreak]: up to two achieved days,
 * the next day to complete, and the days after it.
 */
fun buildStreakTimeline(currentStreak: Int): ImmutableList<StreakDayUi> {
    val firstDay = (currentStreak - 1).coerceAtLeast(1)
    return List(TIMELINE_LENGTH) { index ->
        val day = firstDay + index
        StreakDayUi(
            day = day,
            status = when {
                day <= currentStreak -> StreakDayStatus.ACHIEVED
                day == currentStreak + 1 -> StreakDayStatus.NEXT
                else -> StreakDayStatus.UPCOMING
            },
            isMilestone = day in KEY_MILESTONES || day % RECURRING_MILESTONE_INTERVAL == 0
        )
    }.toImmutableList()
}
