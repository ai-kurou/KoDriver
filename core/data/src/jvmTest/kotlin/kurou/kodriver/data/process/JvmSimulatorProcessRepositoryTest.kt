package kurou.kodriver.data.process

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val INTERVAL_MS = 3_000L
private const val LMU = "le mans ultimate.exe"
private const val ACE = "assettocorsaevo.exe"
private const val ACR = "assettocorsarally.exe"
private const val IRACING = "iracingsim64dx11.exe"

@OptIn(ExperimentalCoroutinesApi::class)
class JvmSimulatorProcessRepositoryTest {
    private var running = emptySet<String>()
    private var pollCount = 0

    private fun repository(
        scope: CoroutineScope,
        runningProcessNames: () -> Set<String> = {
            pollCount++
            running
        },
    ) = JvmSimulatorProcessRepository(
        runningProcessNames = runningProcessNames,
        pollIntervalMillis = INTERVAL_MS,
        scope = scope,
    )

    private fun TestScope.nextPoll(names: Set<String>) {
        running = names
        advanceTimeBy(INTERVAL_MS)
        runCurrent()
    }

    @Test
    fun `購読開始時に起動済みのものは流さず起動と再起動だけ流す`() =
        runTest {
            running = setOf(LMU)
            val launched = mutableListOf<Simulator>()
            backgroundScope.launch { repository(backgroundScope).observeLaunchedSimulators().toList(launched) }
            runCurrent()

            nextPoll(setOf(LMU, ACE, ACR))
            nextPoll(setOf(ACE))
            nextPoll(setOf(ACE, LMU))

            assertEquals(listOf(Simulator.AceWindows, Simulator.AcrWindows, Simulator.LmuWindows), launched)
        }

    @Test
    fun `1回の取得で全シミュレーターの起動を検出しても取りこぼさない`() =
        runTest {
            val launched = mutableListOf<Simulator>()
            backgroundScope.launch { repository(backgroundScope).observeLaunchedSimulators().toList(launched) }
            runCurrent()

            nextPoll(setOf(LMU, ACE, ACR, IRACING))

            assertEquals(JvmSimulatorProcessRepository.SIMULATOR_PROCESS_NAMES.keys.toList(), launched)
        }

    @Test
    fun `複数の購読はポーリングを共有し、全購読の解除で止まって次の購読は起動済みを流さない`() =
        runTest {
            val repository = repository(backgroundScope)
            val first = mutableListOf<Simulator>()
            val second = mutableListOf<Simulator>()
            val firstJob = backgroundScope.launch { repository.observeLaunchedSimulators().toList(first) }
            runCurrent()
            nextPoll(setOf(LMU))

            val secondJob = backgroundScope.launch { repository.observeLaunchedSimulators().toList(second) }
            runCurrent()
            nextPoll(setOf(LMU, ACE))

            assertEquals(3, pollCount)
            assertEquals(listOf(Simulator.LmuWindows, Simulator.AceWindows), first)
            assertEquals(listOf(Simulator.AceWindows), second)

            firstJob.cancel()
            secondJob.cancel()
            runCurrent()
            nextPoll(setOf(LMU, ACE, ACR))
            assertEquals(3, pollCount)

            val third = mutableListOf<Simulator>()
            backgroundScope.launch { repository.observeLaunchedSimulators().toList(third) }
            runCurrent()
            nextPoll(setOf(LMU, ACE, ACR))

            assertEquals(5, pollCount)
            assertEquals(emptyList(), third)
        }

    @Test
    fun `受信が詰まった購読側があっても他の購読側には配信される`() =
        runTest {
            val repository = repository(backgroundScope)
            val received = Channel<Simulator>(Channel.UNLIMITED)
            val stalled = CompletableDeferred<Unit>()
            backgroundScope.launch {
                repository.observeLaunchedSimulators().collect {
                    stalled.complete(Unit)
                    awaitCancellation()
                }
            }
            backgroundScope.launch { repository.observeLaunchedSimulators().collect { received.send(it) } }
            runCurrent()
            val launchCount = 200

            repeat(launchCount) {
                nextPoll(setOf(LMU))
                nextPoll(emptySet())
            }

            assertTrue(stalled.isCompleted)
            repeat(launchCount) { assertEquals(Simulator.LmuWindows, received.tryReceive().getOrNull()) }
        }

    @Test
    fun `プロセス一覧の取得に失敗した回は読み飛ばし、続けて失敗しても1回だけ記録する`() =
        runTest {
            val error = SecurityException("denied")
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            mockkStatic(errorCapture)
            every { captureError(error) } returns Unit
            try {
                var failing = true
                val repository = repository(backgroundScope) { if (failing) throw error else running }
                val launched = mutableListOf<Simulator>()
                backgroundScope.launch { repository.observeLaunchedSimulators().toList(launched) }
                runCurrent()

                // 最初に取得できた回は比較の基準にする
                nextPoll(emptySet())
                failing = false
                nextPoll(setOf(LMU))
                failing = true
                nextPoll(setOf(LMU, ACE))
                nextPoll(setOf(LMU, ACE))
                failing = false
                nextPoll(setOf(LMU, ACE))

                assertEquals(listOf(Simulator.AceWindows), launched)
                verify(exactly = 2) { captureError(error) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `実機の実行中プロセス名を小文字のファイル名で取得でき_暫定のプロセス名は4つのシミュレーターに設定されている`() {
        assertTrue(listRunningProcessNames().isNotEmpty())
        assertEquals(4, JvmSimulatorProcessRepository.SIMULATOR_PROCESS_NAMES.size)
    }
}
