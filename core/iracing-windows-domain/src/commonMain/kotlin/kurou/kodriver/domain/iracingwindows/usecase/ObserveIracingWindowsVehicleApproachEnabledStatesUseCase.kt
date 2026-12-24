package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_VEHICLE_APPROACH_ENABLED_STATE_DEFAULT
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

public class ObserveIracingWindowsVehicleApproachEnabledStatesUseCase(
    private val repository: IracingWindowsVehicleApproachPreferencesRepository,
) {
    public operator fun invoke(): Flow<Map<ReadoutItemKey, Boolean>> =
        repository.observeEnabledStates().map { persisted ->
            IRACING_WINDOWS_VEHICLE_APPROACH_ENABLED_STATE_DEFAULT + persisted
        }
}
