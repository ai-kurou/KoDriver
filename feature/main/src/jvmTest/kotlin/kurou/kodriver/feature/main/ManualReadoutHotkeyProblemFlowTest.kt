package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals

class ManualReadoutHotkeyProblemFlowTest {
    private val sets =
        mapOf(
            Simulator.LmuWindows to MutableStateFlow(listOf(ManualReadoutSet(id = "a-1", hotkeyVirtualKeyCode = 0x70))),
            Simulator.Gt7Ps5 to MutableStateFlow(listOf(ManualReadoutSet(id = "b-1", hotkeyVirtualKeyCode = 0x71))),
            Simulator.AceWindows to MutableStateFlow(listOf(ManualReadoutSet(id = "c-1"))),
        )
    private val states =
        mutableMapOf<Pair<Simulator, String>, Flow<HotkeyRegistrationState>>(
            (Simulator.LmuWindows to "a-1") to flowOf(HotkeyRegistrationState.Registered),
            (Simulator.Gt7Ps5 to "b-1") to flowOf(HotkeyRegistrationState.Conflict),
        )

    private val flow =
        ManualReadoutHotkeyProblemFlow(
            simulators = listOf(Simulator.LmuWindows, Simulator.Gt7Ps5, Simulator.AceWindows),
            sets = { sets.getValue(it) },
            registrationState = { simulator, setId -> states.getValue(simulator to setId) },
        )

    @Test
    fun `手動読み上げ非対応またはホットキー未割り当てなら登録状態を見ず問題なしを流す`() =
        runTest {
            // sets に無い ID や、hotkeyVirtualKeyCode が null の sim-c は購読されない
            assertEquals(false, flow.hasProblem(flowOf("unsupported")).first())
            assertEquals(false, flow.hasProblem(flowOf(Simulator.AceWindows.id)).first())
        }

    @Test
    fun `選択の切り替えとセットの追加で結果が更新される`() =
        runTest {
            val selected = MutableStateFlow(Simulator.LmuWindows.id)
            val newSetState = MutableStateFlow<HotkeyRegistrationState>(HotkeyRegistrationState.Registered)
            states[Simulator.LmuWindows to "a-2"] = newSetState
            val hasProblem = flow.hasProblem(selected)
            assertEquals(false, hasProblem.first())

            selected.value = Simulator.Gt7Ps5.id
            assertEquals(true, hasProblem.first())

            selected.value = Simulator.LmuWindows.id
            sets
                .getValue(
                    Simulator.LmuWindows,
                ).update { it + ManualReadoutSet(id = "a-2", hotkeyVirtualKeyCode = 0x72) }
            newSetState.update { HotkeyRegistrationState.Conflict }
            assertEquals(true, hasProblem.first())
        }
}
