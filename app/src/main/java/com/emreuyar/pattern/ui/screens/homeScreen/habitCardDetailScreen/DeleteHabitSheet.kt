package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.AppCard
import com.emreuyar.pattern.ui.components.HabitIcon
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Sizes
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.habitColor
import com.emreuyar.pattern.ui.theme.itemTitle
import com.emreuyar.pattern.ui.theme.supportingText

/** Asks before a habit is deleted, and shows what would be lost. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteHabitSheet(
    name: String,
    icon: String?,
    accentColor: Color,
    currentStreak: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        DeleteHabitContent(name, icon, accentColor, currentStreak, onDismiss, onConfirm)
    }
}

@Composable
private fun DeleteHabitContent(
    name: String,
    icon: String?,
    accentColor: Color,
    currentStreak: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.detail_delete_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        HabitSummary(name, icon, accentColor, currentStreak)
        Text(
            text = stringResource(R.string.detail_delete_warning),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(stringResource(R.string.detail_delete_confirm))
            }
        }
    }
}

@Composable
private fun HabitSummary(name: String, icon: String?, accentColor: Color, currentStreak: Int) {
    AppCard(contentPadding = PaddingValues(Spacing.medium)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) HabitIcon(iconCode = icon, accentColor = accentColor)
            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.itemTitle,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (currentStreak > 0) {
                    Text(
                        text = "$currentStreak ${pluralStringResource(R.plurals.detail_day_streak, currentStreak)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DeleteHabitPreview() {
    AppTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            DeleteHabitContent(
                name = "Read",
                icon = "📚",
                accentColor = habitColor(HabitPalette.SAGE),
                currentStreak = 5,
                onDismiss = {},
                onConfirm = {}
            )
        }
    }
}
