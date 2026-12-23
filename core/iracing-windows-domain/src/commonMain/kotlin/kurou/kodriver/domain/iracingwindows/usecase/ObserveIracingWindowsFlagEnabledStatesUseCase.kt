package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_FLAG_ENABLED_STATE_DEFAULT
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

public class ObserveIracingWindowsFlagEnabledStatesUseCase(
    private val repository: IracingWindowsFlagPreferencesRepository,
) {
    public operator fun invoke(): Flow<Map<ReadoutItemKey, Boolean>> =
        repository.observeFlagEnabledStates().map { persisted ->
            IRACING_WINDOWS_FLAG_ENABLED_STATE_DEFAULT + persisted
        }
}
