package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository

public class ObserveIracingWindowsVehicleApproachSustainedDurationUseCase(
    private val repository: IracingWindowsVehicleApproachPreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeSustainedDurationSeconds()
}
