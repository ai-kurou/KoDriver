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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withTimeout
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStatusUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsVehicleUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class AcrWindowsRoutesTest {
    private val vehicleRepository: AcrWindowsVehicleRepository = mockk()
    private val statusRepository: AcrWindowsStatusRepository = mockk()
    private val stageProgressRepository: AcrWindowsStageProgressRepository = mockk()

    @Test
    fun `車両の状態とステータスとステージ進捗を同一値も含めて配信し車両とステージ進捗は送信間隔を空ける`() =
        testApplication {
            val vehicle =
                AcrWindowsVehicleData(
                    isActive = true,
                    speedKmh = 81.5f,
                    engineRpm = 5000,
                    gear = 3,
                    brakeTemperatures = emptyMap(),
                    tyrePressures = emptyMap(),
                )
            val status = AcrWindowsStatusData(AcrWindowsStatusType.LIVE)
            // 接続にかかる時間を含めないよう、1件目を流した時点から2件目を受信するまでを測る。
            // 2件目は1件目をクライアントが受信してから流す。時間で待つと、遅い環境で2件が1件に潰れて受信が閉じられる。
            val vehicleFirstReceived = CompletableDeferred<Unit>()
            var firstEmitted: TimeMark? = null
            every { vehicleRepository.vehicleStream() } returns
                flow {
                    firstEmitted = TimeSource.Monotonic.markNow()
                    emit(vehicle)
                    vehicleFirstReceived.await()
                    emit(vehicle)
                }
            val progress = AcrWindowsStageProgressData(1200.5f, 5400f)
            val progressFirstReceived = CompletableDeferred<Unit>()
            var progressFirstEmitted: TimeMark? = null
            every { stageProgressRepository.stageProgressStream() } returns
                flow {
                    progressFirstEmitted = TimeSource.Monotonic.markNow()
                    emit(progress)
                    progressFirstReceived.await()
                    emit(progress)
                }
            every { statusRepository.statusStream() } returns flowOf(status, status)
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows = emptyLmuWindowsServerUseCases(),
                        aceWindows = emptyAceWindowsServerUseCases(),
                        acrWindows =
                            AcrWindowsServerUseCases(
                                ObserveAcrWindowsVehicleUseCase(vehicleRepository),
                                ObserveAcrWindowsStatusUseCase(statusRepository),
                                ObserveAcrWindowsStageProgressUseCase(stageProgressRepository),
                            ),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                    ),
                )
            }
            val webSocketClient = client.config { install(WebSockets) }

            webSocketClient.webSocket("/ws/acr_windows/vehicle") {
                repeat(2) {
                    val message = withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals(vehicle, serverJson.decodeFromString<AcrWindowsVehicleData>(message))
                    vehicleFirstReceived.complete(Unit)
                }
                assertTrue(assertNotNull(firstEmitted).elapsedNow() >= 100.milliseconds)
            }
            webSocketClient.webSocket("/ws/acr_windows/stage_progress") {
                repeat(2) {
                    val message = withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals(progress, serverJson.decodeFromString<AcrWindowsStageProgressData>(message))
                    progressFirstReceived.complete(Unit)
                }
                assertTrue(assertNotNull(progressFirstEmitted).elapsedNow() >= 100.milliseconds)
            }
            webSocketClient.webSocket("/ws/acr_windows/status") {
                repeat(2) {
                    val message = withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals("""{"status":"LIVE"}""", message)
                }
            }

            verify(exactly = 1) { vehicleRepository.vehicleStream() }
            verify(exactly = 1) { statusRepository.statusStream() }
            verify(exactly = 1) { stageProgressRepository.stageProgressStream() }
            confirmVerified(vehicleRepository, statusRepository, stageProgressRepository)
        }
}
