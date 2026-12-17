package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.repository.AutoSwitchSimulatorEnabledPreferencesRepository

internal class AutoSwitchSimulatorEnabledPreferencesRepositoryImpl(
    private val dataStore: DataStore<AutoSwitchSimulatorEnabledPreferences>,
) : AutoSwitchSimulatorEnabledPreferencesRepository {
    override fun observeAutoSwitchSimulatorEnabled(): Flow<Boolean> = dataStore.observeProperty { it.enabled }

    override suspend fun saveAutoSwitchSimulatorEnabled(enabled: Boolean) {
        dataStore.saveProperty(enabled) { prefs, value -> prefs.copy(enabled = value) }
    }
}
