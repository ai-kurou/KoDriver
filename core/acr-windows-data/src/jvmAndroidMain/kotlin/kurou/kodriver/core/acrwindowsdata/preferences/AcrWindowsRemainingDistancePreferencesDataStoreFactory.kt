package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope

internal fun createAcrWindowsRemainingDistancePreferencesDataStore(
    directory: String,
    scope: CoroutineScope,
): DataStore<AcrWindowsRemainingDistancePreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "acr_windows_auto_remaining_distance_preferences.pb",
        serializer = AcrWindowsRemainingDistancePreferencesSerializer,
        scope = scope,
    )
