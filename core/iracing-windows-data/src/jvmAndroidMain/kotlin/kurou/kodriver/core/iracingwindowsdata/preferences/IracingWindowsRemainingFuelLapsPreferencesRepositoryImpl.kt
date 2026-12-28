package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository

internal class IracingWindowsRemainingFuelLapsPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsRemainingFuelLapsPreferences>,
) : IracingWindowsRemainingFuelLapsPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsRemainingFuelLapsPreferences() }
    }

    override fun observeThresholdLaps(): Flow<Int> = dataStore.observeProperty { it.thresholdLaps }

    override suspend fun saveThresholdLaps(laps: Int) {
        dataStore.saveProperty(laps) { prefs, value -> prefs.copy(thresholdLaps = value) }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }

    override fun observeEmptyReadoutText(): Flow<String> = dataStore.observeProperty { it.emptyReadoutText }

    override suspend fun saveEmptyReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(emptyReadoutText = value) }
    }
}
