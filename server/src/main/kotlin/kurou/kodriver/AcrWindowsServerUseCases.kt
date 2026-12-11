package kurou.kodriver

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStatusUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import org.koin.core.Koin

/** ACR の WebSocket エンドポイントの購読用 UseCase。 */
internal data class AcrWindowsServerUseCases(
    val observeAcrWindowsVehicle: ObserveAcrWindowsVehicleUseCase,
    val observeAcrWindowsStatus: ObserveAcrWindowsStatusUseCase,
    val observeAcrWindowsStageProgress: ObserveAcrWindowsStageProgressUseCase,
)

internal fun acrWindowsServerUseCasesFrom(koin: Koin): AcrWindowsServerUseCases =
    AcrWindowsServerUseCases(
        observeAcrWindowsVehicle = ObserveAcrWindowsVehicleUseCase(koin.get<AcrWindowsVehicleRepository>()),
        observeAcrWindowsStatus = ObserveAcrWindowsStatusUseCase(koin.get<AcrWindowsStatusRepository>()),
        observeAcrWindowsStageProgress =
            ObserveAcrWindowsStageProgressUseCase(koin.get<AcrWindowsStageProgressRepository>()),
    )

internal fun emptyAcrWindowsServerUseCases(): AcrWindowsServerUseCases =
    AcrWindowsServerUseCases(
        observeAcrWindowsVehicle = ObserveAcrWindowsVehicleUseCase(EmptyAcrWindowsVehicleRepository),
        observeAcrWindowsStatus = ObserveAcrWindowsStatusUseCase(EmptyAcrWindowsStatusRepository),
        observeAcrWindowsStageProgress = ObserveAcrWindowsStageProgressUseCase(EmptyAcrWindowsStageProgressRepository),
    )

private object EmptyAcrWindowsVehicleRepository : AcrWindowsVehicleRepository {
    override fun vehicleStream(): Flow<AcrWindowsVehicleData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

private object EmptyAcrWindowsStatusRepository : AcrWindowsStatusRepository {
    override fun statusStream(): Flow<AcrWindowsStatusData> = emptyFlow()
}

private object EmptyAcrWindowsStageProgressRepository : AcrWindowsStageProgressRepository {
    override fun stageProgressStream(): Flow<AcrWindowsStageProgressData> = emptyFlow()
}
