package kurou.kodriver.feature.manualreadoutlist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class ManualReadoutListFlowTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `入力状態を反映し存在しない選択セットIDを除外する`() =
        runTest {
            val sets = MutableStateFlow(listOf(ManualReadoutSet(id = "set-1")))
            val selectedSetId = MutableStateFlow<String?>("set-1")
            val playButtonLayoutEnabled = MutableStateFlow(false)
            val startSoundEnabled = MutableStateFlow(false)
            val flow =
                ManualReadoutListFlow(
                    sets,
                    selectedSetId,
                    playButtonLayoutEnabled,
                    startSoundEnabled,
                    Simulator.LmuWindows.id,
                )

            assertEquals(
                ManualReadoutListUiState(
                    selectedSetId = "set-1",
                    canReadSets = true,
                    sets = sets.value,
                    playButtonLayoutEnabled = false,
                ),
                flow.uiState.first(),
            )

            sets.update { emptyList() }
            assertNull(flow.uiState.first().selectedSetId)

            selectedSetId.update { "missing" }
            sets.update { listOf(ManualReadoutSet(id = "set-2")) }
            assertNull(flow.uiState.first().selectedSetId)

            selectedSetId.update { "set-2" }
            playButtonLayoutEnabled.update { true }
            assertEquals("set-2", flow.uiState.first().selectedSetId)
            assertEquals(true, flow.uiState.first().playButtonLayoutEnabled)
            assertEquals(false, flow.uiState.first().startSoundEnabled)
            startSoundEnabled.update { true }
            assertEquals(true, flow.uiState.first().startSoundEnabled)
        }

    @Test
    fun `読み上げ可能なシミュレーターだけcanReadSetsを有効にする`() =
        runTest {
            Simulator.entries.forEach { simulator ->
                val flow =
                    ManualReadoutListFlow(
                        sets = MutableStateFlow(emptyList()),
                        selectedSetId = MutableStateFlow(null),
                        playButtonLayoutEnabled = MutableStateFlow(false),
                        startSoundEnabled = MutableStateFlow(false),
                        simulatorId = simulator.id,
                    )

                assertEquals(true, flow.uiState.first().canReadSets)
            }

            val unknownSimulatorFlow =
                ManualReadoutListFlow(
                    sets = MutableStateFlow(emptyList()),
                    selectedSetId = MutableStateFlow(null),
                    playButtonLayoutEnabled = MutableStateFlow(false),
                    startSoundEnabled = MutableStateFlow(false),
                    simulatorId = "unknown",
                )
            assertEquals(false, unknownSimulatorFlow.uiState.first().canReadSets)
        }

    @Test
    fun `ホットキーを割り当てたセットのうち競合または失敗しているものだけをhotkeyProblemSetIdsにする`() =
        runTest {
            val states =
                mapOf(
                    "ok" to MutableStateFlow<HotkeyRegistrationState>(HotkeyRegistrationState.Registered),
                    "conflict" to MutableStateFlow<HotkeyRegistrationState>(HotkeyRegistrationState.Conflict),
                    "failed" to MutableStateFlow<HotkeyRegistrationState>(HotkeyRegistrationState.Failed(5)),
                )
            val sets =
                MutableStateFlow(
                    listOf(
                        ManualReadoutSet(id = "none"),
                        ManualReadoutSet(id = "ok", hotkeyVirtualKeyCode = 0x31),
                        ManualReadoutSet(id = "conflict", hotkeyVirtualKeyCode = 0x32),
                        ManualReadoutSet(id = "failed", hotkeyVirtualKeyCode = 0x33),
                    ),
                )
            val flow =
                ManualReadoutListFlow(
                    sets = sets,
                    selectedSetId = MutableStateFlow(null),
                    playButtonLayoutEnabled = MutableStateFlow(false),
                    startSoundEnabled = MutableStateFlow(false),
                    simulatorId = Simulator.LmuWindows.id,
                    hotkeyRegistrationState = { states.getValue(it) },
                )

            assertEquals(setOf("conflict", "failed"), flow.uiState.first().hotkeyProblemSetIds)

            states.getValue("conflict").update { HotkeyRegistrationState.Registered }
            states.getValue("ok").update { HotkeyRegistrationState.Conflict }
            assertEquals(setOf("ok", "failed"), flow.uiState.first().hotkeyProblemSetIds)

            sets.update { emptyList() }
            assertEquals(emptySet(), flow.uiState.first().hotkeyProblemSetIds)
        }
}
