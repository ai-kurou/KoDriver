package kurou.kodriver.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

/**
 * 保存先ディレクトリ・ファイル名・[Serializer] を渡すだけで [DataStore] を組み立てる汎用ファクトリ。
 *
 * 破損ファイルは [Serializer.defaultValue] で置き換え、読み取り失敗時の記録先は [onError] で受け取る。
 */
public fun <T> preferencesDataStore(
    directory: String,
    fileName: String,
    serializer: Serializer<T>,
    onError: (Throwable) -> Unit,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<T> =
    FallbackOnReadErrorDataStore(
        delegate =
            DataStoreFactory.create(
                serializer = serializer,
                scope = scope,
                produceFile = { File("$directory/$fileName") },
                corruptionHandler = ReplaceFileCorruptionHandler { serializer.defaultValue },
            ),
        defaultValue = serializer.defaultValue,
        onError = onError,
    )
