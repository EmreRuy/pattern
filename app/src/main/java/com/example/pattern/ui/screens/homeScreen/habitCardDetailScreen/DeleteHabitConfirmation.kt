package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.LargeButton
import com.example.pattern.ui.theme.Sizes
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.supportingText

/**
 * A senior-level, production-ready Delete Confirmation Sheet.
 * Follows the "Pattern" app DNA: Bold typography, clean visual hierarchy, and high contrast.
 */
@Composable
fun DeleteHabitConfirmation(
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.extraLarge)
            .padding(bottom = Spacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Visual Anchor: Destructive Icon with soft background
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Secondary layer for depth
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Spacing.extraLarge))
        Text(
            text = stringResource(R.string.detail_delete_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Spacing.small))
        Text(
            text = stringResource(R.string.detail_delete_warning),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Spacing.huge))

        // The safe choice stands out more than the destructive one.
        LargeButton(text = stringResource(R.string.detail_delete_keep), onClick = onCancel)
        Spacer(Modifier.height(Spacing.small))
        TextButton(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.largeButton),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text(
                text = stringResource(R.string.detail_delete_confirm),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}
