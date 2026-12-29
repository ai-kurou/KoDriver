package kurou.kodriver.data.preferences

import androidx.datastore.core.DataStore

internal fun createSharedMemoryPollingIntervalPreferencesDataStore(
    directory: String,
): DataStore<SharedMemoryPollingIntervalPreferences> =
    preferencesDataStore(
        directory = directory,
        fileName = "shared_memory_polling_interval_preferences.pb",
        serializer = SharedMemoryPollingIntervalPreferencesSerializer,
    )
