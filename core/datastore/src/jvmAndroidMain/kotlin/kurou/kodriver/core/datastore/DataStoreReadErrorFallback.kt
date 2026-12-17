package kurou.kodriver.core.datastore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException

/**
 * `DataStore.data` の読み取り失敗（[IOException]）時に [defaultValue] を emit し、間隔を空けて読み直し続ける。
 *
 * 読み取りに失敗した Flow をそのまま流すと購読側へ値が1つも届かず、UI が設定待ちのまま固まる。
 * 一方、デフォルト値を流して完了させると、ストレージが回復しても購読中の画面が保存値に更新されない。
 * そのため完了させずに再購読する。間隔は [READ_RETRY_INITIAL_DELAY_MILLIS] から倍々に延ばし、
 * [READ_RETRY_MAX_DELAY_MILLIS] を上限とする。
 * [defaultValue] の emit と [onError] での記録は、同じ失敗を繰り返し流さないよう購読ごとに最初の失敗時だけ行う。
 * [IOException] 以外の例外はこれまでどおり伝播させる。
 */
public fun <T> Flow<T>.fallbackOnReadError(
    defaultValue: T,
    onError: (Throwable) -> Unit,
): Flow<T> =
    retryWhen { cause, attempt ->
        if (cause !is IOException) return@retryWhen false
        if (attempt == 0L) {
            onError(cause)
            emit(defaultValue)
        }
        val doublings = attempt.coerceAtMost(READ_RETRY_MAX_DOUBLINGS).toInt()
        delay((READ_RETRY_INITIAL_DELAY_MILLIS shl doublings).coerceAtMost(READ_RETRY_MAX_DELAY_MILLIS))
        true
    }

private const val READ_RETRY_INITIAL_DELAY_MILLIS = 1_000L
private const val READ_RETRY_MAX_DELAY_MILLIS = 30_000L
private const val READ_RETRY_MAX_DOUBLINGS = 5L

/**
 * [DataStore.data] にのみ [fallbackOnReadError] を適用する薄いデコレータ。
 *
 * 書き込み（[DataStore.updateData]）の挙動は変更しない。
 */
public class FallbackOnReadErrorDataStore<T>(
    private val delegate: DataStore<T>,
    defaultValue: T,
    onError: (Throwable) -> Unit,
) : DataStore<T> {
    override val data: Flow<T> = delegate.data.fallbackOnReadError(defaultValue, onError)

    override suspend fun updateData(transform: suspend (t: T) -> T): T = delegate.updateData(transform)
}
