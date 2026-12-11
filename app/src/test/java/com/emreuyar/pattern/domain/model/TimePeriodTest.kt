package com.emreuyar.pattern.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalTime

class TimePeriodTest {

    @ParameterizedTest
    @CsvSource(
        "04:59, NIGHT",
        "05:00, MORNING",
        "11:59, MORNING",
        "12:00, AFTERNOON",
        "16:59, AFTERNOON",
        "17:00, EVENING",
        "20:59, EVENING",
        "21:00, NIGHT",
        "00:00, NIGHT"
    )
    fun `each time falls in its part of the day`(time: String, expected: TimePeriod) {
        assertEquals(expected, TimePeriod.of(LocalTime.parse(time)))
    }
}
