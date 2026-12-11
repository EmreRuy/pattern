package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colors with a meaning that Material's [ColorScheme] has no role for. */
@Immutable
data class ExtendedColors(
    /** Background of cards, which stand out from the screen in both themes. */
    val card: Color,
    val activeStreak: Color,
    /**
     * The app's own accent. It only stands for progress and completion, never for a selection,
     * so that color on the monochrome screens always means something was achieved.
     */
    val accent: AccentTones
)

/**
 * A muted, gray-green sage (Oklch 0.77 / 0.048 / 139°). It is quieter than the habit colors, so
 * that it confirms progress and completion without competing with them on the monochrome screens,
 * and it is not one of them, so that it never reads as a habit's own color.
 */
private val AccentColor = Color(0xFFA6BDA0)

internal val LightExtendedColors = ExtendedColors(
    card = LightColors.surfaceContainerLowest,
    activeStreak = Color(0xFFCA7D44),
    accent = accentTones(AccentColor, isDark = false)
)

internal val DarkExtendedColors = ExtendedColors(
    card = DarkColors.surfaceContainerLow,
    activeStreak = Color(0xFFEDB886),
    accent = accentTones(AccentColor, isDark = true)
)

internal val LocalExtendedColors = staticCompositionLocalOf<ExtendedColors> {
    error("No ExtendedColors provided, wrap the content in AppTheme")
}

/** The unfilled part of a progress indicator. */
val ColorScheme.progressTrack: Color
    get() = primary.copy(alpha = 0.12f)
