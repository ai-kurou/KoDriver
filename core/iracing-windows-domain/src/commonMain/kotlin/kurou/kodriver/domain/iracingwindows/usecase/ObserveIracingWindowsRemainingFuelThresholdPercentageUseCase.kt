package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository

public class ObserveIracingWindowsRemainingFuelThresholdPercentageUseCase(
    private val repository: IracingWindowsRemainingFuelPreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeThresholdPercentage()
}
