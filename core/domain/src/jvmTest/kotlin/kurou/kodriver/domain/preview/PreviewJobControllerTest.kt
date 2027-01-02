package kurou.kodriver.domain.preview

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.captureError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PreviewJobControllerTest {
    @Test
    fun `activateを呼ぶまで停止中で完了後に停止中へ戻る`() =
        runTest {
            val controller = PreviewJobController<String?>(backgroundScope, idle = null)
            val ready = CompletableDeferred<Unit>()
            val finish = CompletableDeferred<Unit>()

            controller.toggle("a") { activate ->
                ready.await()
                activate()
                finish.await()
            }
            runCurrent()
            assertNull(controller.state.value)
            ready.complete(Unit)
            runCurrent()
            assertEquals("a", controller.state.value)
            finish.complete(Unit)
            runCurrent()
            assertNull(controller.state.value)
        }

    @Test
    fun `同じ対象の再押しは停止し別の対象は切り替える`() =
        runTest {
            val controller = PreviewJobController<String?>(backgroundScope, idle = null)
            val jobs = mutableListOf<Job>()
            val preview: suspend (() -> Unit) -> Unit = { activate ->
                jobs += currentCoroutineContext()[Job]!!
                activate()
                CompletableDeferred<Unit>().await()
            }

            controller.toggle("a", preview = preview)
            runCurrent()
            controller.toggle("b", preview = preview)
            runCurrent()
            assertTrue(jobs[0].isCancelled)
            assertEquals("b", controller.state.value)
            controller.toggle("b", preview = preview)
            runCurrent()

            assertTrue(jobs[1].isCancelled)
            assertNull(controller.state.value)
            assertEquals(2, jobs.size)
        }

    @Test
    fun `要求時点で試聴中にする場合は開始待ちでも停止できる`() =
        runTest {
            val controller = PreviewJobController(backgroundScope, idle = false)
            var started = 0
            val preview: suspend (() -> Unit) -> Unit = { started++ }

            controller.toggle(true, activateOnRequest = true, preview = preview)
            assertTrue(controller.state.value)
            controller.toggle(true, activateOnRequest = true, preview = preview)
            runCurrent()

            assertEquals(false, controller.state.value)
            assertEquals(0, started)
        }

    @Test
    fun `停止した古い試聴の終了は新しい試聴状態を消さない`() =
        runTest {
            val controller = PreviewJobController(backgroundScope, idle = false)
            val oldFinish = CompletableDeferred<Unit>()

            controller.toggle(true) { activate ->
                activate()
                // キャンセルに協調しない外部処理が、停止と再開の後に終了する状況を再現する。
                withContext(NonCancellable) { oldFinish.await() }
            }
            runCurrent()
            controller.stop()
            controller.toggle(true, activateOnRequest = true) { CompletableDeferred<Unit>().await() }
            runCurrent()
            oldFinish.complete(Unit)
            runCurrent()

            assertTrue(controller.state.value)
        }

    @Test
    fun `失敗は記録しキャンセルは記録せずどちらも停止中へ戻る`() =
        runTest {
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            val failure = IllegalStateException("失敗")
            mockkStatic(errorCapture)
            try {
                every { captureError(failure) } returns Unit
                val controller = PreviewJobController(backgroundScope, idle = false)

                controller.toggle(true, activateOnRequest = true) { throw failure }
                runCurrent()
                assertEquals(false, controller.state.value)
                controller.toggle(true, activateOnRequest = true) { throw CancellationException("キャンセル") }
                runCurrent()
                assertEquals(false, controller.state.value)

                verify(exactly = 1) { captureError(failure) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }
}
