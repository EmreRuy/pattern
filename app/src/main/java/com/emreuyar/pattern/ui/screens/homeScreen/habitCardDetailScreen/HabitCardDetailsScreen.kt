package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.emreuyar.pattern.R
import com.emreuyar.pattern.ui.components.*
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.CardGroupItem
import com.emreuyar.pattern.ui.components.HabitProgress
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.utils.currentLocale
import com.emreuyar.pattern.ui.utils.habitFrequencyText
import com.emreuyar.pattern.ui.utils.habitGoalText
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HabitCardDetailsScreen(
    habit: HabitDetailsUi,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val accentColor = habit.accentColor
    val scrollState = rememberScrollState()
    var showDeleteSheet by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.navigationBarsPadding()) },
        topBar = {
            PageTopBar(title = habit.name, onBack = onBack) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.detail_edit_desc),
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = { showDeleteSheet = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = stringResource(R.string.detail_delete_desc),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = Spacing.cardGap)
                .padding(bottom = Spacing.large),
            // Each part is a section, as far from the next as the sections of the habit form.
            verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
        ) {
            StreakCard(
                currentStreak = habit.currentStreak,
                timeline = habit.streakTimeline,
                accentColor = accentColor
            )

            CardGroup(title = stringResource(R.string.detail_mastery_progress)) {
                CardGroupItem { HabitProgress(levelInfo = habit.levelInfo, accentColor = accentColor) }
            }

            if (!habit.motivation.isNullOrBlank()) {
                MotivationCard(motivation = habit.motivation)
            }

            ActivityPulseCard(
                activity = habit.activity,
                accentColor = accentColor
            )

            val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(currentLocale())
            ManagementCard(
                goal = habitGoalText(habit.type, habit.durationInMinutes, habit.taskCount),
                frequency = habitFrequencyText(habit.scheduledDays),
                reminderTime = habit.reminderTime,
                createdOn = habit.createdOn.format(dateFormatter),
                accentColor = accentColor
            )
        }

        if (showDeleteSheet) {
            DeleteHabitSheet(
                name = habit.name,
                icon = habit.icon,
                accentColor = accentColor,
                currentStreak = habit.currentStreak,
                onDismiss = { showDeleteSheet = false },
                onConfirm = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showDeleteSheet = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
private fun MotivationCard(motivation: String) {
    CardGroup(title = stringResource(R.string.detail_section_motivation)) {
        CardGroupItem {
            Text(
                text = motivation,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
