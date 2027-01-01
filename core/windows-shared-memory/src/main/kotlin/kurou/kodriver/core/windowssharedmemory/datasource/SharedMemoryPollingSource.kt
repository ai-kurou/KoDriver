package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer

/**
 * [SharedMemoryReader] を一定間隔でポーリングし、更新されたバッファを [bufferFlow] として配信する。
 * ポーリング間隔は読み取りのたびに [pollingIntervalMs] から取得するため、変更は次の待機から反映される。
 * [changeKey] が返す値が前回コピーしたバッファと同じ間は、コピーも配信もしない。
 * [changeKey] には共有メモリを直接指すバッファも渡すため、position を変えない位置指定の読み取りだけを行うこと。
 * 書き込みと重なったコピーを見分けられる場合は [isCopyConsistent] を渡す。コピー直後に、コピーと共有メモリを直接指す
 * バッファの両方を渡し、false を返したコピーは配信せずに次のポーリングで読み直す。
 * open/close の排他制御用に単一の [Mutex] を保持しており、[withReaderLock] を通じて
 * 呼び出し元固有の追加処理（接続判定など）を同じ排他制御の下で安全に行える。
 */
public class SharedMemoryPollingSource(
    private val reader: SharedMemoryReader,
    private val pollingIntervalMs: () -> Long,
    private val reconnectIntervalMs: Long,
    private val changeKey: (ByteBuffer) -> Any,
    private val scope: CoroutineScope,
    private val isCopyConsistent: (copy: ByteBuffer, native: ByteBuffer) -> Boolean = { _, _ -> true },
) {
    private val readerMutex = Mutex()

    // null は読み取れない状態を表す。後段の共有が保持している値を置き換えるために流す。
    private val frames: Flow<Frame?> =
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
                                if (isCopyConsistent(copy, native)) {
                                    // 確認からコピーまでの間に書き換わることがあるため、実際にコピーした内容を記録する。
                                    copiedKey = changeKey(copy)
                                    changed = copy
                                }
                            }
                            true
                        }
                    changed?.let { emit(Frame(it, run)) }
                    if (isReadable) {
                        delay(pollingIntervalMs())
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

    /** 後から購読した側にも、最後にコピーしたバッファを配信する。読み取れない状態では何も配信しない。 */
    public val bufferFlow: Flow<ByteBuffer> =
        frames.mapNotNull { frame -> frame?.takeUnless { it.run.isStopped }?.buffer }

    /**
     * バッファへの [transform] を購読の数によらず1回だけ実行し、結果を共有する Flow を返す。
     * 返す Flow ごとに共有するため、呼び出し側は戻り値を保持して使い回すこと。
     * [distinctKey] を指定すると、そのキーが前回配信したバッファと同じ間は [transform] も配信も行わない
     * （キーは [changeKey] と違い、変換結果に影響する値だけを返せばよい）。読み取れない状態（null）は常に通し、
     * ポーリングが再開した場合（[PollingRun] が変わった場合）は同じキーでも通す。
     * [transform] は [scope] のディスパッチャで実行し、null を返した場合は配信しない。例外は各購読側へ送出する。
     * 後から購読した側への配信と、読み取れない状態や全購読の解除後の破棄は [bufferFlow] と同じ。
     */
    public fun <T : Any> sharedMappedFlow(
        distinctKey: ((ByteBuffer) -> Any)? = null,
        transform: (ByteBuffer) -> T?,
    ): Flow<T> =
        frames
            .distinctFramesBy(distinctKey)
            .map { frame -> frame?.let { Mapped(runCatching { transform(it.buffer) }, it.run) } }
            .shareIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), replay = 1)
            .mapNotNull { mapped -> mapped?.takeUnless { it.run.isStopped }?.result?.getOrThrow() }

    /**
     * 全体をコピーせずに、共有メモリの一部の値を [intervalMs] 間隔で読み取る Flow を返す。
     * [bufferFlow] のポーリングより短い間隔で、一瞬だけ現れる値を拾うために使う。
     * reader の open/close はしないので、値を受け取るには [bufferFlow] などを同時に購読すること。開いていない間は配信しない。
     * [read] には共有メモリを直接指すバッファを渡すため、位置指定で読み取った値だけを返し、バッファを保持しないこと。
     * 返す Flow ごとに共有するため、呼び出し側は戻り値を保持して使い回すこと。
     */
    public fun <T : Any> sampledFlow(
        intervalMs: Long,
        read: (ByteBuffer) -> T,
    ): Flow<T> =
        flow {
            while (true) {
                val value = readerMutex.withLock { if (reader.isOpen()) reader.readBuffer()?.let(read) else null }
                value?.let { emit(it) }
                delay(intervalMs)
            }
        }.flowOn(Dispatchers.IO)
            .shareIn(scope, SharingStarted.WhileSubscribed())

    private class PollingRun {
        @Volatile
        var isStopped = false
    }

    private class Frame(
        val buffer: ByteBuffer,
        val run: PollingRun,
    )

    private class Mapped<T>(
        val result: Result<T?>,
        val run: PollingRun,
    )

    private fun readNativeBuffer(): ByteBuffer? = if (!reader.isOpen() && !reader.open()) null else reader.readBuffer()

    // distinctKey が null の場合は何も除かない。null フレームは毎回異なるキーにして必ず通す。
    private fun Flow<Frame?>.distinctFramesBy(distinctKey: ((ByteBuffer) -> Any)?): Flow<Frame?> =
        if (distinctKey == null) {
            this
        } else {
            distinctUntilChangedBy { frame -> frame?.let { distinctKey(it.buffer) to it.run } ?: Any() }
        }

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
