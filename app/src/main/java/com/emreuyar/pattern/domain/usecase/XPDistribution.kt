package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.HabitType
import com.emreuyar.pattern.domain.model.XPDistribution

/**
 * The XP earned with each type of habit: the sum of what each completion earned, counted under the
 * habit's current type. Days of habits that are not in [habits] are left out.
 */
internal fun calculateXPDistribution(habits: List<Habit>, history: List<HabitDailyState>): XPDistribution {
    val typeById = habits.associate { it.id to it.type }
    val xpByType = history
        .filter { it.xpEarned > 0 }
        .groupingBy { typeById[it.habitId] }
        .fold(0) { total, state -> total + state.xpEarned }

    val buildXP = xpByType[HabitType.BUILD] ?: 0
    val quitXP = xpByType[HabitType.QUIT] ?: 0
    val taskXP = xpByType[HabitType.TASK] ?: 0
    return XPDistribution(
        buildXP = buildXP,
        quitXP = quitXP,
        taskXP = taskXP,
        totalXP = buildXP + quitXP + taskXP
    )
}
