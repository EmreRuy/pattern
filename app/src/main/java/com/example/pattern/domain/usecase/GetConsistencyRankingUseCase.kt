package com.example.pattern.domain.usecase

import com.example.pattern.di.DefaultDispatcher
import com.example.pattern.domain.model.ConsistencyRanking
import com.example.pattern.domain.model.InsightPeriod
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.time.AppClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * The habits completed most reliably in a period and those that need attention, kept up to date.
 */
class GetConsistencyRankingUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(period: InsightPeriod): Flow<ConsistencyRanking> = combine(
        habitRepository.getAllHabitsStream(),
        dailyLogRepository.getAllDailyStatesStream()
    ) { habits, history ->
        val ranked = rankAllByConsistency(habits, history.completedDatesByHabit(), period.days, clock.today())
        val (mostConsistent, needsAttention) = rankConsistency(ranked)
        ConsistencyRanking(mostConsistent = mostConsistent, needsAttention = needsAttention)
    }.flowOn(defaultDispatcher)
}
