package kurou.kodriver.feature.acrwindowsdebugstatedetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.debug.repository.DebugStateCardOrderPreferencesRepository

internal class FakeAcrWindowsVehicleRepository : AcrWindowsVehicleRepository {
    val vehicle = MutableSharedFlow<AcrWindowsVehicleData>(replay = 1)

    override fun vehicleStream(): Flow<AcrWindowsVehicleData> = vehicle

    override suspend fun isConnected(): Boolean = false
}

internal class FakeAcrWindowsStageProgressRepository : AcrWindowsStageProgressRepository {
    val stageProgress = MutableSharedFlow<AcrWindowsStageProgressData>(replay = 1)

    override fun stageProgressStream(): Flow<AcrWindowsStageProgressData> = stageProgress
}

internal class FakeCardOrderRepository : DebugStateCardOrderPreferencesRepository {
    val order = MutableStateFlow<List<String>>(emptyList())

    override fun observeCardOrder(): Flow<List<String>> = order

    override suspend fun saveCardOrder(order: List<String>) {
        this.order.update { order }
    }
}
