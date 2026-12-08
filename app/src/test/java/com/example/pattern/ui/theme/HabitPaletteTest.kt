package com.example.pattern.ui.theme

import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class HabitPaletteTest {

    @Test
    fun `palette colors are kept`() {
        assertEquals(HabitPalette.colors, HabitPalette.colors.map(HabitPalette::closestTo))
    }

    @Test
    fun `palette colors are equally light`() {
        val lightness = HabitPalette.colors.map { habitColor(it).convert(ColorSpaces.Oklab).component1() }

        assertEquals(lightness.min(), lightness.max(), 0.01f)
    }

    @ParameterizedTest
    @CsvSource(
        "#800020, ${HabitPalette.CORAL}",
        "#2A9D8F, ${HabitPalette.TEAL}",
        "#e9c46a, ${HabitPalette.SAND}",
        "#4F6F52, ${HabitPalette.SAGE}",
        "#6366F1, ${HabitPalette.BLUE}",
        "#000000, ${HabitPalette.STONE}",
        "#FFFFFF, ${HabitPalette.STONE}"
    )
    fun `other colors become the pastel with the closest hue`(colorHex: String, expected: String) {
        assertEquals(expected, HabitPalette.closestTo(colorHex))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "red", "#12345", "#GGGGGG"])
    fun `malformed colors become the default`(colorHex: String) {
        assertEquals(HabitPalette.DEFAULT, HabitPalette.closestTo(colorHex))
    }
}
