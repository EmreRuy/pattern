package com.emreuyar.pattern.domain.experience

import com.emreuyar.pattern.domain.model.LevelTitle
import com.emreuyar.pattern.domain.model.NextLevel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ExperienceUtilsTest {

    @Test
    fun `title follows the level`() {
        assertEquals(LevelTitle.NOVICE, ExperienceUtils.getLevelInfo(0).title)
        assertEquals(LevelTitle.BEGINNER, ExperienceUtils.getLevelInfo(100).title)
        assertEquals(LevelTitle.LEARNER, ExperienceUtils.getLevelInfo(1250).title)
    }

    @Test
    fun `highest title is kept beyond the last threshold`() {
        assertEquals(LevelTitle.GRANDMASTER, ExperienceUtils.getLevelInfo(204_700).title)
        assertEquals(LevelTitle.GRANDMASTER, ExperienceUtils.getLevelInfo(1_000_000).title)
    }

    @Test
    fun `next level tells how much XP is missing`() {
        assertEquals(NextLevel(LevelTitle.BEGINNER, remainingXP = 85), ExperienceUtils.getLevelInfo(15).nextLevel)
        assertEquals(NextLevel(LevelTitle.APPRENTICE, remainingXP = 200), ExperienceUtils.getLevelInfo(100).nextLevel)
    }

    @Test
    fun `progress starts over with every level`() {
        assertEquals(0.99f, ExperienceUtils.getLevelInfo(99).progress)
        assertEquals(0f, ExperienceUtils.getLevelInfo(100).progress)
        assertEquals(0.5f, ExperienceUtils.getLevelInfo(200).progress)
    }

    @Test
    fun `highest level is complete and has no next level`() {
        val levelInfo = ExperienceUtils.getLevelInfo(204_700)

        assertEquals(12, levelInfo.level)
        assertEquals(1f, levelInfo.progress)
        assertNull(levelInfo.nextLevel)
    }
}
