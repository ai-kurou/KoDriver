package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository

internal class SharedMemoryPollingIntervalPreferencesRepositoryImpl(
    private val dataStore: DataStore<SharedMemoryPollingIntervalPreferences>,
) : SharedMemoryPollingIntervalPreferencesRepository {
    override fun intervalMs(): Flow<Long> = dataStore.observeProperty { it.intervalMs }

    override suspend fun saveIntervalMs(intervalMs: Long) {
        dataStore.saveProperty(intervalMs) { prefs, value -> prefs.copy(intervalMs = value) }
    }
}
