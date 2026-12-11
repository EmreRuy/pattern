package com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.utils.labelRes
import com.emreuyar.pattern.ui.utils.percentText
import com.emreuyar.pattern.ui.utils.resourceLocale
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * One piece of advice for the week: the habit that needs attention most, set like those of the
 * consistency with its rate, and what to change about it in the user's own data.
 */
@Composable
fun FocusCard(uiState: FocusUiState, modifier: Modifier = Modifier) {
    CardGroup(modifier = modifier, title = stringResource(R.string.insights_focus_title)) {
        HabitInsightItem(
            name = uiState.name,
            iconCode = uiState.iconCode,
            colorHex = uiState.colorHex,
            value = percentText(uiState.rate)
        )
        CardGroupItem {
            Text(
                text = adviceText(uiState),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** The weak day first, as the problem, then the best time, as the way to solve it. */
@Composable
private fun adviceText(uiState: FocusUiState): String = listOfNotNull(
    uiState.weakDay?.let { day ->
        stringResource(R.string.insights_focus_weak_day, day.getDisplayName(TextStyle.FULL, resourceLocale()))
    },
    uiState.bestTime?.let { time ->
        stringResource(R.string.insights_focus_best_time, stringResource(time.labelRes))
    }
).joinToString(separator = " ")

private val PreviewState = FocusUiState(
    name = "Journal",
    iconCode = "✍️",
    colorHex = HabitPalette.APRICOT,
    rate = 0.38f,
    weakDay = DayOfWeek.SATURDAY,
    bestTime = TimePeriod.MORNING
)

@Preview(name = "Focus")
@Composable
private fun FocusCardPreview() = AppTheme(darkTheme = false) {
    FocusCard(PreviewState)
}

@Preview(name = "Focus, best time only, dark")
@Composable
private fun FocusCardDarkPreview() = AppTheme(darkTheme = true) {
    FocusCard(PreviewState.copy(weakDay = null))
}
