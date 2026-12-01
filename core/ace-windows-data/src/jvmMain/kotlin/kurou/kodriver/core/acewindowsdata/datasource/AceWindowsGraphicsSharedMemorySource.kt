package kurou.kodriver.core.acewindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryPollingSource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.WindowsSharedMemoryReader
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS
import kurou.kodriver.domain.captureError
import java.nio.ByteBuffer
import kotlin.time.Clock

/**
 * Assetto Corsa EVO の Graphics 共有メモリ（`Local\acevo_pmf_graphics`）をポーリングし、
 * ByteBuffer として配信する。実データサイズは早期アクセス版で約6〜8KBのため、
 * 余裕を持たせた [GRAPHICS_SEGMENT_SIZE_BYTES] でマッピングする。
 */
internal class AceWindowsGraphicsSharedMemorySource(
    pollingIntervalMs: Long = 25L,
    reconnectIntervalMs: Long = 1_000L,
    readerFactory: (segmentName: String, sizeBytes: Int) -> SharedMemoryReader =
        { segmentName, sizeBytes ->
            WindowsSharedMemoryReader(
                segmentName = segmentName,
                sizeBytes = sizeBytes,
                captureError = ::captureError,
            )
        },
    internal val reader: SharedMemoryReader =
        readerFactory("Local\\acevo_pmf_graphics", GRAPHICS_SEGMENT_SIZE_BYTES),
    private val currentTimeMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    scope: CoroutineScope,
) {
    private val pollingSource =
        SharedMemoryPollingSource(
            reader = reader,
            pollingIntervalMs = pollingIntervalMs,
            reconnectIntervalMs = reconnectIntervalMs,
            changeKey = { it.getInt(PACKET_ID_OFFSET) },
            scope = scope,
        )
    private var lastKnownPacketId: Int? = null
    private var lastPacketIdChangeTimeMs: Long = 0L

    // packetId advances once per simulator frame; repeated polls of a stopped frame must not refresh telemetry.
    val bufferFlow: Flow<ByteBuffer> =
        pollingSource.bufferFlow.distinctUntilChangedBy { it.getInt(PACKET_ID_OFFSET) }

    suspend fun isConnected(): Boolean =
        pollingSource.withReaderLock { reader ->
            // LmuWindowsSharedMemorySource と同様、他プロセスの参照によってセクションが
            // 生き残っているケースに対応するため、まず close してから開き直す。
            reader.close()
            if (!reader.open()) return@withReaderLock false
            val buffer = reader.readBuffer() ?: return@withReaderLock false

            // packetId（+0）はフレームごとに増加するカウンタ。ACE が終了・停止した場合は
            // 値が変化しなくなるため、ACE_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS 以上変化がなければ
            // 実質的に切断されたとみなす。
            val currentPacketId = buffer.getInt(PACKET_ID_OFFSET)
            val nowMs = currentTimeMs()
            if (currentPacketId != lastKnownPacketId) {
                lastKnownPacketId = currentPacketId
                lastPacketIdChangeTimeMs = nowMs
            }
            nowMs - lastPacketIdChangeTimeMs < ACE_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS
        }

    private companion object {
        const val GRAPHICS_SEGMENT_SIZE_BYTES = 8_192
        const val PACKET_ID_OFFSET = 0
    }
}

/**
 * ここまでの上流（バッファの変換を含む）を、購読側のスレッドではなく [Dispatchers.Default] で実行する。
 * 結果は購読側のスレッドで受け取る。[flowOn] だけでは遅い購読側に古い値が滞留するため、バッファは持たせない。
 */
internal fun <T> Flow<T>.convertOnDefaultDispatcher(): Flow<T> = flowOn(Dispatchers.Default).buffer(Channel.RENDEZVOUS)
