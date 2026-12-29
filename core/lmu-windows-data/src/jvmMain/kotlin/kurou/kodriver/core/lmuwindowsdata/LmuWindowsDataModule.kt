package kurou.kodriver.core.lmuwindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsBrakeTemperatureRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsCarGapRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsClassCarGapRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsFfbClippingRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsFlagRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsPitStatusRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsTyreCarcassTemperatureRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsTyreDetachedRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsTyreWearRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsVehicleApproachRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsVehicleClassRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsVehicleDamageRepositoryImpl
import kurou.kodriver.core.lmuwindowsdata.repository.LmuWindowsVirtualEnergyRepositoryImpl
import kurou.kodriver.core.windowssharedmemory.datasource.asIntervalProvider
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsClassCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsPitStatusRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreDetachedRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleDamageRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVirtualEnergyRepository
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
 * LMU 共有メモリの Repository バインドを行う Koin モジュール（:core:lmu-windows-data。JVM 専用）。
 *
 * デスクトップ版 app エントリーポイントで束ねられ、lmu-windows-narrator などの
 * UseCase が get() で解決する各 LmuWindows*Repository を提供する。共有メモリ読み取りは Windows 専用のため、
 * 非 Windows では空 Flow を返す No-Op 実装（NoOpLmuWindowsRepositories.kt）にフォールバックする。
 *
 * LmuWindowsVehicleClassRepository は Scoring セグメントの mVehicleClass（人間可読なクラス名文字列）を
 * プレイヤー車両分だけ読み取る。
 */
public val lmuWindowsDataModule: Module =
    module {
        // 共有メモリのポーリングを回すスコープとデータソース
        single { CoroutineScope(SupervisorJob()) }
        single {
            LmuWindowsSharedMemorySource(pollingIntervalMs = pollingIntervalProvider(get()), scope = get())
        }

        // 各 Repository（Windows は共有メモリ実装、非 Windows は No-Op。get() でスコープ/ソース/閾値設定を解決）
        single<LmuWindowsRepository> {
            if (isWindows) LmuWindowsRepositoryImpl(source = get()) else NoOpLmuWindowsRepository()
        }
        single<LmuWindowsVehicleApproachRepository> {
            if (isWindows) {
                LmuWindowsVehicleApproachRepositoryImpl(source = get())
            } else {
                NoOpVehicleApproachRepository()
            }
        }
        single<LmuWindowsFlagRepository> {
            if (isWindows) LmuWindowsFlagRepositoryImpl(source = get()) else NoOpFlagRepository()
        }
        single<LmuWindowsPitStatusRepository> {
            if (isWindows) LmuWindowsPitStatusRepositoryImpl(source = get()) else NoOpPitStatusRepository()
        }
        single<LmuWindowsVehicleDamageRepository> {
            if (isWindows) LmuWindowsVehicleDamageRepositoryImpl(source = get()) else NoOpVehicleDamageRepository()
        }
        single<LmuWindowsTyreCarcassTemperatureRepository> {
            if (isWindows) {
                LmuWindowsTyreCarcassTemperatureRepositoryImpl(source = get())
            } else {
                NoOpTyreCarcassTemperatureRepository()
            }
        }
        single<LmuWindowsBrakeTemperatureRepository> {
            if (isWindows) {
                LmuWindowsBrakeTemperatureRepositoryImpl(source = get())
            } else {
                NoOpBrakeTemperatureRepository()
            }
        }
        single<LmuWindowsTyreWearRepository> {
            if (isWindows) LmuWindowsTyreWearRepositoryImpl(source = get()) else NoOpTyreWearRepository()
        }
        single<LmuWindowsFfbClippingRepository> {
            if (isWindows) LmuWindowsFfbClippingRepositoryImpl(source = get()) else NoOpFfbClippingRepository()
        }
        single<LmuWindowsTyreDetachedRepository> {
            if (isWindows) LmuWindowsTyreDetachedRepositoryImpl(source = get()) else NoOpTyreDetachedRepository()
        }
        single<LmuWindowsVehicleClassRepository> {
            if (isWindows) LmuWindowsVehicleClassRepositoryImpl(source = get()) else NoOpVehicleClassRepository()
        }
        single<LmuWindowsClassCarGapRepository> {
            if (isWindows) LmuWindowsClassCarGapRepositoryImpl(source = get()) else NoOpClassCarGapRepository()
        }
        single<LmuWindowsCarGapRepository> {
            if (isWindows) LmuWindowsCarGapRepositoryImpl(source = get()) else NoOpCarGapRepository()
        }
        single<LmuWindowsVirtualEnergyRepository> {
            if (isWindows) LmuWindowsVirtualEnergyRepositoryImpl(source = get()) else NoOpVirtualEnergyRepository()
        }
    }
