package kurou.kodriver.core.acewindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.core.acewindowsdata.datasource.AceWindowsGraphicsSharedMemorySource
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsBrakeTemperatureRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsCarGapRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsFfbClippingRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsFlagRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsFuelRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsMyBestLapRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsOverallPositionRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsRemainingFuelLapsRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsStatusRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsTyreCarcassTemperatureRepositoryImpl
import kurou.kodriver.core.acewindowsdata.repository.AceWindowsVehicleApproachRepositoryImpl
import kurou.kodriver.core.windowssharedmemory.datasource.asIntervalProvider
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
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import org.koin.core.module.Module
import org.koin.core.scope.Scope
import org.koin.dsl.module

private val isWindows = System.getProperty("os.name").lowercase().startsWith("windows")

/** 保存されたポーリング間隔を [scope] で購読する。 */
private fun Scope.pollingIntervalProvider(scope: CoroutineScope): () -> Long =
    get<SharedMemoryPollingIntervalPreferencesRepository>()
        .intervalMs()
        .asIntervalProvider(scope, SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT)

/**
 * ACE (Assetto Corsa EVO) 共有メモリの Repository バインドを行う Koin モジュール
 * (:core:ace-windows-data。JVM 専用)。
 *
 * 共有メモリ読み取りは Windows 専用のため、非 Windows では空 Flow を返す
 * No-Op 実装（下部の private class）にフォールバックする。
 */
public val aceWindowsDataModule: Module =
    module {
        single { CoroutineScope(SupervisorJob()) }
        single {
            AceWindowsGraphicsSharedMemorySource(pollingIntervalMs = pollingIntervalProvider(get()), scope = get())
        }

        single<AceWindowsFuelRepository> {
            if (isWindows) AceWindowsFuelRepositoryImpl(source = get()) else NoOpAceWindowsFuelRepository()
        }
        single<AceWindowsRemainingFuelLapsRepository> {
            if (isWindows) {
                AceWindowsRemainingFuelLapsRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsRemainingFuelLapsRepository()
            }
        }
        single<AceWindowsFlagRepository> {
            if (isWindows) AceWindowsFlagRepositoryImpl(source = get()) else NoOpAceWindowsFlagRepository()
        }
        single<AceWindowsStatusRepository> {
            if (isWindows) AceWindowsStatusRepositoryImpl(source = get()) else NoOpAceWindowsStatusRepository()
        }
        single<AceWindowsMyBestLapRepository> {
            if (isWindows) {
                AceWindowsMyBestLapRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsMyBestLapRepository()
            }
        }
        single<AceWindowsFfbClippingRepository> {
            if (isWindows) {
                AceWindowsFfbClippingRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsFfbClippingRepository()
            }
        }
        single<AceWindowsCarGapRepository> {
            if (isWindows) AceWindowsCarGapRepositoryImpl(source = get()) else NoOpAceWindowsCarGapRepository()
        }
        single<AceWindowsOverallPositionRepository> {
            if (isWindows) {
                AceWindowsOverallPositionRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsOverallPositionRepository()
            }
        }
        single<AceWindowsTyreCarcassTemperatureRepository> {
            if (isWindows) {
                AceWindowsTyreCarcassTemperatureRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsTyreCarcassTemperatureRepository()
            }
        }
        single<AceWindowsBrakeTemperatureRepository> {
            if (isWindows) {
                AceWindowsBrakeTemperatureRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsBrakeTemperatureRepository()
            }
        }
        single<AceWindowsVehicleApproachRepository> {
            if (isWindows) {
                AceWindowsVehicleApproachRepositoryImpl(source = get())
            } else {
                NoOpAceWindowsVehicleApproachRepository()
            }
        }
    }

private class NoOpAceWindowsFuelRepository : AceWindowsFuelRepository {
    override fun fuelStream(): Flow<AceWindowsFuelData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

private class NoOpAceWindowsRemainingFuelLapsRepository : AceWindowsRemainingFuelLapsRepository {
    override fun remainingFuelLapsStream(): Flow<AceWindowsRemainingFuelLapsData> = emptyFlow()
}

private class NoOpAceWindowsFlagRepository : AceWindowsFlagRepository {
    override fun flagStream(): Flow<AceWindowsFlagData> = emptyFlow()
}

private class NoOpAceWindowsStatusRepository : AceWindowsStatusRepository {
    override fun statusStream(): Flow<AceWindowsStatusData> = emptyFlow()
}

private class NoOpAceWindowsMyBestLapRepository : AceWindowsMyBestLapRepository {
    override fun myBestLapStream(): Flow<AceWindowsMyBestLapData> = emptyFlow()
}

private class NoOpAceWindowsTyreCarcassTemperatureRepository : AceWindowsTyreCarcassTemperatureRepository {
    override fun tyreCarcassTemperatureStream(): Flow<AceWindowsTyreCarcassTemperatureData> = emptyFlow()
}

private class NoOpAceWindowsBrakeTemperatureRepository : AceWindowsBrakeTemperatureRepository {
    override fun brakeTemperatureStream(): Flow<AceWindowsBrakeTemperatureData> = emptyFlow()
}

private class NoOpAceWindowsVehicleApproachRepository : AceWindowsVehicleApproachRepository {
    override fun vehicleApproachStream(): Flow<AceWindowsVehicleApproachData> = emptyFlow()
}

private class NoOpAceWindowsCarGapRepository : AceWindowsCarGapRepository {
    override fun carGapStream(): Flow<AceWindowsCarGapData> = emptyFlow()
}

private class NoOpAceWindowsOverallPositionRepository : AceWindowsOverallPositionRepository {
    override fun overallPositionStream(): Flow<AceWindowsOverallPositionData> = emptyFlow()
}

private class NoOpAceWindowsFfbClippingRepository : AceWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> = emptyFlow()
}
