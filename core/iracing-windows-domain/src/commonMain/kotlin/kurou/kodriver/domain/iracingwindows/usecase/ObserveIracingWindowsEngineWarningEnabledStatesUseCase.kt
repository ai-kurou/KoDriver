package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_ENGINE_WARNING_ENABLED_STATE_DEFAULT
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

public class ObserveIracingWindowsEngineWarningEnabledStatesUseCase(
    private val repository: IracingWindowsEngineWarningPreferencesRepository,
) {
    public operator fun invoke(): Flow<Map<ReadoutItemKey, Boolean>> =
        repository.observeEnabledStates().map { persisted ->
            IRACING_WINDOWS_ENGINE_WARNING_ENABLED_STATE_DEFAULT + persisted
        }
}
