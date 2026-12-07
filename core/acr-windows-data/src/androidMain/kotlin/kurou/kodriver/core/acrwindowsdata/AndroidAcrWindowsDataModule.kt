package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android 版の ACR の Repository バインド。KoDriver サーバーは ACR の配信に未対応のため、何も流さない実装を登録する。
 */
public val androidAcrWindowsDataModule: Module =
    module {
        single<AcrWindowsVehicleRepository> { NoOpAcrWindowsVehicleRepository() }
        single<AcrWindowsStatusRepository> { NoOpAcrWindowsStatusRepository() }
    }
