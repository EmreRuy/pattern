package com.emreuyar.pattern.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.model.ProAccess
import com.emreuyar.pattern.domain.model.Settings
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.ui.components.CardGroup
import com.emreuyar.pattern.ui.components.PatternTimePickerDialog
import com.emreuyar.pattern.ui.screens.settings.components.SettingsItem
import com.emreuyar.pattern.ui.screens.settings.components.SettingsScaffold
import com.emreuyar.pattern.ui.screens.settings.components.SettingsSwitchItem
import com.emreuyar.pattern.ui.theme.Spacing
import com.emreuyar.pattern.ui.utils.LegalLinks
import com.emreuyar.pattern.ui.utils.currentLanguage
import com.emreuyar.pattern.utils.PlayStoreUtils
import com.emreuyar.pattern.utils.ReviewUtils
import com.emreuyar.pattern.utils.ShareUtils
import com.emreuyar.pattern.utils.SupportUtils

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onLicensesClick: () -> Unit,
    onProClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    backupViewModel: BackupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backupUiState by backupViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val backupMessage = (backupUiState as? BackupUiState.Finished)?.let { stringResource(it.message) }
    LaunchedEffect(backupMessage) {
        if (backupMessage != null) {
            snackbarHostState.showSnackbar(backupMessage)
            backupViewModel.resetState()
        }
    }

    val restoreMessage = uiState.restore.message?.let { stringResource(it) }
    LaunchedEffect(restoreMessage) {
        if (restoreMessage != null) {
            snackbarHostState.showSnackbar(restoreMessage)
            viewModel.onRestoreMessageShown()
        }
    }

    SettingsScaffold(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) {
        // Waits for the stored settings, or the switch would visibly change after opening.
        if (!uiState.isLoading) {
            ProGroup(
                access = uiState.proAccess,
                isRestoring = uiState.restore.isRestoring,
                onProClick = onProClick,
                onRestoreClick = viewModel::restorePurchases
            )
            PreferencesGroup(uiState.themeConfig, onThemeClick, onLanguageClick)
            NotificationsGroup(uiState.settings, viewModel::updateQuietHours)
            BackupGroup(
                isLoading = backupUiState is BackupUiState.Loading,
                onExport = backupViewModel::exportBackup,
                onImport = backupViewModel::importBackup
            )
            AboutGroup(onLicensesClick)
            // Only in the debug build; nothing in release builds.
            DeveloperSettings()
        }
    }
}

@Composable
private fun ProGroup(
    access: ProAccess,
    isRestoring: Boolean,
    onProClick: () -> Unit,
    onRestoreClick: () -> Unit
) {
    val context = LocalContext.current

    CardGroup(title = stringResource(R.string.settings_section_pro)) {
        SettingsItem(
            icon = Icons.Outlined.WorkspacePremium,
            title = stringResource(R.string.settings_item_pro),
            subtitle = when (access) {
                ProAccess.FREE -> stringResource(R.string.settings_item_pro_free_desc)
                ProAccess.SUBSCRIPTION -> stringResource(R.string.settings_item_pro_subscription_desc)
                ProAccess.LIFETIME -> null
            },
            value = stringResource(
                when (access) {
                    ProAccess.FREE -> R.string.settings_pro_free
                    ProAccess.SUBSCRIPTION -> R.string.settings_pro_subscription
                    ProAccess.LIFETIME -> R.string.settings_pro_lifetime
                }
            ),
            onClick = when (access) {
                ProAccess.FREE -> onProClick
                ProAccess.SUBSCRIPTION -> { { PlayStoreUtils.openSubscriptions(context) } }
                ProAccess.LIFETIME -> null
            }
        )
        if (access != ProAccess.LIFETIME) {
            SettingsItem(
                icon = Icons.Outlined.Restore,
                title = stringResource(R.string.settings_item_restore),
                subtitle = stringResource(R.string.settings_item_restore_desc),
                enabled = !isRestoring,
                onClick = onRestoreClick
            )
        }
    }
}

@Composable
private fun PreferencesGroup(
    themeConfig: ThemeConfig,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit
) {
    CardGroup(title = stringResource(R.string.settings_section_preferences)) {
        SettingsItem(
            icon = Icons.Outlined.Palette,
            title = stringResource(R.string.settings_item_theme),
            value = stringResource(themeConfig.labelRes),
            onClick = onThemeClick
        )
        SettingsItem(
            icon = Icons.Outlined.Language,
            title = stringResource(R.string.settings_item_language),
            value = currentLanguage().nativeName,
            onClick = onLanguageClick
        )
    }
}

@Composable
private fun NotificationsGroup(
    settings: Settings,
    onQuietHoursChange: (enabled: Boolean, start: String, end: String) -> Unit
) {
    var showStartTimePicker by rememberSaveable { mutableStateOf(false) }
    var showEndTimePicker by rememberSaveable { mutableStateOf(false) }

    CardGroup(title = stringResource(R.string.settings_section_notifications)) {
        SettingsSwitchItem(
            icon = Icons.Outlined.Bedtime,
            title = stringResource(R.string.settings_item_quiet_hours),
            subtitle = stringResource(R.string.settings_item_quiet_hours_desc),
            checked = settings.quietHoursEnabled,
            onCheckedChange = { onQuietHoursChange(it, settings.startTime, settings.endTime) }
        )
        AnimatedVisibility(visible = settings.quietHoursEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.groupGap)) {
                SettingsItem(
                    title = stringResource(R.string.settings_item_starts_at),
                    value = settings.startTime,
                    onClick = { showStartTimePicker = true }
                )
                SettingsItem(
                    title = stringResource(R.string.settings_item_ends_at),
                    value = settings.endTime,
                    onClick = { showEndTimePicker = true }
                )
            }
        }
    }

    if (showStartTimePicker) {
        PatternTimePickerDialog(
            initialTime = settings.startTime,
            onTimeSelected = { start ->
                showStartTimePicker = false
                onQuietHoursChange(true, start, settings.endTime)
            },
            onDismiss = { showStartTimePicker = false }
        )
    }
    if (showEndTimePicker) {
        PatternTimePickerDialog(
            initialTime = settings.endTime,
            onTimeSelected = { end ->
                showEndTimePicker = false
                onQuietHoursChange(true, settings.startTime, end)
            },
            onDismiss = { showEndTimePicker = false }
        )
    }
}

@Composable
private fun BackupGroup(
    isLoading: Boolean,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit
) {
    var pendingImport by rememberSaveable { mutableStateOf<Uri?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExport) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> pendingImport = uri }

    CardGroup(title = stringResource(R.string.settings_section_backup)) {
        SettingsItem(
            icon = Icons.Outlined.FileDownload,
            title = stringResource(R.string.settings_item_export),
            subtitle = stringResource(R.string.settings_item_export_desc),
            enabled = !isLoading,
            onClick = { exportLauncher.launch("pattern_backup_${System.currentTimeMillis()}.json") }
        )
        SettingsItem(
            icon = Icons.Outlined.FileUpload,
            title = stringResource(R.string.settings_item_import),
            subtitle = stringResource(R.string.settings_item_import_desc),
            enabled = !isLoading,
            onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream")) }
        )
        if (isLoading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }

    pendingImport?.let { uri ->
        ImportConfirmationDialog(
            onConfirm = {
                pendingImport = null
                onImport(uri)
            },
            onDismiss = { pendingImport = null }
        )
    }
}

@Composable
private fun ImportConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_import_confirm_title)) },
        text = { Text(stringResource(R.string.settings_import_confirm_msg)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.settings_import_action),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun AboutGroup(onLicensesClick: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    CardGroup(title = stringResource(R.string.settings_section_about)) {
        SettingsItem(
            icon = Icons.Outlined.Share,
            title = stringResource(R.string.settings_item_share),
            onClick = { ShareUtils.shareApp(context) }
        )
        SettingsItem(
            icon = Icons.Outlined.StarOutline,
            title = stringResource(R.string.settings_rate_us),
            onClick = { ReviewUtils.launchInAppReview(context, scope) }
        )
        SettingsItem(
            icon = Icons.Outlined.MailOutline,
            title = stringResource(R.string.settings_item_contact_support),
            onClick = { SupportUtils.sendSupportEmail(context) }
        )
        LegalLinks.privacyPolicy?.let { url ->
            SettingsItem(
                icon = Icons.Outlined.PrivacyTip,
                title = stringResource(R.string.legal_privacy_policy),
                onClick = { uriHandler.openUri(url) }
            )
        }
        LegalLinks.terms?.let { url ->
            SettingsItem(
                icon = Icons.Outlined.Gavel,
                title = stringResource(R.string.legal_terms),
                onClick = { uriHandler.openUri(url) }
            )
        }
        SettingsItem(
            icon = Icons.Outlined.Description,
            title = stringResource(R.string.settings_item_licenses),
            onClick = onLicensesClick
        )
    }
}
