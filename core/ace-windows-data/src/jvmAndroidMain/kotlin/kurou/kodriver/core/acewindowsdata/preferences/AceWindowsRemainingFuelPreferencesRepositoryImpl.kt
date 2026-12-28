package kurou.kodriver.core.acewindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelPreferencesRepository

internal class AceWindowsRemainingFuelPreferencesRepositoryImpl(
    private val dataStore: DataStore<AceWindowsRemainingFuelPreferences>,
) : AceWindowsRemainingFuelPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { AceWindowsRemainingFuelPreferences() }
    }

    override fun observeThresholdPercent(): Flow<Int> = dataStore.observeProperty { it.thresholdPercent }

    override suspend fun saveThresholdPercent(percent: Int) {
        dataStore.saveProperty(percent) { prefs, value -> prefs.copy(thresholdPercent = value) }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
