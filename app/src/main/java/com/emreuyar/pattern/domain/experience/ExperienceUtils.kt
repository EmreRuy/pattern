package com.emreuyar.pattern.domain.experience

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.LevelInfo
import com.emreuyar.pattern.domain.model.LevelTitle
import com.emreuyar.pattern.domain.model.NextLevel

object ExperienceUtils {
    // XP Rewards
    private const val XP_TASK_COMPLETION = 15
    private const val XP_QUIT_COMPLETION = 20
    private const val XP_BUILD_BASE = 10
    private const val XP_BUILD_PER_15_MINS = 5

    private val THRESHOLDS = listOf(0, 100, 300, 700, 1500, 3100, 6300, 12700, 25500, 51100, 102300, 204700)

    /**
     * The XP a completion of the [habit] earns with its current settings: a Grow habit earns more
     * the longer it lasts. It is stored with the completion, so a later change does not rewrite it.
     */
    fun xpForCompletion(habit: Habit): Int = when (habit.type) {
        HabitType.TASK -> XP_TASK_COMPLETION
        HabitType.QUIT -> XP_QUIT_COMPLETION
        HabitType.BUILD -> XP_BUILD_BASE + ((habit.durationInMinutes ?: 0) / 15) * XP_BUILD_PER_15_MINS
    }

    /** The mastery level a habit has reached with [totalXP]. */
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
