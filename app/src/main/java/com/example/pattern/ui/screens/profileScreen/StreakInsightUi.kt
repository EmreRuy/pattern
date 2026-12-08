package com.example.pattern.ui.screens.profileScreen

import androidx.annotation.StringRes
import com.example.pattern.R

/** Feedback on the longest streak. Each [message] may refer to the habit's name. */
enum class StreakInsightUi(
    @param:StringRes val title: Int,
    @param:StringRes val message: Int,
    @param:StringRes val action: Int,
    val emoji: String
) {
    AUTOMATICITY(
        title = R.string.insights_automaticity_title,
        message = R.string.insights_automaticity_message,
        action = R.string.insights_automaticity_action,
        emoji = "🧬"
    ),
    FORMATION(
        title = R.string.insights_formation_title,
        message = R.string.insights_formation_message,
        action = R.string.insights_formation_action,
        emoji = "🏗️"
    ),
    MOMENTUM(
        title = R.string.insights_momentum_title,
        message = R.string.insights_momentum_message,
        action = R.string.insights_momentum_action,
        emoji = "🔥"
    ),
    SPARK(
        title = R.string.insights_spark_title,
        message = R.string.insights_spark_message,
        action = R.string.insights_spark_action,
        emoji = "🌱"
    )
}
