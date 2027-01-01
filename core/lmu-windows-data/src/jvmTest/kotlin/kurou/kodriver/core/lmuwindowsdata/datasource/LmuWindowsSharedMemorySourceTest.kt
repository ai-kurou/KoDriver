package kurou.kodriver.core.lmuwindowsdata.datasource

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kurou.kodriver.core.lmuwindowsdata.awaitPolls
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LmuWindowsSharedMemorySourceTest {
    private fun makeSource(
        reader: FakeSharedMemoryReader,
        pollingIntervalMs: Long = 1L,
        reconnectIntervalMs: Long = 1L,
        currentTimeMs: () -> Long = System::currentTimeMillis,
    ) = LmuWindowsSharedMemorySource(
        pollingIntervalMs = { pollingIntervalMs },
        reconnectIntervalMs = reconnectIntervalMs,
        reader = reader,
        currentTimeMs = currentTimeMs,
        scope = CoroutineScope(SupervisorJob()),
    )

    // -------------------------------------------------------------------------
    // bufferFlow
    // -------------------------------------------------------------------------

    @Test
    fun `open 成功後に bufferFlow がバッファを emit する`() =
        runBlocking<Unit> {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            source.bufferFlow.first()
        }

    @Test
    fun `同じ mCurrentET の古いバッファは再配信せず新しい mCurrentET のバッファを配信する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true, currentEt = 1.0)
            val source = makeSource(reader)
            var emitCount = 0
            val secondEmission = CompletableDeferred<Unit>()

            val job =
                launch {
                    source.bufferFlow.collect {
                        emitCount++
                        if (emitCount == 2) secondEmission.complete(Unit)
                    }
                }

            withTimeout(5_000) {
                while (emitCount == 0) delay(1)
            }
            awaitPolls(reader.readCount)
            assertEquals(1, emitCount)

            reader.currentEt = 2.0
            withTimeout(5_000) { secondEmission.await() }
            job.cancelAndJoin()

            assertEquals(2, emitCount)
        }

    @Test
    fun `Telemetry更新フローはmElapsedTime更新で配信しScoring更新では再配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true, currentEt = 1.0)
            val source = makeSource(reader)
            var emitCount = 0
            val secondEmission = CompletableDeferred<Unit>()
            val job =
                launch {
                    source.telemetryBufferFlow.collect {
                        emitCount++
                        if (emitCount == 2) secondEmission.complete(Unit)
                    }
                }
            withTimeout(5_000) { while (emitCount == 0) delay(1) }
            reader.currentEt = 2.0
            awaitPolls(reader.readCount)
            assertEquals(1, emitCount)
            reader.telemetryElapsedTime = 1.0
            withTimeout(5_000) { secondEmission.await() }
            job.cancelAndJoin()
            assertEquals(2, emitCount)
        }

    @Test
    fun `Scoring更新フローはmCurrentET更新で配信しTelemetry更新では再配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true, currentEt = 1.0)
            val source = makeSource(reader)
            var emitCount = 0
            val secondEmission = CompletableDeferred<Unit>()
            val job =
                launch {
                    source.scoringBufferFlow.collect {
                        emitCount++
                        if (emitCount == 2) secondEmission.complete(Unit)
                    }
                }
            withTimeout(5_000) { while (emitCount == 0) delay(1) }
            reader.telemetryElapsedTime = 1.0
            awaitPolls(reader.readCount)
            assertEquals(1, emitCount)
            reader.currentEt = 2.0
            withTimeout(5_000) { secondEmission.await() }
            job.cancelAndJoin()
            assertEquals(2, emitCount)
        }

    @Test
    fun `複合フローは初回と片領域の更新で配信し両領域不変では再配信しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true, currentEt = 1.0)
            val source = makeSource(reader)
            var emitCount = 0
            val secondEmission = CompletableDeferred<Unit>()
            val thirdEmission = CompletableDeferred<Unit>()
            val job =
                launch {
                    source.bufferFlow.collect {
                        emitCount++
                        if (emitCount == 2) secondEmission.complete(Unit)
                        if (emitCount == 3) thirdEmission.complete(Unit)
                    }
                }
            withTimeout(5_000) { while (emitCount == 0) delay(1) }
            awaitPolls(reader.readCount)
            assertEquals(1, emitCount)
            reader.telemetryElapsedTime = 1.0
            withTimeout(5_000) { secondEmission.await() }
            reader.currentEt = 2.0
            withTimeout(5_000) { thirdEmission.await() }
            job.cancelAndJoin()
            assertEquals(3, emitCount)
        }

    @Test
    fun `open 失敗中は bufferFlow が emit しない`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = false, openResult = false)
            val source = makeSource(reader)
            var emitCount = 0

            val job = launch { source.bufferFlow.collect { emitCount++ } }
            awaitPolls(reader.openCount)
            job.cancelAndJoin()

            assertTrue(emitCount == 0)
        }

    @Test
    fun `bufferFlow がキャンセルされると reader の close が呼ばれる`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            val job = launch { source.bufferFlow.collect { } }
            awaitPolls(reader.readCount, 1)
            job.cancelAndJoin()
            // WhileSubscribed が IO スレッドへ cancellation を伝播するまで待機
            withTimeout(5_000) { while (!reader.closeCalled) delay(1) }

            assertTrue(reader.closeCalled)
        }

    // -------------------------------------------------------------------------
    // sharedScoringMappedFlow
    // -------------------------------------------------------------------------

    @Test
    fun `sharedScoringMappedFlow は Telemetry 更新では変換せず Scoring 更新で変換する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true, currentEt = 1.0)
            val source = makeSource(reader)
            // 1700 は mCurrentET の位置（FakeSharedMemoryReader と同じ）。変換時に読んだ Scoring の ET を記録する。
            val transformedScoringEts = CopyOnWriteArrayList<Double>()
            val mapped =
                source.sharedScoringMappedFlow { buffer ->
                    buffer.getDouble(1700).also { transformedScoringEts.add(it) }
                }
            val job = launch { mapped.collect { } }
            withTimeout(5_000) { while (transformedScoringEts.isEmpty()) delay(1) }

            reader.telemetryElapsedTime = 2.0
            reader.currentEt = 2.0
            withTimeout(5_000) { while (transformedScoringEts.size < 2) delay(1) }
            job.cancelAndJoin()

            assertEquals(listOf(1.0, 2.0), transformedScoringEts.toList())
        }

    // -------------------------------------------------------------------------
    // isConnected
    // -------------------------------------------------------------------------

    @Test
    fun `reader の状態に応じて isConnected を返す`() =
        runBlocking {
            listOf(
                "open に成功しバッファを読み取れる" to (FakeSharedMemoryReader(openResult = true) to true),
                "open に失敗する" to (FakeSharedMemoryReader(openResult = false) to false),
                "バッファを読み取れない" to
                    (FakeSharedMemoryReader(openResult = true, returnNullBuffer = true) to false),
            ).forEach { (case, input) ->
                val source = makeSource(reader = input.first)

                assertEquals(input.second, source.isConnected(), case)
            }
        }

    @Test
    fun `isConnected は reader を close してから open する`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(openResult = true)
            val source = makeSource(reader = reader)

            source.isConnected()

            assertTrue(reader.closeCalled)
        }

    @Test
    fun `mCurrentET が閾値以内に変化し続けるとき isConnected は true を返す`() =
        runBlocking {
            var fakeTime = 0L
            val reader = FakeSharedMemoryReader(openResult = true, currentEt = 1.0)
            val source = makeSource(reader = reader, currentTimeMs = { fakeTime })

            fakeTime = 0L
            reader.currentEt = 1.0
            assertTrue(source.isConnected())
            fakeTime = 1_000L
            reader.currentEt = 2.0
            assertTrue(source.isConnected())
            fakeTime = 2_000L
            reader.currentEt = 3.0
            assertTrue(source.isConnected())
        }

    @Test
    fun `mCurrentET が閾値以上変化しないとき isConnected は false を返す`() =
        runBlocking {
            var fakeTime = 0L
            val reader = FakeSharedMemoryReader(openResult = true, currentEt = 500.0)
            val source = makeSource(reader = reader, currentTimeMs = { fakeTime })

            fakeTime = 0L
            source.isConnected() // 初回: タイムスタンプ = 0
            fakeTime = 3_000L
            assertFalse(source.isConnected())
        }

    // -------------------------------------------------------------------------
    // disconnect
    // -------------------------------------------------------------------------

    @Test
    fun `disconnect は reader の close を呼ぶ`() =
        runBlocking {
            val reader = FakeSharedMemoryReader(initialOpen = true)
            val source = makeSource(reader)

            source.disconnect()

            assertTrue(reader.closeCalled)
        }
}

// -----------------------------------------------------------------------------
// ヘルパー
// -----------------------------------------------------------------------------

private class FakeSharedMemoryReader(
    initialOpen: Boolean = false,
    private val openResult: Boolean = true,
    private val returnNullBuffer: Boolean = false,
    @Volatile
    var currentEt: Double = 0.0,
) : SharedMemoryReader {
    val readCount = AtomicInteger()
    val openCount = AtomicInteger()

    @Volatile
    var telemetryElapsedTime: Double = 0.0
    private var opened = initialOpen

    @Volatile
    var closeCalled = false

    override fun open(): Boolean {
        openCount.incrementAndGet()
        opened = openResult
        return openResult
    }

    override fun readBuffer(): ByteBuffer? {
        readCount.incrementAndGet()
        return if (opened && !returnNullBuffer) {
            ByteBuffer.allocate(200_000).order(ByteOrder.LITTLE_ENDIAN).also { buf ->
                buf.putDouble(1700, currentEt)
                buf.put(128_464, 1)
                buf.put(128_465, 0)
                buf.put(128_466, 1)
                buf.putDouble(128_480, telemetryElapsedTime)
            }
        } else {
            null
        }
    }

    override fun isOpen(): Boolean = opened

    override fun close() {
        closeCalled = true
        opened = false
    }
}
