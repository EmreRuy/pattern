package com.example.pattern.ui.screens.profileScreen.mapper

import com.example.pattern.R
import com.example.pattern.domain.model.*
import com.example.pattern.ui.screens.profileScreen.ProfileUiState
import com.example.pattern.ui.screens.profileScreen.StreakInsightUi
import com.example.pattern.ui.screens.profileScreen.components.dashboard.SuccessDashboardUiState
import kotlinx.collections.immutable.toImmutableList

object ProfileStateMapper {

    fun mapToUiState(stats: ProfileStats): ProfileUiState {
        return ProfileUiState(
            levelInfo = stats.levelInfo,
            weeklyXpHistory = stats.weeklyXpHistory,
            xpHistory = stats.xpHistory,
            yearlyXpHistory = stats.yearlyXpHistory,
            successDashboard = calculateSuccessDashboard(stats),
            xpDistribution = stats.xpDistribution,
            totalHabits = stats.totalHabits,
            successRate = stats.successRate,
            bestStreaks = stats.bestStreaks,
            streakInsight = calculateStreakInsight(stats.bestStreaks),
            activeDaysAnalysis = stats.activeDaysAnalysis,
            isLoading = false
        )
    }

    private fun calculateSuccessDashboard(stats: ProfileStats): SuccessDashboardUiState {
        val doneCount = stats.doneCount
        val missedCount = stats.missedCount
        
        val successRate = if (doneCount + missedCount > 0) {
            doneCount.toFloat() / (doneCount + missedCount)
        } else 0f

        val status = when {
            successRate >= 0.9f -> R.string.insights_status_elite
            successRate >= 0.75f -> R.string.insights_status_optimal
            successRate >= 0.5f -> R.string.insights_status_stable
            successRate >= 0.25f -> R.string.insights_status_gaining
            else -> R.string.insights_status_starting
        }

        return SuccessDashboardUiState(
            doneCount = doneCount,
            missedCount = missedCount,
            successRate = successRate,
            status = status,
            xpPoints = stats.totalXp,
            topDoneHabits = stats.topDoneHabits,
            topMissedHabits = stats.topMissedHabits
        )
    }

    private fun calculateStreakInsight(bestStreaks: List<StreakStat>): StreakInsightUi? {
        val topStreak = bestStreaks.firstOrNull()?.streakCount ?: 0

        return when {
            topStreak >= 66 -> StreakInsightUi.AUTOMATICITY
            topStreak >= 21 -> StreakInsightUi.FORMATION
            topStreak >= 7 -> StreakInsightUi.MOMENTUM
            topStreak > 0 -> StreakInsightUi.SPARK
            else -> null
        }
    }
}
