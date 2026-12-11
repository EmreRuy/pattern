package com.emreuyar.pattern.domain.pro

import com.emreuyar.pattern.domain.model.ProAccess
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.Duration
import java.time.Instant

class ProVerificationTest {

    private val verifiedAt = Instant.parse("2026-01-05T10:00:00Z")

    private fun daysLater(days: Long): Instant = verifiedAt.plus(Duration.ofDays(days))

    @Test
    fun `a subscription holds for 30 days`() = assertEquals(30L, ProVerification.SUBSCRIPTION_OFFLINE_DAYS)

    @ParameterizedTest(name = "day {0}: {1}")
    @CsvSource(
        "0, SUBSCRIPTION",
        "29, SUBSCRIPTION",
        "30, SUBSCRIPTION",
        "31, FREE",
        "365, FREE"
    )
    fun `a subscription holds 30 days after the store confirmed it`(days: Long, expected: ProAccess) {
        assertEquals(expected, ProVerification.accessAt(ProAccess.SUBSCRIPTION, verifiedAt, daysLater(days)))
    }

    @Test
    fun `a subscription ends the moment the 30 days are over`() {
        val justAfter = daysLater(30).plusMillis(1)

        assertEquals(ProAccess.FREE, ProVerification.accessAt(ProAccess.SUBSCRIPTION, verifiedAt, justAfter))
    }

    @ParameterizedTest
    @CsvSource("0", "31", "3650")
    fun `a lifetime purchase always holds`(days: Long) {
        assertEquals(ProAccess.LIFETIME, ProVerification.accessAt(ProAccess.LIFETIME, verifiedAt, daysLater(days)))
        assertEquals(ProAccess.LIFETIME, ProVerification.accessAt(ProAccess.LIFETIME, verifiedAt = null, daysLater(days)))
    }

    @Test
    fun `the clock may be corrected by 5 minutes`() = assertEquals(5L, ProVerification.CLOCK_CORRECTION_MINUTES)

    @ParameterizedTest(name = "{0} seconds earlier: {1}")
    @CsvSource(
        "1, SUBSCRIPTION",
        "240, SUBSCRIPTION",
        "300, SUBSCRIPTION",
        "301, FREE",
        "360, FREE",
        "86400, FREE"
    )
    fun `a clock set back more than 5 minutes before the last check locks a subscription`(
        seconds: Long,
        expected: ProAccess
    ) {
        val earlier = verifiedAt.minusSeconds(seconds)

        assertEquals(expected, ProVerification.accessAt(ProAccess.SUBSCRIPTION, verifiedAt, earlier))
    }

    @Test
    fun `a clock set back leaves a lifetime purchase alone`() {
        val earlier = verifiedAt.minus(Duration.ofDays(400))

        assertEquals(ProAccess.LIFETIME, ProVerification.accessAt(ProAccess.LIFETIME, verifiedAt, earlier))
    }

    @Test
    fun `a subscription the store never confirmed does not hold`() {
        assertEquals(ProAccess.FREE, ProVerification.accessAt(ProAccess.SUBSCRIPTION, verifiedAt = null, verifiedAt))
    }
}
