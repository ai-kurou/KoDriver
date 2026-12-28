package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository

public class ObserveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeThresholdLaps()
}
