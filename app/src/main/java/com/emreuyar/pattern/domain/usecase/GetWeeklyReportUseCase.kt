package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.di.DefaultDispatcher
import com.emreuyar.pattern.domain.model.WeeklyReport
import com.emreuyar.pattern.domain.repository.DailyLogRepository
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.time.AppClock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/** The report of the week [weeksAgo] weeks before the current one, kept up to date. */
class GetWeeklyReportUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val clock: AppClock,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) {
    operator fun invoke(weeksAgo: Int): Flow<WeeklyReport> = combine(
        habitRepository.getAllHabitsStream(),
        dailyLogRepository.getAllDailyStatesStream()
    ) { habits, history ->
        val today = clock.today()
        calculateWeeklyReport(
            habits = habits,
            history = history,
            completedDates = history.completedDatesByHabit(),
            weekStart = weekStartOf(today).minusWeeks(weeksAgo.toLong()),
            today = today
        )
    }.flowOn(defaultDispatcher)
}
