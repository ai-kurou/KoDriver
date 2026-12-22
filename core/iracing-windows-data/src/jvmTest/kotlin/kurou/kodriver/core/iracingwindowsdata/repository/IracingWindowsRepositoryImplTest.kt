package kurou.kodriver.core.iracingwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import kurou.kodriver.core.iracingwindowsdata.FakeSharedMemoryReader
import kurou.kodriver.core.iracingwindowsdata.datasource.IracingWindowsSharedMemorySource
import kurou.kodriver.core.iracingwindowsdata.iracingTelemetryMemory
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class IracingWindowsRepositoryImplTest {
    private fun makeSource(buffer: ByteBuffer = iracingTelemetryMemory()) =
        IracingWindowsSharedMemorySource(
            scope = CoroutineScope(SupervisorJob()),
            readerFactory = { _, _ -> FakeSharedMemoryReader(buffer = buffer) },
        )

    @Test
    fun `状態の Repository は共有メモリを変換して配信し接続状態を返す`() =
        runBlocking {
            val repository = IracingWindowsStatusRepositoryImpl(makeSource())

            val status = repository.statusStream().first()
            assertEquals(IracingWindowsSessionState.RACING, status.sessionState)
            assertEquals(true, status.isOnTrack)
            assertEquals(true, repository.isConnected())
        }

    @Test
    fun `テレメトリの Repository は共有メモリを変換して配信する`() =
        runBlocking {
            val repository = IracingWindowsTelemetryRepositoryImpl(makeSource())

            val telemetry = repository.telemetryStream().first()
            assertEquals(55.5f, telemetry.speedMetersPerSecond)
            assertEquals(4, telemetry.gear)
        }

    @Test
    fun `読めない共有メモリは配信しない`() =
        runBlocking {
            // ヘッダーの大きさに足りないバッファはパーサが null を返すため、何も配信されない。
            val source = makeSource(ByteBuffer.allocate(16))

            assertNull(withTimeoutOrNull(300) { IracingWindowsStatusRepositoryImpl(source).statusStream().first() })
            assertNull(
                withTimeoutOrNull(300) { IracingWindowsTelemetryRepositoryImpl(source).telemetryStream().first() },
            )
        }
}
