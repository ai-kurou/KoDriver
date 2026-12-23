package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsFlagPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsFlagPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_flag_preferences.pb",
        serializer = IracingWindowsFlagPreferencesSerializer,
    )
