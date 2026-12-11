package com.emreuyar.pattern.domain.model

import androidx.compose.runtime.Immutable

/** How many of the habits [scheduled] for a day are [completed]. */
@Immutable
data class DayCompletion(val completed: Int, val scheduled: Int) {
    init {
        require(completed in 0..scheduled) { "Invalid completion: $completed/$scheduled" }
    }

    val hasHabits: Boolean get() = scheduled > 0

    val fraction: Float get() = if (hasHabits) completed.toFloat() / scheduled else 0f
}
