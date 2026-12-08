@file:Suppress("FunctionNaming")

package kurou.kodriver.core.acrwindowsdata.websocket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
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
import kotlin.test.assertFalse
import kotlin.test.assertNull

class WebSocketAcrWindowsVehicleRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var fakeIpRepository: FakeAcrVehicleServerIpPreferencesRepository

    @BeforeTest
    fun setUp() {
        server = MockWebServer()
        server.start()
        fakeIpRepository = FakeAcrVehicleServerIpPreferencesRepository(null)
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    private fun buildRepository() =
        WebSocketAcrWindowsVehicleRepository(
            serverIpRepository = fakeIpRepository,
            port = server.port,
            retryDelayMs = 0L,
        )

    @Test
    fun `ipがnullのときvehicleStreamは何もemitしない`() =
        runTest {
            val result =
                withTimeoutOrNull(300) {
                    buildRepository().vehicleStream().first()
                }
            assertNull(result)
        }

    @Test
    fun `接続確認は疎通確認を別で行うため常にfalseを返す`() =
        runTest {
            assertFalse(buildRepository().isConnected())
        }

    @Test
    fun `有効なJSONフレームを受信したときAcrWindowsVehicleDataをemitする`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send(VEHICLE_JSON)
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            fakeIpRepository.setIp("127.0.0.1")

            val result = buildRepository().vehicleStream().first()

            assertEquals(
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 81.5f,
                    engineRpm = 5000,
                    gear = 3,
                    brakeTemperatures = emptyMap(),
                    tyrePressures = emptyMap(),
                ),
                result,
            )
            assertEquals("/ws/acr_windows/vehicle", server.takeRequest().path)
        }
}

private class FakeAcrVehicleServerIpPreferencesRepository(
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

private const val VEHICLE_JSON =
    """{"isActive": true, "speedKmh": 81.5, "engineRpm": 5000, "gear": 3, "brakeTemperatures": {}, "tyrePressures": {}}"""
