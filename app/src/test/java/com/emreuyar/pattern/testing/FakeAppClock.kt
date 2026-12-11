package com.emreuyar.pattern.testing

import com.emreuyar.pattern.domain.time.AppClock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** Deterministic, mutable clock for tests. */
class FakeAppClock(
    var currentInstant: Instant = Instant.parse("2026-01-05T10:00:00Z"),
    var currentZone: ZoneId = ZoneId.of("UTC"),
    var elapsed: Long = 0L,
) : AppClock {
    override fun instant(): Instant = currentInstant
    override fun zone(): ZoneId = currentZone
    override fun elapsedRealtimeMs(): Long = elapsed

    fun advance(duration: Duration) {
        currentInstant = currentInstant.plus(duration)
        elapsed += duration.toMillis()
    }

    fun setLocal(date: LocalDate, time: LocalTime = LocalTime.NOON) {
        currentInstant = ZonedDateTime.of(date, time, currentZone).toInstant()
    }
}
