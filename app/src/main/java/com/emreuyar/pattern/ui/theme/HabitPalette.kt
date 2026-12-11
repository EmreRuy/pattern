package com.emreuyar.pattern.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import com.emreuyar.pattern.domain.model.HabitType
import kotlin.math.hypot

/**
 * The colors a habit can have: a gray, soft pastels, lighter, airy pastels and deeper, dusty
 * pastels. The colors of a group are equally light, so that none of them stands out from the
 * monochrome design more than another. Habits store them as hex strings.
 */
object HabitPalette {
    const val STONE = "#BEBEBE"
    const val ROSE = "#E3ADB8"
    const val CORAL = "#E5AFA5"
    const val APRICOT = "#DEB494"
    const val SAND = "#CFBC8E"
    const val OLIVE = "#BCC393"
    const val SAGE = "#A1CAA8"
    const val TEAL = "#8DCCC3"
    const val SKY = "#90C7DD"
    const val BLUE = "#A6BFE8"
    const val LAVENDER = "#C0B6E4"
    const val ORCHID = "#D6AFD2"

    const val BLUSH = "#FAC8D2"
    const val PEACH = "#FACDAF"
    const val BUTTER = "#E6D997"
    const val PISTACHIO = "#C8E2AA"
    const val MINT = "#A9E8CB"
    const val ICE = "#AAE3EF"
    const val PERIWINKLE = "#CDD6FB"
    const val LILAC = "#EBCAF3"

    const val CLAY = "#CC908A"
    const val OCHRE = "#C09A6E"
    const val MOSS = "#A0A771"
    const val JADE = "#77B091"
    const val LAGOON = "#65AFB8"
    const val DENIM = "#7EA6CF"
    const val IRIS = "#A499CC"
    const val MAUVE = "#C28FB0"

    /** The color of a habit until the user picks another one. */
    const val DEFAULT = BLUE

    private val softPastels = listOf(
        ROSE, CORAL, APRICOT, SAND, OLIVE, SAGE,
        TEAL, SKY, BLUE, LAVENDER, ORCHID
    )

    private val airyPastels = listOf(BLUSH, PEACH, BUTTER, PISTACHIO, MINT, ICE, PERIWINKLE, LILAC)

    private val dustyPastels = listOf(CLAY, OCHRE, MOSS, JADE, LAGOON, DENIM, IRIS, MAUVE)

    val colors = listOf(STONE) + softPastels + airyPastels + dustyPastels

    /** The colors without Pro: the gray, the default and a soft pastel from across the hues. */
    val freeColors: Set<String> = setOf(STONE, ROSE, APRICOT, SAND, SAGE, TEAL, BLUE, LAVENDER)

    /**
     * The palette's version of any color, so that habits from before the palette, or from an old
     * backup, fit in without changing what is stored. They become soft pastels, and a malformed
     * color becomes the default.
     */
    fun closestTo(colorHex: String): String {
        if (colorHex in colors) return colorHex
        val color = parseColor(colorHex)?.toOklab() ?: return DEFAULT
        return if (color.chroma < GrayChroma) STONE else softPastels.maxBy { color.hueSimilarity(it) }
    }

    private fun Oklab.hueSimilarity(colorHex: String): Float {
        val other = checkNotNull(parseColor(colorHex)).toOklab()
        return (a * other.a + b * other.b) / (chroma * other.chroma)
    }
}

/** The color to show for a habit's stored [colorHex]. */
fun habitColor(colorHex: String): Color = checkNotNull(parseColor(HabitPalette.closestTo(colorHex)))

/**
 * The color that stands for a type of habits. None of them is close to the app's sage accent for
 * progress, so that a type is never mistaken for an achievement.
 */
val HabitType.color: Color
    get() = habitColor(
        when (this) {
            HabitType.BUILD -> HabitPalette.TEAL
            HabitType.QUIT -> HabitPalette.ROSE
            HabitType.TASK -> HabitPalette.LAVENDER
        }
    )

/** Below this chroma, its colorfulness, a color is perceived as gray and has no meaningful hue. */
private const val GrayChroma = 0.01f

private val HexColor = Regex("#[0-9A-Fa-f]{6}")

private fun parseColor(colorHex: String): Color? =
    if (HexColor.matches(colorHex)) Color(0xFF000000 or colorHex.drop(1).toLong(radix = 16)) else null

/** A color in Oklab, where equal values look equally light and colorful in every hue. */
private data class Oklab(val a: Float, val b: Float) {
    val chroma: Float get() = hypot(a, b)
}

private fun Color.toOklab(): Oklab {
    val (_, a, b) = convert(ColorSpaces.Oklab)
    return Oklab(a, b)
}

/** Keeps the hue of a color but replaces its [lightness] and [chroma]. Gray stays gray. */
internal fun Color.withTone(lightness: Float, chroma: Float): Color {
    val color = toOklab()
    val scale = if (color.chroma < GrayChroma) 0f else chroma / color.chroma
    return Color(lightness, color.a * scale, color.b * scale, colorSpace = ColorSpaces.Oklab)
        .convert(ColorSpaces.Srgb)
}
