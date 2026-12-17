package kurou.kodriver.core.acewindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingPreferencesRepository

internal class AceWindowsFfbClippingPreferencesRepositoryImpl(
    private val dataStore: DataStore<AceWindowsFfbClippingPreferences>,
) : AceWindowsFfbClippingPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { AceWindowsFfbClippingPreferences() }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
