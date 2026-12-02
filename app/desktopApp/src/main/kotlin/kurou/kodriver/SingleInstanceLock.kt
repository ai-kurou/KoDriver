package kurou.kodriver

import java.io.File
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.StandardOpenOption

/**
 * デスクトップアプリの多重起動を防ぐ、ロックファイルによる排他制御。
 *
 * [directory] 配下のロックファイルを OS のファイルロックで確保する。先に起動しているインスタンスが
 * ロックを保持している間は [tryAcquire] が `false` を返す。ロックはプロセスの終了時に OS が解放するため、
 * 異常終了しても次回の起動を妨げない。同一 JVM 内で別のチャネルが保持している場合
 * （[OverlappingFileLockException]）も、保持中として `false` を返す。
 */
internal class SingleInstanceLock(
    private val directory: File,
) {
    private var channel: FileChannel? = null
    private var lock: FileLock? = null

    /**
     * ロックの取得を試み、取得できたら `true`、他のインスタンスが保持中なら `false` を返す。
     * 取得済みの場合は何もせず `true` を返す。ディレクトリやファイルを扱えない場合は [IOException] を投げる。
     */
    @Synchronized
    fun tryAcquire(): Boolean {
        if (lock != null) return true
        directory.mkdirs()
        val opened =
            FileChannel.open(
                File(directory, LOCK_FILE_NAME).toPath(),
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
            )
        var held = false
        try {
            val acquired =
                try {
                    opened.tryLock()
                } catch (e: OverlappingFileLockException) {
                    null
                } ?: return false
            channel = opened
            lock = acquired
            held = true
            return true
        } finally {
            if (!held) opened.close()
        }
    }

    /** 確保したロックを解放する。未取得なら何もしない。 */
    @Synchronized
    fun release() {
        lock?.release()
        channel?.close()
        lock = null
        channel = null
    }

    private companion object {
        const val LOCK_FILE_NAME = "kodriver.lock"
    }
}
