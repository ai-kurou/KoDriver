package kurou.kodriver.domain.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository

public class ObserveSharedMemoryPollingIntervalUseCase(
    private val repository: SharedMemoryPollingIntervalPreferencesRepository,
) {
    public operator fun invoke(): Flow<Long> = repository.intervalMs()
}
