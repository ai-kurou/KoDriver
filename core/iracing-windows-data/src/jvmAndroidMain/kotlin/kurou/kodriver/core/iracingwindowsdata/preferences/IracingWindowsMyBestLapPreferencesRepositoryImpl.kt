package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository

internal class IracingWindowsMyBestLapPreferencesRepositoryImpl(
    private val dataStore: DataStore<MyBestLapPreferences>,
) : IracingWindowsMyBestLapPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { MyBestLapPreferences() }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
