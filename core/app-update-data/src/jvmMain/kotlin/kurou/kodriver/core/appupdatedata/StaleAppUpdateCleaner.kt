package kurou.kodriver.core.appupdatedata

import java.io.File

/**
 * アプリ内更新のダウンロード用に作った一時フォルダ（`kodriver-update*`）の取り残しを、OS の一時フォルダから削除する。
 *
 * 更新中のファイルを消さないよう、単一起動のロックを取得した後に呼ぶ。使用中などで削除できないファイルは残し、
 * 次回の起動で改めて削除する。
 */
public fun cleanupStaleAppUpdateFiles() {
    cleanupStaleAppUpdateFiles(File(System.getProperty("java.io.tmpdir")))
}

internal fun cleanupStaleAppUpdateFiles(tempDir: File) {
    tempDir
        .listFiles { file -> file.isDirectory && file.name.startsWith(APP_UPDATE_DIRECTORY_PREFIX) }
        ?.forEach { it.deleteRecursively() }
}
