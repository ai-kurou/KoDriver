package kurou.kodriver.domain.usecase

import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_MAX
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_MIN
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository

public class SaveSharedMemoryPollingIntervalUseCase(
    private val repository: SharedMemoryPollingIntervalPreferencesRepository,
) {
    public suspend operator fun invoke(intervalMs: Long) {
        require(intervalMs in SHARED_MEMORY_POLLING_INTERVAL_MS_MIN..SHARED_MEMORY_POLLING_INTERVAL_MS_MAX) {
            "intervalMs must be between $SHARED_MEMORY_POLLING_INTERVAL_MS_MIN and " +
                "$SHARED_MEMORY_POLLING_INTERVAL_MS_MAX"
        }
        repository.saveIntervalMs(intervalMs)
    }
}
