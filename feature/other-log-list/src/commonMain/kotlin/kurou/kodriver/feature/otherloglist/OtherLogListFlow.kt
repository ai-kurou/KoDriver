package kurou.kodriver.feature.otherloglist

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary

internal data class OtherLogListDeleteState(
    val status: TelemetryLogDeleteStatus = TelemetryLogDeleteStatus.Idle,
)

/** テレメトリログ一覧と画面内状態を合成する冷たい Flow。 */
internal class OtherLogListFlow(
    logs: Flow<List<TelemetryLogSummary>>,
    selectedLogId: Flow<Long?>,
    deleteState: Flow<OtherLogListDeleteState>,
    pendingDeleteLogId: Flow<Long?>,
    selectedSimulator: Flow<Simulator>,
) {
    val uiState: Flow<OtherLogListUiState> =
        combine(
            logs,
            selectedLogId,
            deleteState,
            pendingDeleteLogId,
            selectedSimulator,
        ) { logs, selectedLogId, deleteState, pendingDeleteLogId, selectedSimulator ->
            // 切り替え直後は新しい検索結果が届くまで前のシミュレーターのログが残るため、表示・選択の対象から外す。
            val visibleLogs = logs.filter { it.simulator == selectedSimulator }
            OtherLogListUiState(
                logs = visibleLogs,
                selectedLogId = selectedLogId?.takeIf { selectedId -> visibleLogs.any { it.id == selectedId } },
                selectedSimulator = selectedSimulator,
                pendingDeleteLogId = pendingDeleteLogId,
                deleteStatus = deleteState.status,
            )
        }
}
