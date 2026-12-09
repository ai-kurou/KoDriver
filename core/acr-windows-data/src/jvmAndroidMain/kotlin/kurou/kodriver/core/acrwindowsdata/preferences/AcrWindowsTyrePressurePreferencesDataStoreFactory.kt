package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createAcrWindowsTyrePressurePreferencesDataStore(
    directory: String,
): DataStore<AcrWindowsTyrePressurePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_tyre_pressure_preferences.pb",
        serializer = AcrWindowsTyrePressurePreferencesSerializer,
    )
