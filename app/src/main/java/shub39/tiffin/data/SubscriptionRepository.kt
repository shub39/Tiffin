package shub39.tiffin.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

interface SubscriptionRepository {
    val launchCount: Flow<Int>
    val trialStartedAt: Flow<Long?>
    suspend fun incrementLaunchCount(): Int
    suspend fun startTrial(atMillis: Long)
}

private val Context.tiffinDataStore: DataStore<Preferences> by preferencesDataStore(name = "tiffin_prefs")

class DataStoreSubscriptionRepository(
    private val context: Context,
) : SubscriptionRepository {

    private object Keys {
        val LAUNCH_COUNT = intPreferencesKey("launch_count")
        val TRIAL_STARTED_AT = longPreferencesKey("trial_started_at")
    }

    private val preferences: Flow<Preferences> = context.tiffinDataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val launchCount: Flow<Int> = preferences.map { it[Keys.LAUNCH_COUNT] ?: 0 }

    override val trialStartedAt: Flow<Long?> = preferences.map { it[Keys.TRIAL_STARTED_AT] }

    override suspend fun incrementLaunchCount(): Int {
        var updated = 0
        context.tiffinDataStore.edit { prefs ->
            updated = (prefs[Keys.LAUNCH_COUNT] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNT] = updated
        }
        return updated
    }

    override suspend fun startTrial(atMillis: Long) {
        context.tiffinDataStore.edit { prefs ->
            prefs[Keys.TRIAL_STARTED_AT] = atMillis
        }
    }
}
