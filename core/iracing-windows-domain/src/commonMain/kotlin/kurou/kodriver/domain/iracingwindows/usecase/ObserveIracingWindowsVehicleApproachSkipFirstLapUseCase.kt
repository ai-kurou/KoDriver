package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository

public class ObserveIracingWindowsVehicleApproachSkipFirstLapUseCase(
    private val repository: IracingWindowsVehicleApproachPreferencesRepository,
) {
    public operator fun invoke(): Flow<Boolean> = repository.observeSkipFirstLap()
}
