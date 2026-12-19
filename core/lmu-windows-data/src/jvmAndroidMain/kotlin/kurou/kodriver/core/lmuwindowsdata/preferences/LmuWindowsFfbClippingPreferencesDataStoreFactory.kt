package kurou.kodriver.core.lmuwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createLmuWindowsFfbClippingPreferencesDataStore(
    directory: String,
): DataStore<LmuWindowsFfbClippingPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "lmu_windows_auto_ffb_clipping_preferences.pb",
        serializer = LmuWindowsFfbClippingPreferencesSerializer,
    )
