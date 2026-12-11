package com.emreuyar.pattern.domain.streak

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StreakMilestonesTest {

    @Test
    fun `milestones get further apart and continue after the first year`() {
        assertEquals(
            listOf(1, 3, 7, 14, 21, 30, 50, 100, 150, 200, 250, 300, 365, 400, 500, 600),
            StreakMilestones.all.take(16).toList()
        )
    }
}
