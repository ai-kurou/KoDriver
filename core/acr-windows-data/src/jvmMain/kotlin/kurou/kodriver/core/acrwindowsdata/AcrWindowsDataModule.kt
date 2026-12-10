package kurou.kodriver.core.acrwindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemoryBlock
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemorySource
import kurou.kodriver.core.acrwindowsdata.repository.AcrWindowsStageProgressRepositoryImpl
import kurou.kodriver.core.acrwindowsdata.repository.AcrWindowsStatusRepositoryImpl
import kurou.kodriver.core.acrwindowsdata.repository.AcrWindowsVehicleRepositoryImpl
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import org.koin.core.module.Module
import org.koin.dsl.module

private val isWindows = System.getProperty("os.name").lowercase().startsWith("windows")

/**
 * ACR（Assetto Corsa Rally）共有メモリの Repository バインドを行う Koin モジュール
 * （:core:acr-windows-data。JVM 専用）。
 *
 * 共有メモリ読み取りは Windows 専用のため、非 Windows では読み取り元を生成せず、
 * No-Op 実装にフォールバックする。
 */
public val acrWindowsDataModule: Module =
    module {
        single<AcrWindowsVehicleRepository> {
            if (isWindows) {
                AcrWindowsVehicleRepositoryImpl(physicsSource = createSource(AcrWindowsSharedMemoryBlock.PHYSICS))
            } else {
                NoOpAcrWindowsVehicleRepository()
            }
        }
        single<AcrWindowsStatusRepository> {
            if (isWindows) {
                AcrWindowsStatusRepositoryImpl(graphicsSource = createSource(AcrWindowsSharedMemoryBlock.GRAPHICS))
            } else {
                NoOpAcrWindowsStatusRepository()
            }
        }
        single<AcrWindowsStageProgressRepository> {
            if (isWindows) {
                AcrWindowsStageProgressRepositoryImpl(
                    graphicsSource = createSource(AcrWindowsSharedMemoryBlock.GRAPHICS),
                    staticSource = createSource(AcrWindowsSharedMemoryBlock.STATIC),
                )
            } else {
                NoOpAcrWindowsStageProgressRepository()
            }
        }
    }

private fun createSource(block: AcrWindowsSharedMemoryBlock): AcrWindowsSharedMemorySource =
    AcrWindowsSharedMemorySource(block = block, scope = CoroutineScope(SupervisorJob()))
