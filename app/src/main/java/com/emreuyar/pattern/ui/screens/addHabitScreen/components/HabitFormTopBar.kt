package com.emreuyar.pattern.ui.screens.addHabitScreen.components

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.PageTopBar
import com.emreuyar.pattern.ui.screens.addHabitScreen.HabitFormStep
import com.emreuyar.pattern.ui.theme.supportingText

/** Top bar for creating or editing a habit. Going back from a step leads to the main step first. */
@Composable
fun HabitFormTopBar(
    @StringRes mainTitle: Int,
    currentStep: HabitFormStep,
    isValid: Boolean,
    onStepChange: (HabitFormStep) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val returnToMain = { onStepChange(HabitFormStep.Main) }

    BackHandler(enabled = currentStep != HabitFormStep.Main, onBack = returnToMain)

    PageTopBar(
        title = stringResource(currentStep.titleRes(mainTitle)),
        onBack = if (currentStep == HabitFormStep.Main) onBack else returnToMain
    ) {
        when (currentStep) {
            HabitFormStep.Main -> ConfirmButton(R.string.save, onSave, isHighlighted = isValid)
            HabitFormStep.Category, HabitFormStep.Motivation -> ConfirmButton(R.string.done, returnToMain)
            // Picking a color or an icon already returns to the main step.
            HabitFormStep.Color, HabitFormStep.Emoji -> Unit
        }
    }
}

@Composable
private fun ConfirmButton(
    @StringRes description: Int,
    onClick: () -> Unit,
    isHighlighted: Boolean = true
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(description),
            tint = with(MaterialTheme.colorScheme) { if (isHighlighted) primary else supportingText }
        )
    }
}

/** Title of the step, where the main step is named after the screen showing it. */
@StringRes
private fun HabitFormStep.titleRes(@StringRes mainTitle: Int): Int = when (this) {
    HabitFormStep.Main -> mainTitle
    HabitFormStep.Category -> R.string.add_title_category
    HabitFormStep.Color -> R.string.add_title_color
    HabitFormStep.Emoji -> R.string.add_title_icon
    HabitFormStep.Motivation -> R.string.add_title_motivation
}
