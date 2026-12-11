package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalTime
import java.time.format.DateTimeParseException

@Immutable
data class Settings(
    val quietHoursEnabled: Boolean = false,
    val startTime: String = "22:00",
    val endTime: String = "08:00"
) {
    /**
     * Whether [now] falls in the quiet hours, which may run past midnight. Times that cannot be read
     * count as no quiet hours, so that a reminder is shown rather than lost.
     */
    fun isQuietTime(now: LocalTime = LocalTime.now()): Boolean {
        if (!quietHoursEnabled) return false

        return try {
            val start = LocalTime.parse(startTime)
            val end = LocalTime.parse(endTime)
            
            if (start.isBefore(end)) {
                // Same day range (e.g., 14:00 - 16:00)
                !now.isBefore(start) && now.isBefore(end)
            } else {
                // Overnight range (e.g., 22:00 - 08:00)
                !now.isBefore(start) || now.isBefore(end)
            }
        } catch (_: DateTimeParseException) {
            false
        }
    }
}
