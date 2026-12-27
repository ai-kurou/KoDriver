package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutEngineWarningDetailFlowTest {
    @Test
    fun `全警告の文言FlowからMapを合成する`() =
        runTest {
            val inputs = Inputs()

            assertEquals(
                IracingWindowsAutoReadoutEngineWarningDetailUiState(warningTexts = inputs.currentTexts()),
                inputs.flow().first(),
            )
            assertEquals(0, inputs.activeSubscriptions)
        }

    @Test
    fun `各入力の更新を反映する`() =
        runTest {
            val inputs = Inputs()
            val flow = inputs.flow()
            val states = mutableListOf<IracingWindowsAutoReadoutEngineWarningDetailUiState>()
            backgroundScope.launch { flow.collect { states.add(it) } }
            testScheduler.runCurrent()
            var expected = IracingWindowsAutoReadoutEngineWarningDetailUiState(warningTexts = inputs.currentTexts())
            assertEquals(expected, states.last())

            val enabledStates: Map<ReadoutItemKey, Boolean> =
                mapOf(IracingWindowsReadoutItemKey.EngineWarning.FuelPressure to false)
            inputs.enabledStates.update { enabledStates }
            testScheduler.runCurrent()
            expected = expected.copy(enabledStates = enabledStates)
            assertEquals(expected, states.last())

            EngineWarningReadoutItem.entries.forEach { item ->
                val text = "更新: ${item.name}"
                inputs.warningTexts.getValue(item).update { text }
                testScheduler.runCurrent()
                expected = expected.copy(warningTexts = expected.warningTexts + (item to text))
                assertEquals(expected, states.last())
            }

            inputs.isTextToSpeechAvailable.update { true }
            testScheduler.runCurrent()
            expected = expected.copy(isTextToSpeechAvailable = true)
            assertEquals(expected, states.last())

            inputs.warningTexts.getValue(EngineWarningReadoutItem.OilPressure).update { "" }
            testScheduler.runCurrent()
            assertEquals(
                expected.copy(warningTexts = expected.warningTexts + (EngineWarningReadoutItem.OilPressure to "")),
                states.last(),
            )
        }

    @Test
    fun `購読時だけ上流を購読し解除後は最新入力で再購読できる`() =
        runTest {
            val inputs = Inputs()
            val flow = inputs.flow()
            assertEquals(0, inputs.activeSubscriptions)

            val firstCollector = backgroundScope.launch { flow.collect {} }
            testScheduler.runCurrent()
            assertEquals(EngineWarningReadoutItem.entries.size + 2, inputs.activeSubscriptions)

            val secondCollector = backgroundScope.launch { flow.collect {} }
            testScheduler.runCurrent()
            assertEquals((EngineWarningReadoutItem.entries.size + 2) * 2, inputs.activeSubscriptions)

            firstCollector.cancel()
            secondCollector.cancel()
            testScheduler.runCurrent()
            assertEquals(0, inputs.activeSubscriptions)

            EngineWarningReadoutItem.entries.forEach { item ->
                inputs.warningTexts.getValue(item).update { "再購読: ${item.name}" }
            }
            assertEquals(
                IracingWindowsAutoReadoutEngineWarningDetailUiState(warningTexts = inputs.currentTexts()),
                flow.first(),
            )
            assertEquals(0, inputs.activeSubscriptions)
        }

    private class Inputs {
        val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
        val warningTexts = EngineWarningReadoutItem.entries.associateWith { MutableStateFlow("初期: ${it.name}") }
        val isTextToSpeechAvailable = MutableStateFlow(false)
        var activeSubscriptions = 0
            private set

        fun currentTexts(): Map<EngineWarningReadoutItem, String> = warningTexts.mapValues { (_, texts) -> texts.value }

        fun flow(): Flow<IracingWindowsAutoReadoutEngineWarningDetailUiState> =
            IracingWindowsAutoReadoutEngineWarningDetailFlow(
                enabledStates = enabledStates.tracked(),
                warningTextFlows = warningTexts.mapValues { (_, texts) -> texts.tracked() },
                isTextToSpeechAvailable = isTextToSpeechAvailable.tracked(),
            ).uiState

        private fun <T> Flow<T>.tracked(): Flow<T> =
            onStart { activeSubscriptions++ }.onCompletion { activeSubscriptions-- }
    }
}
