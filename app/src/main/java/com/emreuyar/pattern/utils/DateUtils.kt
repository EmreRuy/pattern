package com.emreuyar.pattern.utils

import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * Returns the localized, capitalized weekday abbreviation, e.g. "Mon" or "Sun".
 * Some locales abbreviate with a trailing period (Norwegian "man."), which is dropped.
 */
fun DayOfWeek.toShortDisplayName(locale: Locale = Locale.getDefault()): String =
    getDisplayName(TextStyle.SHORT, locale)
        .removeSuffix(".")
        .replaceFirstChar { it.titlecase(locale) }

/** Returns the localized, capitalized weekday name, e.g. "Monday". */
fun DayOfWeek.toFullDisplayName(locale: Locale = Locale.getDefault()): String =
    getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.titlecase(locale) }
