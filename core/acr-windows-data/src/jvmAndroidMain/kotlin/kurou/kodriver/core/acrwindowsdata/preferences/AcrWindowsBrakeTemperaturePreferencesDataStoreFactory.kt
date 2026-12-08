package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createAcrWindowsBrakeTemperaturePreferencesDataStore(
    directory: String,
): DataStore<AcrWindowsBrakeTemperaturePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_brake_temperature_preferences.pb",
        serializer = AcrWindowsBrakeTemperaturePreferencesSerializer,
    )
