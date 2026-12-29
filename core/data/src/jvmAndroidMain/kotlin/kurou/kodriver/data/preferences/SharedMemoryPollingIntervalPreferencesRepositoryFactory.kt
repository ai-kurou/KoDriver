package kurou.kodriver.data.preferences

import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository

/**
 * SharedMemoryPollingIntervalPreferences Repository の永続化実装を生成する。
 */
internal fun createSharedMemoryPollingIntervalPreferencesRepository(
    directory: String,
): SharedMemoryPollingIntervalPreferencesRepository =
    SharedMemoryPollingIntervalPreferencesRepositoryImpl(
        createSharedMemoryPollingIntervalPreferencesDataStore(directory),
    )
