package kurou.kodriver

import java.io.File
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.concurrent.ConcurrentHashMap

/**
 * デスクトップアプリの多重起動を防ぐ、ロックファイルによる排他制御。
 *
 * [directory] 配下のロックファイルを OS のファイルロックで確保する。先に起動しているインスタンスが
 * ロックを保持している間は [tryAcquire] が `false` を返す。ロックはプロセスの終了時に OS が解放するため、
 * 異常終了しても次回の起動を妨げない。同一 JVM 内ですでに同じファイルを保持している場合も `false` を返す。
 * 一部の OS では、別のチャネルを閉じるだけで同じファイルの既存のロックまで解放されるため、
 * 保持中のファイルは先に [heldPaths] で確認し、競合側のチャネルは開かない。
 */
internal class SingleInstanceLock(
    private val directory: File,
) {
    private var channel: FileChannel? = null
    private var lock: FileLock? = null
    private var heldPath: Path? = null

    /**
     * ロックの取得を試み、取得できたら `true`、他のインスタンスが保持中なら `false` を返す。
     * 取得済みの場合は何もせず `true` を返す。ディレクトリやファイルを扱えない場合は [IOException] を投げる。
     */
    @Synchronized
    fun tryAcquire(): Boolean {
        if (lock != null) return true
        directory.mkdirs()
        val path = File(directory, LOCK_FILE_NAME).canonicalFile.toPath()
        if (!heldPaths.add(path)) return false
        var acquired = false
        try {
            val opened = FileChannel.open(path, StandardOpenOption.CREATE, StandardOpenOption.WRITE)
            try {
                val fileLock = opened.tryLock() ?: return false
                channel = opened
                lock = fileLock
                heldPath = path
                acquired = true
                return true
            } finally {
                if (!acquired) opened.close()
            }
        } finally {
            if (!acquired) heldPaths.remove(path)
        }
    }

    /** 確保したロックを解放する。未取得なら何もしない。 */
    @Synchronized
    fun release() {
        val held = lock ?: return
        try {
            held.release()
        } finally {
            channel?.close()
            heldPath?.let(heldPaths::remove)
            lock = null
            channel = null
            heldPath = null
        }
    }

    private companion object {
        const val LOCK_FILE_NAME = "kodriver.lock"

        /** この JVM 内で保持中のロックファイル。 */
        val heldPaths: MutableSet<Path> = ConcurrentHashMap.newKeySet()
    }
}

/**
 * 単一インスタンスのロックを確保し、他のインスタンスが起動中なら `false` を返す。
 * ロックを扱えない場合は起動を妨げず、[report] へ記録して `true` を返す。
 * 例外のメッセージにはホームディレクトリ（ユーザー名）を含むパスが入りうるため、報告するのは例外の型だけにする。
 */
internal fun acquireSingleInstance(
    tryAcquire: () -> Boolean,
    report: (Throwable) -> Unit,
): Boolean =
    try {
        tryAcquire().also { if (!it) System.err.println("KoDriver is already running.") }
    } catch (e: IOException) {
        report(IOException("単一インスタンスのロックを扱えません: ${e.javaClass.name}"))
        true
    }
