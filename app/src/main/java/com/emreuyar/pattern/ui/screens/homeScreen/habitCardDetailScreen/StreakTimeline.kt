package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.streak.StreakMilestones
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

enum class MilestoneStatus { ACHIEVED, NEXT, UPCOMING }

@Immutable
data class StreakMilestoneUi(
    val day: Int,
    val status: MilestoneStatus
)

@Immutable
data class StreakTimelineUi(
    val milestones: ImmutableList<StreakMilestoneUi>,
    /** How much of the way from the last achieved milestone to the next one is done, from 0 to 1. */
    val progressToNext: Float,
    val daysToNext: Int
)

private const val TIMELINE_LENGTH = 4
private const val MAX_ACHIEVED = 2

/**
 * Builds the window of milestones around [currentStreak]: up to two achieved ones, the next one,
 * and the ones after it.
 */
fun buildStreakTimeline(currentStreak: Int): StreakTimelineUi {
    val achieved = StreakMilestones.all.takeWhile { it <= currentStreak }.toList()
    val remaining = StreakMilestones.all.drop(achieved.size)
    val previous = achieved.lastOrNull() ?: 0
    val next = remaining.first()

    val shownAchieved = achieved.takeLast(MAX_ACHIEVED)
    val shownRemaining = remaining.take(TIMELINE_LENGTH - shownAchieved.size)

    return StreakTimelineUi(
        milestones = (shownAchieved + shownRemaining).map { day ->
            StreakMilestoneUi(
                day = day,
                status = when {
                    day <= currentStreak -> MilestoneStatus.ACHIEVED
                    day == next -> MilestoneStatus.NEXT
                    else -> MilestoneStatus.UPCOMING
                }
            )
        }.toImmutableList(),
        progressToNext = (currentStreak - previous).toFloat() / (next - previous),
        daysToNext = next - currentStreak
    )
}
