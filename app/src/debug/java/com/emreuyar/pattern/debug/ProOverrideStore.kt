package com.emreuyar.pattern.debug

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProOverrideDataStore

private val OverrideKey = stringPreferencesKey("override")

/** Keeps the [ProOverride] across launches. */
@Singleton
class ProOverrideStore @Inject constructor(
    @param:ProOverrideDataStore private val dataStore: DataStore<Preferences>
) {
    val override: Flow<ProOverride> = dataStore.data
        .map { preferences -> ProOverride.entries.find { it.name == preferences[OverrideKey] } ?: ProOverride.DEFAULT }
        .distinctUntilChanged()

    suspend fun set(override: ProOverride) {
        dataStore.edit { it[OverrideKey] = override.name }
    }
}
