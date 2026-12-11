package com.emreuyar.pattern.domain.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalTime

class SettingsTest {

    private val overnight = Settings(quietHoursEnabled = true, startTime = "22:00", endTime = "08:00")

    @Test
    fun `quiet hours may run past midnight`() {
        assertTrue(overnight.isQuietTime(LocalTime.of(23, 30)))
        assertTrue(overnight.isQuietTime(LocalTime.of(7, 59)))
        assertFalse(overnight.isQuietTime(LocalTime.of(8, 0)))
        assertFalse(overnight.isQuietTime(LocalTime.of(12, 0)))
    }

    @Test
    fun `quiet hours within a day`() {
        val afternoon = Settings(quietHoursEnabled = true, startTime = "14:00", endTime = "16:00")
        assertTrue(afternoon.isQuietTime(LocalTime.of(15, 0)))
        assertFalse(afternoon.isQuietTime(LocalTime.of(16, 0)))
    }

    @Test
    fun `disabled quiet hours are never quiet`() {
        assertFalse(overnight.copy(quietHoursEnabled = false).isQuietTime(LocalTime.of(23, 30)))
    }

    @Test
    fun `unreadable times count as no quiet hours, so that a reminder is not lost`() {
        assertFalse(overnight.copy(startTime = "late").isQuietTime(LocalTime.of(23, 30)))
    }
}
