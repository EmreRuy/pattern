package com.emreuyar.pattern.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.supportingText

/** Says what a card will show once there is something to show, centered in the space it would take. */
@Composable
fun CardEmptyMessage(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.huge),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.supportingText,
        textAlign = TextAlign.Center
    )
}
