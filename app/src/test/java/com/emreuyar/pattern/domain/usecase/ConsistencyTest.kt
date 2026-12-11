package com.emreuyar.pattern.domain.usecase

import com.emreuyar.pattern.domain.model.HabitConsistency
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ConsistencyTest {

    private fun habit(id: Int, completed: Int, scheduled: Int = 10) =
        HabitConsistency(id, "Habit $id", "📚", "#A6BFE8", completed, scheduled)

    @Test
    fun `the most consistent habits have the highest rates`() {
        val (mostConsistent, _) = rankConsistency(
            listOf(habit(1, 5), habit(2, 9), habit(3, 7), habit(4, 8, scheduled = 8), habit(5, 2))
        )

        assertEquals(listOf(4, 2, 3), mostConsistent.map { it.habitId })
    }

    @Test
    fun `equal rates rank the habit done more often first`() {
        val (mostConsistent, _) = rankConsistency(listOf(habit(1, 5, scheduled = 10), habit(2, 10, scheduled = 20)))

        assertEquals(listOf(2, 1), mostConsistent.map { it.habitId })
    }

    @Test
    fun `habits that need attention have the lowest rates and are not among the most consistent`() {
        val (mostConsistent, needsAttention) = rankConsistency(
            listOf(habit(1, 9), habit(2, 8), habit(3, 7), habit(4, 2), habit(5, 5))
        )

        assertEquals(listOf(4, 5), needsAttention.map { it.habitId })
        assertTrue(needsAttention.none { it in mostConsistent })
    }

    @Test
    fun `habits that were never missed need no attention`() {
        val (_, needsAttention) = rankConsistency(
            listOf(habit(1, 10), habit(2, 10), habit(3, 10), habit(4, 10))
        )

        assertTrue(needsAttention.isEmpty())
    }

    @Test
    fun `habits that were never done are not consistent`() {
        val (mostConsistent, needsAttention) = rankConsistency(listOf(habit(1, 0)))

        assertTrue(mostConsistent.isEmpty())
        assertEquals(listOf(1), needsAttention.map { it.habitId })
    }
}
