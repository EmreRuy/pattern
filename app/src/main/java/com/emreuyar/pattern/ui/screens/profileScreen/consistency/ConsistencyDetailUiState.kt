package com.emreuyar.pattern.ui.screens.profileScreen.consistency

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.domain.model.InsightPeriod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * How reliably habits were completed in the selected [period]: the [mostConsistent] ones and those
 * that [needsAttention].
 */
@Immutable
data class ConsistencyDetailUiState(
    val period: InsightPeriod = ConsistencyDetailViewModel.DefaultPeriod,
    val mostConsistent: ImmutableList<HabitConsistency> = persistentListOf(),
    val needsAttention: ImmutableList<HabitConsistency> = persistentListOf(),
    val isLoading: Boolean = true
)
