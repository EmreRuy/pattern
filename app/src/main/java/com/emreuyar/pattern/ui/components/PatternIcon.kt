package com.emreuyar.pattern.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.utils.PatternIconMapper

private const val SystemIconPrefix = "system:"

/** A habit's icon, either one of the app's own or an emoji. Both take up the same [size]. */
@Composable
fun PatternIcon(
    iconCode: String,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    if (iconCode.startsWith(SystemIconPrefix)) {
        Icon(
            imageVector = PatternIconMapper.getIcon(iconCode.removePrefix(SystemIconPrefix)),
            contentDescription = null,
            tint = color,
            modifier = modifier.size(size)
        )
    } else {
        EmojiIcon(emoji = iconCode, size = size, color = color, modifier = modifier)
    }
}

/** Draws [emoji] as wide as [size], whatever the font size setting or the number of characters. */
@Composable
private fun EmojiIcon(emoji: String, size: Dp, color: Color, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer(cacheSize = 0)
    val fontSize = with(LocalDensity.current) { size.toSp() }
    val layout = remember(textMeasurer, emoji, fontSize) {
        textMeasurer.measure(
            text = emoji,
            style = TextStyle(fontSize = fontSize),
            softWrap = false,
            maxLines = 1
        )
    }

    Spacer(
        modifier = modifier
            .size(size)
            .semantics { text = AnnotatedString(emoji) }
            .drawBehind {
                val textWidth = layout.size.width.toFloat()
                // Emojis are wider than their font size, so they are scaled down to fit.
                scale(if (textWidth > this.size.width) this.size.width / textWidth else 1f) {
                    drawText(
                        textLayoutResult = layout,
                        color = color,
                        topLeft = center - Offset(textWidth / 2, layout.size.height / 2f)
                    )
                }
            }
    )
}
