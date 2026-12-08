package com.example.pattern.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colors with a meaning that Material's [ColorScheme] has no role for. */
@Immutable
data class ExtendedColors(
    /** Background of cards, which stand out from the screen in both themes. */
    val card: Color,
    val activeStreak: Color
)

internal val LightExtendedColors = ExtendedColors(
    card = LightColors.surfaceContainerLowest,
    activeStreak = Color(0xFFCA7D44)
)

internal val DarkExtendedColors = ExtendedColors(
    card = DarkColors.surfaceContainerLow,
    activeStreak = Color(0xFFEDB886)
)

internal val LocalExtendedColors = staticCompositionLocalOf<ExtendedColors> {
    error("No ExtendedColors provided, wrap the content in AppTheme")
}

/** The unfilled part of a progress indicator drawn in [ColorScheme.primary]. */
val ColorScheme.progressTrack: Color
    get() = primary.copy(alpha = 0.12f)
