@file:Suppress("FunctionNaming")

package kurou.kodriver.data.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.model.Simulator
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

class WebSocketSimulatorProcessRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var fakeIpRepository: FakeServerIpPreferencesRepository

    @BeforeTest
    fun setUp() {
        server = MockWebServer()
        server.start()
        fakeIpRepository = FakeServerIpPreferencesRepository(null)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    private fun buildRepository() =
        WebSocketSimulatorProcessRepository(
            serverIpRepository = fakeIpRepository,
            port = server.port,
            retryDelayMs = 0L,
        )

    @Test
    fun `ipがnullのときは何もemitしない`() =
        runTest {
            val result = withTimeoutOrNull(300) { buildRepository().observeLaunchedSimulators().toList() }

            assertNull(result)
        }

    @Test
    fun `受信したIDをSimulatorに変換して順に流し未知のIDは無視する`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send("\"${Simulator.AcrWindows.id}\"")
                            webSocket.send("\"unknown_simulator\"")
                            webSocket.send("\"${Simulator.LmuWindows.id}\"")
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            fakeIpRepository.setIp("127.0.0.1")

            val result = buildRepository().observeLaunchedSimulators().take(2).toList()

            assertEquals(listOf(Simulator.AcrWindows, Simulator.LmuWindows), result)
            assertEquals("/ws/launched_simulator", server.takeRequest().path)
        }
}

private class FakeServerIpPreferencesRepository(
    initialIp: String?,
) : ServerIpPreferencesRepository {
    private val ip = MutableStateFlow(initialIp)

    fun setIp(value: String?) {
        ip.value = value
    }

    override fun serverIp(): Flow<String?> = ip.asStateFlow()

    override suspend fun saveServerIp(ip: String) {
        this.ip.value = ip
    }
}
