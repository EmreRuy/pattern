package com.example.pattern.ui.screens.settings

import androidx.annotation.StringRes
import com.example.pattern.R
import com.example.pattern.domain.model.ThemeConfig

@get:StringRes
internal val ThemeConfig.labelRes: Int
    get() = when (this) {
        ThemeConfig.FOLLOW_SYSTEM -> R.string.settings_theme_system
        ThemeConfig.LIGHT -> R.string.settings_theme_light
        ThemeConfig.DARK -> R.string.settings_theme_dark
    }
