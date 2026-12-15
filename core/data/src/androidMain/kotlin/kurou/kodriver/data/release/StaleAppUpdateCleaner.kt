package kurou.kodriver.data.release

import android.content.Context
import java.io.File

internal const val APP_UPDATE_DIRECTORY_PREFIX = "kodriver-update"

/**
 * アプリ内更新のダウンロード用に作った一時フォルダ（`kodriver-update*`）の取り残しを、キャッシュ領域から削除する。
 *
 * アプリ起動時に呼ぶ。インストールのセッションへ書き込み済みの APK は OS 側に複製されているため、起動時点で
 * キャッシュ領域に残っているファイルは不要になっている。
 */
public fun cleanupStaleAppUpdateFiles(context: Context) {
    cleanupStaleAppUpdateFiles(context.cacheDir)
}

internal fun cleanupStaleAppUpdateFiles(cacheDir: File) {
    cacheDir
        .listFiles { file -> file.isDirectory && file.name.startsWith(APP_UPDATE_DIRECTORY_PREFIX) }
        ?.forEach { it.deleteRecursively() }
}
