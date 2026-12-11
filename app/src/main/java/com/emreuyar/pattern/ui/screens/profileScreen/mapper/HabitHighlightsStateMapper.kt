package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.KeystoneAnalysis
import com.emreuyar.pattern.domain.model.StreakStat
import com.emreuyar.pattern.ui.screens.profileScreen.StreakInsightUi
import com.emreuyar.pattern.ui.screens.profileScreen.StreakMilestone
import com.emreuyar.pattern.ui.screens.profileScreen.StreakRecordUi
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

object HabitHighlightsStateMapper {

    fun mapKeystone(analysis: KeystoneAnalysis): KeystoneUiState = when (analysis) {
        KeystoneAnalysis.TooEarly -> KeystoneUiState.TooEarly
        KeystoneAnalysis.RarelyMissed -> KeystoneUiState.RarelyMissed
        KeystoneAnalysis.NoneStandsOut -> KeystoneUiState.NoneStandsOut
        is KeystoneAnalysis.Found -> KeystoneUiState.Found(
            name = analysis.habit.name,
            iconCode = analysis.habit.iconCode,
            colorHex = analysis.habit.colorHex,
            liftPoints = analysis.habit.liftPoints,
            rateWith = analysis.habit.rateWith,
            rateWithout = analysis.habit.rateWithout
        )
    }

    /** The [bestStreaks] in their order. */
    fun mapStreakRecords(bestStreaks: List<StreakStat>): ImmutableList<StreakRecordUi> =
        bestStreaks.map { streak ->
            StreakRecordUi(
                name = streak.name,
                iconCode = streak.iconCode,
                colorHex = streak.colorHex,
                recordDays = streak.streakCount
            )
        }.toImmutableList()

    /**
     * How far the longest of the [bestStreaks], the first, is from its next milestone, or that it
     * reached them all. Null without a streak.
     */
    fun streakInsight(bestStreaks: List<StreakStat>): StreakInsightUi? {
        val longest = bestStreaks.firstOrNull()?.takeIf { it.streakCount > 0 } ?: return null
        val milestone = StreakMilestone.next(longest.streakCount)
            ?: return StreakInsightUi.Automatic(habitName = longest.name)
        return StreakInsightUi.BeforeMilestone(habitName = longest.name, milestone = milestone)
    }
}
