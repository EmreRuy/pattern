package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.model.Rhythm
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.time.AppClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/** When habits get done, by day of the week and time of day, kept up to date. */
class GetRhythmUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(): Flow<Rhythm> = combine(
        habitRepository.getAllHabitsStream(),
        dailyLogRepository.getAllDailyStatesStream()
    ) { habits, history ->
        calculateRhythm(habits, history, history.completedDatesByHabit(), clock.today(), clock.zone())
    }.flowOn(defaultDispatcher)
}
