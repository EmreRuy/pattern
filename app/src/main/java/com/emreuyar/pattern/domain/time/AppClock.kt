package com.emreuyar.pattern.domain.time

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Single source of time for the whole app.
 *
 * The zone is resolved on every call instead of being captured once, so a device
 * time-zone change is picked up without restarting the process.
 * [elapsedRealtimeMs] is a monotonic clock that is immune to wall-clock changes.
 */
interface AppClock {
    fun instant(): Instant
    fun zone(): ZoneId
    fun elapsedRealtimeMs(): Long

    fun nowMillis(): Long = instant().toEpochMilli()
    fun today(): LocalDate = instant().atZone(zone()).toLocalDate()
    fun now(): ZonedDateTime = ZonedDateTime.ofInstant(instant(), zone())
    fun localDateTime(): LocalDateTime = LocalDateTime.ofInstant(instant(), zone())
    fun asJavaClock(): Clock = Clock.fixed(instant(), zone())
}
