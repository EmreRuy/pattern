package com.emreuyar.pattern.ui.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PercentOfTest {

    @ParameterizedTest(name = "{0} is {1}%")
    @CsvSource(
        "0.7987, 80",  // rounds up
        "0.8949, 89",  // rounds down
        "0.9655, 97",
        "0.5, 50",
        "0.276, 28"
    )
    fun `a fraction rounds to the nearest percent`(fraction: Float, expected: Int) {
        assertEquals(expected, percentOf(fraction))
    }

    @ParameterizedTest(name = "{0} is {1}%")
    @CsvSource(
        "0.999, 99",   // a single miss is never hidden as 100%
        "0.001, 1",    // a single completion is never hidden as 0%
        "1.0, 100",
        "0.0, 0"
    )
    fun `only all of it is 100 percent and only none of it 0 percent`(fraction: Float, expected: Int) {
        assertEquals(expected, percentOf(fraction))
    }

    @ParameterizedTest(name = "{0} is {1}%")
    @CsvSource("NaN, 0", "-0.5, 0", "1.5, 100")
    fun `an undefined or out of range fraction stays within 0 and 100 percent`(fraction: Float, expected: Int) {
        assertEquals(expected, percentOf(fraction))
    }
}
