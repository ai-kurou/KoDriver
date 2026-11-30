package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer

/**
 * [SharedMemoryReader] を一定間隔でポーリングし、更新されたバッファを [bufferFlow] として配信する。
 * [changeKey] が返す値が前回コピーしたバッファと同じ間は、コピーも配信もしない。
 * [changeKey] には共有メモリを直接指すバッファも渡すため、position を変えない位置指定の読み取りだけを行うこと。
 * open/close の排他制御用に単一の [Mutex] を保持しており、[withReaderLock] を通じて
 * 呼び出し元固有の追加処理（接続判定など）を同じ排他制御の下で安全に行える。
 */
public class SharedMemoryPollingSource(
    private val reader: SharedMemoryReader,
    private val pollingIntervalMs: Long,
    private val reconnectIntervalMs: Long,
    private val changeKey: (ByteBuffer) -> Any,
    scope: CoroutineScope,
) {
    private val readerMutex = Mutex()

    /** 後から購読した側にも、最後にコピーしたバッファを配信する。読み取れない状態では何も配信しない。 */
    public val bufferFlow: Flow<ByteBuffer> =
        flow<Frame?> {
            val run = PollingRun()
            try {
                var copiedKey: Any? = null
                while (true) {
                    var changed: ByteBuffer? = null
                    val isReadable =
                        readerMutex.withLock {
                            val native = readNativeBuffer() ?: return@withLock false
                            if (changeKey(native) != copiedKey) {
                                val copy = native.copyToHeap()
                                // 確認からコピーまでの間に書き換わることがあるため、実際にコピーした内容を記録する。
                                copiedKey = changeKey(copy)
                                changed = copy
                            }
                            true
                        }
                    changed?.let { emit(Frame(it, run)) }
                    if (isReadable) {
                        delay(pollingIntervalMs)
                    } else {
                        if (copiedKey != null) {
                            // 後から購読した側に切断前のバッファが届かないよう、保持している値を置き換える。
                            emit(null)
                            copiedKey = null
                        }
                        delay(reconnectIntervalMs)
                    }
                }
            } finally {
                // shareIn が保持値を消すのは停止の完了後なので、その前に購読されても届かないようここで無効にする。
                run.isStopped = true
                withContext(NonCancellable) {
                    readerMutex.withLock { reader.close() }
                }
            }
        }.flowOn(Dispatchers.IO)
            .shareIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), replay = 1)
            .mapNotNull { frame -> frame?.takeUnless { it.run.isStopped }?.buffer }

    private class PollingRun {
        @Volatile
        var isStopped = false
    }

    private class Frame(
        val buffer: ByteBuffer,
        val run: PollingRun,
    )

    private fun readNativeBuffer(): ByteBuffer? = if (!reader.isOpen() && !reader.open()) null else reader.readBuffer()

    // ヒープ上のバッファへコピーする。下流がネイティブメモリを参照したままにならないため、
    // withReaderLock の呼び出し側が Windows でアクセス違反を起こすことなく安全にリーダーをアンマップ・再マップできる。
    private fun ByteBuffer.copyToHeap(): ByteBuffer {
        val copy = ByteBuffer.allocate(limit()).order(order())
        rewind()
        copy.put(this)
        copy.rewind()
        return copy
    }

    /**
     * [bufferFlow] のポーリングループと同じ [Mutex] の下で [reader] を操作する。
     * 接続判定・切断など、reader の open/close を伴う追加処理をポーリングループと
     * 競合させずに実行するために使用する。
     */
    public suspend fun <T> withReaderLock(block: suspend (SharedMemoryReader) -> T): T =
        withContext(Dispatchers.IO) {
            readerMutex.withLock { block(reader) }
        }
}
