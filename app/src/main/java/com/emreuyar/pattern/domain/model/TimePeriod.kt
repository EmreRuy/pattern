package com.emreuyar.pattern.domain.model

import java.time.LocalTime

/** A part of the day, both the one the home page greets with and the one a habit was done in. */
enum class TimePeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT;

    companion object {
        /** Morning starts at 5, afternoon at 12, evening at 17 and night at 21. */
        fun of(time: LocalTime): TimePeriod = when (time.hour) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            in 17..20 -> EVENING
            else -> NIGHT
        }
    }
}
