package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

internal fun createAcrWindowsTyrePressurePreferencesDataStore(
    directory: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<AcrWindowsTyrePressurePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_tyre_pressure_preferences.pb",
        serializer = AcrWindowsTyrePressurePreferencesSerializer,
        scope = scope,
    )
