package kurou.kodriver.core.iracingwindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.core.iracingwindowsdata.datasource.IracingWindowsSharedMemorySource
import kurou.kodriver.core.iracingwindowsdata.repository.IracingWindowsStatusRepositoryImpl
import kurou.kodriver.core.iracingwindowsdata.repository.IracingWindowsTelemetryRepositoryImpl
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

private val isWindows = System.getProperty("os.name").lowercase().startsWith("windows")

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
        val source by lazy { IracingWindowsSharedMemorySource(scope = CoroutineScope(SupervisorJob())) }
        single<IracingWindowsStatusRepository> {
            if (isWindows) IracingWindowsStatusRepositoryImpl(source) else NoOpIracingWindowsStatusRepository()
        }
        single<IracingWindowsTelemetryRepository> {
            if (isWindows) IracingWindowsTelemetryRepositoryImpl(source) else NoOpIracingWindowsTelemetryRepository()
        }
    }
