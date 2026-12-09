package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

internal fun createAcrWindowsBrakeTemperaturePreferencesDataStore(
    directory: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<AcrWindowsBrakeTemperaturePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_brake_temperature_preferences.pb",
        serializer = AcrWindowsBrakeTemperaturePreferencesSerializer,
        scope = scope,
    )
