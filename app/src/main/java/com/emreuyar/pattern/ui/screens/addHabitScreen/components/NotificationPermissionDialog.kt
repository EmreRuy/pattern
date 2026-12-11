package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.compose.animation.*
import androidx.compose.animation.core.EaseInQuart
import androidx.compose.animation.core.EaseOutQuart
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.LargeButton
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.supportingText

/** Explains that reminders need a permission, which can only be granted in the system settings. */
@Composable
fun NotificationPermissionDialog(
    isVisible: Boolean,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(durationMillis = 250, easing = EaseOutQuart)
        ) + fadeIn(animationSpec = tween(250)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(durationMillis = 150, easing = EaseInQuart)
        ) + fadeOut(animationSpec = tween(150))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.cardGap),
            shape = MaterialTheme.shapes.extraLarge,
            color = AppTheme.extendedColors.card,
            tonalElevation = 8.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(Spacing.extraLarge)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
            ) {
                // Icon Header with Gradient Ring
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Text Content
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    Text(
                        text = stringResource(R.string.permission_notification_title),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.permission_notification_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.small)
                ) {
                    LargeButton(text = stringResource(R.string.settings_title), onClick = onOpenSettings)
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.permission_notification_later),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.supportingText
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Notification Permission Dialog - Light Theme", showBackground = true)
@Composable
private fun NotificationPermissionDialogPreview() {
    AppTheme {
        // A surface container using the current theme's background color
        Surface(
            color = MaterialTheme.colorScheme.background
        ) {
            NotificationPermissionDialog(
                isVisible = true,
                onOpenSettings = {},
                onDismiss = {}
            )
        }
    }
}
