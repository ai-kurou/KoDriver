package kurou.kodriver.data.preferences

import androidx.datastore.core.Serializer

internal val SharedMemoryPollingIntervalPreferencesSerializer: Serializer<SharedMemoryPollingIntervalPreferences> =
    protoBufPreferencesSerializer(
        defaultValue = SharedMemoryPollingIntervalPreferences(),
        kSerializer = SharedMemoryPollingIntervalPreferences.serializer(),
    )
