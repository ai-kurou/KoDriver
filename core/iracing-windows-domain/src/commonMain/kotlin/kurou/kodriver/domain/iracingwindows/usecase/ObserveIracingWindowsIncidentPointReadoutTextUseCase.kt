package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository

public class ObserveIracingWindowsIncidentPointReadoutTextUseCase(
    private val repository: IracingWindowsIncidentPointPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
