package com.emreuyar.pattern.ui.screens.homeScreen.components

import android.text.format.DateFormat
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.DayCompletion
import com.emreuyar.pattern.ui.theme.RegularWeight
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.utils.completionText
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.ui.utils.labelRes
import com.emreuyar.pattern.domain.model.TimePeriod
import com.emreuyar.pattern.utils.toFullDisplayName
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Names the selected day and shows how many of its habits are completed. */
@Composable
fun HomeDateHeader(
    selectedDate: LocalDate,
    today: LocalDate,
    timePeriod: TimePeriod,
    completion: DayCompletion?,
    modifier: Modifier = Modifier
) {
    val isToday = selectedDate == today
    val dateText = calendarDateText(selectedDate, today)
    val label = DateLabel(
        title = relativeDayText(selectedDate, today),
        // The time of day describes the present, so it only applies to today.
        subtitle = if (isToday) "$dateText · ${stringResource(timePeriod.labelRes)}" else dateText
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.large),
        verticalAlignment = Alignment.Bottom
    ) {
        Crossfade(
            targetState = label,
            modifier = Modifier.weight(1f),
            label = "dateLabel"
        ) { DateLabelText(it) }

        if (completion != null) CompletionCount(completion)
    }
}

private data class DateLabel(val title: String, val subtitle: String)

@Composable
private fun DateLabelText(label: DateLabel) {
    Column {
        Text(
            text = label.title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        SecondaryText(label.subtitle)
    }
}

@Composable
private fun CompletionCount(completion: DayCompletion) {
    val description = completionText(completion)
    val totalColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = buildAnnotatedString {
                append(completion.completed.toString())
                withStyle(SpanStyle(color = totalColor, fontWeight = RegularWeight)) {
                    append("/${completion.scheduled}")
                }
            },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
        SecondaryText(stringResource(R.string.home_completed))
    }
}

@Composable
private fun SecondaryText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun relativeDayText(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.date_today)
    today.minusDays(1) -> stringResource(R.string.date_yesterday)
    today.plusDays(1) -> stringResource(R.string.date_tomorrow)
    else -> date.dayOfWeek.toFullDisplayName(currentLocale())
}

/** Formats day and month in the order the locale expects, adding the year only if it is not this one. */
@Composable
private fun calendarDateText(date: LocalDate, today: LocalDate): String {
    val locale = currentLocale()
    val skeleton = if (date.year == today.year) "dMMMM" else "dMMMMy"
    val formatter = remember(locale, skeleton) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
    }
    return formatter.format(date)
}
