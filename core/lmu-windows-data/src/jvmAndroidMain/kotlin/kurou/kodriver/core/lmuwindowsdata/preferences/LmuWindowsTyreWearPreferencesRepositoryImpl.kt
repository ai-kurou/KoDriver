package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearPreferencesRepository

internal class LmuWindowsTyreWearPreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsTyreWearPreferences>,
) : LmuWindowsTyreWearPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsTyreWearPreferences() }
    }

    override fun observeThresholdPercentage(): Flow<Int> = dataStore.observeProperty { it.thresholdPercentage }

    override suspend fun saveThresholdPercentage(percentage: Int) {
        dataStore.saveProperty(percentage) { prefs, value -> prefs.copy(thresholdPercentage = value) }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
