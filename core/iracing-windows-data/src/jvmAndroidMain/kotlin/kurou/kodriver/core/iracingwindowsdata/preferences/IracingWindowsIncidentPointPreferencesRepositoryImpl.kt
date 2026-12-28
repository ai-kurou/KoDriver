package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository

internal class IracingWindowsIncidentPointPreferencesRepositoryImpl(
    private val dataStore: DataStore<IncidentPointPreferences>,
) : IracingWindowsIncidentPointPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IncidentPointPreferences() }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
