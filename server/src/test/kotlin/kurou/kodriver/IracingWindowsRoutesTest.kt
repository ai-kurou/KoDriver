package kurou.kodriver

import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.server.testing.testApplication
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsStatusUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsTelemetryUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class IracingWindowsRoutesTest {
    private val statusRepository: IracingWindowsStatusRepository = mockk()
    private val telemetryRepository: IracingWindowsTelemetryRepository = mockk()

    @Test
    fun `状態とテレメトリを同一値も含めて配信し送信間隔を空ける`() =
        testApplication {
            val status =
                IracingWindowsStatusData(
                    isConnected = true,
                    tickCount = 1234,
                    sessionState = IracingWindowsSessionState.RACING,
                    isOnTrack = true,
                    isInGarage = false,
                    onPitRoad = false,
                    sessionFlags = 0x10000,
                )
            val telemetry =
                IracingWindowsTelemetryData(
                    speedMetersPerSecond = 50f,
                    rpm = 6500f,
                    gear = 3,
                    lap = 4,
                    lapCompleted = 3,
                    lastLapTimeSeconds = 92.5f,
                    bestLapTimeSeconds = 91.5f,
                    fuelLevelLiters = 42.5f,
                    fuelLevelPercent = 0.425f,
                )
            // 接続にかかる時間を含めないよう、1件目を流した時点から2件目を受信するまでを測る。
            // 2件目は1件目をクライアントが受信してから流す。時間で待つと、遅い環境で2件が1件に潰れて受信が閉じられる。
            val statusFirstReceived = CompletableDeferred<Unit>()
            var statusFirstEmitted: TimeMark? = null
            every { statusRepository.statusStream() } returns
                flow {
                    statusFirstEmitted = TimeSource.Monotonic.markNow()
                    emit(status)
                    statusFirstReceived.await()
                    emit(status)
                }
            val telemetryFirstReceived = CompletableDeferred<Unit>()
            var telemetryFirstEmitted: TimeMark? = null
            every { telemetryRepository.telemetryStream() } returns
                flow {
                    telemetryFirstEmitted = TimeSource.Monotonic.markNow()
                    emit(telemetry)
                    telemetryFirstReceived.await()
                    emit(telemetry)
                }
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows = emptyLmuWindowsServerUseCases(),
                        aceWindows = emptyAceWindowsServerUseCases(),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows =
                            IracingWindowsServerUseCases(
                                ObserveIracingWindowsStatusUseCase(statusRepository),
                                ObserveIracingWindowsTelemetryUseCase(telemetryRepository),
                            ),
                    ),
                )
            }
            val webSocketClient = client.config { install(WebSockets) }

            webSocketClient.webSocket("/ws/iracing_windows/status") {
                repeat(2) {
                    val message = withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals(status, serverJson.decodeFromString<IracingWindowsStatusData>(message))
                    statusFirstReceived.complete(Unit)
                }
                assertTrue(assertNotNull(statusFirstEmitted).elapsedNow() >= 100.milliseconds)
            }
            webSocketClient.webSocket("/ws/iracing_windows/telemetry") {
                repeat(2) {
                    val message = withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals(telemetry, serverJson.decodeFromString<IracingWindowsTelemetryData>(message))
                    telemetryFirstReceived.complete(Unit)
                }
                assertTrue(assertNotNull(telemetryFirstEmitted).elapsedNow() >= 100.milliseconds)
            }

            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { telemetryRepository.telemetryStream() }
            confirmVerified(statusRepository, telemetryRepository)
        }
}
