package kurou.kodriver.core.lmuwindowsdata.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryConnectionMonitor
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryPollingSource
import kurou.kodriver.core.windowssharedmemory.datasource.SharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.WindowsSharedMemoryReader
import kurou.kodriver.core.windowssharedmemory.datasource.monotonicTimeMs
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_ET_STALE_THRESHOLD_MILLIS
import java.nio.ByteBuffer

internal class LmuWindowsSharedMemorySource(
    pollingIntervalMs: Long = 25L,
    reconnectIntervalMs: Long = 1_000L,
    internal val reader: SharedMemoryReader =
        WindowsSharedMemoryReader(
            segmentName = "LMU_Data",
            sizeBytes = 324_820,
            captureError = ::captureError,
        ),
    // システム時計が戻っても切断を検知できるよう、単調増加する時刻で経過時間を測る。
    currentTimeMs: () -> Long = monotonicTimeMs(),
    scope: CoroutineScope,
) {
    private val pollingSource =
        SharedMemoryPollingSource(
            reader = reader,
            pollingIntervalMs = pollingIntervalMs,
            reconnectIntervalMs = reconnectIntervalMs,
            // 下流の Flow はどちらかの ET が変わった時だけ配信するため、両方が同じ間はコピーしない。
            changeKey = { buffer ->
                buffer.getDouble(CURRENT_ET_OFFSET).toBits() to
                    LmuWindowsMapper.readTelemetryElapsedTime(buffer)?.toBits()
            },
            scope = scope,
        )
    private val connectionMonitor =
        SharedMemoryConnectionMonitor(
            pollingSource = pollingSource,
            staleThresholdMillis = LMU_WINDOWS_ET_STALE_THRESHOLD_MILLIS,
            readKey = { it.getDouble(CURRENT_ET_OFFSET) },
            currentTimeMs = currentTimeMs,
        )

    // mCurrentET advances with simulator time; repeated polls of a stopped frame must not refresh telemetry.
    private val rawBufferFlow = pollingSource.bufferFlow

    /** Telemetry領域の更新で配信する。 */
    val telemetryBufferFlow: Flow<ByteBuffer> =
        rawBufferFlow.distinctUntilChangedBy { LmuWindowsMapper.readTelemetryElapsedTime(it) }

    /** Scoring領域の更新で配信する。 */
    val scoringBufferFlow: Flow<ByteBuffer> =
        rawBufferFlow.distinctUntilChangedBy { it.getDouble(CURRENT_ET_OFFSET) }

    /** いずれかの領域が更新された時に配信する。 */
    val bufferFlow: Flow<ByteBuffer> =
        flow {
            var previousScoringEtBits = 0L
            var previousTelemetryEtBits: Long? = null
            var isFirstBuffer = true
            rawBufferFlow.collect { buffer ->
                val scoringEt = buffer.getDouble(CURRENT_ET_OFFSET)
                val telemetryEt = LmuWindowsMapper.readTelemetryElapsedTime(buffer)
                val scoringEtBits = scoringEt.toBits()
                val telemetryEtBits = telemetryEt?.toBits()
                if (
                    isFirstBuffer ||
                    scoringEtBits != previousScoringEtBits ||
                    telemetryEtBits != previousTelemetryEtBits
                ) {
                    emit(buffer)
                    isFirstBuffer = false
                    previousScoringEtBits = scoringEtBits
                    previousTelemetryEtBits = telemetryEtBits
                }
            }
        }

    /** いずれかの領域が更新された時の変換結果を、購読の数によらず1回の変換で共有する。 */
    fun <T : Any> sharedMappedFlow(transform: (ByteBuffer) -> T?): Flow<T> =
        pollingSource.sharedMappedFlow(transform = transform)

    /** Scoring領域が更新された時の変換結果を、購読の数によらず1回の変換で共有する。 */
    fun <T : Any> sharedScoringMappedFlow(transform: (ByteBuffer) -> T?): Flow<T> =
        pollingSource.sharedMappedFlow(
            distinctKey = { buffer -> buffer.getDouble(CURRENT_ET_OFFSET).toBits() },
            transform = transform,
        )

    /**
     * 存在確認の前に自分のマッピングを解放する（LMU 終了後は自分の MapViewOfFile が最後の参照になるため）。
     * OpenFileMappingA が成功しても Steam など別プロセスがセクションを保持し続ける場合があるため、
     * mCurrentET が [LMU_WINDOWS_ET_STALE_THRESHOLD_MILLIS] の間変化しなければ LMU は起動していないとみなす。
     */
    suspend fun isConnected(): Boolean = connectionMonitor.isConnected()

    suspend fun disconnect() = pollingSource.withReaderLock { reader -> reader.close() }

    private companion object {
        // LMUObjectOut の scoring は +1632 から始まり、LMUScoringInfo の mCurrentET は +68。
        const val CURRENT_ET_OFFSET = 1632 + 68
    }
}

/**
 * ここまでの上流（バッファの変換を含む）を、購読側のスレッドではなく [Dispatchers.Default] で実行する。
 * 結果は購読側のスレッドで受け取る。[flowOn] だけでは遅い購読側に古い値が滞留するため、バッファは持たせない。
 */
internal fun <T> Flow<T>.convertOnDefaultDispatcher(): Flow<T> = flowOn(Dispatchers.Default).buffer(Channel.RENDEZVOUS)
