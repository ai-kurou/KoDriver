package kurou.kodriver.core.acrwindowsdata.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.KSerializer
import kurou.kodriver.domain.captureError
import kurou.kodriver.core.datastore.fallbackOnReadError as commonFallbackOnReadError
import kurou.kodriver.core.datastore.preferencesDataStore as commonPreferencesDataStore
import kurou.kodriver.core.datastore.protoBufPreferencesSerializer as commonProtoBufPreferencesSerializer

// 共通実装は :core:datastore。エラーの記録先（captureError）だけをこのモジュールで束ねる。

/** [commonPreferencesDataStore] に [captureError] を渡す。 */
internal fun <T> preferencesDataStore(
    directory: String,
    fileName: String,
    serializer: Serializer<T>,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<T> =
    commonPreferencesDataStore(
        directory = directory,
        fileName = fileName,
        serializer = serializer,
        onError = ::captureError,
        scope = scope,
    )

/** [commonProtoBufPreferencesSerializer] に [captureError] を渡す。 */
internal fun <T> protoBufPreferencesSerializer(
    defaultValue: T,
    kSerializer: KSerializer<T>,
): Serializer<T> = commonProtoBufPreferencesSerializer(defaultValue, kSerializer, ::captureError)

/** [commonFallbackOnReadError] に [captureError] を渡す。 */
internal fun <T> Flow<T>.fallbackOnReadError(defaultValue: T): Flow<T> =
    commonFallbackOnReadError(defaultValue, ::captureError)
