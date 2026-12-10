package com.example.pattern.domain.model

/**
 * The habits completed most reliably in a period, the [mostConsistent], and those that
 * [needsAttention], never one habit in both.
 */
data class ConsistencyRanking(
    val mostConsistent: List<HabitConsistency> = emptyList(),
    val needsAttention: List<HabitConsistency> = emptyList()
)
