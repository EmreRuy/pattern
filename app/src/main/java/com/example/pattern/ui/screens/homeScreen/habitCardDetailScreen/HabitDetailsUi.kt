package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.LevelInfo
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class HabitDetailsUi(
    val id: Int,
    val name: String,
    val icon: String?,
    val accentColor: Color,
    val currentStreak: Int,
    val streakTimeline: ImmutableList<StreakDayUi>,
    val totalCompletions: Int,
    val type: HabitType,
    val durationInMinutes: Int,
    val taskCount: Int,
    val scheduledDays: ImmutableList<DayOfWeek>,
    val createdOn: LocalDate,
    val levelInfo: LevelInfo,
    val activity: ActivityPulseUi,
    val reminderTime: String? = null,
    val motivation: String? = null
)
