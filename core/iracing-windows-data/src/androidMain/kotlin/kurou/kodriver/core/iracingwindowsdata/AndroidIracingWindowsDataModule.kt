package kurou.kodriver.core.iracingwindowsdata

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android 版の iRacing の Repository バインド。KoDriver サーバーからの受信は後続の PR で実装するため、
 * それまでは何も流さない No-Op 実装を登録する。
 */
public val androidIracingWindowsDataModule: Module =
    module {
        single<IracingWindowsStatusRepository> { NoOpIracingWindowsStatusRepository() }
        single<IracingWindowsTelemetryRepository> { NoOpIracingWindowsTelemetryRepository() }
    }
