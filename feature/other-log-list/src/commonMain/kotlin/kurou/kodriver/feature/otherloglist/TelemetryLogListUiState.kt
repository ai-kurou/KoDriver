package kurou.kodriver.feature.otherloglist

import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog

/**
 * TelemetryLogList 画面の表示状態。
 */
internal data class TelemetryLogListUiState(
    val logs: List<TelemetryLog> = emptyList(),
    val selectedLogId: Long? = null,
    val selectedSimulator: Simulator? = null,
    val pendingDeleteLogId: Long? = null,
    val deleteStatus: TelemetryLogDeleteStatus = TelemetryLogDeleteStatus.Idle,
) {
    val isDeleting: Boolean get() = deleteStatus == TelemetryLogDeleteStatus.Deleting
}

/** ログ削除の実行から結果通知までの進行状態。同時に成り立たない状態を排他的に表す。 */
internal enum class TelemetryLogDeleteStatus {
    /** 削除していない。 */
    Idle,

    /** 削除の実行中。 */
    Deleting,

    /** 削除に成功した。結果は未通知。 */
    Succeeded,

    /** 削除に失敗した。結果は未通知。 */
    Failed,
}
