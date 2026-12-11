package com.emreuyar.pattern.ui.screens.settings

import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emreuyar.pattern.R
import com.emreuyar.pattern.domain.repository.BackupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "BackupViewModel"

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = BackupUiState.Loading
            backupRepository.exportTo(uri.toString())
                .onSuccess { _uiState.value = BackupUiState.Finished(R.string.settings_export_success) }
                .onFailure {
                    Log.e(TAG, "Failed to export backup", it)
                    _uiState.value = BackupUiState.Finished(R.string.settings_export_error)
                }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = BackupUiState.Loading
            backupRepository.importFrom(uri.toString())
                .onSuccess { _uiState.value = BackupUiState.Finished(R.string.settings_import_success) }
                .onFailure {
                    Log.e(TAG, "Failed to import backup", it)
                    _uiState.value = BackupUiState.Finished(R.string.settings_import_error)
                }
        }
    }

    fun resetState() {
        _uiState.value = BackupUiState.Idle
    }
}

sealed interface BackupUiState {
    data object Idle : BackupUiState
    data object Loading : BackupUiState
    data class Finished(@param:StringRes val message: Int) : BackupUiState
}
