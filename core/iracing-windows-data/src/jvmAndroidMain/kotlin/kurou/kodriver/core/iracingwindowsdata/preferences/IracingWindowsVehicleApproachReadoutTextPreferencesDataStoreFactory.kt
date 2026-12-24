package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsVehicleApproachReadoutTextPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsVehicleApproachReadoutTextPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_vehicle_approach_readout_text_preferences.pb",
        serializer = IracingWindowsVehicleApproachReadoutTextPreferencesSerializer,
    )
