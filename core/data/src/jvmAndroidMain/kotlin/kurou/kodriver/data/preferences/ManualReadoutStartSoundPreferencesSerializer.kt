package kurou.kodriver.data.preferences

import androidx.datastore.core.Serializer

internal val ManualReadoutStartSoundPreferencesSerializer: Serializer<ManualReadoutStartSoundPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = ManualReadoutStartSoundPreferences(),
        kSerializer = ManualReadoutStartSoundPreferences.serializer(),
    )
