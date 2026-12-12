package kurou.kodriver

import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.server.application.install
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import io.ktor.server.websocket.WebSockets as ServerWebSockets

class TelemetryWebSocketTest {
    @Test
    fun `Originなしの接続ではdistinct有効時に連続する同一値を一度だけ送信する`() =
        testApplication {
            application {
                install(ServerWebSockets)
                routing {
                    telemetryWebSocket(
                        feature = KoDriverServerFeature.FLAGS,
                        simulator = Simulator.LmuWindows,
                    ) {
                        flowOf(1, 1, 2)
                    }
                }
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/flags") {
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals("1", first)
                    assertEquals("2", second)
                }
        }

    @Test
    fun `distinct無効時は連続する同一値も送信する`() =
        testApplication {
            application {
                install(ServerWebSockets)
                routing {
                    telemetryWebSocket(
                        feature = KoDriverServerFeature.FLAGS,
                        simulator = Simulator.LmuWindows,
                        distinct = false,
                    ) {
                        flowOf(1, 1)
                    }
                }
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/flags") {
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals("1", first)
                    assertEquals("1", second)
                }
        }

    @Test
    fun `送信間隔の下限を指定すると待機中の古い値を捨てて最新値だけを送信する`() =
        testApplication {
            // 2・3件目は1件目をクライアントが受信してから流す。時間で待つと、遅い環境では1件目も潰れて2回目の受信が閉じられる。
            val firstReceived = CompletableDeferred<Unit>()
            application {
                install(ServerWebSockets)
                routing {
                    telemetryWebSocket(
                        feature = KoDriverServerFeature.FLAGS,
                        simulator = Simulator.LmuWindows,
                        distinct = false,
                        minSendInterval = 100.milliseconds,
                    ) {
                        flow {
                            emit(1)
                            firstReceived.await()
                            emit(2)
                            emit(3)
                        }
                    }
                }
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/flags") {
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    firstReceived.complete(Unit)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals("1", first)
                    assertEquals("3", second)
                }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `limitSendRateは25ms間隔の入力を100ms間隔の最新値にして最後の値も流す`() =
        runTest {
            val source =
                flow {
                    for (value in 0..9) {
                        emit(value)
                        delay(25)
                    }
                }

            val actual =
                source
                    .limitSendRate(100.milliseconds)
                    .map { currentTime to it }
                    .toList()

            assertEquals(listOf(0L to 0, 100L to 3, 200L to 7, 300L to 9), actual)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `limitSendRateは下限より遅い入力を遅らせず同一値も流す`() =
        runTest {
            val source =
                flow {
                    emit(1)
                    delay(150)
                    emit(1)
                }

            val actual =
                source
                    .limitSendRate(100.milliseconds)
                    .map { currentTime to it }
                    .toList()

            assertEquals(listOf(0L to 1, 150L to 1), actual)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `送信が詰まっても上流を止めず直近の値を残して古い値を捨てる`() =
        runTest {
            val resume = CompletableDeferred<Unit>()
            var emittedCount = 0
            val source =
                flow {
                    for (value in 0 until 1_000) {
                        emit(value)
                        emittedCount++
                        yield()
                    }
                }

            val received = mutableListOf<Int>()
            val job =
                launch {
                    source.decoupleFromSender(Duration.ZERO).collect {
                        received += it
                        resume.await()
                    }
                }
            advanceUntilIdle()
            assertEquals(1_000, emittedCount)

            resume.complete(Unit)
            job.join()
            assertEquals(listOf(0) + (936 until 1_000).toList(), received)
        }
}
