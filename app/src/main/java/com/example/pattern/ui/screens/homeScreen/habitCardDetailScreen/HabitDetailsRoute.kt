package com.example.pattern.ui.screens.homeScreen.habitCardDetailScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pattern.R

@Composable
fun HabitDetailsRoute(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: HabitDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        // Loads while the page opens, where a progress indicator would only flash.
        HabitDetailsUiState.Loading -> MessagePage(message = null)
        HabitDetailsUiState.Error -> MessagePage(stringResource(R.string.detail_load_error))
        is HabitDetailsUiState.Success -> HabitCardDetailsScreen(
            habit = state.habit,
            onBack = onBack,
            onDelete = {
                viewModel.onDelete()
                onBack()
            },
            onEdit = onEdit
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
