package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.pattern.R
import com.example.pattern.ui.components.AppCard
import com.example.pattern.ui.components.CardHeader
import com.example.pattern.ui.components.detailCardBackdrop
import com.example.pattern.ui.theme.AppTheme
import com.example.pattern.ui.theme.HabitPalette
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.habitColor
import com.example.pattern.ui.theme.rememberAccentTones
import java.time.LocalDate

/** The last year of activity, scrollable back from the current week. */
@Composable
fun ActivityPulseCard(
    activity: ActivityPulseUi,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val tones = rememberAccentTones(accentColor)

    AppCard(modifier = modifier, backdrop = Modifier.detailCardBackdrop(tones.base)) {
        CardHeader(
            icon = painterResource(R.drawable.ic_activity_pulse),
            title = stringResource(R.string.detail_section_activity)
        )
        Spacer(Modifier.height(Spacing.extraLarge))
        ActivityHeatMap(
            weeks = activity.weeks,
            completedColor = tones.base,
            contentDescription = pluralStringResource(
                R.plurals.detail_activity_summary,
                activity.completedDays,
                activity.completedDays
            )
        )
    }
}

@Composable
private fun ActivityPulseCardPreviewContent(darkTheme: Boolean) {
    val today = LocalDate.of(2026, 12, 7)
    AppTheme(darkTheme = darkTheme) {
        ActivityPulseCard(
            activity = buildActivityPulse(
                completedDates = setOf("2026-09-07", "2026-10-01", "2026-11-13", "2026-11-29"),
                createdOn = LocalDate.of(2026, 9, 1),
                today = today
            ),
            accentColor = habitColor(HabitPalette.SAGE)
        )
    }
}

@Preview(name = "Light")
@Composable
private fun ActivityPulseCardPreview() = ActivityPulseCardPreviewContent(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun ActivityPulseCardDarkPreview() = ActivityPulseCardPreviewContent(darkTheme = true)
