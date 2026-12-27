package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository

public class SaveIracingWindowsRemainingFuelThresholdPercentageUseCase(
    private val repository: IracingWindowsRemainingFuelPreferencesRepository,
) {
    public suspend operator fun invoke(percentage: Int): Unit = repository.saveThresholdPercentage(percentage)
}
