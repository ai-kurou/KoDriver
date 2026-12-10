package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository

public class ObserveAcrWindowsVehicleUseCase(
    private val repository: AcrWindowsVehicleRepository,
) {
    public operator fun invoke(): Flow<AcrWindowsVehicleData> = repository.vehicleStream()
}
