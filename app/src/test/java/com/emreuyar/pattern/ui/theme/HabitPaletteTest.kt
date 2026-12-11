package com.emreuyar.pattern.ui.theme

import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.math.pow
import kotlin.math.sqrt

class HabitPaletteTest {

    @Test
    fun `palette colors are kept`() {
        assertEquals(HabitPalette.colors, HabitPalette.colors.map(HabitPalette::closestTo))
    }

    @Test
    fun `palette has 28 different colors`() {
        assertEquals(28, HabitPalette.colors.distinct().size)
    }

    @Test
    fun `palette colors are clearly distinguishable`() {
        val colors = HabitPalette.colors.map { habitColor(it).convert(ColorSpaces.Oklab) }

        colors.forEachIndexed { index, color ->
            colors.drop(index + 1).forEach { other ->
                val distance = sqrt(
                    (color.red - other.red).pow(2) +
                        (color.green - other.green).pow(2) +
                        (color.blue - other.blue).pow(2)
                )
                assertTrue(distance > 0.025f) { "$color and $other only differ by $distance" }
            }
        }
    }

    @Test
    fun `soft, airy and dusty colors are equally light within their group`() {
        val lightness = HabitPalette.colors.map { habitColor(it).convert(ColorSpaces.Oklab).component1() }
        val firstAiry = HabitPalette.colors.indexOf(HabitPalette.BLUSH)
        val firstDusty = HabitPalette.colors.indexOf(HabitPalette.CLAY)

        listOf(
            lightness.take(firstAiry),
            lightness.subList(firstAiry, firstDusty),
            lightness.drop(firstDusty)
        ).forEach { group ->
            assertEquals(group.min(), group.max(), 0.01f)
        }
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
