package com.emreuyar.pattern.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/** A habit with all of its days. */
data class HabitWithHistory(
    @Embedded val habit: Habit,
    @Relation(
        parentColumn = "id",
        entityColumn = "habit_id"
    )
    val history: List<HabitDailyState>
)
