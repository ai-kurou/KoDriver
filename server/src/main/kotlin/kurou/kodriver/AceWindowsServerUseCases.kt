package kurou.kodriver

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsOverallPositionRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import org.koin.core.Koin

/** ACE の WebSocket エンドポイントの購読用 UseCase。 */
internal data class AceWindowsServerUseCases(
    val observeAceWindowsFuel: ObserveAceWindowsFuelUseCase,
    val observeAceWindowsFlag: ObserveAceWindowsFlagUseCase,
    val observeAceWindowsStatus: ObserveAceWindowsStatusUseCase,
    val observeAceWindowsTyreCarcassTemperature: ObserveAceWindowsTyreCarcassTemperatureUseCase,
    val observeAceWindowsBrakeTemperature: ObserveAceWindowsBrakeTemperatureUseCase,
    val observeAceWindowsVehicleApproach: ObserveAceWindowsVehicleApproachUseCase,
    val observeAceWindowsMyBestLap: ObserveAceWindowsMyBestLapUseCase,
    val observeAceWindowsRemainingFuelLaps: ObserveAceWindowsRemainingFuelLapsUseCase,
    val observeAceWindowsCarGap: ObserveAceWindowsCarGapUseCase,
    val observeAceWindowsOverallPosition: ObserveAceWindowsOverallPositionUseCase,
    val observeAceWindowsFfbClipping: ObserveAceWindowsFfbClippingUseCase,
)

internal fun aceWindowsServerUseCasesFrom(koin: Koin): AceWindowsServerUseCases =
    AceWindowsServerUseCases(
        observeAceWindowsFuel = ObserveAceWindowsFuelUseCase(koin.get<AceWindowsFuelRepository>()),
        observeAceWindowsFlag = ObserveAceWindowsFlagUseCase(koin.get<AceWindowsFlagRepository>()),
        observeAceWindowsStatus = ObserveAceWindowsStatusUseCase(koin.get<AceWindowsStatusRepository>()),
        observeAceWindowsTyreCarcassTemperature =
            ObserveAceWindowsTyreCarcassTemperatureUseCase(
                koin.get<AceWindowsTyreCarcassTemperatureRepository>(),
            ),
        observeAceWindowsBrakeTemperature =
            ObserveAceWindowsBrakeTemperatureUseCase(
                koin.get<AceWindowsBrakeTemperatureRepository>(),
            ),
        observeAceWindowsVehicleApproach =
            ObserveAceWindowsVehicleApproachUseCase(
                koin.get<AceWindowsVehicleApproachRepository>(),
            ),
        observeAceWindowsMyBestLap =
            ObserveAceWindowsMyBestLapUseCase(
                koin.get<AceWindowsMyBestLapRepository>(),
            ),
        observeAceWindowsRemainingFuelLaps =
            ObserveAceWindowsRemainingFuelLapsUseCase(
                koin.get<AceWindowsRemainingFuelLapsRepository>(),
            ),
        observeAceWindowsCarGap = ObserveAceWindowsCarGapUseCase(koin.get<AceWindowsCarGapRepository>()),
        observeAceWindowsOverallPosition =
            ObserveAceWindowsOverallPositionUseCase(
                koin.get<AceWindowsOverallPositionRepository>(),
            ),
        observeAceWindowsFfbClipping = ObserveAceWindowsFfbClippingUseCase(koin.get<AceWindowsFfbClippingRepository>()),
    )

internal fun emptyAceWindowsServerUseCases(): AceWindowsServerUseCases =
    AceWindowsServerUseCases(
        observeAceWindowsFuel = ObserveAceWindowsFuelUseCase(EmptyAceWindowsFuelRepository),
        observeAceWindowsFlag = ObserveAceWindowsFlagUseCase(EmptyAceWindowsFlagRepository),
        observeAceWindowsStatus = ObserveAceWindowsStatusUseCase(EmptyAceWindowsStatusRepository),
        observeAceWindowsTyreCarcassTemperature =
            ObserveAceWindowsTyreCarcassTemperatureUseCase(
                EmptyAceWindowsTyreCarcassTemperatureRepository,
            ),
        observeAceWindowsBrakeTemperature =
            ObserveAceWindowsBrakeTemperatureUseCase(
                EmptyAceWindowsBrakeTemperatureRepository,
            ),
        observeAceWindowsVehicleApproach =
            ObserveAceWindowsVehicleApproachUseCase(
                EmptyAceWindowsVehicleApproachRepository,
            ),
        observeAceWindowsMyBestLap =
            ObserveAceWindowsMyBestLapUseCase(
                EmptyAceWindowsMyBestLapRepository,
            ),
        observeAceWindowsRemainingFuelLaps =
            ObserveAceWindowsRemainingFuelLapsUseCase(
                EmptyAceWindowsRemainingFuelLapsRepository,
            ),
        observeAceWindowsCarGap = ObserveAceWindowsCarGapUseCase(EmptyAceWindowsCarGapRepository),
        observeAceWindowsOverallPosition =
            ObserveAceWindowsOverallPositionUseCase(
                EmptyAceWindowsOverallPositionRepository,
            ),
        observeAceWindowsFfbClipping = ObserveAceWindowsFfbClippingUseCase(EmptyAceWindowsFfbClippingRepository),
    )

private object EmptyAceWindowsFuelRepository : AceWindowsFuelRepository {
    override fun fuelStream(): Flow<AceWindowsFuelData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

private object EmptyAceWindowsFlagRepository : AceWindowsFlagRepository {
    override fun flagStream(): Flow<AceWindowsFlagData> = emptyFlow()
}

private object EmptyAceWindowsStatusRepository : AceWindowsStatusRepository {
    override fun statusStream(): Flow<AceWindowsStatusData> = emptyFlow()
}

private object EmptyAceWindowsTyreCarcassTemperatureRepository : AceWindowsTyreCarcassTemperatureRepository {
    override fun tyreCarcassTemperatureStream(): Flow<AceWindowsTyreCarcassTemperatureData> = emptyFlow()
}

private object EmptyAceWindowsBrakeTemperatureRepository : AceWindowsBrakeTemperatureRepository {
    override fun brakeTemperatureStream(): Flow<AceWindowsBrakeTemperatureData> = emptyFlow()
}

private object EmptyAceWindowsVehicleApproachRepository : AceWindowsVehicleApproachRepository {
    override fun vehicleApproachStream(): Flow<AceWindowsVehicleApproachData> = emptyFlow()
}

private object EmptyAceWindowsMyBestLapRepository : AceWindowsMyBestLapRepository {
    override fun myBestLapStream(): Flow<AceWindowsMyBestLapData> = emptyFlow()
}

private object EmptyAceWindowsRemainingFuelLapsRepository : AceWindowsRemainingFuelLapsRepository {
    override fun remainingFuelLapsStream(): Flow<AceWindowsRemainingFuelLapsData> = emptyFlow()
}

private object EmptyAceWindowsCarGapRepository : AceWindowsCarGapRepository {
    override fun carGapStream(): Flow<AceWindowsCarGapData> = emptyFlow()
}

private object EmptyAceWindowsOverallPositionRepository : AceWindowsOverallPositionRepository {
    override fun overallPositionStream(): Flow<AceWindowsOverallPositionData> = emptyFlow()
}

private object EmptyAceWindowsFfbClippingRepository : AceWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> = emptyFlow()
}
