package kurou.kodriver.core.windowssharedmemory.datasource

import java.nio.ByteBuffer
import kotlin.time.TimeSource

/**
 * 共有メモリの接続判定を共通化する。reader を開き直して読み取り、[readKey] が返す値（`packetId` や経過時間など）が
 * [staleThresholdMillis] 以上変化しなければ、シミュレーターが終了・停止したとみなす。
 * 他プロセスの参照でセクションが残る場合に備え、読み取りの前に一度 close してから開き直す。
 * 既定の [currentTimeMs] は単調増加する時刻で、システム時計が戻っても切断を検知できる。
 */
public class SharedMemoryConnectionMonitor<K : Any>(
    private val pollingSource: SharedMemoryPollingSource,
    private val staleThresholdMillis: Long,
    private val readKey: (ByteBuffer) -> K,
    private val currentTimeMs: () -> Long = monotonicTimeMs(),
) {
    private var lastKey: K? = null
    private var lastChangeTimeMs: Long = 0L

    public suspend fun isConnected(): Boolean =
        pollingSource.withReaderLock { reader ->
            reader.close()
            if (!reader.open()) return@withReaderLock false
            val buffer = reader.readBuffer() ?: return@withReaderLock false

            val key = readKey(buffer)
            val nowMs = currentTimeMs()
            if (key != lastKey) {
                lastKey = key
                lastChangeTimeMs = nowMs
            }
            nowMs - lastChangeTimeMs < staleThresholdMillis
        }
}

/** 呼び出し時点からの経過ミリ秒を返す、単調増加する時刻。 */
public fun monotonicTimeMs(): () -> Long {
    val start = TimeSource.Monotonic.markNow()
    return { start.elapsedNow().inWholeMilliseconds }
}
