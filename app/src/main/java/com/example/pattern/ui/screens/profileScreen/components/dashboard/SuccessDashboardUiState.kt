package com.example.pattern.ui.screens.profileScreen.components.dashboard

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.pattern.R
import com.example.pattern.domain.model.HabitStat
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class SuccessDashboardUiState(
    val doneCount: Int = 0,
    val missedCount: Int = 0,
    val successRate: Float = 0f,
    @param:StringRes val status: Int = R.string.insights_status_starting,
    val xpPoints: Int = 0,
    val topDoneHabits: ImmutableList<HabitStat> = persistentListOf(),
    val topMissedHabits: ImmutableList<HabitStat> = persistentListOf()
)
