package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository

public class SaveIracingWindowsRemainingFuelLapsThresholdLapsUseCase(
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository,
) {
    public suspend operator fun invoke(laps: Int): Unit = repository.saveThresholdLaps(laps)
}
