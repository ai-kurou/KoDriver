package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository

internal class AcrWindowsRemainingDistancePreferencesRepositoryImpl(
    private val dataStore: DataStore<AcrWindowsRemainingDistancePreferences>,
) : AcrWindowsRemainingDistancePreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { AcrWindowsRemainingDistancePreferences() }
    }

    override fun observeThresholdMeters(): Flow<Int> = dataStore.observeProperty { it.thresholdMeters }

    override suspend fun saveThresholdMeters(meters: Int) {
        dataStore.saveProperty(meters) { prefs, value -> prefs.copy(thresholdMeters = value) }
    }

    override fun observeProgressDivisions(): Flow<Int> = dataStore.observeProperty { it.progressDivisions }

    override suspend fun saveProgressDivisions(divisions: Int) {
        dataStore.saveProperty(divisions) { prefs, value -> prefs.copy(progressDivisions = value) }
    }

    override fun observeDistanceReadoutText(): Flow<String> = dataStore.observeProperty { it.distanceReadoutText }

    override suspend fun saveDistanceReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(distanceReadoutText = value) }
    }

    override fun observeProgressReadoutText(): Flow<String> = dataStore.observeProperty { it.progressReadoutText }

    override suspend fun saveProgressReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(progressReadoutText = value) }
    }
}
