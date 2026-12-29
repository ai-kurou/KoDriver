package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsFfbClippingPreferencesDataStore(directory: String): DataStore<FfbClippingPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_ffb_clipping_preferences.pb",
        serializer = FfbClippingPreferencesSerializer,
    )
