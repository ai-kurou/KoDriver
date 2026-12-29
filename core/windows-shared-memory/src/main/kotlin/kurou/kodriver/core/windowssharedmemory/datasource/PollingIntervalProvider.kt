package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

/**
 * 保存されたポーリング間隔の Flow から、[SharedMemoryPollingSource] へ渡す「現在の間隔」を作る。
 * [scope] で購読を続け、値が届くまでは [initialIntervalMs] を返す。
 */
public fun Flow<Long>.asIntervalProvider(
    scope: CoroutineScope,
    initialIntervalMs: Long,
): () -> Long {
    val latest = stateIn(scope, SharingStarted.Eagerly, initialIntervalMs)
    return { latest.value }
}
