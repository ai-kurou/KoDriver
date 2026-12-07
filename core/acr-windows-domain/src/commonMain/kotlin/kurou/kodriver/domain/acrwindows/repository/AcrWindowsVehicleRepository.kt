package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData

public interface AcrWindowsVehicleRepository {
    public fun vehicleStream(): Flow<AcrWindowsVehicleData>

    public suspend fun isConnected(): Boolean
}
