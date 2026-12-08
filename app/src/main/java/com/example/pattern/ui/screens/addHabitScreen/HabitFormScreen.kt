package com.example.pattern.ui.screens.addHabitScreen

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pattern.R
import com.example.pattern.ui.components.CardGroup
import com.example.pattern.ui.components.PatternEmojiInputDialog
import com.example.pattern.ui.components.PatternTimePickerDialog
import com.example.pattern.ui.screens.addHabitScreen.components.ColorPickerView
import com.example.pattern.ui.screens.addHabitScreen.components.ColorSelector
import com.example.pattern.ui.screens.addHabitScreen.components.EmojiPickerView
import com.example.pattern.ui.screens.addHabitScreen.components.EmojiSelector
import com.example.pattern.ui.screens.addHabitScreen.components.HabitFormTopBar
import com.example.pattern.ui.screens.addHabitScreen.components.HabitNameCard
import com.example.pattern.ui.screens.addHabitScreen.components.HabitReminderCard
import com.example.pattern.ui.screens.addHabitScreen.components.HabitTypeSelectorCard
import com.example.pattern.ui.screens.addHabitScreen.components.HabitTypeSelectorModern
import com.example.pattern.ui.screens.addHabitScreen.components.MotivationCard
import com.example.pattern.ui.screens.addHabitScreen.components.NotificationPermissionDialog
import com.example.pattern.ui.theme.Spacing
import com.example.pattern.ui.theme.supportingText

/** Creates a habit or edits an existing one, depending on the destination it is shown for. */
@Composable
fun HabitFormScreen(
    onClose: () -> Unit,
    viewModel: HabitFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnClose by rememberUpdatedState(onClose)

    LifecycleResumeEffect(viewModel) {
        viewModel.onResume(canNotify = context.canNotify())
        onPauseOrDispose { }
    }

    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) currentOnClose()
    }

    val message = uiState.message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            HabitFormTopBar(
                mainTitle = if (uiState.isEditing) R.string.add_title_edit else R.string.add_title_new,
                currentStep = uiState.currentStep,
                isValid = uiState.isValid,
                onStepChange = viewModel::onStepChange,
                onSave = viewModel::save,
                onBack = onClose
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { padding ->
        // Loads while the page opens, where a progress indicator would only flash.
        if (uiState.isLoading) return@Scaffold

        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = uiState.currentStep,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(padding),
                label = "habitFormStep"
            ) { step ->
                when (step) {
                    HabitFormStep.Main -> MainStep(
                        uiState = uiState,
                        onNameChange = viewModel::onNameChange,
                        onStepChange = viewModel::onStepChange,
                        onReminderEnabledChange = { viewModel.onReminderEnabledChange(it, context.canNotify()) },
                        onReminderTimeClick = { viewModel.onReminderTimeClick(context.canNotify()) }
                    )

                    HabitFormStep.Category -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        HabitTypeSelectorModern(
                            selectedType = uiState.habitType,
                            onTypeChange = viewModel::onTypeChange,
                            selectedDays = uiState.scheduledDays,
                            onDaysChange = viewModel::onDaysChange,
                            durationHours = uiState.durationHours,
                            durationMinutes = uiState.durationMinutes,
                            onDurationChange = viewModel::onDurationChange,
                            taskCount = uiState.taskCount,
                            onTaskCountChange = viewModel::onTaskCountChange
                        )
                    }

                    HabitFormStep.Color -> ColorPickerView(
                        selectedColor = uiState.selectedColor,
                        onColorSelected = viewModel::onColorSelected
                    )

                    HabitFormStep.Emoji -> EmojiPickerView(
                        selectedEmoji = uiState.emoji,
                        onEmojiSelected = viewModel::onEmojiSelected,
                        searchQuery = uiState.emojiSearchQuery,
                        onSearchQueryChange = viewModel::onEmojiSearchQueryChange,
                        selectedCategory = uiState.selectedEmojiCategory,
                        onCategorySelected = viewModel::onEmojiCategoryChange,
                        categories = uiState.availableEmojiCategories,
                        emojis = uiState.filteredEmojis,
                        onCustomEmojiClick = { viewModel.onShowCustomEmojiDialogChange(true) }
                    )

                    HabitFormStep.Motivation -> MotivationStep(
                        motivation = uiState.motivation,
                        onMotivationChange = viewModel::onMotivationChange
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            ) {
                NotificationPermissionDialog(
                    isVisible = uiState.showPermissionDialog,
                    onOpenSettings = context::openAppSettings,
                    onDismiss = viewModel::onPermissionDialogDismiss
                )
            }
        }
    }

    if (uiState.showTimePicker) {
        PatternTimePickerDialog(
            initialTime = uiState.reminderTime,
            onTimeSelected = viewModel::onReminderTimeChange,
            onDismiss = viewModel::onTimePickerDismiss
        )
    }

    PatternEmojiInputDialog(
        isVisible = uiState.showCustomEmojiDialog,
        onDismiss = { viewModel.onShowCustomEmojiDialogChange(false) },
        onEmojiSubmitted = viewModel::onEmojiSelected
    )
}

@Composable
private fun MainStep(
    uiState: HabitFormUiState,
    onNameChange: (String) -> Unit,
    onStepChange: (HabitFormStep) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.cardGap, vertical = Spacing.small)
            .navigationBarsPadding()
            .pointerInput(Unit) {
                detectTapGestures { focusManager.clearFocus() }
            },
        verticalArrangement = Arrangement.spacedBy(Spacing.extraLarge)
    ) {
        CardGroup(title = stringResource(R.string.add_section_basics)) {
            HabitNameCard(name = uiState.habitName, onNameChange = onNameChange)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.groupGap)) {
                EmojiSelector(
                    selectedEmoji = uiState.emoji,
                    onOpen = { onStepChange(HabitFormStep.Emoji) },
                    modifier = Modifier.weight(1f)
                )
                ColorSelector(
                    selectedColor = uiState.selectedColor,
                    onOpen = { onStepChange(HabitFormStep.Color) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        CardGroup(title = stringResource(R.string.add_section_structure)) {
            HabitTypeSelectorCard(
                selectedType = uiState.habitType,
                onOpen = { onStepChange(HabitFormStep.Category) }
            )
            HabitReminderCard(
                isEnabled = uiState.reminderEnabled,
                reminderTime = uiState.reminderTime,
                onEnabledChange = onReminderEnabledChange,
                onOpenTimePicker = onReminderTimeClick
            )
        }

        CardGroup(title = stringResource(R.string.add_section_mindset)) {
            MotivationCard(onOpen = { onStepChange(HabitFormStep.Motivation) })
        }
    }
}

@Composable
private fun MotivationStep(motivation: String, onMotivationChange: (String) -> Unit) {
    BasicTextField(
        value = motivation,
        onValueChange = onMotivationChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.content, vertical = Spacing.small),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            if (motivation.isEmpty()) {
                Text(
                    text = stringResource(R.string.add_motivation_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.supportingText
                )
            }
            innerTextField()
        }
    )
}

private fun Context.canNotify(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()

private fun Context.openAppSettings() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri()))
}
