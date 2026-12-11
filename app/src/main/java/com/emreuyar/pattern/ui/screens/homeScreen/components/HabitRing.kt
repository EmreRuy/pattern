package com.emreuyar.pattern.ui.screens.homeScreen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.ui.components.progressRing
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.progressTrack

private val RingSize = 32.dp
private val RingStrokeWidth = 2.dp
private const val PressedScale = 0.88f

/**
 * The control at the end of a habit card. It shows [content] inside a progress ring and turns into
 * a filled check mark once the habit [isCompleted], both in the app's accent.
 * The content is only emphasized while the habit [isInProgress], so that it stands out in the list.
 */
@Composable
fun HabitRing(
    progress: Float,
    isCompleted: Boolean,
    isInProgress: Boolean,
    enabled: Boolean,
    interactionSource: InteractionSource,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val tones = AppTheme.extendedColors.accent
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) PressedScale else 1f,
        animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium),
        label = "ringScale"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = if (isCompleted) 1f else progress.coerceIn(0f, 1f),
        label = "ringProgress"
    )
    val fill by animateFloatAsState(
        targetValue = if (isCompleted) 1f else 0f,
        label = "ringFill"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isCompleted -> tones.onBase
            isInProgress -> tones.content
            else -> colors.outline
        },
        label = "ringContent"
    )

    Box(
        modifier = modifier
            .size(RingSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else DisabledAlpha
            }
            // The thin ring needs a deeper shade than the filled circle to be visible on the card.
            .progressRing(tones.deep, colors.progressTrack, RingStrokeWidth) { animatedProgress }
            .drawBehind { drawCircle(tones.base, radius = size.minDimension / 2 * fill) },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            AnimatedContent(
                targetState = isCompleted,
                transitionSpec = {
                    (fadeIn() + scaleIn(spring(Spring.DampingRatioMediumBouncy))) togetherWith fadeOut()
                },
                contentAlignment = Alignment.Center,
                label = "ringContent"
            ) { completed ->
                if (completed) RingIcon(Icons.Rounded.Check) else content()
            }
        }
    }
}

@Composable
fun RingIcon(imageVector: ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null, // The ring itself describes its action.
        modifier = Modifier.size(18.dp)
    )
}
