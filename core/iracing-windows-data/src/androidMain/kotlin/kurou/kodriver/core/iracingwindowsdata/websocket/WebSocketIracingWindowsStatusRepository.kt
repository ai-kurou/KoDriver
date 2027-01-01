package kurou.kodriver.core.iracingwindowsdata.websocket

import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.shareIn
import kurou.kodriver.core.websocketclient.connectWhenIpAvailable
import kurou.kodriver.core.websocketclient.createWebSocketHttpClient
import kurou.kodriver.core.websocketclient.webSocketFlow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.model.KODRIVER_SERVER_PORT_DEFAULT
import kurou.kodriver.domain.model.KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository

internal class WebSocketIracingWindowsStatusRepository(
    private val serverIpRepository: ServerIpPreferencesRepository,
    scope: CoroutineScope,
    private val port: Int = KODRIVER_SERVER_PORT_DEFAULT,
    private val retryDelayMs: Long = KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT,
    private val client: HttpClient = createWebSocketHttpClient(),
) : IracingWindowsStatusRepository {
    // 購読ごとに接続すると同じ状態を重複して受信するため、全購読で1本の接続を共有する。
    // 切断・IP変更前の値を新しい受信として扱わないよう、後からの購読には過去の値を流さない。
    private val sharedStatus =
        serverIpRepository
            .serverIp()
            .connectWhenIpAvailable { ip ->
                client.webSocketFlow(
                    host = ip,
                    port = port,
                    path = KoDriverServerFeature.STATUS.webSocketPath(Simulator.IracingWindows),
                    retryDelayMs = retryDelayMs,
                    decode = { webSocketJson.decodeFromString<IracingWindowsStatusData>(it) },
                )
            }.shareIn(scope, SharingStarted.WhileSubscribed(), replay = 0)

    // 遅い購読が他の購読を止めないよう、購読ごとのバッファがあふれた場合は古い値から捨てる。
    override fun statusStream(): Flow<IracingWindowsStatusData> =
        sharedStatus.buffer(Channel.BUFFERED, BufferOverflow.DROP_OLDEST)

    /** Android は共有メモリを読まないため、常に false を返す。接続状態はサーバーの疎通で判定する。 */
    override suspend fun isConnected(): Boolean = false
}
