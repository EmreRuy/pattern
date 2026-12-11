package com.emreuyar.pattern.ui.screens.profileScreen.mapper

import com.emreuyar.pattern.domain.model.Focus
import com.emreuyar.pattern.ui.screens.profileScreen.components.dashboard.FocusUiState

object FocusStateMapper {

    fun mapToUiState(focus: Focus) = FocusUiState(
        name = focus.habit.name,
        iconCode = focus.habit.iconCode,
        colorHex = focus.habit.colorHex,
        rate = focus.habit.rate,
        weakDay = focus.weakDay,
        bestTime = focus.bestTime
    )
}
