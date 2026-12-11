package com.emreuyar.pattern.ui.screens.profileScreen.weeklyReport

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.text.format.DateFormat
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.HabitConsistency
import com.emreuyar.pattern.ui.components.CardEmptyMessage
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.PageTopBar
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ChartColumn
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.ColumnChart
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.FocusCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.HabitInsightItem
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneHabitCard
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.KeystoneUiState
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummary
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.WeekSummaryUiState
import com.emreuyar.pattern.ui.theme.AppTheme
import com.emreuyar.pattern.ui.theme.HabitPalette
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.theme.emphasized
import com.emreuyar.pattern.ui.theme.supportingText
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.ui.utils.percentText
import com.emreuyar.pattern.ui.utils.resourceLocale
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@Composable
fun WeeklyReportScreen(
    onBack: () -> Unit,
    viewModel: WeeklyReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WeeklyReportContent(
        uiState = uiState,
        onBack = onBack,
        onPreviousWeek = viewModel::onPreviousWeek,
        onNextWeek = viewModel::onNextWeek
    )
}

/**
 * A week at a time: how it went, each of its days and the habits that stood out, then, with the
 * current and the last week, the advice for this week.
 */
@Composable
private fun WeeklyReportContent(
    uiState: WeeklyReportUiState,
    onBack: () -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(title = stringResource(R.string.insights_week_title), onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = Spacing.cardGap,
                end = Spacing.cardGap,
                top = Spacing.small,
                bottom = Spacing.large
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
        ) {
            // Without data the summary would first be empty and then fill in.
            val weekStart = uiState.weekStart
            if (uiState.isLoading || weekStart == null) return@LazyColumn

            item(key = "navigator") {
                WeekNavigator(
                    weekStart = weekStart,
                    weeksAgo = uiState.weeksAgo,
                    canGoBack = uiState.canGoBack,
                    canGoForward = uiState.canGoForward,
                    onPreviousWeek = onPreviousWeek,
                    onNextWeek = onNextWeek
                )
            }
            item(key = "summary") { SummaryCard(uiState.summary, isBeforeFirstWeek = uiState.isBeforeFirstWeek) }
            if (!uiState.summary.isEmpty) {
                item(key = "days") { DaysCard(uiState.days) }
            }
            if (uiState.bestHabits.isNotEmpty()) {
                item(key = "best_habits") {
                    Highlight(
                        title = stringResource(R.string.insights_ranking_completed),
                        habits = uiState.bestHabits
                    )
                }
            }
            uiState.habitToWatch?.let { habit ->
                item(key = "habit_to_watch") {
                    Highlight(
                        title = stringResource(R.string.insights_ranking_missed),
                        habits = listOf(habit)
                    )
                }
            }
            // Last, as what the report leads to: what to do about it this week.
            uiState.focus?.let { focus ->
                item(key = "focus") { FocusCard(focus) }
            }
            uiState.keystone?.let { keystone ->
                item(key = "keystone") { KeystoneHabitCard(keystone) }
            }
        }
    }
}

/** The dates of the week, how long ago it was, and the way to the weeks around it. */
@Composable
private fun WeekNavigator(
    weekStart: LocalDate,
    weeksAgo: Int,
    canGoBack: Boolean,
    canGoForward: Boolean,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WeekButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            description = stringResource(R.string.insights_week_previous),
            enabled = canGoBack,
            onClick = onPreviousWeek
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = weekRangeText(weekStart),
                style = MaterialTheme.typography.titleMedium.emphasized(),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = weeksAgoText(weeksAgo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.supportingText
            )
        }
        WeekButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            description = stringResource(R.string.insights_week_next),
            enabled = canGoForward,
            onClick = onNextWeek
        )
    }
}

@Composable
private fun WeekButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = description)
    }
}

@Composable
private fun SummaryCard(summary: WeekSummaryUiState, isBeforeFirstWeek: Boolean) {
    CardGroup {
        if (summary.isEmpty) {
            val message = if (isBeforeFirstWeek) R.string.insights_week_empty_first else R.string.insights_week_empty
            CardGroupItem { CardEmptyMessage(stringResource(message)) }
        } else {
            WeekSummary(
                uiState = summary,
                caption = stringResource(R.string.insights_week_caption, summary.completed, summary.scheduled)
            )
        }
    }
}

/** Each day of the week in a column, the best ones in the app's accent as in the active days. */
@Composable
private fun DaysCard(days: List<WeekDayUiState>) {
    val locale = currentLocale()
    CardGroup(title = stringResource(R.string.insights_week_days)) {
        CardGroupItem {
            ColumnChart(
                columns = days.map { day ->
                    ChartColumn(
                        label = day.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                        fraction = day.rate,
                        isBest = day.isBest
                    )
                }
            )
        }
    }
}

/**
 * The habits kept up best in the week, or the one that needs attention, under the [title] the
 * consistency uses for them.
 */
@Composable
private fun Highlight(title: String, habits: List<HabitConsistency>) {
    CardGroup(title = title) {
        habits.forEach { habit ->
            HabitInsightItem(
                name = habit.name,
                iconCode = habit.iconCode,
                colorHex = habit.colorHex,
                value = percentText(habit.rate)
            )
        }
    }
}

/** The first and last day of the week, e.g. "Dec 1 – Dec 7" in English and "1 Ara – 7 Ara" in Turkish. */
@Composable
private fun weekRangeText(weekStart: LocalDate): String {
    val locale = resourceLocale()
    val formatter = remember(locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "MMMd"), locale)
    }
    return stringResource(
        R.string.insights_week_range,
        formatter.format(weekStart),
        formatter.format(weekStart.plusDays(6))
    )
}

@Composable
private fun weeksAgoText(weeksAgo: Int): String = when (weeksAgo) {
    0 -> stringResource(R.string.insights_week_this)
    1 -> stringResource(R.string.insights_week_last)
    else -> pluralStringResource(R.plurals.insights_week_ago, weeksAgo, weeksAgo)
}

private val PreviewState = WeeklyReportUiState(
    weeksAgo = 1,
    weekStart = LocalDate.of(2026, 11, 30),
    summary = WeekSummaryUiState(rate = 0.78f, trendPoints = 5, completed = 32, scheduled = 41, minutes = 185, xp = 460),
    days = listOf(0.8f, 0.9f, 0.7f, 1f, 0.75f, 0.5f, 0.6f).mapIndexed { index, rate ->
        WeekDayUiState(DayOfWeek.of(index + 1), rate, isBest = rate == 1f)
    }.toImmutableList(),
    bestHabits = persistentListOf(
        HabitConsistency(1, "Morning walk", "🚶", HabitPalette.SAGE, completed = 7, scheduled = 7),
        HabitConsistency(3, "Drink water", "💧", HabitPalette.SKY, completed = 7, scheduled = 7)
    ),
    habitToWatch = HabitConsistency(2, "Journal", "✍️", HabitPalette.APRICOT, completed = 2, scheduled = 5),
    keystone = KeystoneUiState.Found(
        name = "Morning walk",
        iconCode = "🚶",
        colorHex = HabitPalette.SAGE,
        liftPoints = 24,
        rateWith = 0.86f,
        rateWithout = 0.62f
    ),
    canGoBack = true,
    isLoading = false
)

@Preview(name = "Weekly report")
@Composable
private fun WeeklyReportPreview() = AppTheme(darkTheme = false) {
    WeeklyReportContent(PreviewState, onBack = {}, onPreviousWeek = {}, onNextWeek = {})
}

@Preview(name = "Weekly report, dark")
@Composable
private fun WeeklyReportDarkPreview() = AppTheme(darkTheme = true) {
    WeeklyReportContent(PreviewState, onBack = {}, onPreviousWeek = {}, onNextWeek = {})
}

@Preview(name = "Weekly report, empty")
@Composable
private fun WeeklyReportEmptyPreview() = AppTheme(darkTheme = false) {
    WeeklyReportContent(
        WeeklyReportUiState(weeksAgo = 0, weekStart = LocalDate.of(2026, 12, 7), isLoading = false),
        onBack = {},
        onPreviousWeek = {},
        onNextWeek = {}
    )
}
