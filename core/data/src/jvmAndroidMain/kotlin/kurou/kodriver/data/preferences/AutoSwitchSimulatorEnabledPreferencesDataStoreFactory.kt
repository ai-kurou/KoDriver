package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore

internal fun createAutoSwitchSimulatorEnabledPreferencesDataStore(
    directory: String,
): DataStore<AutoSwitchSimulatorEnabledPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "auto_switch_simulator_enabled_preferences.pb",
        serializer = AutoSwitchSimulatorEnabledPreferencesSerializer,
    )
