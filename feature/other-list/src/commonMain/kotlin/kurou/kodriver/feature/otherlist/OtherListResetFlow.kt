package kurou.kodriver.feature.otherlist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kurou.kodriver.domain.runCapturingErrorsOrNull

/**
 * 確認ダイアログ付きの初期化・削除操作の確認・実行・結果通知を管理する。
 * 実際の処理は [reset] として渡され、用途ごとに別インスタンスを生成して使う。実行のライフサイクルは呼び出し元に従う。
 */
internal class OtherListResetFlow(
    private val reset: suspend () -> Unit,
) {
    public val uiState: StateFlow<OtherListResetUiState>
        field = MutableStateFlow(OtherListResetUiState())

    public fun onResetClick() {
        if (uiState.value.status == ResetStatus.Resetting) return
        uiState.update { it.copy(status = ResetStatus.Confirming) }
    }

    public fun onResetDismiss() {
        uiState.update { if (it.status == ResetStatus.Confirming) it.copy(status = ResetStatus.Idle) else it }
    }

    public suspend fun onResetConfirm() {
        if (uiState.value.status != ResetStatus.Confirming) return
        uiState.update { it.copy(status = ResetStatus.Resetting) }
        try {
            val succeeded =
                runCapturingErrorsOrNull {
                    reset()
                    true
                } != null
            uiState.update { it.copy(status = if (succeeded) ResetStatus.Succeeded else ResetStatus.Failed) }
        } finally {
            uiState.update { if (it.status == ResetStatus.Resetting) it.copy(status = ResetStatus.Idle) else it }
        }
    }

    public fun consumeResetResult() {
        uiState.update {
            if (it.status == ResetStatus.Succeeded ||
                it.status == ResetStatus.Failed
            ) {
                it.copy(status = ResetStatus.Idle)
            } else {
                it
            }
        }
    }
}
