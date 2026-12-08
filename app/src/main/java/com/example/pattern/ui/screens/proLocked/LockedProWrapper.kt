package com.example.pattern.ui.screens.proLocked

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.emphasized

@Composable
fun LockedProWrapper(
    isLocked: Boolean,
    content: @Composable () -> Unit
) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = if (isLocked) Modifier
                .blur(16.dp)
                .alpha(0.5f) else Modifier
        ) {
            content()
        }

        if (isLocked) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = "UPGRADE TO PRO",
                        style = MaterialTheme.typography.labelSmall.emphasized(),
                        modifier = Modifier.padding(horizontal = Spacing.small, vertical = Spacing.extraSmall)
                    )
                }
            }
        }
    }
}
