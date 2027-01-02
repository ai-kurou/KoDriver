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
            OtherLogListUiState(
                logs = logs,
                selectedLogId = selectedLogId?.takeIf { selectedId -> logs.any { it.id == selectedId } },
                selectedSimulator = selectedSimulator,
                pendingDeleteLogId = pendingDeleteLogId,
                deleteStatus = deleteState.status,
            )
        }
}
