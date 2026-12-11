package com.emreuyar.pattern.data.mapper

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

class DaysOfWeekBitmaskTest {

    @Test
    fun `Monday is the lowest bit and Sunday the highest`() {
        assertEquals(0b0000001, setOf(DayOfWeek.MONDAY).toBitmask())
        assertEquals(0b1000000, setOf(DayOfWeek.SUNDAY).toBitmask())
        assertEquals(0b0010101, setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY).toBitmask())
    }

    @Test
    fun `every set of days survives the round trip`() {
        (0..0b1111111).forEach { mask ->
            assertEquals(mask, mask.toDaysOfWeek().toBitmask())
        }
    }

    @Test
    fun `no day and every day`() {
        assertEquals(emptySet<DayOfWeek>(), 0.toDaysOfWeek())
        assertEquals(DayOfWeek.entries.toSet(), 0b1111111.toDaysOfWeek())
    }

    @Test
    fun `bits beyond Sunday are ignored`() {
        assertEquals(setOf(DayOfWeek.MONDAY), (0b10000001).toDaysOfWeek())
    }
}
