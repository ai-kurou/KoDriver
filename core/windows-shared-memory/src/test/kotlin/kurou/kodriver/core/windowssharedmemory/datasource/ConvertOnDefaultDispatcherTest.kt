package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConvertOnDefaultDispatcherTest {
    @Test
    fun `変換結果を順番どおりに配信する`() =
        runTest {
            val converted = flow { repeat(3) { emit(it) } }.map { it * 10 }.convertOnDefaultDispatcher()

            assertEquals(listOf(0, 10, 20), converted.toList())
        }

    @Test
    fun `受け手が止まっている間は上流の値を滞留させない`() =
        runTest {
            val produced = AtomicInteger()
            val release = CompletableDeferred<Unit>()
            val converted =
                flow {
                    repeat(100) {
                        produced.incrementAndGet()
                        emit(it)
                    }
                }.convertOnDefaultDispatcher()

            val job = launch { converted.collect { release.await() } }
            // 実時間で待ち、上流が進めるところまで進ませる。
            withContext(Dispatchers.Default) { withTimeoutOrNull(200) { release.await() } }

            // 受け手が処理中の1件と、受け渡し待ちの1件だけが生成される。
            assertTrue(produced.get() <= 2, "produced=${produced.get()}")
            job.cancel()
        }
}
