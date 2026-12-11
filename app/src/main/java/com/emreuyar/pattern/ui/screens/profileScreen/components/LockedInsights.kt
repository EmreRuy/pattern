package com.emreuyar.pattern.ui.screens.profileScreen.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.LargeButton
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.supportingText

private val ContentBlur = 16.dp

/** Without blur, before Android 12, the content is faded until it can no longer be read. */
private const val FadedContentAlpha = 0.08f

/**
 * The user's own insights, blurred, under an offer to unlock them with Pro. The [content] can be
 * neither read nor used, by touch or by a screen reader.
 */
@Composable
fun LockedInsights(
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Box(modifier = Modifier.obscured().clearAndSetSemantics { }) {
            content()
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to MaterialTheme.colorScheme.background
                    )
                )
                // Keeps the taps from the cards below.
                .pointerInput(Unit) { detectTapGestures { } },
            contentAlignment = Alignment.Center
        ) {
            UnlockOffer(onUnlockClick)
        }
    }
}

@Composable
private fun UnlockOffer(onUnlockClick: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.extraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_crown),
            contentDescription = null,
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.pro_insights_locked_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.pro_insights_locked_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.supportingText,
            textAlign = TextAlign.Center
        )
        LargeButton(
            text = stringResource(R.string.pro_unlock_with_pro),
            onClick = onUnlockClick,
            modifier = Modifier.padding(top = Spacing.small)
        )
    }
}

private fun Modifier.obscured(): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) blur(ContentBlur) else alpha(FadedContentAlpha)
