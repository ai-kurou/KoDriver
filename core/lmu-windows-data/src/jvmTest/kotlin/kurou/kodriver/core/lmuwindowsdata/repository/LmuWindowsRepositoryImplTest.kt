package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.FakeWindowsSharedMemoryReader
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LmuWindowsRepositoryImplTest {
    private fun makeSource(
        reader: FakeWindowsSharedMemoryReader,
        pollingIntervalMs: Long = 25L,
        reconnectIntervalMs: Long = 1_000L,
    ) = LmuWindowsSharedMemorySource(
        pollingIntervalMs = pollingIntervalMs,
        reconnectIntervalMs = reconnectIntervalMs,
        reader = reader,
        currentTimeMs = System::currentTimeMillis,
        scope = CoroutineScope(SupervisorJob()),
    )

    /** activeVehicles=1・playerVehicleIdx=0 を設定し、map() が有効なテレメトリを返す状態にする。 */
    private fun withPlayerVehicle(buffer: java.nio.ByteBuffer) {
        buffer.put(TELEMETRY_BASE + OFF_ACTIVE_VEHICLES, 1)
        buffer.put(TELEMETRY_BASE + OFF_PLAYER_VEHICLE_IDX, 0)
        buffer.put(TELEMETRY_BASE + OFF_PLAYER_HAS_VEHICLE, 1)
    }

    private companion object {
        const val TELEMETRY_BASE = 128_464
        const val OFF_ACTIVE_VEHICLES = 0
        const val OFF_PLAYER_VEHICLE_IDX = 1
        const val OFF_PLAYER_HAS_VEHICLE = 2
    }

    @Test
    fun `reader が open 済みかつデータを読み取れるとき isConnected は true を返す`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(initialOpen = true, openResults = listOf(true), bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake))

            assertTrue(repo.isConnected())
        }

    @Test
    fun `reader が未 open かつ open 後にデータを読み取れるとき isConnected は true を返す`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(initialOpen = false, openResults = listOf(true), bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake))

            assertTrue(repo.isConnected())
        }

    @Test
    fun `reader が未 open かつ open 失敗のとき isConnected は false を返す`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(initialOpen = false, openResults = listOf(false), bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake))

            assertFalse(repo.isConnected())
        }

    @Test
    fun `reader が open 済みでもデータを読み取れないとき isConnected は false を返す`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    openResults = listOf(true),
                    returnNullBuffer = true,
                    bufferSize = 135_000,
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake))

            assertFalse(repo.isConnected())
        }

    @Test
    fun `disconnect は reader の close を呼ぶ`() =
        runBlocking {
            val fake = FakeWindowsSharedMemoryReader(bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake))

            repo.disconnect()

            assertTrue(fake.closeCalled)
        }

    @Test
    fun `reader が open 済みのときデータを emit する`() =
        runBlocking<Unit> {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    bufferSize = 135_000,
                    configureBuffer = ::withPlayerVehicle,
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))

            repo.telemetryStream().first()
        }

    @Test
    fun `複合 telemetry はScoring不変でもTelemetry領域の更新で再配信する`() =
        runBlocking {
            val elapsedTime = AtomicReference(1.0)
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    bufferSize = 135_000,
                    configureBuffer = { buffer ->
                        withPlayerVehicle(buffer)
                        buffer.putDouble(128_480, elapsedTime.get())
                    },
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))
            val emissionCount = AtomicInteger(0)
            val secondEmission = CompletableDeferred<Unit>()
            val job =
                launch {
                    repo.telemetryStream().collect {
                        if (emissionCount.incrementAndGet() == 2) secondEmission.complete(Unit)
                    }
                }

            withTimeout(1_000) { while (emissionCount.get() == 0) delay(1) }
            elapsedTime.set(2.0)
            withTimeout(1_000) { secondEmission.await() }
            job.cancelAndJoin()

            assertEquals(2, emissionCount.get())
        }

    @Test
    fun `同時の購読には同じ変換結果を配信する`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    bufferSize = 135_000,
                    configureBuffer = ::withPlayerVehicle,
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))
            val first = CompletableDeferred<LmuWindowsTelemetryData>()
            val job = launch { repo.telemetryStream().collect { first.complete(it) } }
            val received = withTimeout(1_000) { first.await() }

            val second = withTimeout(1_000) { repo.telemetryStream().first() }
            job.cancelAndJoin()

            assertSame(received, second)
        }

    @Test
    fun `未接続から open に成功するとデータを emit する`() =
        runBlocking<Unit> {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = false,
                    openResults = listOf(true),
                    bufferSize = 135_000,
                    configureBuffer = ::withPlayerVehicle,
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))

            repo.telemetryStream().first()

            assertEquals(1, fake.openCallCount)
        }

    @Test
    fun `open 失敗後に再接続してデータを emit する`() =
        runBlocking<Unit> {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = false,
                    openResults = listOf(false, true),
                    bufferSize = 135_000,
                    configureBuffer = ::withPlayerVehicle,
                )
            val repo =
                LmuWindowsRepositoryImpl(
                    source =
                        makeSource(
                            reader = fake,
                            pollingIntervalMs = 1,
                            reconnectIntervalMs = 1,
                        ),
                )

            withTimeout(1_000) { repo.telemetryStream().first() }

            assertEquals(2, fake.openCallCount)
        }

    @Test
    fun `activeVehiclesが0のときは例外を投げずemitしない`() =
        runBlocking {
            // playerVehicleIdx/activeVehicles を設定しない = activeVehicles 0 のまま
            val fake = FakeWindowsSharedMemoryReader(initialOpen = true, bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))
            val emitCount = AtomicInteger(0)

            val job = launch { repo.telemetryStream().collect { emitCount.incrementAndGet() } }
            delay(50)
            job.cancelAndJoin()

            assertEquals(0, emitCount.get())
        }

    @Test
    fun `playerHasVehicleがfalseのときはemitしない`() =
        runBlocking {
            val fake =
                FakeWindowsSharedMemoryReader(
                    initialOpen = true,
                    bufferSize = 135_000,
                    configureBuffer = {
                        withPlayerVehicle(it)
                        it.put(TELEMETRY_BASE + OFF_PLAYER_HAS_VEHICLE, 0)
                    },
                )
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))
            val emitCount = AtomicInteger(0)

            val job = launch { repo.telemetryStream().collect { emitCount.incrementAndGet() } }
            delay(50)
            job.cancelAndJoin()

            assertEquals(0, emitCount.get())
        }

    @Test
    fun `readBuffer が null の間は emit せずキャンセル時に close する`() =
        runBlocking {
            val fake = FakeWindowsSharedMemoryReader(initialOpen = true, returnNullBuffer = true, bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))
            var emitCount = 0

            val job = launch { repo.telemetryStream().collect { emitCount++ } }
            delay(50)
            job.cancelAndJoin()
            // WhileSubscribed が IO スレッドへ cancellation を伝播するまで待機
            delay(100)

            assertEquals(0, emitCount)
            assertTrue(fake.closeCalled)
        }

    @Test
    fun `フローがキャンセルされると reader の close が呼ばれる`() =
        runBlocking {
            val fake = FakeWindowsSharedMemoryReader(initialOpen = true, bufferSize = 135_000)
            val repo = LmuWindowsRepositoryImpl(source = makeSource(fake, pollingIntervalMs = 1))

            val job = launch { repo.telemetryStream().collect { } }
            delay(50)
            job.cancelAndJoin()
            // WhileSubscribed が IO スレッドへ cancellation を伝播するまで待機
            delay(100)

            assertTrue(fake.closeCalled)
        }
}
