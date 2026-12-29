package kurou.kodriver.core.iracingwindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.core.iracingwindowsdata.datasource.IracingWindowsSharedMemorySource
import kurou.kodriver.core.iracingwindowsdata.repository.IracingWindowsStatusRepositoryImpl
import kurou.kodriver.core.iracingwindowsdata.repository.IracingWindowsTelemetryRepositoryImpl
import kurou.kodriver.core.windowssharedmemory.datasource.asIntervalProvider
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import kurou.kodriver.domain.repository.SharedMemoryPollingIntervalPreferencesRepository
import org.koin.core.module.Module
import org.koin.core.scope.Scope
import org.koin.dsl.module

private val isWindows = System.getProperty("os.name").lowercase().startsWith("windows")

/** 状態とテレメトリで共有する読み取り元を取得する。 */
private fun Scope.sharedSource(): IracingWindowsSharedMemorySource = get<Lazy<IracingWindowsSharedMemorySource>>().value

/**
 * iRacing 共有メモリの Repository バインドを行う Koin モジュール（:core:iracing-windows-data。JVM 専用）。
 *
 * 状態とテレメトリは同じ共有メモリを読むので、読み取り元は1つを共有する（1ティックごとに約1.1MiBを
 * コピーするため、読み取りを重複させない）。共有メモリ読み取りは Windows 専用のため、Windows 以外では
 * 読み取り元を生成せず、No-Op 実装にフォールバックする。
 */
public val iracingWindowsDataModule: Module =
    module {
        // 検証で全定義が解決されても非 Windows でネイティブ API を読み込まないよう、Windows の分岐の中で初めて生成する。
        single {
            val scope = CoroutineScope(SupervisorJob())
            val repository = get<SharedMemoryPollingIntervalPreferencesRepository>()
            lazy {
                IracingWindowsSharedMemorySource(
                    scope = scope,
                    pollingIntervalMs =
                        repository.intervalMs().asIntervalProvider(scope, SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT),
                )
            }
        }
        single<IracingWindowsStatusRepository> {
            if (isWindows) IracingWindowsStatusRepositoryImpl(sharedSource()) else NoOpIracingWindowsStatusRepository()
        }
        single<IracingWindowsTelemetryRepository> {
            if (isWindows) {
                IracingWindowsTelemetryRepositoryImpl(sharedSource())
            } else {
                NoOpIracingWindowsTelemetryRepository()
            }
        }
    }
