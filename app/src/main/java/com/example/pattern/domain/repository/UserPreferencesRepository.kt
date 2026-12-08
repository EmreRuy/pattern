package com.example.pattern.domain.repository

import com.example.pattern.domain.model.ThemeConfig
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val isFirstRun: Flow<Boolean>
    val themeConfig: Flow<ThemeConfig>

    suspend fun setThemeConfig(themeConfig: ThemeConfig)
    suspend fun setFirstRunCompleted()
}
