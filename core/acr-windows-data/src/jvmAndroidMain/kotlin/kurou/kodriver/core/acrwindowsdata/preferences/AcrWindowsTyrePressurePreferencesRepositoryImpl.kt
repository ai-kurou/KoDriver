package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey

internal class AcrWindowsTyrePressurePreferencesRepositoryImpl(
    private val dataStore: DataStore<AcrWindowsTyrePressurePreferences>,
) : AcrWindowsTyrePressurePreferencesRepository,
    AcrWindowsTyrePressureReadoutTextPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { AcrWindowsTyrePressurePreferences() }
    }

    override fun observeLowThresholdKpa(): Flow<PressureKpa> =
        dataStore.observeProperty { it.lowThresholdKpa }.map { PressureKpa(it) }

    override suspend fun saveLowThresholdKpa(pressure: PressureKpa) {
        dataStore.saveProperty(pressure.value) { prefs, value -> prefs.copy(lowThresholdKpa = value) }
    }

    override fun observeHighThresholdKpa(): Flow<PressureKpa> =
        dataStore.observeProperty { it.highThresholdKpa }.map { PressureKpa(it) }

    override suspend fun saveHighThresholdKpa(pressure: PressureKpa) {
        dataStore.saveProperty(pressure.value) { prefs, value -> prefs.copy(highThresholdKpa = value) }
    }

    override fun observeEnabledStates(): Flow<Map<ReadoutItemKey, Boolean>> =
        dataStore.observeProperty { prefs ->
            prefs.enabledStates
                .mapNotNull { (key, enabled) -> ReadoutItemKey.fromValue(key)?.let { it to enabled } }
                .toMap()
        }

    override suspend fun saveEnabledState(
        key: ReadoutItemKey,
        enabled: Boolean,
    ) {
        dataStore.saveProperty(enabled) { prefs, value ->
            prefs.copy(
                enabledStates =
                    prefs.enabledStates + (key.value to value),
            )
        }
    }

    override fun observeLowReadoutText(): Flow<String> = dataStore.observeProperty { it.lowReadoutText }

    override suspend fun saveLowReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(lowReadoutText = value) }
    }

    override fun observeHighReadoutText(): Flow<String> = dataStore.observeProperty { it.highReadoutText }

    override suspend fun saveHighReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(highReadoutText = value) }
    }
}
