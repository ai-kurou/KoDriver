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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withTimeout
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import kurou.kodriver.domain.usecase.ObserveLaunchedSimulatorUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LaunchedSimulatorRoutesTest {
    private val processRepository: SimulatorProcessRepository = mockk()

    @Test
    fun `起動を検出したシミュレーターのIDを起動のたびにJSON文字列で配信する`() =
        testApplication {
            every { processRepository.observeLaunchedSimulators() } returns
                flowOf(Simulator.AcrWindows, Simulator.AcrWindows, Simulator.LmuWindows)
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows = emptyLmuWindowsServerUseCases(),
                        aceWindows = emptyAceWindowsServerUseCases(),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        observeLaunchedSimulator = ObserveLaunchedSimulatorUseCase(processRepository),
                    ),
                )
            }
            val webSocketClient = client.config { install(WebSockets) }

            webSocketClient.webSocket("/ws/launched_simulator") {
                val messages =
                    List(3) { withTimeout(5_000) { (incoming.receive() as Frame.Text).readText() } }
                assertEquals(
                    listOf(
                        "\"${Simulator.AcrWindows.id}\"",
                        "\"${Simulator.AcrWindows.id}\"",
                        "\"${Simulator.LmuWindows.id}\"",
                    ),
                    messages,
                )
            }

            verify(exactly = 1) { processRepository.observeLaunchedSimulators() }
            confirmVerified(processRepository)
        }

    @Test
    fun `既定のUseCaseでは何も配信せずに接続が閉じられる`() =
        testApplication {
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows = emptyLmuWindowsServerUseCases(),
                        aceWindows = emptyAceWindowsServerUseCases(),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                    ),
                )
            }
            val webSocketClient = client.config { install(WebSockets) }

            webSocketClient.webSocket("/ws/launched_simulator") {
                assertNull(withTimeout(5_000) { incoming.receiveCatching().getOrNull() })
            }
        }
}
