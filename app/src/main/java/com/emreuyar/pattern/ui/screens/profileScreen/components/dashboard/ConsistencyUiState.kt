package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.HabitConsistency
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** The habits completed most reliably in the last 30 days, the most reliable first. */
@Immutable
data class ConsistencyUiState(
    val topHabits: ImmutableList<HabitConsistency> = persistentListOf()
)
