package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository

public class SaveIracingWindowsVehicleApproachSustainedDurationUseCase(
    private val repository: IracingWindowsVehicleApproachPreferencesRepository,
) {
    public suspend operator fun invoke(seconds: Int): Unit = repository.saveSustainedDurationSeconds(seconds)
}
