package kurou.kodriver.feature.iracingwindowsautoreadout.vehicleapproachdetail

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsAutoReadoutVehicleApproachDetailFlowTest {
    @Test
    fun `各入力の更新を反映して UiState を合成する`() =
        runTest {
            val enabled =
                MutableStateFlow<Map<ReadoutItemKey, Boolean>>(
                    mapOf(
                        IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
                        IracingWindowsReadoutItemKey.VehicleApproach.Sustained to false,
                    ),
                )
            val duration = MutableStateFlow(7)
            val texts = VehicleApproachReadoutItem.entries.associateWith { MutableStateFlow(it.defaultText) }
            val available = MutableStateFlow(false)
            val skipFirstLap = MutableStateFlow(true)
            val states = mutableListOf<IracingWindowsAutoReadoutVehicleApproachDetailUiState>()
            backgroundScope.launch {
                IracingWindowsAutoReadoutVehicleApproachDetailFlow(enabled, duration, texts, available, skipFirstLap)
                    .uiState
                    .collect { states.add(it) }
            }
            runCurrent()
            var expected = IracingWindowsAutoReadoutVehicleApproachDetailUiState()
            assertEquals(expected, states.last())

            enabled.value =
                mapOf(
                    IracingWindowsReadoutItemKey.VehicleApproach.StartReadout to false,
                    IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true,
                )
            duration.value = 9
            runCurrent()
            expected =
                expected.copy(
                    startReadoutEnabled = false,
                    sustainedReadoutEnabled = true,
                    sustainedDurationSeconds = 9,
                )
            assertEquals(expected, states.last())

            VehicleApproachReadoutItem.entries.forEach { item ->
                texts.getValue(item).value = item.name
                runCurrent()
                expected = expected.copy(texts = expected.texts + (item to item.name))
                assertEquals(expected, states.last())
            }

            skipFirstLap.value = false
            runCurrent()
            expected = expected.copy(skipFirstLap = false)
            assertEquals(expected, states.last())

            available.value = true
            runCurrent()
            assertEquals(expected.copy(isTextToSpeechAvailable = true), states.last())
        }
}
