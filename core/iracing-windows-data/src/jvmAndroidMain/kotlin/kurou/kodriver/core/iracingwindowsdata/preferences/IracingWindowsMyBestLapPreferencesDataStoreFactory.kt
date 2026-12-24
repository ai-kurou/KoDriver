package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsMyBestLapPreferencesDataStore(directory: String): DataStore<MyBestLapPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_my_best_lap_preferences.pb",
        serializer = MyBestLapPreferencesSerializer,
    )
