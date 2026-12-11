package com.emreuyar.pattern.domain.model

/** How many days back, up to today, a detailed insight looks. */
enum class InsightPeriod(val days: Long) {
    WEEK(7),
    MONTH(30),
    QUARTER(90)
}
