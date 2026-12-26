package kurou.kodriver.core.lmuwindowsdata.websocket

import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.websocketclient.connectWhenIpAvailable
import kurou.kodriver.core.websocketclient.createWebSocketHttpClient
import kurou.kodriver.core.websocketclient.webSocketFlow
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kurou.kodriver.domain.model.KODRIVER_SERVER_PORT_DEFAULT
import kurou.kodriver.domain.model.KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository

internal class WebSocketLmuWindowsFfbClippingRepository(
    private val serverIpRepository: ServerIpPreferencesRepository,
    private val port: Int = KODRIVER_SERVER_PORT_DEFAULT,
    private val retryDelayMs: Long = KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT,
    private val client: HttpClient = createWebSocketHttpClient(),
) : LmuWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> =
        serverIpRepository
            .serverIp()
            .connectWhenIpAvailable { ip ->
                client.webSocketFlow(
                    host = ip,
                    port = port,
                    path = KoDriverServerFeature.FFB_CLIPPING.webSocketPath(Simulator.LmuWindows),
                    retryDelayMs = retryDelayMs,
                    decode = { webSocketJson.decodeFromString<LmuWindowsFfbClippingData>(it) },
                )
            }
}
