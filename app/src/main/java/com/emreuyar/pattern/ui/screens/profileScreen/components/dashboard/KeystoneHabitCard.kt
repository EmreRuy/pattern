package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.CardGroupText
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.utils.percentText

/**
 * The habit whose days go best for the others, with by how many points, then the share of the
 * other habits done on its days and on the others side by side, like the figures of the success
 * score, and a note on how to use it. Without one, a message tells whether it needs more history,
 * the habits are kept up too reliably to tell one apart, or none stands out.
 */
@Composable
fun KeystoneHabitCard(uiState: KeystoneUiState, modifier: Modifier = Modifier) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_keystone_title)) {
        when (uiState) {
            KeystoneUiState.TooEarly -> Message(R.string.insights_keystone_empty)
            KeystoneUiState.RarelyMissed -> Message(R.string.insights_keystone_rarely_missed)
            KeystoneUiState.NoneStandsOut -> Message(R.string.insights_keystone_none)
            is KeystoneUiState.Found -> Keystone(uiState)
        }
    }
}

@Composable
private fun Message(@StringRes text: Int) {
    CardGroupItem { CardEmptyMessage(stringResource(text)) }
}

@Composable
private fun Keystone(uiState: KeystoneUiState.Found) {
    HabitInsightItem(
        name = uiState.name,
        iconCode = uiState.iconCode,
        colorHex = uiState.colorHex,
        value = stringResource(R.string.insights_trend_points, uiState.liftPoints)
    )
    val caption = stringResource(R.string.insights_keystone_caption)
    InsightRow {
        InsightFigure(
            label = stringResource(R.string.insights_keystone_with),
            value = percentText(uiState.rateWith),
            caption = caption,
            modifier = Modifier.weight(1f)
        )
        InsightFigure(
            label = stringResource(R.string.insights_keystone_without),
            value = percentText(uiState.rateWithout),
            caption = caption,
            modifier = Modifier.weight(1f)
        )
    }
    CardGroupText(stringResource(R.string.insights_keystone_note))
}

@Preview(name = "Keystone habit")
@Composable
private fun KeystoneHabitCardPreview() = AppTheme(darkTheme = false) {
    KeystoneHabitCard(
        KeystoneUiState.Found(
            name = "Morning walk",
            iconCode = "🚶",
            colorHex = HabitPalette.SAGE,
            liftPoints = 32,
            rateWith = 0.82f,
            rateWithout = 0.5f
        )
    )
}

@Preview(name = "Keystone habit, empty")
@Composable
private fun KeystoneHabitCardEmptyPreview() = AppTheme(darkTheme = false) {
    KeystoneHabitCard(KeystoneUiState.TooEarly)
}

@Preview(name = "Keystone habit, rarely missed")
@Composable
private fun KeystoneHabitCardRarelyMissedPreview() = AppTheme(darkTheme = false) {
    KeystoneHabitCard(KeystoneUiState.RarelyMissed)
}

@Preview(name = "Keystone habit, none stands out")
@Composable
private fun KeystoneHabitCardNonePreview() = AppTheme(darkTheme = false) {
    KeystoneHabitCard(KeystoneUiState.NoneStandsOut)
}
