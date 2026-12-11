package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Shades of an accent color, such as one from [HabitPalette]. Apart from [base], they keep its hue
 * but not its lightness, so that all accents are equally soft and legible in both themes.
 */
@Immutable
data class AccentTones(
    /** The accent itself, for fills such as progress. Too light for text and icons. */
    val base: Color,
    /** Icons on [base]. */
    val onBase: Color,
    /** Shaded and lit parts of illustrations in [base]. */
    val deep: Color,
    val bright: Color,
    /** Quiet background of icons and progress. */
    val container: Color,
    /** Text and icons, on [container] as well as on cards. */
    val content: Color
)

@Composable
fun rememberAccentTones(accentColor: Color): AccentTones {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return remember(accentColor, isDark) { accentTones(accentColor, isDark) }
}

internal fun accentTones(accentColor: Color, isDark: Boolean): AccentTones = with(accentColor) {
    AccentTones(
        base = accentColor,
        onBase = withTone(lightness = 0.33f, chroma = 0.06f),
        deep = withTone(lightness = 0.62f, chroma = 0.075f),
        bright = withTone(lightness = 0.88f, chroma = 0.05f),
        container = if (isDark) {
            withTone(lightness = 0.36f, chroma = 0.04f)
        } else {
            withTone(lightness = 0.94f, chroma = 0.03f)
        },
        content = if (isDark) {
            withTone(lightness = 0.85f, chroma = 0.065f)
        } else {
            withTone(lightness = 0.5f, chroma = 0.08f)
        }
    )
}
