package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository

public class ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase(
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
