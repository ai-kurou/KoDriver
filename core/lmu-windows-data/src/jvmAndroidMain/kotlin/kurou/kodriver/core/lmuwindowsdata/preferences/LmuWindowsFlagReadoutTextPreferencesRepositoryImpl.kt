package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagReadoutTextPreferencesRepository

internal class LmuWindowsFlagReadoutTextPreferencesRepositoryImpl(
    private val dataStore: DataStore<FlagReadoutTextPreferences>,
) : LmuWindowsFlagReadoutTextPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { FlagReadoutTextPreferences() }
    }

    override fun observeSectorYellowFlagText(): Flow<String> = dataStore.observeProperty { it.sectorYellowFlagText }

    override suspend fun saveSectorYellowFlagText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(sectorYellowFlagText = value) }
    }

    override fun observeBlueFlagText(): Flow<String> = dataStore.observeProperty { it.blueFlagText }

    override suspend fun saveBlueFlagText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(blueFlagText = value) }
    }

    override fun observeFullCourseYellowFlagText(): Flow<String> =
        dataStore.observeProperty { it.fullCourseYellowFlagText }

    override suspend fun saveFullCourseYellowFlagText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(fullCourseYellowFlagText = value) }
    }

    override fun observeRedFlagText(): Flow<String> = dataStore.observeProperty { it.redFlagText }

    override suspend fun saveRedFlagText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(redFlagText = value) }
    }

    override fun observeCheckeredFlagText(): Flow<String> = dataStore.observeProperty { it.checkeredFlagText }

    override suspend fun saveCheckeredFlagText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(checkeredFlagText = value) }
    }
}
