package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRemainingFuelPreferencesRepository

internal class LmuWindowsRemainingFuelPreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsRemainingFuelPreferences>,
) : LmuWindowsRemainingFuelPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsRemainingFuelPreferences() }
    }

    override fun observeThresholdPercent(): Flow<Int> = dataStore.observeProperty { it.thresholdPercent }

    override suspend fun saveThresholdPercent(percent: Int) {
        dataStore.saveProperty(percent) { prefs, item -> prefs.copy(thresholdPercent = item) }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, item -> prefs.copy(readoutText = item) }
    }
}
