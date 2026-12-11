package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.time.AppClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * Advice on the habit that needs attention most this week, kept up to date, or null while the
 * history supports none. See [calculateFocus].
 */
class GetFocusUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(): Flow<Focus?> = combine(
        habitRepository.getAllHabitsStream(),
        dailyLogRepository.getAllDailyStatesStream()
    ) { habits, history ->
        val today = clock.today()
        val zone = clock.zone()
        val completedDates = history.completedDatesByHabit()
        calculateFocus(
            needsAttention = calculateConsistency(habits, completedDates, today).needsAttention,
            habits = habits,
            history = history,
            completedDates = completedDates,
            today = today,
            zone = zone,
            bestTime = calculateTimeOfDay(habits, history, zone).bestPeriod
        )
    }.flowOn(defaultDispatcher)
}
