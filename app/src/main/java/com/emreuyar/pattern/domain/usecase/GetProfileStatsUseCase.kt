package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.model.*
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.streak.StreakCalculator
import com.emreuyar.pattern.domain.time.AppClock
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * 1. Zero-Allocation Dates: Uses Set<LocalDate> directly from the repository.
 * 2. XP is the sum of what each completion earned, as stored with it.
 * 3. Offloads all computations to the default dispatcher.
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

            val xpDistribution = calculateXPDistribution(habits, allHistory)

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
                successTrend = consistency.trend,
                totalHabits = habits.size,
                mostConsistent = consistency.mostConsistent.toImmutableList(),
                bestStreaks = bestStreaks.toImmutableList(),
                xpDistribution = xpDistribution,
                rhythm = rhythm,
                lastWeek = lastWeek,
                timeInvestment = timeInvestment
            )
        }.flowOn(defaultDispatcher)
    }
}
