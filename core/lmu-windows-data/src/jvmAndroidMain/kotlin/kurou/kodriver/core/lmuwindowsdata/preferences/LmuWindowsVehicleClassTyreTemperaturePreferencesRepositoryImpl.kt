package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_SELECTED_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsAllVehicleClasses
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassTyreTemperaturePreferencesRepository
import kurou.kodriver.domain.model.Celsius

internal class LmuWindowsVehicleClassTyreTemperaturePreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsVehicleClassTyreTemperaturePreferences>,
) : LmuWindowsVehicleClassTyreTemperaturePreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsVehicleClassTyreTemperaturePreferences() }
    }

    override fun observeHighThresholdCelsius(): Flow<Map<LmuWindowsVehicleClassData, Celsius>> =
        dataStore.observeProperty { prefs ->
            lmuWindowsAllVehicleClasses.associateWith { vehicleClass ->
                prefs.highThresholdCelsiusByVehicleClass[keyOf(vehicleClass)]?.let { Celsius(it) }
                    ?: lmuWindowsVehicleClassTyreTemperatureHighThresholdCelsiusDefault(vehicleClass)
            }
        }

    override suspend fun saveHighThresholdCelsius(
        vehicleClass: LmuWindowsVehicleClassData,
        celsius: Celsius,
    ) {
        dataStore.saveProperty(celsius.value) { prefs, value ->
            val updated = prefs.highThresholdCelsiusByVehicleClass + (keyOf(vehicleClass) to value)
            prefs.copy(highThresholdCelsiusByVehicleClass = updated)
        }
    }

    override fun observeSelectedVehicleClass(): Flow<LmuWindowsVehicleClassData> =
        dataStore.observeProperty { prefs ->
            prefs.selectedVehicleClassKey
                .takeIf { it.isNotEmpty() }
                ?.let { LmuWindowsVehicleClassData.fromRawValue(it) }
                ?: LMU_WINDOWS_VEHICLE_CLASS_TYRE_TEMPERATURE_SELECTED_DEFAULT
        }

    override suspend fun saveSelectedVehicleClass(vehicleClass: LmuWindowsVehicleClassData) {
        dataStore.saveProperty(keyOf(vehicleClass)) { prefs, value -> prefs.copy(selectedVehicleClassKey = value) }
    }

    // Unknown は raw 値によらず1つの閾値を共有する（未知クラス全体の安全網としての性質上、
    // raw文字列ごとに個別の閾値を持たせる必要はないため）。
    private fun keyOf(vehicleClass: LmuWindowsVehicleClassData): String =
        if (vehicleClass is LmuWindowsVehicleClassData.Unknown) {
            LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY
        } else {
            vehicleClass.name
        }
}
