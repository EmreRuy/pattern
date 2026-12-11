package com.emreuyar.pattern.ui.screens.profileScreen

import androidx.compose.runtime.Immutable

/** The longest streak a habit ever had, [recordDays] long. */
@Immutable
data class StreakRecordUi(
    val name: String,
    val iconCode: String,
    val colorHex: String,
    val recordDays: Int
)
