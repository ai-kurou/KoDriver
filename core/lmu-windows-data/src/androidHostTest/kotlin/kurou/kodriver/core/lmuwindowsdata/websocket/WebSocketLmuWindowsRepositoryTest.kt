@file:Suppress("FunctionNaming")

package kurou.kodriver.core.lmuwindowsdata.websocket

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
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WebSocketLmuWindowsRepositoryTest {
    private val server = MockWebServer()
    private val fakeIpRepository = FakeServerIpPreferencesRepositoryForTelemetry(null)

    private val telemetryResponses = LinkedBlockingQueue<MockResponse>()
    private val openedSockets = CopyOnWriteArrayList<WebSocket>()
    private val openedSocketChannel = Channel<WebSocket>(Channel.UNLIMITED)
    private val disconnectedSocketChannel = Channel<WebSocket>(Channel.UNLIMITED)

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @BeforeTest
    fun setUp() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse =
                    when (request.path) {
                        "/ws/lmu_windows/telemetry" -> {
                            telemetryResponses.poll(1, TimeUnit.SECONDS) ?: MockResponse().setResponseCode(404)
                        }

                        else -> {
                            MockResponse().setResponseCode(404)
                        }
                    }
            }
        server.start()
    }

    @AfterTest
    fun tearDown() {
        repositoryScope.cancel()
        openedSockets.forEach { it.close(1000, "done") }
        server.shutdown()
    }

    private fun buildRepository(currentTimeMs: () -> Long = System::currentTimeMillis) =
        WebSocketLmuWindowsRepository(
            serverIpRepository = fakeIpRepository,
            scope = repositoryScope,
            port = server.port,
            retryDelayMs = 3_000L,
            currentTimeMs = currentTimeMs,
        )

    @Test
    fun `有効なJSONフレームを受信したとき全フィールドを復元する`() =
        runTest {
            telemetryResponses.add(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send(TELEMETRY_JSON)
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            fakeIpRepository.setIp("127.0.0.1")

            val result = buildRepository(currentTimeMs = { 1234L }).telemetryStream().first()

            assertEquals(60_000L, result.timing.bestLapTimeMs)
            assertEquals(2, result.timing.currentLap)
            val expected =
                TELEMETRY_JSON_FORMAT.decodeFromString<LmuWindowsTelemetryData>(TELEMETRY_JSON)
            assertEquals(expected.copy(fuel = result.fuel), result)
            assertEquals(expected.fuel.copy(receivedAtMs = result.fuel.receivedAtMs), result.fuel)
            assertEquals(1234L, result.fuel.receivedAtMs)
            assertEquals("/ws/lmu_windows/telemetry", server.takeRequest(1, TimeUnit.SECONDS)?.path)
        }

    @Test
    fun `IPがnullになるとemitが止まり再設定すると再接続してデータをemitする`() =
        runTest {
            repeat(2) { telemetryResponses.add(socketCapturingResponse()) }
            val repository = buildRepository()
            val results = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)

            // 購読し直すと共有の停止・再開と競合するため、1本の購読を最後まで維持する。
            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    val job = launch { repository.telemetryStream().collect { results.send(it) } }
                    assertNull(withTimeoutOrNull(300) { results.receive() })
                    assertEquals(0, server.requestCount)

                    fakeIpRepository.setIp("127.0.0.1")
                    val socket = openedSocketChannel.receive()
                    socket.send(TELEMETRY_JSON)
                    assertEquals(123456L, results.receive().timestampMs)

                    fakeIpRepository.setIp(null)
                    assertEquals(socket, disconnectedSocketChannel.receive())

                    fakeIpRepository.setIp("127.0.0.1")
                    openedSocketChannel.receive().send(TELEMETRY_JSON.replace("123456", "999999"))
                    assertEquals(999999L, results.receive().timestampMs)
                    job.cancelAndJoin()
                }
            }
        }

    @Test
    fun `IP変更で全テレメトリの接続を切り替える`() =
        runTest {
            repeat(2) { telemetryResponses.add(webSocketResponse(TELEMETRY_JSON)) }
            fakeIpRepository.setIp("127.0.0.1")
            val results = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val job =
                launch(Dispatchers.IO) {
                    buildRepository().telemetryStream().collect { results.send(it) }
                }
            try {
                withContext(Dispatchers.IO) {
                    withTimeout(5_000) {
                        assertEquals(123456L, results.receive().timestampMs)
                        assertEquals("/ws/lmu_windows/telemetry", server.takeRequest(1, TimeUnit.SECONDS)?.path)
                        fakeIpRepository.setIp("localhost")
                        assertEquals(123456L, results.receive().timestampMs)
                        assertEquals("/ws/lmu_windows/telemetry", server.takeRequest(1, TimeUnit.SECONDS)?.path)
                    }
                }
            } finally {
                job.cancel()
            }
        }

    @Test
    fun `受信が止まると燃料が失効し再受信で回復する`() =
        runTest {
            val sockets = Channel<WebSocket>(Channel.UNLIMITED)
            var currentTimeMs = 1_000L
            telemetryResponses.add(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            openedSockets.add(webSocket)
                            sockets.trySend(webSocket)
                        }
                    },
                ),
            )
            fakeIpRepository.setIp("127.0.0.1")
            val results = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val job =
                launch(Dispatchers.IO) {
                    buildRepository(currentTimeMs = { currentTimeMs++ })
                        .telemetryStream()
                        .collect { results.send(it) }
                }
            try {
                withContext(Dispatchers.IO) {
                    withTimeout(15_000) {
                        val socket = sockets.receive()
                        socket.send(TELEMETRY_JSON)
                        val received = results.receive()
                        assertEquals(1_000L, received.fuel.receivedAtMs)
                        val expired = results.receive()
                        assertEquals(0.0, expired.fuel.capacityLiters.value)
                        assertNull(expired.fuel.receivedAtMs)
                        assertEquals(received.copy(fuel = expired.fuel), expired)
                        socket.send(TELEMETRY_JSON)
                        val restored = results.receive()
                        assertEquals(100.0, restored.fuel.capacityLiters.value)
                        assertEquals(1_001L, restored.fuel.receivedAtMs)
                    }
                }
            } finally {
                job.cancel()
            }
        }

    @Test
    fun `複数の購読は1本の接続を共有し全購読の解除後は再接続する`() =
        runTest {
            repeat(2) { telemetryResponses.add(socketCapturingResponse()) }
            fakeIpRepository.setIp("127.0.0.1")
            val repository = buildRepository()
            val first = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val second = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)

            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    val firstJob = launch { repository.telemetryStream().collect { first.send(it) } }
                    val secondJob = launch { repository.telemetryStream().collect { second.send(it) } }
                    val socket = openedSocketChannel.receive()
                    // 後からの購読に過去の値は流れないため、両方に届くまで送り直す。
                    val sender =
                        launch {
                            while (true) {
                                socket.send(TELEMETRY_JSON)
                                delay(50)
                            }
                        }
                    assertEquals(123456L, first.receive().timestampMs)
                    assertEquals(123456L, second.receive().timestampMs)
                    assertEquals(1, server.requestCount)
                    sender.cancelAndJoin()
                    firstJob.cancelAndJoin()
                    secondJob.cancelAndJoin()

                    // 再購読の前に、全購読の解除で最初の接続が切断されることを確認する。
                    assertEquals(socket, disconnectedSocketChannel.receive())

                    val resubscribed = launch { repository.telemetryStream().collect {} }
                    openedSocketChannel.receive()
                    assertEquals(2, server.requestCount)
                    resubscribed.cancelAndJoin()
                }
            }
        }

    @Test
    fun `処理が止まった購読があっても他の購読は受信を続け止まった購読も直近の値を取りこぼさない`() =
        runTest {
            telemetryResponses.add(socketCapturingResponse())
            fakeIpRepository.setIp("127.0.0.1")
            val repository = buildRepository()
            val stalledStarted = CompletableDeferred<Unit>()
            val release = CompletableDeferred<Unit>()
            val stalledReceived = Channel<Long>(Channel.UNLIMITED)
            val activeLatest = MutableStateFlow(0L)
            val values = (1..32).map { 1000L + it }

            withContext(Dispatchers.IO) {
                withTimeout(10_000) {
                    val stalled =
                        launch {
                            repository.telemetryStream().collect {
                                stalledStarted.complete(Unit)
                                release.await()
                                stalledReceived.send(it.timestampMs)
                            }
                        }
                    val active =
                        launch {
                            repository.telemetryStream().collect { value -> activeLatest.update { value.timestampMs } }
                        }
                    val socket = openedSocketChannel.receive()
                    while (!stalledStarted.isCompleted || activeLatest.value == 0L) {
                        socket.send(TELEMETRY_JSON)
                        delay(50)
                    }
                    // 止まった購読のバッファがあふれる量を流しても、他の購読は受信を続ける。
                    repeat(500) { socket.send(TELEMETRY_JSON) }
                    socket.send(TELEMETRY_JSON.replace("123456", "999"))
                    activeLatest.first { it == 999L }
                    values.forEach { socket.send(TELEMETRY_JSON.replace("123456", "$it")) }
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

    private fun webSocketResponse(json: String): MockResponse =
        MockResponse().withWebSocketUpgrade(
            object : WebSocketListener() {
                override fun onOpen(
                    webSocket: WebSocket,
                    response: Response,
                ) {
                    openedSockets.add(webSocket)
                    webSocket.send(json)
                }
            },
        )

    @Test
    fun `isConnectedは常にfalseを返す`() =
        runTest {
            assertEquals(false, buildRepository().isConnected())
        }

    @Test
    fun `disconnectは何もしない`() =
        runTest {
            buildRepository().disconnect()
        }
}

private class FakeServerIpPreferencesRepositoryForTelemetry(
    initialIp: String?,
) : ServerIpPreferencesRepository {
    private val _ip = MutableStateFlow(initialIp)

    fun setIp(ip: String?) {
        _ip.update { ip }
    }

    override fun serverIp(): Flow<String?> = _ip.asStateFlow()

    override suspend fun saveServerIp(ip: String) {
        _ip.update { ip }
    }
}

private val TELEMETRY_JSON_FORMAT = Json { ignoreUnknownKeys = true }

private val TELEMETRY_JSON =
    """
    {
        "timestampMs": 123456,
        "engine": {"rpm": 6500.0, "maxRpm": 9000.0, "gear": 4},
        "inputs": {"throttle": 0.8, "brake": 0.2, "clutch": 0.1, "steering": -0.3},
        "tyres": {"wheels": {
            "FRONT_LEFT": {
                "surfaceTemperature": 91.0, "carcassTemperature": 85.0,
                "brakeTemperature": 400.0, "pressureKpa": 180.0, "wear": 0.9
            }
        }},
        "fuel": {"currentLiters": 42.0, "capacityLiters": 100.0, "receivedAtMs": 1},
        "timing": {
            "currentLapTimeMs": 30000, "lastLapTimeMs": 61000, "bestLapTimeMs": 60000,
            "sector1Ms": 20000, "sector1And2Ms": 40000, "currentLap": 2, "maxLaps": 10
        },
        "vehicle": {
            "localVelocityX": 1.0, "localVelocityY": 2.0, "localVelocityZ": 50.0,
            "positionX": 100.0, "positionY": 200.0, "positionZ": 300.0
        },
        "futureField": true
    }
    """.trimIndent()
