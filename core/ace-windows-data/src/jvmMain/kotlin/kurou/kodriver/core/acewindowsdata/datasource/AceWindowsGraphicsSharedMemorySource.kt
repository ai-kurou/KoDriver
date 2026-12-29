package kurou.kodriver.core.acewindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kurou.kodriver.core.acewindowsdata.mapper.AceWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryConnectionMonitor
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryPollingSource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.WindowsSharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.monotonicTimeMs
import kurou.kodriver.domain.acewindows.model.ACE_WINDOWS_PACKET_ID_STALE_THRESHOLD_MS
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.model.SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT
import java.nio.ByteBuffer

/**
 * Assetto Corsa EVO の Graphics 共有メモリ（`Local\acevo_pmf_graphics`）をポーリングし、
 * ByteBuffer として配信する。実データサイズは早期アクセス版で約6〜8KBのため、
 * 余裕を持たせた [GRAPHICS_SEGMENT_SIZE_BYTES] でマッピングする。
 */
internal class AceWindowsGraphicsSharedMemorySource(
    val pollingIntervalMs: () -> Long = { SHARED_MEMORY_POLLING_INTERVAL_MS_DEFAULT },
    reconnectIntervalMs: Long = 1_000L,
    ffbSamplingIntervalMs: Long = 10L,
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
    // システム時計が戻っても切断を検知できるよう、単調増加する時刻で経過時間を測る。
    currentTimeMs: () -> Long = monotonicTimeMs(),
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
    private val connectionMonitor =
        SharedMemoryConnectionMonitor(
            pollingSource = pollingSource,
            staleThresholdMillis = ACE_WINDOWS_PACKET_ID_STALE_THRESHOLD_MS,
            readKey = { it.getInt(PACKET_ID_OFFSET) },
            currentTimeMs = currentTimeMs,
        )

    // packetId advances once per simulator frame; repeated polls of a stopped frame must not refresh telemetry.
    val bufferFlow: Flow<ByteBuffer> =
        pollingSource.bufferFlow.distinctUntilChangedBy { it.getInt(PACKET_ID_OFFSET) }

    /**
     * FFB 強度だけを短い間隔で読み取った値。クリッピングは一瞬のため [bufferFlow] の間隔では取りこぼす。
     * 共有メモリは開かないので [bufferFlow] と同時に購読すること。
     */
    val ffbStrengthSampleFlow: Flow<Float> =
        pollingSource.sampledFlow(ffbSamplingIntervalMs) { AceWindowsMapper.mapFfbClipping(it).ffbStrength }

    /** packetId（+0）はフレームごとに増加するカウンタ。変化が止まった場合は ACE が終了・停止したとみなす。 */
    suspend fun isConnected(): Boolean = connectionMonitor.isConnected()

    private companion object {
        const val GRAPHICS_SEGMENT_SIZE_BYTES = 8_192
        const val PACKET_ID_OFFSET = 0
    }
}
