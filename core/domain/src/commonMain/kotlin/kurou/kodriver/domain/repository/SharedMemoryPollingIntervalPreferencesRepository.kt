package kurou.kodriver.domain.repository

import kotlinx.coroutines.flow.Flow

public interface SharedMemoryPollingIntervalPreferencesRepository {
    public fun intervalMs(): Flow<Long>

    public suspend fun saveIntervalMs(intervalMs: Long)
}
