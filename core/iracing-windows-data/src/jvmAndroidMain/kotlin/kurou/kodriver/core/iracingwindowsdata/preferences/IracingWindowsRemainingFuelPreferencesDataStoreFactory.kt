package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsRemainingFuelPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsRemainingFuelPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_remaining_fuel_preferences.pb",
        serializer = IracingWindowsRemainingFuelPreferencesSerializer,
    )
