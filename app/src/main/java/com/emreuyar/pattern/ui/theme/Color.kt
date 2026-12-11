package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * Pattern is monochrome: black on light gray, inverted in dark theme. Color is soft and reserved
 * for what the user chose from [HabitPalette], for the app's accent in [ExtendedColors], and for a
 * few meanings such as errors.
 */

internal val LightColors = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E2E2),
    onPrimaryContainer = Color(0xFF1B1B1B),
    inversePrimary = Color(0xFFE2E2E2),
    secondary = Color(0xFF5E5E5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E2E2),
    onSecondaryContainer = Color(0xFF1B1B1B),
    tertiary = Color(0xFF3B3B3B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE2E2E2),
    onTertiaryContainer = Color(0xFF1B1B1B),
    error = Color(0xFFA94F4B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDFDD),
    onErrorContainer = Color(0xFF742E2C),
    background = Color(0xFFF9F9F9),
    onBackground = Color(0xFF1B1B1B),
    surface = Color(0xFFF9F9F9),
    onSurface = Color(0xFF1B1B1B),
    surfaceVariant = Color(0xFFE2E2E2),
    onSurfaceVariant = Color(0xFF474747),
    inverseSurface = Color(0xFF303030),
    inverseOnSurface = Color(0xFFF1F1F1),
    outline = Color(0xFF777777),
    outlineVariant = Color(0xFFC6C6C6),
    surfaceBright = Color(0xFFF9F9F9),
    surfaceDim = Color(0xFFDADADA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3F3),
    surfaceContainer = Color(0xFFEEEEEE),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE2E2E2)
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFE2E2E2),
    onPrimary = Color(0xFF1B1B1B),
    primaryContainer = Color(0xFF353535),
    onPrimaryContainer = Color(0xFFE2E2E2),
    inversePrimary = Color(0xFF1B1B1B),
    secondary = Color(0xFFC6C6C6),
    onSecondary = Color(0xFF1B1B1B),
    secondaryContainer = Color(0xFF353535),
    onSecondaryContainer = Color(0xFFE2E2E2),
    tertiary = Color(0xFFD4D4D4),
    onTertiary = Color(0xFF1B1B1B),
    tertiaryContainer = Color(0xFF353535),
    onTertiaryContainer = Color(0xFFE2E2E2),
    error = Color(0xFFEEB3AE),
    onError = Color(0xFF4F1A19),
    errorContainer = Color(0xFF742E2C),
    onErrorContainer = Color(0xFFFFDFDD),
    background = Color(0xFF131313),
    onBackground = Color(0xFFE2E2E2),
    surface = Color(0xFF131313),
    onSurface = Color(0xFFE2E2E2),
    surfaceVariant = Color(0xFF474747),
    onSurfaceVariant = Color(0xFFC6C6C6),
    inverseSurface = Color(0xFFE2E2E2),
    inverseOnSurface = Color(0xFF303030),
    outline = Color(0xFF919191),
    outlineVariant = Color(0xFF474747),
    surfaceBright = Color(0xFF393939),
    surfaceDim = Color(0xFF131313),
    surfaceContainerLowest = Color(0xFF0E0E0E),
    surfaceContainerLow = Color(0xFF1B1B1B),
    surfaceContainer = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFF2A2A2A),
    surfaceContainerHighest = Color(0xFF353535)
)
