package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository

public class ObserveIracingWindowsIncidentPointTargetUseCase(
    private val repository: IracingWindowsIncidentPointPreferencesRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsIncidentPointTarget> = repository.observeTarget()
}
