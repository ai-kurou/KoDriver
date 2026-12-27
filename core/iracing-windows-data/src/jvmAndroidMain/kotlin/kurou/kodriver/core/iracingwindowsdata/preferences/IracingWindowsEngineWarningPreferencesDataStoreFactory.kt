package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsEngineWarningPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsEngineWarningPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_engine_warning_preferences.pb",
        serializer = IracingWindowsEngineWarningPreferencesSerializer,
    )
