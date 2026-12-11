package com.emreuyar.pattern.data.local.converter

import com.emreuyar.pattern.data.local.entity.HabitType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `every habit type survives the round trip`() {
        HabitType.entries.forEach { type ->
            assertEquals(type, converters.toHabitType(converters.fromHabitType(type)))
        }
    }

    @Test
    fun `an unknown habit type is an error, not another type`() {
        assertThrows<IllegalArgumentException> { converters.toHabitType("SLEEP") }
    }
}
