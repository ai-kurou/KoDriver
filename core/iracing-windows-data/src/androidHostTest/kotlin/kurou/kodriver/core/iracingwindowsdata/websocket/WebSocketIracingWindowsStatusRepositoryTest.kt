@file:Suppress("FunctionNaming")

package kurou.kodriver.core.iracingwindowsdata.websocket

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class WebSocketIracingWindowsStatusRepositoryTest {
    private val server = MockWebServer()
    private val fakeIpRepository = FakeIracingStatusServerIpPreferencesRepository(null)

    @BeforeTest
    fun setUp() {
        server.start()
    }

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val openedSockets = CopyOnWriteArrayList<WebSocket>()
    private val openedSocketChannel = Channel<WebSocket>(Channel.UNLIMITED)
    private val disconnectedSocketChannel = Channel<WebSocket>(Channel.UNLIMITED)

    @AfterTest
    fun tearDown() {
        repositoryScope.cancel()
        openedSockets.forEach { it.close(1000, "done") }
        server.shutdown()
    }

    private fun buildRepository() =
        WebSocketIracingWindowsStatusRepository(
            serverIpRepository = fakeIpRepository,
            scope = repositoryScope,
            port = server.port,
            retryDelayMs = 0L,
        )

    @Test
    fun `有効なJSONフレームを受信したときIracingWindowsStatusDataをemitする`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send(FRAME_JSON)
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            fakeIpRepository.setIp("127.0.0.1")

            val result = buildRepository().statusStream().first()

            assertEquals(42, result.tickCount)
            assertEquals(IracingWindowsSessionState.RACING, result.sessionState)
            assertEquals("/ws/iracing_windows/status", server.takeRequest().path)
        }

    @Test
    fun `複数の購読は1本の接続を共有し全購読の解除後は再接続する`() =
        runTest {
            repeat(2) { server.enqueue(socketCapturingResponse()) }
            fakeIpRepository.setIp("127.0.0.1")
            val repository = buildRepository()
            val first = Channel<Int>(Channel.UNLIMITED)
            val second = Channel<Int>(Channel.UNLIMITED)

            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    val firstJob = launch { repository.statusStream().collect { first.send(it.tickCount) } }
                    val secondJob = launch { repository.statusStream().collect { second.send(it.tickCount) } }
                    val socket = openedSocketChannel.receive()
                    // 後からの購読に過去の値は流れないため、両方に届くまで送り直す。
                    val sender =
                        launch {
                            while (true) {
                                socket.send(FRAME_JSON)
                                delay(50)
                            }
                        }
                    assertEquals(42, first.receive())
                    assertEquals(42, second.receive())
                    assertEquals(1, server.requestCount)
                    sender.cancelAndJoin()
                    firstJob.cancelAndJoin()
                    secondJob.cancelAndJoin()

                    // 再購読の前に、全購読の解除で最初の接続が切断されることを確認する。
                    assertEquals(socket, disconnectedSocketChannel.receive())

                    val resubscribed = launch { repository.statusStream().collect {} }
                    openedSocketChannel.receive()
                    assertEquals(2, server.requestCount)
                    resubscribed.cancelAndJoin()
                }
            }
        }

    @Test
    fun `処理が止まった購読があっても他の購読は受信を続け止まった購読も直近の値を取りこぼさない`() =
        runTest {
            server.enqueue(socketCapturingResponse())
            fakeIpRepository.setIp("127.0.0.1")
            val repository = buildRepository()
            val stalledStarted = CompletableDeferred<Unit>()
            val release = CompletableDeferred<Unit>()
            val stalledReceived = Channel<Int>(Channel.UNLIMITED)
            val activeLatest = MutableStateFlow(0)
            val values = (1..32).map { 1000 + it }

            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    val stalled =
                        launch {
                            repository.statusStream().collect {
                                stalledStarted.complete(Unit)
                                release.await()
                                stalledReceived.send(it.tickCount)
                            }
                        }
                    val active =
                        launch {
                            repository.statusStream().collect { value -> activeLatest.update { value.tickCount } }
                        }
                    val socket = openedSocketChannel.receive()
                    while (!stalledStarted.isCompleted || activeLatest.value == 0) {
                        socket.send(FRAME_JSON)
                        delay(50)
                    }
                    // 止まった購読のバッファがあふれる量を流しても、他の購読は受信を続ける。
                    repeat(500) { socket.send(FRAME_JSON) }
                    socket.send(FRAME_JSON.replace("42", "999"))
                    activeLatest.first { it == 999 }
                    values.forEach { socket.send(FRAME_JSON.replace("42", "$it")) }
                    activeLatest.first { it == values.last() }
                    release.complete(Unit)
                    val resumed =
                        buildList {
                            while (lastOrNull() != values.last()) {
                                add(stalledReceived.receive())
                            }
                        }
                    assertEquals(values, resumed.filter { it in values })
                    stalled.cancelAndJoin()
                    active.cancelAndJoin()
                }
            }
        }

    @Test
    fun `IPの変更と解除に合わせて接続を切り替える`() =
        runTest {
            repeat(2) { server.enqueue(socketCapturingResponse()) }
            val repository = buildRepository()

            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    // 購読し直すと共有の停止・再開と競合するため、1本の購読を最後まで維持する。
                    val job = launch { repository.statusStream().collect {} }
                    fakeIpRepository.setIp("127.0.0.1")
                    val first = openedSocketChannel.receive()
                    fakeIpRepository.setIp(null)
                    assertEquals(first, disconnectedSocketChannel.receive())
                    fakeIpRepository.setIp("localhost")
                    openedSocketChannel.receive()
                    // 同じサーバーに届くため、Host ヘッダーで接続先が切り替わったことを確認する。
                    assertEquals("127.0.0.1:${server.port}", server.takeRequest().getHeader("Host"))
                    assertEquals("localhost:${server.port}", server.takeRequest().getHeader("Host"))
                    job.cancelAndJoin()
                }
            }
        }

    private fun socketCapturingResponse(): MockResponse =
        MockResponse().withWebSocketUpgrade(
            object : WebSocketListener() {
                override fun onOpen(
                    webSocket: WebSocket,
                    response: Response,
                ) {
                    openedSockets.add(webSocket)
                    openedSocketChannel.trySend(webSocket)
                }

                override fun onClosing(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String,
                ) {
                    disconnectedSocketChannel.trySend(webSocket)
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: Response?,
                ) {
                    disconnectedSocketChannel.trySend(webSocket)
                }
            },
        )

    @Test
    fun `isConnectedは常にfalseを返す`() =
        runTest {
            assertEquals(false, buildRepository().isConnected())
        }
}

private class FakeIracingStatusServerIpPreferencesRepository(
    initialIp: String?,
) : ServerIpPreferencesRepository {
    private val _ip = MutableStateFlow(initialIp)

    fun setIp(ip: String?) {
        _ip.value = ip
    }

    override fun serverIp(): Flow<String?> = _ip.asStateFlow()

    override suspend fun saveServerIp(ip: String) {
        _ip.value = ip
    }
}

private val FRAME_JSON =
    """
    {
      "isConnected": true,
      "tickCount": 42,
      "sessionState": "RACING",
      "isOnTrack": true,
      "isInGarage": false,
      "onPitRoad": false,
      "sessionFlags": 4,
      "unknown": 1
    }
    """.trimIndent()
