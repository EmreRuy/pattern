package com.emreuyar.pattern.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Small uppercase caption of a figure, such as "TOTAL XP". All other text is in sentence case. */
val Typography.valueCaption: TextStyle
    get() = labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)

/**
 * Title of an item on a card, such as the name of a habit. Lighter than [Typography.titleSmall], the
 * title of the card itself, as it repeats and usually stands next to an icon.
 */
val Typography.itemTitle: TextStyle
    get() = titleSmall.copy(fontWeight = FontWeight.Medium)

/**
 * Title of an item in a plain list, such as the settings. Lighter than [itemTitle], as in a list of
 * nothing but titles none of them has to stand out.
 */
val Typography.listTitle: TextStyle
    get() = bodyLarge.subdued()

/** Weight of the part of a text that stands out, and of the rest of it. */
val EmphasizedWeight = FontWeight.Bold
val RegularWeight = FontWeight.Medium

/** Makes text stand out among others of the same style, for example because it is selected. */
fun TextStyle.emphasized(isEmphasized: Boolean = true): TextStyle =
    if (isEmphasized) copy(fontWeight = EmphasizedWeight) else this

/** Makes text step back, for example behind the title above it. */
fun TextStyle.subdued(): TextStyle = copy(fontWeight = FontWeight.Normal)

/** Gives all digits the same width, so that changing numbers do not move the text around them. */
fun TextStyle.tabularNumbers(): TextStyle = copy(fontFeatureSettings = "'tnum', $NoLigatures")

/** Color of text that explains other text. */
val ColorScheme.supportingText: Color
    get() = onSurfaceVariant.copy(alpha = 0.8f)
