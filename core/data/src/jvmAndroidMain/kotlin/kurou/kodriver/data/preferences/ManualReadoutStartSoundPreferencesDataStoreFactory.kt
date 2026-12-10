package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore

internal fun createManualReadoutStartSoundPreferencesDataStore(
    directory: String,
): DataStore<ManualReadoutStartSoundPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "manual_readout_start_sound_preferences.pb",
        serializer = ManualReadoutStartSoundPreferencesSerializer,
    )
