package kurou.kodriver.feature.otherloglist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.TelemetryLogSummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class OtherLogListFlowTest {
    @Test
    fun `初期状態は入力された一覧と画面状態を合成する`() =
        runTest {
            val logs = MutableStateFlow(listOf(createTelemetryLog(id = 1)))
            val selectedLogId = MutableStateFlow<Long?>(1)
            val deleteState = MutableStateFlow(OtherLogListDeleteState())
            val pendingDeleteLogId = MutableStateFlow<Long?>(null)
            val selectedSimulator = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val flow = createFlow(logs, selectedLogId, deleteState, pendingDeleteLogId, selectedSimulator)

            assertEquals(
                OtherLogListUiState(
                    logs = logs.value,
                    selectedLogId = 1,
                    selectedSimulator = Simulator.LmuWindows,
                ),
                flow.uiState.first(),
            )
        }

    @Test
    fun `各入力の更新を画面状態へ反映し一覧にない選択IDを除外する`() =
        runTest {
            val logs = MutableStateFlow(listOf(createTelemetryLog(id = 1)))
            val selectedLogId = MutableStateFlow<Long?>(1)
            val deleteState = MutableStateFlow(OtherLogListDeleteState())
            val pendingDeleteLogId = MutableStateFlow<Long?>(null)
            val selectedSimulator = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val flow = createFlow(logs, selectedLogId, deleteState, pendingDeleteLogId, selectedSimulator)

            deleteState.update { OtherLogListDeleteState(status = TelemetryLogDeleteStatus.Succeeded) }
            pendingDeleteLogId.update { 1L }
            selectedSimulator.update { Simulator.AceWindows }
            val updated = flow.uiState.first { it.deleteStatus == TelemetryLogDeleteStatus.Succeeded }
            assertEquals(1L, updated.pendingDeleteLogId)
            assertEquals(Simulator.AceWindows, updated.selectedSimulator)
            // 新しい検索結果が届くまでの前のシミュレーターのログは、表示も選択もしない。
            assertEquals(emptyList(), updated.logs)
            assertNull(updated.selectedLogId)
            selectedSimulator.update { Simulator.LmuWindows }

            selectedLogId.update { 99L }
            assertNull(flow.uiState.first { it.selectedLogId == null }.selectedLogId)

            logs.update { listOf(createTelemetryLog(id = 2)) }
            selectedLogId.update { 2L }
            assertEquals(2L, flow.uiState.first { it.logs.singleOrNull()?.id == 2L }.selectedLogId)
        }

    private fun createFlow(
        logs: MutableStateFlow<List<TelemetryLogSummary>>,
        selectedLogId: MutableStateFlow<Long?>,
        deleteState: MutableStateFlow<OtherLogListDeleteState>,
        pendingDeleteLogId: MutableStateFlow<Long?>,
        selectedSimulator: MutableStateFlow<Simulator>,
    ) = OtherLogListFlow(logs, selectedLogId, deleteState, pendingDeleteLogId, selectedSimulator)
}

private fun createTelemetryLog(id: Long) =
    TelemetryLogSummary(
        id = id,
        createdAt = id,
        simulator = Simulator.LmuWindows,
        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
        narratedText = "イエローフラッグ",
        narrationOutcome = NarrationOutcome.INTERRUPTED,
        narrationSource = NarrationSource.AUTO,
    )
