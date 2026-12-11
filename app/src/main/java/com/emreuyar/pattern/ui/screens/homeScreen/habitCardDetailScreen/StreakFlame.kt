package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.theme.AccentTones

/** All coordinates below are expressed in this viewport and scaled to the composable's size. */
private const val VIEWPORT_WIDTH = 280f

private val HaloCenter = Offset(140f, 130f)
private const val GLOW_RADIUS = 140f
private const val OUTER_HALO_RADIUS = 107f
private const val INNER_HALO_RADIUS = 89f

private const val FLAME_SHADOW =
    "M140,5 C128,52 56,64 52,130 C80,110 130,80 140,5Z"
private const val FLAME_BODY =
    "M140,5 C161,22 172,45 170,70 C170,80 162,86 162,93 C162,100 168,105 176,105 " +
        "C186,105 193,97 193,84 C208,100 217,122 217,148 C217,175 204,198 182,212 " +
        "L102,212 C78,198 63,174 63,147 C63,100 95,84 116,62 C132,45 140,26 140,5Z"
private const val FLAME_TONGUE =
    "M140,5 C161,22 172,45 170,70 C170,80 162,86 162,93 C162,100 168,105 176,105 " +
        "C186,105 193,97 193,84 C193,50 165,22 140,5Z"
private const val FLAME_ARCH =
    "M140,118 C160,140 189,160 189,186 C189,196 188,204 182,212 C170,228 110,228 102,212 " +
        "C95,204 92,196 92,186 C92,160 120,140 140,118Z"
private const val FLAME_CORE =
    "M140,148 C150,160 169,174 169,191 A29,29 0 0 1 111,191 C111,174 130,160 140,148Z"
private const val SPARKLE =
    "M254,25 C256,35 259,38 269,40 C259,42 256,45 254,55 C252,45 249,42 239,40 " +
        "C249,38 252,35 254,25Z"

/**
 * Decorative flame on a soft halo, tinted with the habit's accent [tones].
 * [cardColor] fills the arch so it reads as a cut-out of the card behind it.
 */
@Composable
fun StreakFlame(
    tones: AccentTones,
    cardColor: Color,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier
            .size(width = 112.dp, height = 96.dp)
            .drawWithCache {
                val shadow = FLAME_SHADOW.toPath()
                val body = FLAME_BODY.toPath()
                val tongue = FLAME_TONGUE.toPath()
                val arch = FLAME_ARCH.toPath()
                val core = FLAME_CORE.toPath()
                val sparkle = SPARKLE.toPath()

                val bodyBrush = Brush.linearGradient(
                    0f to tones.deep,
                    0.55f to tones.base,
                    1f to tones.bright,
                    start = Offset(80f, 190f),
                    end = Offset(225f, 130f)
                )
                val tongueBrush = Brush.verticalGradient(
                    colors = listOf(tones.bright, tones.base.copy(alpha = 0.3f)),
                    startY = 5f,
                    endY = 105f
                )
                val viewportScale = size.width / VIEWPORT_WIDTH

                onDrawBehind {
                    scale(scale = viewportScale, pivot = Offset.Zero) {
                        drawHalo(tones)
                        drawPath(shadow, tones.container)
                        drawPath(body, bodyBrush)
                        drawPath(tongue, cardColor)
                        drawPath(tongue, tongueBrush)
                        drawPath(arch, cardColor)
                        drawPath(core, tones.deep)
                        drawPath(sparkle, tones.deep)
                    }
                }
            }
    )
}

private fun DrawScope.drawHalo(tones: AccentTones) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(tones.container, Color.Transparent),
            center = HaloCenter,
            radius = GLOW_RADIUS
        ),
        radius = GLOW_RADIUS,
        center = HaloCenter
    )
    drawCircle(tones.base.copy(alpha = 0.06f), OUTER_HALO_RADIUS, HaloCenter)
    drawCircle(tones.base.copy(alpha = 0.2f), INNER_HALO_RADIUS, HaloCenter)
}

private fun String.toPath(): Path = PathParser().parsePathString(this).toPath()
