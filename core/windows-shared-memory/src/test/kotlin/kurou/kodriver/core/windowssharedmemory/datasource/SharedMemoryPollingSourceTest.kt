package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharedMemoryPollingSourceTest {
    private fun makeSource(
        reader: FakeSharedMemoryReader,
        pollingIntervalMs: Long = 1L,
        reconnectIntervalMs: Long = 1L,
    ) = SharedMemoryPollingSource(
        reader = reader,
        pollingIntervalMs = { pollingIntervalMs },
        reconnectIntervalMs = reconnectIntervalMs,
        changeKey = { it.getInt(0) },
        scope = CoroutineScope(SupervisorJob()),
    )

    @Test
    fun `sampledFlow は reader が開いている間だけ読み取った値を配信し、reader を開かない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = false)
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { makeSource(reader).sampledFlow(1L) { it.getInt(0) }.collect { values.add(it) } }

            withTimeout(5_000) { while (reader.isOpenCount.get() < 100) delay(1) }
            assertTrue(values.isEmpty())
            assertTrue(!reader.isOpen())
            reader.value = 7
            reader.open()
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }
            job.cancelAndJoin()

            assertEquals(7, values.first())
        }

    @Test
    fun `ポーリング間隔の変更は購読し直さずに反映される`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val intervalReadCount = AtomicInteger()
            val source =
                SharedMemoryPollingSource(
                    reader = reader,
                    // 2回目の待機から長くする。
                    pollingIntervalMs = { if (intervalReadCount.incrementAndGet() == 1) 1L else 60_000L },
                    reconnectIntervalMs = 1L,
                    changeKey = { it.getInt(0) },
                    scope = CoroutineScope(SupervisorJob()),
                )

            val job = launch { source.bufferFlow.collect {} }
            withTimeout(5_000) { while (intervalReadCount.get() < 2) delay(1) }
            delay(50)
            job.cancelAndJoin()

            assertEquals(2, intervalReadCount.get())
        }

    @Test
    fun `書き込みと重なったコピーは配信せず次のポーリングで読み直す`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val checkCount = AtomicInteger()
            val source =
                SharedMemoryPollingSource(
                    reader = reader,
                    pollingIntervalMs = { 1L },
                    reconnectIntervalMs = 1L,
                    changeKey = { it.getInt(0) },
                    scope = CoroutineScope(SupervisorJob()),
                    // 1回目のコピーだけ重なったことにする。
                    isCopyConsistent = { _, _ -> checkCount.incrementAndGet() > 1 },
                )

            withTimeout(5_000) { source.bufferFlow.first() }

            assertEquals(2, checkCount.get())
        }

    @Test
    fun `open 成功後に bufferFlow がバッファを emit する`() =
        runBlocking<Unit> {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            source.bufferFlow.first()
        }

    @Test
    fun `open 失敗中は bufferFlow が emit しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = false, openResult = false)
            val source = makeSource(reader)
            var emitCount = 0

            val job = launch { source.bufferFlow.collect { emitCount++ } }
            withTimeout(5_000) { while (reader.openCount.get() < 100) delay(1) }
            job.cancelAndJoin()

            assertTrue(emitCount == 0)
        }

    @Test
    fun `bufferFlow がキャンセルされると reader の close が呼ばれる`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            val job = launch { source.bufferFlow.collect { } }
            awaitReads(reader, 1)
            job.cancelAndJoin()
            // WhileSubscribed が IO スレッドへ cancellation を伝播するまで待機
            withTimeout(5_000) { while (!reader.closeCalled) delay(1) }

            assertTrue(reader.closeCalled)
        }

    @Test
    fun `判定値が同じ間はポーリングを続けても再配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { source.bufferFlow.collect { values.add(it.getInt(0)) } }

            // 読み取り回数だけでは受信を保証できないため、値が届くのを待つ。
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }
            awaitReads(reader, 5)

            assertEquals(listOf(0), values.toList())
            reader.value = 1
            withTimeout(5_000) { while (values.size < 2) delay(1) }
            awaitReads(reader, 5)
            job.cancelAndJoin()
            assertEquals(listOf(0, 1), values.toList())
        }

    @Test
    fun `判定値の確認後にコピーまでで値が変わった場合はコピーした値を基準にする`() =
        runBlocking {
            // 1回目の読み取りでは確認時に 0、コピー時に 1 になる。
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val keys = CopyOnWriteArrayList<Int>()
            val source =
                SharedMemoryPollingSource(
                    reader = reader,
                    pollingIntervalMs = { 1L },
                    reconnectIntervalMs = 1L,
                    changeKey = { buffer ->
                        val key = buffer.getInt(0)
                        if (keys.isEmpty()) {
                            buffer.putInt(0, 1)
                            reader.value = 1
                        }
                        keys.add(key)
                        key
                    },
                    scope = CoroutineScope(SupervisorJob()),
                )
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { source.bufferFlow.collect { values.add(it.getInt(0)) } }

            // 読み取り回数だけでは受信を保証できないため、値が届くのを待つ。
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }
            awaitReads(reader, 5)
            job.cancelAndJoin()

            assertEquals(listOf(1), values.toList())
        }

    @Test
    fun `値が変わらない間に後から購読しても最後のバッファを受け取る`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val job = launch { source.bufferFlow.collect { } }
            awaitReads(reader, 5)

            val late = withTimeout(5_000) { source.bufferFlow.first() }
            job.cancelAndJoin()

            assertEquals(0, late.getInt(0))
        }

    @Test
    fun `読み取れなくなった後に後から購読しても切断前のバッファは届かず復帰後に再配信する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { source.bufferFlow.collect { values.add(it.getInt(0)) } }
            awaitReads(reader, 2)

            reader.returnNullBuffer = true
            // 保持値の置き換えは配信側へ非同期に伝わるため、届かなくなるまで待つ。
            withTimeout(5_000) {
                while (withTimeoutOrNull(50) { source.bufferFlow.first() } != null) delay(1)
            }
            awaitReads(reader, 5)
            assertNull(withTimeoutOrNull(50) { source.bufferFlow.first() })

            reader.returnNullBuffer = false
            withTimeout(5_000) { while (values.size < 2) delay(1) }
            job.cancelAndJoin()
            assertEquals(listOf(0, 0), values.toList())
        }

    @Test
    fun `全購読の解除後に再購読すると解除前のバッファではなく現在の値を受け取る`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            assertEquals(0, withTimeout(5_000) { source.bufferFlow.first() }.getInt(0))
            withTimeout(5_000) { while (!reader.closeCalled) delay(1) }

            reader.value = 1

            assertEquals(1, withTimeout(5_000) { source.bufferFlow.first() }.getInt(0))
        }

    @Test
    fun `停止の完了前に購読しても解除前のバッファは届かない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val closeGate = CountDownLatch(1)
            // close を止めることで、停止が完了せず保持値がまだ破棄されていない状態を作る。
            reader.onClose = { closeGate.await(5, TimeUnit.SECONDS) }
            withTimeout(5_000) { source.bufferFlow.first() }
            withTimeout(5_000) { while (!reader.closeCalled) delay(1) }

            val received = withTimeoutOrNull(100) { source.bufferFlow.first() }
            closeGate.countDown()

            assertNull(received)
        }

    @Test
    fun `sharedMappedFlow は購読が複数でも変換を1回だけ実行する`() =
        runBlocking {
            val source = makeSource(FakeSharedMemoryReader(initialOpen = true))
            val transformCount = AtomicInteger(0)
            val mapped = source.sharedMappedFlow { "value-${transformCount.incrementAndGet()}" }
            val values = CopyOnWriteArrayList<String>()
            val job = launch { mapped.collect { values.add(it) } }
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }

            val late = withTimeout(5_000) { mapped.first() }
            job.cancelAndJoin()

            assertEquals("value-1", late)
            assertEquals(1, transformCount.get())
        }

    @Test
    fun `sharedMappedFlow は変換結果が null の場合は配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val mapped = source.sharedMappedFlow { buffer -> buffer.getInt(0).takeIf { it > 0 } }
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { mapped.collect { values.add(it) } }
            awaitReads(reader, 5)

            reader.value = 1
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }
            job.cancelAndJoin()

            assertEquals(listOf(1), values.toList())
        }

    @Test
    fun `sharedMappedFlow は変換の例外を購読側へ送出する`() =
        runBlocking {
            val source = makeSource(FakeSharedMemoryReader(initialOpen = true))
            val mapped = source.sharedMappedFlow<Int> { error("変換失敗") }

            val failure = withTimeout(5_000) { runCatching { mapped.first() } }

            assertEquals("変換失敗", failure.exceptionOrNull()?.message)
        }

    @Test
    fun `sharedMappedFlow は読み取れなくなった後の購読に切断前の値を配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val mapped = source.sharedMappedFlow { it.getInt(0) }
            val job = launch { mapped.collect { } }
            awaitReads(reader, 2)

            reader.returnNullBuffer = true
            // 保持値の置き換えは配信側へ非同期に伝わるため、届かなくなるまで待つ。
            withTimeout(5_000) {
                while (withTimeoutOrNull(50) { mapped.first() } != null) delay(1)
            }
            awaitReads(reader, 5)
            val received = withTimeoutOrNull(50) { mapped.first() }
            job.cancelAndJoin()

            assertNull(received)
        }

    @Test
    fun `sharedMappedFlow は全購読の解除後に解除前の値を配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val mapped = source.sharedMappedFlow { it.getInt(0) }
            assertEquals(0, withTimeout(5_000) { mapped.first() })
            withTimeout(5_000) { while (!reader.closeCalled) delay(1) }

            reader.value = 1

            assertEquals(1, withTimeout(5_000) { mapped.first() })
        }

    @Test
    fun `sharedMappedFlow は distinctKey が同じ間は変換も配信もしない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val transformCount = AtomicInteger(0)
            val mapped =
                source.sharedMappedFlow(distinctKey = { 0 }) { buffer ->
                    transformCount.incrementAndGet()
                    buffer.getInt(0)
                }
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { mapped.collect { values.add(it) } }
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }

            // changeKey は値の変化ごとにコピーを作るが、distinctKey が同じ間は変換されない。
            reader.value = 1
            awaitReads(reader, 5)
            job.cancelAndJoin()

            assertEquals(listOf(0), values.toList())
            assertEquals(1, transformCount.get())
        }

    @Test
    fun `sharedMappedFlow は distinctKey が変わったら変換して配信する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val mapped = source.sharedMappedFlow(distinctKey = { it.getInt(0) }) { it.getInt(0) }
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { mapped.collect { values.add(it) } }
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }

            reader.value = 1
            withTimeout(5_000) { while (values.size < 2) delay(1) }
            job.cancelAndJoin()

            assertEquals(listOf(0, 1), values.toList())
        }

    @Test
    fun `sharedMappedFlow は切断後の再接続で distinctKey が同じでも配信する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)
            val mapped = source.sharedMappedFlow(distinctKey = { it.getInt(0) }) { it.getInt(0) }
            val values = CopyOnWriteArrayList<Int>()
            val job = launch { mapped.collect { values.add(it) } }
            withTimeout(5_000) { while (values.isEmpty()) delay(1) }

            reader.returnNullBuffer = true
            awaitReads(reader, 5)
            reader.returnNullBuffer = false
            withTimeout(5_000) { while (values.size < 2) delay(1) }
            job.cancelAndJoin()

            assertEquals(listOf(0, 0), values.toList())
        }

    private suspend fun awaitReads(
        reader: FakeSharedMemoryReader,
        count: Int,
    ) {
        val target = reader.readCount + count
        withTimeout(5_000) { while (reader.readCount < target) delay(1) }
    }

    @Test
    fun `withReaderLock は reader を渡して block を実行する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            val result = source.withReaderLock { r -> r.isOpen() }

            assertEquals(true, result)
        }
}

private class FakeSharedMemoryReader(
    initialOpen: Boolean = false,
    private val openResult: Boolean = true,
) : SharedMemoryReader {
    private var opened = initialOpen

    @Volatile
    var closeCalled = false

    @Volatile
    var onClose: () -> Unit = {}

    @Volatile
    var returnNullBuffer = false

    @Volatile
    var value = 0

    @Volatile
    var readCount = 0
        private set

    val openCount = AtomicInteger()
    val isOpenCount = AtomicInteger()

    override fun open(): Boolean {
        openCount.incrementAndGet()
        opened = openResult
        return openResult
    }

    override fun readBuffer(): ByteBuffer? {
        readCount++
        return if (opened && !returnNullBuffer) {
            ByteBuffer.allocate(8_192).order(ByteOrder.LITTLE_ENDIAN).putInt(0, value)
        } else {
            null
        }
    }

    override fun isOpen(): Boolean {
        isOpenCount.incrementAndGet()
        return opened
    }

    override fun close() {
        closeCalled = true
        opened = false
        onClose()
    }
}
