package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope

internal fun createAcrWindowsBrakeTemperaturePreferencesDataStore(
    directory: String,
    scope: CoroutineScope,
): DataStore<AcrWindowsBrakeTemperaturePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_brake_temperature_preferences.pb",
        serializer = AcrWindowsBrakeTemperaturePreferencesSerializer,
        scope = scope,
    )
