package com.example.pattern.utils

import java.time.LocalTime

enum class TimePeriod {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT
}

object TimeUtils {
    fun getCurrentTimePeriod(time: LocalTime = LocalTime.now()): TimePeriod {
        return when (time.hour) {
            in 5..11 -> TimePeriod.MORNING
            in 12..16 -> TimePeriod.AFTERNOON
            in 17..20 -> TimePeriod.EVENING
            else -> TimePeriod.NIGHT
        }
    }
}
