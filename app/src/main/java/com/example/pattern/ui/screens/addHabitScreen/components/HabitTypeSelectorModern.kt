package com.example.pattern.ui.screens.addHabitScreen.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.domain.model.HabitType
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.Sizes
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.color
import com.example.pattern.ui.theme.emphasized
import com.example.pattern.ui.theme.rememberAccentTones
import com.example.pattern.ui.theme.supportingText
import com.example.pattern.ui.utils.labelRes
import java.time.DayOfWeek
import kotlinx.collections.immutable.ImmutableList

internal val HabitType.icon: ImageVector
    get() = when (this) {
        HabitType.BUILD -> Icons.Default.AutoGraph
        HabitType.QUIT -> Icons.Default.RemoveCircleOutline
        HabitType.TASK -> Icons.Default.ChangeCircle
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTypeSelectorModern(
    selectedType: HabitType,
    onTypeChange: (HabitType) -> Unit,
    selectedDays: ImmutableList<DayOfWeek>,
    onDaysChange: (List<DayOfWeek>) -> Unit,
    durationHours: Int,
    durationMinutes: Int,
    onDurationChange: (Int, Int) -> Unit,
    taskCount: Int,
    onTaskCountChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.cardGap, vertical = Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.cardGap)
        ) {
            HabitType.entries.forEach { type ->
                val isSelected = selectedType == type
                val tones = rememberAccentTones(type.color)

                Surface(
                    onClick = { onTypeChange(type) },
                    shape = MaterialTheme.shapes.extraLarge,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) tones.base
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    ),
                    color = if (isSelected) tones.container
                    else AppTheme.extendedColors.card,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = Spacing.large)
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = null,
                            tint = if (isSelected) tones.content
                            else MaterialTheme.colorScheme.supportingText,
                            modifier = Modifier.size(Sizes.icon)
                        )
                        Spacer(modifier = Modifier.height(Spacing.small))
                        Text(
                            text = stringResource(type.labelRes),
                            style = MaterialTheme.typography.labelLarge.emphasized(isSelected),
                            color = if (isSelected) tones.content
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            AnimatedContent(
                targetState = selectedType,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220, delayMillis = 90)) +
                            slideInVertically(
                                initialOffsetY = { it / 6 },
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            ))
                        .togetherWith(fadeOut(animationSpec = tween(110)))
                },
                label = "PremiumHabitTransition"
            ) { targetType ->
                when (targetType) {
                    HabitType.BUILD -> GrowTypeOfHabit(
                        selectedDays = selectedDays,
                        onDaysChange = onDaysChange,
                        durationHours = durationHours,
                        durationMinutes = durationMinutes,
                        onDurationChange = onDurationChange
                    )

                    HabitType.QUIT -> DaySelector(
                        selectedDays = selectedDays,
                        onDaysChange = onDaysChange
                    )

                    HabitType.TASK -> TaskTypeOfHabits(
                        selectedDays = selectedDays,
                        onDaysChange = onDaysChange,
                        taskCount = taskCount,
                        onTaskCountChange = onTaskCountChange
                    )
                }
            }
        }
    }
}
