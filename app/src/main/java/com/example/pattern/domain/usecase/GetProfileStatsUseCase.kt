package com.example.pattern.domain.usecase

import com.example.pattern.di.DefaultDispatcher
import com.example.pattern.domain.model.*
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.experience.ExperienceUtils
import com.example.pattern.domain.streak.StreakCalculator
import com.example.pattern.domain.time.AppClock
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * 1. Zero-Allocation Dates: Uses Set<LocalDate> directly from the repository.
 * 2. Reference Performance: Uses pre-calculated habit.createdAtLocalDate.
 * 3. Single-pass XP distribution and ranking generation.
 * 4. Offloads all computations to the default dispatcher.
 */
class GetProfileStatsUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val streakCalculator: StreakCalculator,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(): Flow<ProfileStats> {
        return combine(
            habitRepository.getAllHabitsStream(),
            dailyLogRepository.getAllDailyStatesStream()
        ) { habits, allHistory ->
            val today = clock.today()
            val completedDatesMap = allHistory.completedDatesByHabit()

            // 1. Core Metrics Calculation
            var totalXP = 0
            var buildXP = 0
            var quitXP = 0
            var taskXP = 0

            habits.forEach { habit ->
                val completionDates = completedDatesMap[habit.id] ?: emptySet()
                val habitDone = completionDates.size

                val habitXpPerCompletion = ExperienceUtils.calculateMaxXP(habit)
                val totalHabitXp = habitDone * habitXpPerCompletion
                totalXP += totalHabitXp

                when (habit.type) {
                    HabitType.BUILD -> buildXP += totalHabitXp
                    HabitType.QUIT -> quitXP += totalHabitXp
                    HabitType.TASK -> taskXP += totalHabitXp
                }
            }

            val levelInfo = ExperienceUtils.getLevelInfo(totalXP)

            // 2. Rankings
            val consistency = calculateConsistency(habits, completedDatesMap, today)
            val bestStreaks = calculateBestStreaks(habits, allHistory, today, streakCalculator)

            val rhythm = calculateRhythm(habits, allHistory, completedDatesMap, today, clock.zone())
            val timeInvestment = calculateTimeInvestment(habits, allHistory, today)
            val lastWeek = calculateWeeklyReport(
                habits = habits,
                history = allHistory,
                completedDates = completedDatesMap,
                weekStart = weekStartOf(today).minusWeeks(1),
                today = today
            )

            ProfileStats(
                levelInfo = levelInfo,
                successTrend = consistency.trend,
                totalXp = totalXP,
                totalHabits = habits.size,
                mostConsistent = consistency.mostConsistent.toImmutableList(),
                bestStreaks = bestStreaks.toImmutableList(),
                xpDistribution = XPDistribution(
                    buildXP = buildXP,
                    quitXP = quitXP,
                    taskXP = taskXP,
                    totalXP = totalXP
                ),
                rhythm = rhythm,
                lastWeek = lastWeek,
                timeInvestment = timeInvestment
            )
        }.flowOn(defaultDispatcher)
    }
}
