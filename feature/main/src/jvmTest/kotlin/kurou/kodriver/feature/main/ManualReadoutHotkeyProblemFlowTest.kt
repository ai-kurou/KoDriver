package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.ManualReadoutSet
import kotlin.test.Test
import kotlin.test.assertEquals

class ManualReadoutHotkeyProblemFlowTest {
    private val sets =
        mapOf(
            "sim-a" to MutableStateFlow(listOf(ManualReadoutSet(id = "a-1", hotkeyVirtualKeyCode = 0x70))),
            "sim-b" to MutableStateFlow(listOf(ManualReadoutSet(id = "b-1", hotkeyVirtualKeyCode = 0x71))),
            "sim-c" to MutableStateFlow(listOf(ManualReadoutSet(id = "c-1"))),
        )
    private val states =
        mutableMapOf<Pair<String, String>, Flow<HotkeyRegistrationState>>(
            ("sim-a" to "a-1") to flowOf(HotkeyRegistrationState.Registered),
            ("sim-b" to "b-1") to flowOf(HotkeyRegistrationState.Registered),
        )

    private fun flow(simulatorIds: List<String>) =
        ManualReadoutHotkeyProblemFlow(
            simulatorIds = simulatorIds,
            sets = { sets.getValue(it) },
            registrationState = { simulatorId, setId -> states.getValue(simulatorId to setId) },
        )

    @Test
    fun `対象シミュレーターが無ければ問題なしを流す`() =
        runTest {
            assertEquals(false, flow(emptyList()).hasProblem.first())
        }

    @Test
    fun `ホットキー未割り当てのセットは登録状態を見ず問題なしにする`() =
        runTest {
            // sim-c のセットは hotkeyVirtualKeyCode が null なので、states に無くても購読されない
            assertEquals(false, flow(listOf("sim-c")).hasProblem.first())
        }

    @Test
    fun `登録済みや未対応のセットだけなら問題なしにする`() =
        runTest {
            states["sim-b" to "b-1"] = flowOf(HotkeyRegistrationState.Unsupported)
            assertEquals(false, flow(listOf("sim-a", "sim-b")).hasProblem.first())
        }

    @Test
    fun `どれかのシミュレーターのセットが競合か失敗なら問題ありにする`() =
        runTest {
            states["sim-b" to "b-1"] = flowOf(HotkeyRegistrationState.Conflict)
            assertEquals(true, flow(listOf("sim-a", "sim-b")).hasProblem.first())

            states["sim-b" to "b-1"] = flowOf(HotkeyRegistrationState.Failed(errorCode = 5))
            assertEquals(true, flow(listOf("sim-a", "sim-b")).hasProblem.first())
        }

    @Test
    fun `セットの追加で登録状態の購読対象が変わると結果が更新される`() =
        runTest {
            val newSetState = MutableStateFlow<HotkeyRegistrationState>(HotkeyRegistrationState.Registered)
            states["sim-a" to "a-2"] = newSetState
            val flow = flow(listOf("sim-a"))
            assertEquals(false, flow.hasProblem.first())

            sets.getValue("sim-a").update { it + ManualReadoutSet(id = "a-2", hotkeyVirtualKeyCode = 0x72) }
            newSetState.update { HotkeyRegistrationState.Conflict }
            assertEquals(true, flow.hasProblem.first())
        }
}
