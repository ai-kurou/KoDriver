package kurou.kodriver.core.acrwindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryPollingSource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.WindowsSharedMemoryReader
import kurou.kodriver.domain.acrwindows.model.ACR_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS
import kurou.kodriver.domain.captureError
import java.nio.ByteBuffer
import kotlin.time.TimeSource

/** ACR が公開する共有メモリのブロック。[sizeBytes] は読み取るフィールドを含む実データサイズ。 */
internal enum class AcrWindowsSharedMemoryBlock(
    val segmentName: String,
    val sizeBytes: Int,
    val changeKey: (ByteBuffer) -> Any = { it.getInt(PACKET_ID_OFFSET) },
) {
    PHYSICS("Local\\acpmf_physics", 800),
    GRAPHICS("Local\\acpmf_graphics", 976),

    // Static には packetId がないため、ステージ ID（先頭 8 文字分）とステージ長が変わったときに更新とみなす。
    STATIC(
        "Local\\acpmf_static",
        STATIC_BLOCK_SIZE_BYTES,
        changeKey = { buffer ->
            List(STATIC_TRACK_KEY_INT_COUNT) { buffer.getInt(STATIC_TRACK_OFFSET + it * Int.SIZE_BYTES) } +
                buffer.getInt(STATIC_TRACK_SPLINE_LENGTH_OFFSET)
        },
    ),
}

private const val PACKET_ID_OFFSET = 0
private const val STATIC_TRACK_OFFSET = 134
private const val STATIC_TRACK_KEY_INT_COUNT = 4
internal const val STATIC_TRACK_SPLINE_LENGTH_OFFSET = 520
private const val STATIC_BLOCK_SIZE_BYTES = 528

private fun monotonicTimeMs(): () -> Long {
    val start = TimeSource.Monotonic.markNow()
    return { start.elapsedNow().inWholeMilliseconds }
}

/**
 * ACR の共有メモリの 1 ブロックをポーリングし、`packetId` が変わるたびに ByteBuffer として配信する。
 */
internal class AcrWindowsSharedMemorySource(
    block: AcrWindowsSharedMemoryBlock,
    scope: CoroutineScope,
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
    // システム時計が戻っても切断を検知できるよう、単調増加する時刻で経過時間を測る。
    private val currentTimeMs: () -> Long = monotonicTimeMs(),
) {
    private val pollingSource =
        SharedMemoryPollingSource(
            reader = readerFactory(block.segmentName, block.sizeBytes),
            pollingIntervalMs = pollingIntervalMs,
            reconnectIntervalMs = reconnectIntervalMs,
            changeKey = block.changeKey,
            scope = scope,
        )
    private var lastKnownPacketId: Int? = null
    private var lastPacketIdChangeTimeMs: Long = 0L

    val bufferFlow: Flow<ByteBuffer> = pollingSource.bufferFlow

    /**
     * `packetId` が進んでいるかで、ACR が動作中かを判定する。Physics の `packetId` はメニューやポーズ中も進むため、
     * 走行中かどうかの判定には使えない。Graphics はポーズ中に止まるため、接続判定には Physics を使うこと。
     */
    suspend fun isConnected(): Boolean =
        pollingSource.withReaderLock { reader ->
            // 他プロセスの参照でセクションが残る場合に備え、一度 close してから開き直す。
            reader.close()
            if (!reader.open()) return@withReaderLock false
            val buffer = reader.readBuffer() ?: return@withReaderLock false

            val currentPacketId = buffer.getInt(PACKET_ID_OFFSET)
            val nowMs = currentTimeMs()
            if (currentPacketId != lastKnownPacketId) {
                lastKnownPacketId = currentPacketId
                lastPacketIdChangeTimeMs = nowMs
            }
            nowMs - lastPacketIdChangeTimeMs < ACR_WINDOWS_PACKET_ID_STALE_THRESHOLD_MILLIS
        }
}

/**
 * ここまでの上流（バッファの変換を含む）を、購読側のスレッドではなく [Dispatchers.Default] で実行する。
 * 遅い購読側に古い値が滞留しないよう、バッファは持たせない。
 */
internal fun <T> Flow<T>.convertOnDefaultDispatcher(): Flow<T> = flowOn(Dispatchers.Default).buffer(Channel.RENDEZVOUS)
