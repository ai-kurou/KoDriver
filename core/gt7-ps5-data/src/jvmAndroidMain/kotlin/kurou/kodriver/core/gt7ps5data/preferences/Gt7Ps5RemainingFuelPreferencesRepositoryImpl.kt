package kurou.kodriver.core.gt7ps5data.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.gt7ps5.repository.Gt7Ps5RemainingFuelPreferencesRepository

internal class Gt7Ps5RemainingFuelPreferencesRepositoryImpl(
    private val dataStore: DataStore<Gt7Ps5RemainingFuelPreferences>,
) : Gt7Ps5RemainingFuelPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { Gt7Ps5RemainingFuelPreferences() }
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
