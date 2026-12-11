package com.emreuyar.pattern.ui.screens.profileScreen.rhythm

import androidx.compose.runtime.Immutable
import com.emreuyar.pattern.domain.model.Rhythm

/** When habits get done, by time of day and by day of the week. */
@Immutable
data class RhythmDetailUiState(
    val rhythm: Rhythm = Rhythm(),
    val isLoading: Boolean = true
)
