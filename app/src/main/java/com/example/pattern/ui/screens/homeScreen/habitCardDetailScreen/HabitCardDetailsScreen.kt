package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.pattern.R
import com.example.pattern.ui.components.*
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.utils.currentLocale
import com.example.pattern.ui.utils.habitFrequencyText
import com.example.pattern.ui.utils.habitGoalText
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HabitCardDetailsScreen(
    habit: HabitDetailsUi,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit = {}
) {
    val accentColor = habit.accentColor
    val scrollState = rememberScrollState()
    var showDeleteSheet by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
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
            verticalArrangement = Arrangement.spacedBy(Spacing.cardGap)
        ) {
            StreakCard(
                currentStreak = habit.currentStreak,
                timeline = habit.streakTimeline,
                accentColor = accentColor
            )

            HabitProgressCard(
                levelInfo = habit.levelInfo,
                accentColor = accentColor
            )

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
            DeleteBottomSheet(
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
    AppCard {
        CardHeader(
            icon = rememberVectorPainter(Icons.Rounded.FormatQuote),
            title = stringResource(R.string.detail_section_motivation)
        )
        Spacer(Modifier.height(Spacing.medium))
        Text(
            text = motivation,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        DeleteHabitConfirmation(
            onCancel = onDismiss,
            onConfirm = onConfirm
        )
    }
}
