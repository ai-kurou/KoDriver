package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository

public class SaveIracingWindowsIncidentPointTargetUseCase(
    private val repository: IracingWindowsIncidentPointPreferencesRepository,
) {
    public suspend operator fun invoke(target: IracingWindowsIncidentPointTarget) {
        repository.saveTarget(target)
    }
}
