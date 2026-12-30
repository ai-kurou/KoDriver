package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsPitLimiterPreferencesDataStore(directory: String): DataStore<PitLimiterPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_pit_limiter_preferences.pb",
        serializer = PitLimiterPreferencesSerializer,
    )
