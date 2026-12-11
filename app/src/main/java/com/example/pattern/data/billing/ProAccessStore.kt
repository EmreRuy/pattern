package com.example.pattern.data.billing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.pattern.domain.model.ProAccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProDataStore

private val AccessKey = stringPreferencesKey("access")

/**
 * The access the store last confirmed. Kept on the device so that Pro is unlocked from the first
 * frame and offline, instead of only once the store has answered.
 */
@Singleton
class ProAccessStore @Inject constructor(
    @param:ProDataStore private val dataStore: DataStore<Preferences>
) {
    val access: Flow<ProAccess> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { preferences -> preferences.access }
        .distinctUntilChanged()

    /** Replaces what is known, with the full list of purchases. */
    suspend fun save(access: ProAccess) {
        dataStore.edit { it[AccessKey] = access.name }
    }

    /** Adds a single purchase, which never takes away access that another purchase gives. */
    suspend fun grant(access: ProAccess) {
        dataStore.edit { it[AccessKey] = maxOf(it.access, access).name }
    }

    private val Preferences.access: ProAccess
        get() = ProAccess.entries.find { it.name == this[AccessKey] } ?: ProAccess.FREE
}
