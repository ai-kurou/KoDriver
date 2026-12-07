package kurou.kodriver.core.acewindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createAceWindowsFfbClippingPreferencesDataStore(
    directory: String,
): DataStore<AceWindowsFfbClippingPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "ace_windows_auto_ffb_clipping_preferences.pb",
        serializer = AceWindowsFfbClippingPreferencesSerializer,
    )
