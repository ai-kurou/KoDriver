package kurou.kodriver.core.acrwindowsdata

import kurou.kodriver.core.acrwindowsdata.websocket.WebSocketAcrWindowsStatusRepository
import kurou.kodriver.core.acrwindowsdata.websocket.WebSocketAcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android 版の ACR の Repository バインド。KoDriver サーバーの WebSocket から受信する。
 */
public val androidAcrWindowsDataModule: Module =
    module {
        single<AcrWindowsVehicleRepository> {
            WebSocketAcrWindowsVehicleRepository(serverIpRepository = get(), client = get())
        }
        single<AcrWindowsStatusRepository> {
            WebSocketAcrWindowsStatusRepository(serverIpRepository = get(), client = get())
        }
    }
