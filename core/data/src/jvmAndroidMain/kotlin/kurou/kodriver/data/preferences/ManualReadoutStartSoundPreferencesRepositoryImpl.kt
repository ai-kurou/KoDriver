package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.manualreadout.repository.ManualReadoutStartSoundEnabledPreferencesRepository

internal class ManualReadoutStartSoundPreferencesRepositoryImpl(
    private val dataStore: DataStore<ManualReadoutStartSoundPreferences>,
) : ManualReadoutStartSoundEnabledPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { ManualReadoutStartSoundPreferences() }
    }

    override fun observeManualReadoutStartSoundEnabled(): Flow<Boolean> = dataStore.observeProperty { it.enabled }

    override suspend fun saveManualReadoutStartSoundEnabled(enabled: Boolean) {
        dataStore.saveProperty(enabled) { prefs, value -> prefs.copy(enabled = value) }
    }
}
