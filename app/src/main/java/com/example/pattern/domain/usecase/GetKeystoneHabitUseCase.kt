package com.example.pattern.domain.usecase

import com.example.pattern.di.DefaultDispatcher
import com.example.pattern.domain.model.KeystoneAnalysis
import com.example.pattern.domain.repository.DailyLogRepository
import com.example.pattern.domain.repository.HabitRepository
import com.example.pattern.domain.time.AppClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/** The habit whose days go best for the others, kept up to date. */
class GetKeystoneHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(): Flow<KeystoneAnalysis> = combine(
        habitRepository.getAllHabitsStream(),
        dailyLogRepository.getAllDailyStatesStream()
    ) { habits, history ->
        calculateKeystoneHabit(habits, history.completedDatesByHabit(), clock.today())
    }.flowOn(defaultDispatcher)
}
