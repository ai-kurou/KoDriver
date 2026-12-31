package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository

public class SaveIracingWindowsVehicleApproachSkipFirstLapUseCase(
    private val repository: IracingWindowsVehicleApproachPreferencesRepository,
) {
    public suspend operator fun invoke(skip: Boolean): Unit = repository.saveSkipFirstLap(skip)
}
