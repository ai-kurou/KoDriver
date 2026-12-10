package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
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
}
