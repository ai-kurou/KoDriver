package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.datastore.observeProperty
import kurou.kodriver.core.datastore.saveProperty
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_CLASS_BRAKE_WEAR_SELECTED_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_CLASS_UNKNOWN_KEY
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsAllVehicleClasses
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassBrakeWearPreferencesRepository

internal class LmuWindowsVehicleClassBrakeWearPreferencesRepositoryImpl(
    private val dataStore: DataStore<LmuWindowsVehicleClassBrakeWearPreferences>,
) : LmuWindowsVehicleClassBrakeWearPreferencesRepository {
    override suspend fun resetToDefault() {
        dataStore.updateData { LmuWindowsVehicleClassBrakeWearPreferences() }
    }

    override fun observeLowThresholdPercent(): Flow<Map<LmuWindowsVehicleClassData, Int>> =
        dataStore.observeProperty { prefs ->
            lmuWindowsAllVehicleClasses.associateWith { vehicleClass ->
                prefs.lowThresholdPercentByVehicleClass[keyOf(vehicleClass)]
                    ?: lmuWindowsVehicleClassBrakeWearLowThresholdPercentDefault(vehicleClass)
            }
        }

    override suspend fun saveLowThresholdPercent(
        vehicleClass: LmuWindowsVehicleClassData,
        percent: Int,
    ) {
        dataStore.saveProperty(percent) { prefs, value ->
            val updated = prefs.lowThresholdPercentByVehicleClass + (keyOf(vehicleClass) to value)
            prefs.copy(lowThresholdPercentByVehicleClass = updated)
        }
    }

    override fun observeSelectedVehicleClass(): Flow<LmuWindowsVehicleClassData> =
        dataStore.observeProperty { prefs ->
            prefs.selectedVehicleClassKey
                .takeIf { it.isNotEmpty() }
                ?.let { LmuWindowsVehicleClassData.fromRawValue(it) }
                ?: LMU_WINDOWS_VEHICLE_CLASS_BRAKE_WEAR_SELECTED_DEFAULT
        }

    override suspend fun saveSelectedVehicleClass(vehicleClass: LmuWindowsVehicleClassData) {
        dataStore.saveProperty(keyOf(vehicleClass)) { prefs, value -> prefs.copy(selectedVehicleClassKey = value) }
    }

    override fun observeReadoutText(): Flow<String> = dataStore.observeProperty { it.readoutText }

    override suspend fun saveReadoutText(text: String) {
        dataStore.saveProperty(text) { prefs, value -> prefs.copy(readoutText = value) }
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
