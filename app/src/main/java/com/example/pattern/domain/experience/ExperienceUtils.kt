package com.example.pattern.domain.experience

import com.example.pattern.domain.model.Habit
import com.example.pattern.domain.model.HabitDailyState
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.LevelInfo
import com.example.pattern.domain.model.LevelTitle
import com.example.pattern.domain.model.NextLevel

object ExperienceUtils {
    // XP Rewards
    private const val XP_TASK_COMPLETION = 15
    private const val XP_QUIT_COMPLETION = 20
    private const val XP_BUILD_BASE = 10
    private const val XP_BUILD_PER_15_MINS = 5

    private val THRESHOLDS = listOf(0, 100, 300, 700, 1500, 3100, 6300, 12700, 25500, 51100, 102300, 204700)
    /**
     * Calculates XP for a single habit completion.
     */
    fun calculateHabitXP(habit: Habit, dailyState: HabitDailyState): Int {
        if (!dailyState.isCompleted) return 0

        return when (habit.type) {
            HabitType.TASK -> XP_TASK_COMPLETION
            HabitType.QUIT -> XP_QUIT_COMPLETION
            HabitType.BUILD -> {
                val durationBonus = ((habit.durationInMinutes ?: 0) / 15) * XP_BUILD_PER_15_MINS
                XP_BUILD_BASE + durationBonus
            }
        }
    }

    /**
     * Calculates the maximum possible XP for a habit in a single day.
     */
    fun calculateMaxXP(habit: Habit): Int {
        return when (habit.type) {
            HabitType.TASK -> XP_TASK_COMPLETION
            HabitType.QUIT -> XP_QUIT_COMPLETION
            HabitType.BUILD -> {
                val durationBonus = ((habit.durationInMinutes ?: 0) / 15) * XP_BUILD_PER_15_MINS
                XP_BUILD_BASE + durationBonus
            }
        }
    }

    /**
     * Determines Level and Title based on total accumulated XP.
     */
    fun getLevelInfo(totalXP: Int): LevelInfo {
        val index = THRESHOLDS.indexOfLast { totalXP >= it }.coerceAtLeast(0)
        val currentThreshold = THRESHOLDS[index]
        val nextThreshold = THRESHOLDS.getOrNull(index + 1)

        return LevelInfo(
            level = index + 1,
            title = LevelTitle.entries[index],
            currentXP = totalXP,
            progress = if (nextThreshold == null) {
                1f
            } else {
                ((totalXP - currentThreshold).toFloat() / (nextThreshold - currentThreshold)).coerceIn(0f, 1f)
            },
            nextLevel = nextThreshold?.let {
                NextLevel(title = LevelTitle.entries[index + 1], remainingXP = it - totalXP)
            }
        )
    }
}
