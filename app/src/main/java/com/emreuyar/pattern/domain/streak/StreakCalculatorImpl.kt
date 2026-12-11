package com.emreuyar.pattern.domain.streak

import com.emreuyar.pattern.domain.model.Habit
import com.emreuyar.pattern.domain.model.HabitDailyState
import com.emreuyar.pattern.domain.model.StreakInfo
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StreakCalculatorImpl @Inject constructor() : StreakCalculator {

    override fun calculate(
        habit: Habit,
        history: List<HabitDailyState>,
        today: LocalDate
    ): StreakInfo {
        if (history.isEmpty()) return StreakInfo(0, 0, 0)

        val completedEpochs = history
            .filter { it.isCompleted }
            .map { LocalDate.parse(it.date).toEpochDay() }
            .toSet()

        val startEpoch = habit.startDate.toEpochDay()
        val todayEpoch = today.toEpochDay()

        // 1. Core State
        val isCompletedToday = completedEpochs.contains(todayEpoch)
        val isScheduledToday = today.dayOfWeek in habit.scheduledDays
        
        // 2. Calculate Current Streak
        // We start scanning from "effectiveToday"
        // If it's completed today, we start from today.
        // If not completed today but scheduled, today is a "grace period" (streak hasn't broken yet).
        // If not completed today and NOT scheduled, we start from yesterday.
        val currentStreak = calculateCurrentStreak(
            completedEpochs, 
            startEpoch, 
            todayEpoch, 
            isCompletedToday, 
            habit.scheduledDays
        )

        // 3. Calculate Longest Streak (Forward scan)
        val longestStreak = calculateLongestStreak(
            habit,
            completedEpochs,
            startEpoch,
            todayEpoch
        )

        // 4. Determine if At Risk
        // At Risk = Not completed today and today is scheduled.
        val isAtRisk = !isCompletedToday && isScheduledToday

        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalCompletions = completedEpochs.size,
            isAtRisk = isAtRisk,
            isCompletedToday = isCompletedToday
        )
    }

    private fun calculateCurrentStreak(
        completedEpochs: Set<Long>,
        startEpoch: Long,
        todayEpoch: Long,
        isCompletedToday: Boolean,
        scheduledDays: Set<DayOfWeek>
    ): Int {
        var streak = 0
        var checkEpoch = if (isCompletedToday) todayEpoch else todayEpoch - 1

        while (checkEpoch >= startEpoch) {
            if (completedEpochs.contains(checkEpoch)) {
                streak++
            } else {
                if (dayOfWeekOf(checkEpoch) in scheduledDays) break
            }
            checkEpoch--
        }
        return streak
    }

    private fun calculateLongestStreak(
        habit: Habit,
        completedEpochs: Set<Long>,
        startEpoch: Long,
        todayEpoch: Long
    ): Int {
        var longest = 0
        var current = 0
        
        for (epoch in startEpoch..todayEpoch) {
            if (completedEpochs.contains(epoch)) {
                current++
                if (current > longest) longest = current
            } else {
                if (dayOfWeekOf(epoch) in habit.scheduledDays) {
                    current = 0
                }
            }
        }
        return longest
    }

    /** Without creating a [LocalDate]: day 0, 1970-01-01, was a Thursday. */
    private fun dayOfWeekOf(epochDay: Long): DayOfWeek = DayOfWeek.of((epochDay + 3).mod(7) + 1)
}
