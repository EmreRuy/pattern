package com.emreuyar.pattern.utils

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.util.Locale

class DateUtilsTest {

    @Test
    @DisplayName("English weekdays are abbreviated to three letters")
    fun englishShortNames() {
        val names = DayOfWeek.entries.map { it.toShortDisplayName(Locale.ENGLISH) }

        assertEquals(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), names)
    }

    @Test
    @DisplayName("Norwegian weekdays are capitalized without a trailing period")
    fun norwegianShortNames() {
        val locale = Locale.forLanguageTag("nb")
        val names = DayOfWeek.entries.map { it.toShortDisplayName(locale) }

        assertEquals(listOf("Man", "Tir", "Ons", "Tor", "Fre", "Lør", "Søn"), names)
    }

    @Test
    @DisplayName("Full weekday names are capitalized in every supported language")
    fun fullNames() {
        val names = listOf("en", "tr", "nb").map {
            DayOfWeek.MONDAY.toFullDisplayName(Locale.forLanguageTag(it))
        }

        assertEquals(listOf("Monday", "Pazartesi", "Mandag"), names)
    }
}
