package com.example.pattern.ui.utils

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.pattern.R
import com.example.pattern.domain.model.DayCompletion
import com.example.pattern.domain.model.EmojiCategory
import com.example.pattern.domain.model.HabitType
import com.example.pattern.domain.model.LevelTitle
import com.example.pattern.utils.TimePeriod
import com.example.pattern.utils.toShortDisplayName
import java.time.DayOfWeek
import java.util.Locale

@get:StringRes
val HabitType.labelRes: Int
    get() = when (this) {
        HabitType.BUILD -> R.string.habit_type_grow
        HabitType.QUIT -> R.string.habit_type_drop
        HabitType.TASK -> R.string.habit_type_task
    }

@get:StringRes
val LevelTitle.labelRes: Int
    get() = when (this) {
        LevelTitle.NOVICE -> R.string.level_novice
        LevelTitle.BEGINNER -> R.string.level_beginner
        LevelTitle.APPRENTICE -> R.string.level_apprentice
        LevelTitle.LEARNER -> R.string.level_learner
        LevelTitle.PRACTITIONER -> R.string.level_practitioner
        LevelTitle.CONSISTENT -> R.string.level_consistent
        LevelTitle.SKILLED -> R.string.level_skilled
        LevelTitle.ADVANCED -> R.string.level_advanced
        LevelTitle.EXPERT -> R.string.level_expert
        LevelTitle.ELITE -> R.string.level_elite
        LevelTitle.MASTER -> R.string.level_master
        LevelTitle.GRANDMASTER -> R.string.level_grandmaster
    }

@get:StringRes
val EmojiCategory.labelRes: Int
    get() = when (this) {
        EmojiCategory.ALL -> R.string.icon_category_all
        EmojiCategory.RECOMMENDED -> R.string.icon_category_recommended
        EmojiCategory.NUTRITION -> R.string.icon_category_nutrition
        EmojiCategory.FITNESS -> R.string.icon_category_fitness
        EmojiCategory.MINDSET -> R.string.icon_category_mindset
        EmojiCategory.PRODUCTIVITY -> R.string.icon_category_productivity
        EmojiCategory.FINANCE -> R.string.icon_category_finance
        EmojiCategory.HOME -> R.string.icon_category_home
        EmojiCategory.SELF_CARE -> R.string.icon_category_self_care
        EmojiCategory.HOBBY -> R.string.icon_category_hobby
        EmojiCategory.QUIT -> R.string.icon_category_quit
        EmojiCategory.SOCIAL -> R.string.icon_category_social
    }

@get:StringRes
val TimePeriod.labelRes: Int
    get() = when (this) {
        TimePeriod.MORNING -> R.string.time_period_morning
        TimePeriod.AFTERNOON -> R.string.time_period_afternoon
        TimePeriod.EVENING -> R.string.time_period_evening
        TimePeriod.NIGHT -> R.string.time_period_night
    }

/** Formats a [fraction] between 0 and 1, e.g. "68%" in English and "%68" in Turkish. */
@Composable
fun percentText(fraction: Float): String =
    stringResource(R.string.percent, (fraction * 100).toInt())

/** Describes a day's progress for screen readers, e.g. "2 of 9 completed". */
@Composable
fun completionText(completion: DayCompletion): String =
    stringResource(R.string.home_completed_desc, completion.completed, completion.scheduled)

/** Formats a duration without empty units, e.g. "30 m", "2 h" or "1 h 30 m". */
@Composable
fun durationText(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours == 0 -> stringResource(R.string.duration_minutes, minutes)
        minutes == 0 -> stringResource(R.string.duration_hours, hours)
        else -> stringResource(R.string.duration_hours_minutes, hours, minutes)
    }
}

@Composable
fun habitGoalText(type: HabitType, durationInMinutes: Int, taskCount: Int): String = when (type) {
    HabitType.BUILD -> durationText(durationInMinutes)
    HabitType.QUIT -> stringResource(R.string.habit_goal_drop_habit)
    HabitType.TASK ->
        if (taskCount > 1) {
            pluralStringResource(R.plurals.habit_goal_times_a_day, taskCount, taskCount)
        } else {
            stringResource(R.string.habit_goal_complete_task)
        }
}

private val Weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
private val Weekdays = DayOfWeek.entries.toSet() - Weekend

/** Summarizes the scheduled [days], which are expected in week order. */
@Composable
fun habitFrequencyText(days: List<DayOfWeek>): String {
    val locale = currentLocale()
    return when (days.toSet()) {
        emptySet<DayOfWeek>() -> stringResource(R.string.schedule_none)
        Weekdays + Weekend -> stringResource(R.string.schedule_everyday)
        Weekdays -> stringResource(R.string.schedule_weekdays)
        Weekend -> stringResource(R.string.schedule_weekends)
        else -> days.joinToString { it.toShortDisplayName(locale) }
    }
}

/** Shortens thousands, such as "1.2k". */
fun formatXp(value: Int): String =
    if (value >= 1000) String.format(Locale.US, "%.1fk", value / 1000f) else value.toString()
