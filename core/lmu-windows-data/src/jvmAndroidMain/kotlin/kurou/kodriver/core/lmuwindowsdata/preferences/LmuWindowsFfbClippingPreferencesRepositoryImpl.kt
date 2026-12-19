package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingPreferencesRepository

internal class LmuWindowsFfbClippingPreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsFfbClippingPreferences>,
) : LmuWindowsFfbClippingPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsFfbClippingPreferences() }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
    }
}
