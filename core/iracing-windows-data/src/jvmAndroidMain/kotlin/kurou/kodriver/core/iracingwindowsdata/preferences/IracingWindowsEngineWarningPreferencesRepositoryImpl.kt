package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

internal class IracingWindowsEngineWarningPreferencesRepositoryImpl(
    private val dataStore: DataStore<IracingWindowsEngineWarningPreferences>,
) : IracingWindowsEngineWarningPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { IracingWindowsEngineWarningPreferences() }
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
            prefs.copy(enabledStates = prefs.enabledStates + (key.value to value))
        }
    }

    override fun observeReadoutText(type: IracingWindowsEngineWarningType): Flow<String> =
        dataStore.observeProperty { prefs ->
            when (type) {
                IracingWindowsEngineWarningType.WATER_TEMPERATURE -> prefs.waterTemperatureText
                IracingWindowsEngineWarningType.FUEL_PRESSURE -> prefs.fuelPressureText
                IracingWindowsEngineWarningType.OIL_PRESSURE -> prefs.oilPressureText
                IracingWindowsEngineWarningType.OIL_TEMPERATURE -> prefs.oilTemperatureText
            }
        }

    override suspend fun saveReadoutText(
        type: IracingWindowsEngineWarningType,
        text: String,
    ) {
        dataStore.saveProperty(text) { prefs, value ->
            when (type) {
                IracingWindowsEngineWarningType.WATER_TEMPERATURE -> prefs.copy(waterTemperatureText = value)
                IracingWindowsEngineWarningType.FUEL_PRESSURE -> prefs.copy(fuelPressureText = value)
                IracingWindowsEngineWarningType.OIL_PRESSURE -> prefs.copy(oilPressureText = value)
                IracingWindowsEngineWarningType.OIL_TEMPERATURE -> prefs.copy(oilTemperatureText = value)
            }
        }
    }
}
