@file:Suppress("FunctionNaming")

package kurou.kodriver.core.iracingwindowsdata.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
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

class WebSocketIracingWindowsStatusRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var fakeIpRepository: FakeIracingStatusServerIpPreferencesRepository

    @BeforeTest
    fun setUp() {
        server = MockWebServer()
        server.start()
        fakeIpRepository = FakeIracingStatusServerIpPreferencesRepository(null)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    private fun buildRepository() =
        WebSocketIracingWindowsStatusRepository(
            serverIpRepository = fakeIpRepository,
            port = server.port,
            retryDelayMs = 0L,
        )

    @Test
    fun `ipがnullのときstatusStreamは何もemitしない`() =
        runTest {
            val result =
                withTimeoutOrNull(300) {
                    buildRepository().statusStream().first()
                }
            assertNull(result)
        }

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
