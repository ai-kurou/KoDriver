package kurou.kodriver.feature.iracingwindowsautoreadout.incidentpointdetail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.iracingwindows.model.IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentPointTarget
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutIncidentPointDetailFlowTest {
    @Test
    fun `既定の入力からUiState初期値と一致する状態を合成する`() =
        runTest {
            val inputs = Inputs()

            val state = IracingWindowsAutoReadoutIncidentPointDetailUiState()
            assertEquals(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT, state.readoutText)
            assertEquals(false, state.isTextToSpeechAvailable)
            assertEquals(true, state.enabled)
            assertEquals(state, inputs.flow().first())
            assertEquals(0, inputs.activeSubscriptions)
        }

    @Test
    fun `4入力の更新と詳細有効キーの有効無効を反映する`() =
        runTest {
            val inputs = Inputs()
            val states = mutableListOf<IracingWindowsAutoReadoutIncidentPointDetailUiState>()
            backgroundScope.launch { inputs.flow().collect { states.add(it) } }
            testScheduler.runCurrent()
            var expected = IracingWindowsAutoReadoutIncidentPointDetailUiState()
            assertEquals(expected, states.last())

            inputs.readoutText.update { "注意{points}" }
            testScheduler.runCurrent()
            expected = expected.copy(readoutText = "注意{points}")
            assertEquals(expected, states.last())

            inputs.isTextToSpeechAvailable.update { true }
            testScheduler.runCurrent()
            expected = expected.copy(isTextToSpeechAvailable = true)
            assertEquals(expected, states.last())

            val key = IracingWindowsReadoutItemKey.IncidentPoint.DetailEnabled
            val enabledStates: Map<ReadoutItemKey, Boolean> = mapOf(key to false)
            inputs.enabledStates.update { enabledStates }
            testScheduler.runCurrent()
            expected = expected.copy(enabled = false)
            assertEquals(expected, states.last())
            val state = states.last()
            assertEquals("注意{points}", state.readoutText)
            assertEquals(true, state.isTextToSpeechAvailable)
            assertEquals(false, state.enabled)

            inputs.target.update { IracingWindowsIncidentPointTarget.MY }
            testScheduler.runCurrent()
            expected = expected.copy(target = IracingWindowsIncidentPointTarget.MY)
            assertEquals(expected, states.last())

            inputs.enabledStates.update { mapOf(key to true) }
            testScheduler.runCurrent()
            assertEquals(expected.copy(enabled = true), states.last())
        }

    @Test
    fun `購読開始解除後に最新入力で再購読できる`() =
        runTest {
            val inputs = Inputs()
            val flow = inputs.flow()
            assertEquals(0, inputs.activeSubscriptions)

            val collector = backgroundScope.launch { flow.collect {} }
            testScheduler.runCurrent()
            assertEquals(4, inputs.activeSubscriptions)

            collector.cancel()
            testScheduler.runCurrent()
            assertEquals(0, inputs.activeSubscriptions)

            inputs.readoutText.update { "再購読" }
            assertEquals(
                IracingWindowsAutoReadoutIncidentPointDetailUiState(readoutText = "再購読"),
                flow.first(),
            )
            assertEquals(0, inputs.activeSubscriptions)
        }

    private class Inputs {
        val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
        val readoutText = MutableStateFlow(IRACING_WINDOWS_INCIDENT_POINT_READOUT_TEXT_DEFAULT)
        val isTextToSpeechAvailable = MutableStateFlow(false)
        val target = MutableStateFlow(IracingWindowsIncidentPointTarget.TEAM)
        var activeSubscriptions = 0
            private set

        fun flow(): Flow<IracingWindowsAutoReadoutIncidentPointDetailUiState> =
            IracingWindowsAutoReadoutIncidentPointDetailFlow(
                enabledStates = enabledStates.tracked(),
                readoutText = readoutText.tracked(),
                isTextToSpeechAvailable = isTextToSpeechAvailable.tracked(),
                target = target.tracked(),
            ).uiState

        private fun <T> Flow<T>.tracked(): Flow<T> =
            onStart { activeSubscriptions++ }.onCompletion { activeSubscriptions-- }
    }
}
