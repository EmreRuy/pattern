package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Guards the WCAG AA contrast of the palette: 4.5:1 for text and 3:1 for icons. */
class ThemeContrastTest {

    @Test
    fun `light theme is legible`() = assertLegible(LightColors, LightExtendedColors, isDark = false)

    @Test
    fun `dark theme is legible`() = assertLegible(DarkColors, DarkExtendedColors, isDark = true)

    private fun assertLegible(colors: ColorScheme, extended: ExtendedColors, isDark: Boolean) {
        with(colors) {
            assertContrast("onPrimary", onPrimary, primary)
            assertContrast("onPrimaryContainer", onPrimaryContainer, primaryContainer)
            assertContrast("onSecondaryContainer", onSecondaryContainer, secondaryContainer)
            assertContrast("onTertiary", onTertiary, tertiary)
            assertContrast("onError", onError, error)
            assertContrast("onErrorContainer", onErrorContainer, errorContainer)

            for (surface in listOf(background, extended.card)) {
                assertContrast("primary", primary, surface)
                assertContrast("onSurface", onSurface, surface)
                assertContrast("onSurfaceVariant", onSurfaceVariant, surface)
                assertContrast("supportingText", supportingText, surface)
                assertContrast("error", error, surface)
                assertContrast("outline", outline, surface, minimum = 3f)
            }
        }
        assertContrast("activeStreak", extended.activeStreak, extended.card, minimum = 3f)
        assertContrast("deep accent", extended.accent.deep, extended.card, minimum = 3f)
        HabitPalette.colors.forEach { colorHex ->
            with(accentTones(habitColor(colorHex), isDark)) {
                assertContrast("content of $colorHex on cards", content, extended.card)
                assertContrast("content of $colorHex on its container", content, container)
                assertContrast("onBase of $colorHex", onBase, base)
            }
        }
    }

    private fun assertContrast(name: String, foreground: Color, background: Color, minimum: Float = 4.5f) {
        val luminances = listOf(foreground.compositeOver(background), background).map { it.luminance() }
        val ratio = (luminances.max() + 0.05f) / (luminances.min() + 0.05f)
        assertTrue(ratio >= minimum) { "$name has a contrast of $ratio:1, expected at least $minimum:1" }
    }
}
