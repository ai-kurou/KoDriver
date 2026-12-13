package kurou.kodriver.data.websocket

import io.ktor.client.HttpClient
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.serialization.json.Json
import kurou.kodriver.core.websocketclient.createWebSocketHttpClient
import kurou.kodriver.core.websocketclient.webSocketFlow
import kurou.kodriver.domain.model.KODRIVER_SERVER_LAUNCHED_SIMULATOR_PATH
import kurou.kodriver.domain.model.KODRIVER_SERVER_PORT_DEFAULT
import kurou.kodriver.domain.model.KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository

/**
 * Android は他アプリのプロセスを検出できないため、Windows 版（サーバー）が検出した起動を WebSocket で受け取る。
 * サーバーの IP が未設定の間は何も流さない。未知の ID は無視する。
 * 接続時点で既に起動中のシミュレーターはサーバーが送らず、切断中に起動したものも受け取れない。
 */
internal class WebSocketSimulatorProcessRepository(
    private val serverIpRepository: ServerIpPreferencesRepository,
    private val port: Int = KODRIVER_SERVER_PORT_DEFAULT,
    private val retryDelayMs: Long = KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT,
    private val client: HttpClient = createWebSocketHttpClient(),
) : SimulatorProcessRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeLaunchedSimulators(): Flow<Simulator> =
        serverIpRepository
            .serverIp()
            .flatMapLatest { ip ->
                if (ip == null) {
                    emptyFlow()
                } else {
                    client.webSocketFlow(
                        host = ip,
                        port = port,
                        path = KODRIVER_SERVER_LAUNCHED_SIMULATOR_PATH,
                        retryDelayMs = retryDelayMs,
                        decode = { Json.decodeFromString<String>(it) },
                    )
                }
            }.mapNotNull { Simulator.fromId(it) }
}
