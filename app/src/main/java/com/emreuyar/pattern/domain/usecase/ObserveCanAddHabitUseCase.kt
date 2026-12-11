package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.pro.FreeTier
import com.emreuyar.pattern.domain.repository.HabitRepository
import com.emreuyar.pattern.domain.repository.ProRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

/** Whether another habit can be added: always with Pro, otherwise up to [FreeTier.MAX_HABITS]. */
class ObserveCanAddHabitUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    private val proRepository: ProRepository
) {
    operator fun invoke(): Flow<Boolean> =
        combine(proRepository.access, habitRepository.getHabitCountStream()) { access, count ->
            access.isPro || count < FreeTier.MAX_HABITS
        }.distinctUntilChanged()
}
