package kurou.kodriver.core.iracingwindowsdata

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kurou.kodriver.core.iracingwindowsdata.websocket.WebSocketIracingWindowsStatusRepository
import kurou.kodriver.core.iracingwindowsdata.websocket.WebSocketIracingWindowsTelemetryRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Android 版の iRacing の Repository バインド。走行情報は KoDriver サーバーの WebSocket から受信する。
 */
public val androidIracingWindowsDataModule: Module =
    module {
        single<IracingWindowsStatusRepository> {
            WebSocketIracingWindowsStatusRepository(
                serverIpRepository = get(),
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
                client = get(),
            )
        }
        single<IracingWindowsTelemetryRepository> {
            WebSocketIracingWindowsTelemetryRepository(serverIpRepository = get(), client = get())
        }
    }
