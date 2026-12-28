package kurou.kodriver.core.acrwindowsdata.websocket

import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.websocketclient.connectWhenIpAvailable
import kurou.kodriver.core.websocketclient.createWebSocketHttpClient
import kurou.kodriver.core.websocketclient.webSocketFlow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.model.KODRIVER_SERVER_PORT_DEFAULT
import kurou.kodriver.domain.model.KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository

internal class WebSocketAcrWindowsVehicleRepository(
    private val serverIpRepository: ServerIpPreferencesRepository,
    private val port: Int = KODRIVER_SERVER_PORT_DEFAULT,
    private val retryDelayMs: Long = KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT,
    private val client: HttpClient = createWebSocketHttpClient(),
) : AcrWindowsVehicleRepository {
    override fun vehicleStream(): Flow<AcrWindowsVehicleData> =
        serverIpRepository
            .serverIp()
            .connectWhenIpAvailable { ip ->
                client.webSocketFlow(
                    host = ip,
                    port = port,
                    path = KoDriverServerFeature.VEHICLE.webSocketPath(Simulator.AcrWindows),
                    retryDelayMs = retryDelayMs,
                    decode = { webSocketJson.decodeFromString<AcrWindowsVehicleData>(it) },
                )
            }

    // 接続確認バナー（ConnectionBannerViewModel）は KoDriver サーバーへの疎通確認
    // (AcrWindowsServerBannerConnectionChecker) を別途行うため、ここでは常に false を返す。
    override suspend fun isConnected(): Boolean = false
}
