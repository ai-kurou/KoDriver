package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsVehicleApproachPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsVehicleApproachPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_vehicle_approach_preferences.pb",
        serializer = IracingWindowsVehicleApproachPreferencesSerializer,
    )
