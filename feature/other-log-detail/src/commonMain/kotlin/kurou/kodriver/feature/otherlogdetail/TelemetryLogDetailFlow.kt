package kurou.kodriver.feature.otherlogdetail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogDetail
import kurou.kodriver.domain.telemetrylog.usecase.ObserveTelemetryLogDetailUseCase

/** 選択したログIDから詳細の表示状態を組み立てる冷たい Flow。 */
internal class TelemetryLogDetailFlow(
    selectedLogId: Flow<Long?>,
    observeTelemetryLogDetail: ObserveTelemetryLogDetailUseCase,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: Flow<TelemetryLogDetailUiState> =
        selectedLogId.flatMapLatest { id ->
            if (id == null) {
                flowOf(TelemetryLogDetailUiState())
            } else {
                observeTelemetryLogDetail(id).map { detail ->
                    TelemetryLogDetailUiState(
                        items = detail.toItems(),
                        narratedText = detail?.let { it.current.narratedText.ifBlank { null } },
                        skipReason = detail?.let { it.current.toSkipReason() },
                    )
                }
            }
        }
}

/**
 * 読み上げなしになるのは、本文を確定できない（文言がない・音声合成が使えない）場合と、優先度に負けた場合。
 * 前者だけが空の本文で保存されるため、保存済みの本文から理由を判別する。
 */
private fun TelemetryLog.toSkipReason(): TelemetryLogDetailSkipReason? =
    when {
        narrationOutcome != NarrationOutcome.SKIPPED -> null
        narratedText.isBlank() -> TelemetryLogDetailSkipReason.NO_TEXT
        else -> TelemetryLogDetailSkipReason.PRIORITY
    }

private fun TelemetryLogDetail?.toItems(): List<TelemetryLogDetailItemUiState> {
    if (this == null) return emptyList()
    return buildList {
        add(
            TelemetryLogDetailItemUiState(
                kind = TelemetryLogDetailItemKind.SELECTED,
                telemetryJson = current.telemetryJson,
            ),
        )
        previous?.let { log ->
            add(
                TelemetryLogDetailItemUiState(
                    kind = TelemetryLogDetailItemKind.PREVIOUS,
                    telemetryJson = log.telemetryJson,
                ),
            )
        }
    }
}
