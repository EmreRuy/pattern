package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.emreuyar.pattern.R

private val ManropeWeights = listOf(
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold
)

/**
 * Manrope, bundled as a single variable font so that text renders correctly offline and from the
 * first frame. Licensed under the SIL Open Font License, see config/aboutlibraries/licenses.
 */
@OptIn(ExperimentalTextApi::class)
private val Manrope = FontFamily(
    ManropeWeights.map { weight ->
        Font(
            resId = R.font.manrope,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
        )
    }
)

/** Manrope joins "tt", which leaves a gap in letter-spaced text on older Android versions. */
internal const val NoLigatures = "'liga' 0"

private fun style(size: Int, lineHeight: Int, weight: FontWeight, letterSpacing: Double = 0.0) = TextStyle(
    fontFamily = Manrope,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    fontFeatureSettings = NoLigatures,
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

/**
 * Larger text is bolder and set tighter. Components use these styles as they are, and may only add
 * [emphasized], [subdued], [tabularNumbers] and a color.
 */
val AppTypography = Typography(
    // The digits of the time picker
    displayLarge = style(56, 64, FontWeight.Medium, -1.0),
    displayMedium = style(44, 52, FontWeight.Medium, -1.0),
    // The one figure or sentence a page is about
    displaySmall = style(36, 44, FontWeight.ExtraBold, -0.5),
    headlineLarge = style(32, 40, FontWeight.ExtraBold, -0.5),
    headlineMedium = style(28, 36, FontWeight.ExtraBold, -0.5),
    // Figures
    headlineSmall = style(22, 28, FontWeight.Bold, -0.2),
    // The app's name and headlines inside cards
    titleLarge = style(20, 28, FontWeight.SemiBold, -0.2),
    // Titles of pages, sheets and dialogs
    titleMedium = style(18, 24, FontWeight.SemiBold, -0.2),
    // Titles of cards, and large buttons
    titleSmall = style(16, 24, FontWeight.SemiBold, -0.2),
    // Text to read or enter
    bodyLarge = style(16, 24, FontWeight.Medium),
    bodyMedium = style(14, 20, FontWeight.Medium),
    // The line below a title, and notes
    bodySmall = style(13, 18, FontWeight.Normal),
    // Buttons, chips and section headers
    labelLarge = style(14, 20, FontWeight.SemiBold),
    // Labels of values and charts
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium)
)
