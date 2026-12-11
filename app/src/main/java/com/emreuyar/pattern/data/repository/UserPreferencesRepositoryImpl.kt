package com.emreuyar.pattern.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.emreuyar.pattern.domain.model.ThemeConfig
import com.emreuyar.pattern.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

private val IsFirstRunKey = booleanPreferencesKey("is_first_run")
private val ThemeConfigKey = stringPreferencesKey("theme_config")

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
) : UserPreferencesRepository {

    private val preferences: Flow<Preferences> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }

    /** Applies a newly selected theme right away instead of after it has been written to disk. */
    private val selectedTheme = MutableStateFlow<ThemeConfig?>(null)

    override val isFirstRun: Flow<Boolean> = preferences.map { it[IsFirstRunKey] ?: true }

    override val themeConfig: Flow<ThemeConfig> = combine(preferences, selectedTheme) { preferences, selected ->
        selected
            ?: ThemeConfig.entries.find { it.name == preferences[ThemeConfigKey] }
            ?: ThemeConfig.FOLLOW_SYSTEM
    }

    override suspend fun setThemeConfig(themeConfig: ThemeConfig) {
        selectedTheme.value = themeConfig
        context.dataStore.edit { it[ThemeConfigKey] = themeConfig.name }
    }

    override suspend fun setFirstRunCompleted() {
        context.dataStore.edit { it[IsFirstRunKey] = false }
    }
}
