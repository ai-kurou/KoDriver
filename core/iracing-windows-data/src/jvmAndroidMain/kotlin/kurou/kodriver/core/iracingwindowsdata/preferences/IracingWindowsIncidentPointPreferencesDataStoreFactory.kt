package kurou.kodriver.core.iracingwindowsdata.preferences

import androidx.datastore.core.DataStore

internal fun createIracingWindowsIncidentPointPreferencesDataStore(
    directory: String,
): DataStore<IncidentPointPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "iracing_windows_auto_incident_point_preferences.pb",
        serializer = IncidentPointPreferencesSerializer,
    )
