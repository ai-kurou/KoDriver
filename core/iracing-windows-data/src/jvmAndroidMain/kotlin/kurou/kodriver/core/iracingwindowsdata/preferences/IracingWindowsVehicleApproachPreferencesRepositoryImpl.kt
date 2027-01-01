package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

internal class IracingWindowsVehicleApproachPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsVehicleApproachPreferences>,
) : IracingWindowsVehicleApproachPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsVehicleApproachPreferences() }
    }

    override fun observeEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>> =
        dataStore.observeProperty { prefs ->
            prefs.enabledStates
                .mapNotNull { (key, enabled) -> ReadoutItemKey.fromValue(key)?.let { it to enabled } }
                .toMap()
        }

    override suspend fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        dataStore.saveProperty(enabled) { prefs, value ->
            prefs.copy(enabledStates = prefs.enabledStates + (key.value to value))
        }
    }

    override fun observeSustainedDurationSeconds(): Flow<Int> =
        dataStore.observeProperty { prefs -> prefs.sustainedDurationSeconds }

    override suspend fun saveSustainedDurationSeconds(seconds: Int) {
        dataStore.saveProperty(seconds) { prefs, value -> prefs.copy(sustainedDurationSeconds = value) }
    }

    override fun observeSkipFirstLap(): Flow<Boolean> = dataStore.observeProperty { prefs -> prefs.skipFirstLap }

    override suspend fun saveSkipFirstLap(skip: Boolean) {
        dataStore.saveProperty(skip) { prefs, value -> prefs.copy(skipFirstLap = value) }
    }
}
