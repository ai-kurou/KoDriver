package kurou.kodriver.domain.debug.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

/**
 * 並べ替え直後の順序を優先して保存済み順序を合成する cold Flow。共有と初期値は ViewModel が管理する。
 *
 * 並べ替え直後の順序は、保存値が追いつくか保存に失敗した時点で破棄する。
 */
public class DebugStateCardOrderFlow<K>(
    persistedOrder: Flow<List<K>>,
    defaultOrder: List<K>,
    resolveCardOrder: ResolveDebugStateCardOrderUseCase,
) {
    // 同じ並びを繰り返し操作しても別の操作として区別できるよう、data class にしない。
    private class LocalOrder<K>(
        val items: List<K>,
        val isSaved: Boolean = false,
    )

    private val localOrder = MutableStateFlow<LocalOrder<K>?>(null)

    public val order: Flow<List<K>> =
        combine(persistedOrder, localOrder) { persisted, local ->
            val resolved = resolveCardOrder(persistedOrder = persisted, defaultOrder = defaultOrder)
            if (local == null) {
                resolved
            } else {
                if (local.isSaved && local.items == resolved) {
                    localOrder.compareAndSet(local, null)
                }
                local.items
            }
        }

    /**
     * [newOrder] を直ちに [order] へ反映し、[save] で保存する処理を返す。
     * 返した処理は呼び出し側のコルーチンで必ず実行する。
     */
    public fun reorder(
        newOrder: List<K>,
        save: suspend (List<K>) -> Unit,
    ): suspend () -> Unit {
        val local = LocalOrder(newOrder)
        localOrder.update { local }
        return {
            // 保存に失敗した場合は null になり、保存値の表示に戻る
            var next: LocalOrder<K>? = null
            try {
                save(newOrder)
                next = LocalOrder(newOrder, isSaved = true)
            } finally {
                // 後続の並べ替えがある場合は何もしない
                localOrder.compareAndSet(local, next)
            }
        }
    }
}
