package kurou.kodriver.domain.preview

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kurou.kodriver.domain.captureError

/**
 * 試聴の開始・再押しでの停止と、試聴中を表す [state] を管理する。
 * [state] は試聴していない間は [idle] になる。
 */
public class PreviewJobController<S>(
    private val scope: CoroutineScope,
    private val idle: S,
) {
    private val _state = MutableStateFlow(idle)
    public val state: StateFlow<S> = _state
    private var job: Job? = null
    private var request = 0

    /** 再生中または開始待ちの試聴を止める。 */
    public fun stop() {
        request++
        job?.cancel()
        _state.update { idle }
    }

    /**
     * [state] が [active] のときは停止し、それ以外は前の試聴を止めて [preview] を開始する。
     * [preview] は引数の関数を呼んだ時点で [state] を [active] にする。
     * [activateOnRequest] が `true` の場合は、開始を待たず要求した時点で [active] にする。
     */
    public fun toggle(
        active: S,
        activateOnRequest: Boolean = false,
        preview: suspend (activate: () -> Unit) -> Unit,
    ) {
        val stopPreview = state.value == active
        stop()
        if (stopPreview) return
        val current = request
        val activate = { _state.update { active } }
        if (activateOnRequest) activate()
        job =
            scope.launch {
                try {
                    preview(activate)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // 試聴に失敗しても画面の操作を続けられるようにする。
                    captureError(e)
                } finally {
                    // 古い試聴の終了で新しい試聴状態を解除しない。
                    if (request == current) _state.update { idle }
                }
            }
    }
}
