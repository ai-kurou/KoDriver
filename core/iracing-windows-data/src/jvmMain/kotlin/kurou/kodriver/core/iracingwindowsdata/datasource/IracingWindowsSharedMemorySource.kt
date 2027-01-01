package kurou.kodriver.core.iracingwindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kurou.kodriver.core.iracingwindowsdata.parser.IRACING_SHARED_MEMORY_NAME
import kurou.kodriver.core.iracingwindowsdata.parser.IRACING_SHARED_MEMORY_SIZE_BYTES
import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsHeaderReader
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryConnectionMonitor
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryPollingSource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.WindowsSharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.monotonicTimeMs
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MS
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import java.nio.ByteBuffer

/**
 * iRacing の共有メモリ（`Local\IRSDKMemMapFileName`）をポーリングし、最新バッファの `tickCount` が変わるたびに
 * ByteBuffer として配信する。書き込みと重なったコピーは配信しない。バッファは可変レイアウトのため、値の読み取りはパーサが行う。
 */
internal class IracingWindowsSharedMemorySource(
    scope: CoroutineScope,
    pollingIntervalMs: () -> Long = { SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT },
    reconnectIntervalMs: Long = 1_000L,
    readerFactory: (segmentName: String, sizeBytes: Int) -> SharedMemoryReader =
        { segmentName, sizeBytes ->
            WindowsSharedMemoryReader(
                segmentName = segmentName,
                sizeBytes = sizeBytes,
                captureError = ::captureError,
            )
        },
    // システム時計が戻っても切断を検知できるよう、単調増加する時刻で経過時間を測る。
    currentTimeMs: () -> Long = monotonicTimeMs(),
) {
    private val pollingSource =
        SharedMemoryPollingSource(
            reader = readerFactory(IRACING_SHARED_MEMORY_NAME, IRACING_SHARED_MEMORY_SIZE_BYTES),
            pollingIntervalMs = pollingIntervalMs,
            reconnectIntervalMs = reconnectIntervalMs,
            changeKey = IracingWindowsHeaderReader::latestTickCount,
            scope = scope,
            isCopyConsistent = IracingWindowsHeaderReader::isLatestBufferComplete,
        )

    // 接続判定の1回の読み取りで見た接続ビット。readKey の中で更新し、同じ呼び出しの中でだけ使う。
    private var statusConnected = false
    private val connectionMutex = Mutex()
    private val connectionMonitor =
        SharedMemoryConnectionMonitor(
            pollingSource = pollingSource,
            staleThresholdMillis = IRACING_WINDOWS_TICK_COUNT_STALE_THRESHOLD_MS,
            readKey = { buffer ->
                statusConnected = IracingWindowsHeaderReader.isStatusConnected(buffer)
                IracingWindowsHeaderReader.latestTickCount(buffer)
            },
            currentTimeMs = currentTimeMs,
        )

    /** バッファの変換を購読の数によらず1回だけ行って共有する。戻り値は保持して使い回すこと。 */
    fun <T : Any> sharedMappedFlow(transform: (ByteBuffer) -> T?): Flow<T> =
        pollingSource.sharedMappedFlow(transform = transform)

    /** 接続ビットが立ち、かつ最新バッファの `tickCount` が閾値以上止まっていない間だけ true を返す。 */
    suspend fun isConnected(): Boolean =
        connectionMutex.withLock {
            statusConnected = false
            connectionMonitor.isConnected() && statusConnected
        }
}
