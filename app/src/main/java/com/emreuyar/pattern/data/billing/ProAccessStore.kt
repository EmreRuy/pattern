package com.emreuyar.pattern.data.billing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.emreuyar.pattern.domain.model.ProAccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProDataStore

private val AccessKey = stringPreferencesKey("access")
private val VerifiedAtKey = longPreferencesKey("verified_at")

/** The access the store last confirmed, and when; null if it never did. */
data class VerifiedAccess(val access: ProAccess, val verifiedAt: Instant?)

/**
 * The access the store last confirmed. Kept on the device so that Pro is unlocked from the first
 * frame and offline, instead of only once the store has answered.
 */
@Singleton
class ProAccessStore @Inject constructor(
    @param:ProDataStore private val dataStore: DataStore<Preferences>
) {
    val verifiedAccess: Flow<VerifiedAccess> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { preferences -> VerifiedAccess(preferences.access, preferences[VerifiedAtKey]?.let(Instant::ofEpochMilli)) }
        .distinctUntilChanged()

    /** Replaces what is known with the full list of purchases, which the store confirmed at [verifiedAt]. */
    suspend fun save(access: ProAccess, verifiedAt: Instant) {
        dataStore.edit {
            it[AccessKey] = access.name
            it[VerifiedAtKey] = verifiedAt.toEpochMilli()
        }
    }

    /**
     * Adds a single purchase, which never takes away access that another purchase gives. A
     * purchase that gives no access, such as a pending one, confirms nothing.
     */
    suspend fun grant(access: ProAccess, verifiedAt: Instant) {
        if (!access.isPro) return
        dataStore.edit {
            it[AccessKey] = maxOf(it.access, access).name
            it[VerifiedAtKey] = verifiedAt.toEpochMilli()
        }
    }

    private val Preferences.access: ProAccess
        get() = ProAccess.entries.find { it.name == this[AccessKey] } ?: ProAccess.FREE
}
