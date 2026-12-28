package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsRemainingFuelLapsPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsRemainingFuelLapsPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_remaining_fuel_laps_preferences.pb",
        serializer = IracingWindowsRemainingFuelLapsPreferencesSerializer,
    )
