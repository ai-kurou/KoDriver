package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

internal class IracingWindowsFlagPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsFlagPreferences>,
) : IracingWindowsFlagPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsFlagPreferences() }
    }

    override fun observeFlagEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>> =
        dataStore.observeProperty { prefs ->
            prefs.enabledStates
                .mapNotNull { (key, enabled) -> ReadoutItemKey.fromValue(key)?.let { it to enabled } }
                .toMap()
        }

    override suspend fun saveFlagEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        dataStore.saveProperty(enabled) { prefs, value ->
            prefs.copy(enabledStates = prefs.enabledStates + (key.value to value))
        }
    }
}
