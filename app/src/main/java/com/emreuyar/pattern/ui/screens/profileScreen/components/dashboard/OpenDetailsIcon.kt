package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.emreuyar.pattern.ui.theme.Sizes

/** Shows at the end of a card's header that the card opens a page with its details. */
@Composable
internal fun OpenDetailsIcon() {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        // The card itself describes what a tap does.
        contentDescription = null,
        modifier = Modifier.size(Sizes.icon),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
