package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsFlagReadoutTextPreferencesDataStore(
    directory: String,
): DataStore<IracingWindowsFlagReadoutTextPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_flag_readout_text_preferences.pb",
        serializer = IracingWindowsFlagReadoutTextPreferencesSerializer,
    )
