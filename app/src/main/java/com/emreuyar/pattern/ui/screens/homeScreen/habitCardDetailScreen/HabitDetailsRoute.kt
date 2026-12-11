package com.emreuyar.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emreuyar.pattern.R

@Composable
fun HabitDetailsRoute(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: HabitDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnBack by rememberUpdatedState(onBack)

    val success = uiState as? HabitDetailsUiState.Success
    LaunchedEffect(success?.isDeleted) {
        if (success?.isDeleted == true) currentOnBack()
    }

    val message = success?.message?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    when (val state = uiState) {
        // Loads while the page opens, where a progress indicator would only flash.
        HabitDetailsUiState.Loading -> MessagePage(message = null)
        HabitDetailsUiState.Error -> MessagePage(stringResource(R.string.detail_load_error))
        is HabitDetailsUiState.Success -> HabitCardDetailsScreen(
            habit = state.habit,
            onBack = onBack,
            onDelete = viewModel::onDelete,
            onEdit = onEdit,
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
private fun MessagePage(message: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        if (message != null) Text(message)
    }
}
