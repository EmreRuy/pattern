package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing

/**
 * A sheet to pick a value with the given [content], which only takes effect once it is confirmed.
 * Confirming is an action, so it is drawn in ink like the other primary buttons and not in the
 * app's accent, which stands for progress.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSheet(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isConfirmEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // Dragging the sheet would interfere with turning the wheels.
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.medium)) {
                val buttonModifier = Modifier
                    .weight(1f)
                    .heightIn(min = Sizes.largeButton)
                OutlinedButton(onClick = onDismiss, modifier = buttonModifier) {
                    Text(stringResource(R.string.cancel))
                }
                Button(
                    onClick = onConfirm,
                    modifier = buttonModifier,
                    enabled = isConfirmEnabled
                ) {
                    Text(stringResource(R.string.confirm))
                }
            }
        }
    }
}
