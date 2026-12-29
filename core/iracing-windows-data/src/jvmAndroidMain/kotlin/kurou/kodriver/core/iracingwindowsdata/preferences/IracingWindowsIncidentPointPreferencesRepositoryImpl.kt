package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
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

    override fun observeTarget(): Flow<IracingWindowsIncidentPointTarget> =
        dataStore.observeProperty { prefs ->
            IracingWindowsIncidentPointTarget.entries.firstOrNull { it.name == prefs.target }
                ?: IRACING_WINDOWS_INCIDENT_POINT_TARGET_DEFAULT
        }

    override suspend fun saveTarget(target: IracingWindowsIncidentPointTarget) {
        dataStore.saveProperty(target.name) { prefs, value -> prefs.copy(target = value) }
    }
}
