package kurou.kodriver.core.lmuwindowsdata.websocket

import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.transformLatest
import kurou.kodriver.core.websocketclient.createWebSocketHttpClient
import kurou.kodriver.core.websocketclient.webSocketFlow
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_FUEL_MAX_AGE_MS
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.model.KODRIVER_SERVER_PORT_DEFAULT
import kurou.kodriver.domain.model.KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository

private val emptyFuel =
    LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0))

internal class WebSocketLmuWindowsRepository(
    private val serverIpRepository: ServerIpPreferencesRepository,
    scope: CoroutineScope,
    private val port: Int = KODRIVER_SERVER_PORT_DEFAULT,
    private val retryDelayMs: Long = KODRIVER_SERVER_RETRY_DELAY_MS_DEFAULT,
    private val client: HttpClient = createWebSocketHttpClient(),
    private val currentTimeMs: () -> Long = System::currentTimeMillis,
) : LmuWindowsRepository {
    // 購読ごとに接続すると同じテレメトリを重複して受信するため、全購読で1本の接続を共有する。
    // 切断・IP変更前の値を新しい受信として扱わないよう、後からの購読には過去の値を流さない。
    @OptIn(ExperimentalCoroutinesApi::class)
    private val sharedTelemetry =
        serverIpRepository
            .serverIp()
            .flatMapLatest { ip ->
                if (ip == null) {
                    emptyFlow()
                } else {
                    client
                        .webSocketFlow(
                            host = ip,
                            port = port,
                            path = KoDriverServerFeature.TELEMETRY.webSocketPath(Simulator.LmuWindows),
                            retryDelayMs = retryDelayMs,
                            decode = {
                                val telemetry = webSocketJson.decodeFromString<LmuWindowsTelemetryData>(it)
                                telemetry.copy(fuel = telemetry.fuel.copy(receivedAtMs = currentTimeMs()))
                            },
                        ).transformLatest { telemetry ->
                            emit(telemetry)
                            delay(LMU_WINDOWS_FUEL_MAX_AGE_MS)
                            emit(telemetry.copy(fuel = emptyFuel))
                        }
                }
            }.shareIn(scope, SharingStarted.WhileSubscribed(), replay = 0)

    // 遅い購読が他の購読や燃料の失効を止めないよう、購読ごとのバッファがあふれた場合は古い値から捨てる。
    override fun telemetryStream(): Flow<LmuWindowsTelemetryData> =
        sharedTelemetry.buffer(Channel.BUFFERED, BufferOverflow.DROP_OLDEST)

    override suspend fun isConnected(): Boolean = false

    override suspend fun disconnect() = Unit
}
