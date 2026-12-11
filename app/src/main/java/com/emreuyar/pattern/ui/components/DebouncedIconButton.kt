package com.emreuyar.pattern.ui.components

import android.os.SystemClock
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

private const val DebounceMillis = 500L

/** Ignores the second tap of an accidental double tap, without looking disabled in the meantime. */
@Composable
fun DebouncedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var lastClickMillis by remember { mutableLongStateOf(-DebounceMillis) }

    IconButton(
        onClick = {
            val now = SystemClock.uptimeMillis()
            if (now - lastClickMillis >= DebounceMillis) {
                lastClickMillis = now
                onClick()
            }
        },
        modifier = modifier,
        content = content
    )
}
