@file:Suppress("FunctionNaming")

package kurou.kodriver.core.iracingwindowsdata.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.serverconnection.repository.ServerIpPreferencesRepository
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WebSocketIracingWindowsTelemetryRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var fakeIpRepository: FakeIracingTelemetryServerIpPreferencesRepository

    @BeforeTest
    fun setUp() {
        server = MockWebServer()
        server.start()
        fakeIpRepository = FakeIracingTelemetryServerIpPreferencesRepository(null)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    private fun buildRepository() =
        WebSocketIracingWindowsTelemetryRepository(
            serverIpRepository = fakeIpRepository,
            port = server.port,
            retryDelayMs = 0L,
        )

    @Test
    fun `ipがnullのときtelemetryStreamは何もemitしない`() =
        runTest {
            val result =
                withTimeoutOrNull(300) {
                    buildRepository().telemetryStream().first()
                }
            assertNull(result)
        }

    @Test
    fun `有効なJSONフレームを受信したときIracingWindowsTelemetryDataをemitする`() =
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

            val result = buildRepository().telemetryStream().first()

            assertEquals(3, result.gear)
            assertEquals(true, result.speedMetersPerSecond.isNaN())
            assertEquals("/ws/iracing_windows/telemetry", server.takeRequest().path)
        }
}

private class FakeIracingTelemetryServerIpPreferencesRepository(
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
      "speedMetersPerSecond": NaN,
      "rpm": 7000.5,
      "gear": 3,
      "lap": 2,
      "lapCompleted": 1,
      "lastLapTimeSeconds": -1.0,
      "bestLapTimeSeconds": 90.5,
      "fuelLevelLiters": 40.0,
      "fuelLevelPercent": 0.5
    }
    """.trimIndent()
