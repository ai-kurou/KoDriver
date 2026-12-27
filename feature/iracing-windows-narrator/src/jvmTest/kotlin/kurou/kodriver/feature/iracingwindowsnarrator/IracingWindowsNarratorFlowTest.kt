package kurou.kodriver.feature.iracingwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class IracingWindowsNarratorFlowTest {
    @Test
    fun `テレメトリは選択中だけiRacingを購読し切り替えでキャンセルする`() =
        runTest {
            val selected = MutableStateFlow(Simulator.LmuWindows)
            val telemetry = MutableSharedFlow<Int>()
            var observations = 0
            val values = mutableListOf<Int>()
            val flow =
                IracingWindowsNarratorFlow(selected).telemetry {
                    observations++
                    telemetry
                }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect { values += it } }
            runCurrent()
            assertEquals(0, observations)

            selected.update { Simulator.IracingWindows }
            runCurrent()
            assertEquals(1, telemetry.subscriptionCount.value)
            telemetry.emit(1)
            assertEquals(listOf(1), values)

            selected.update { Simulator.AceWindows }
            runCurrent()
            assertEquals(0, telemetry.subscriptionCount.value)
            telemetry.emit(2)
            assertEquals(listOf(1), values)
        }

    @Test
    fun `一覧設定と順序は選択中のシミュレーターで購読し直す`() =
        runTest {
            val selected = MutableStateFlow(Simulator.LmuWindows)
            val flow = IracingWindowsNarratorFlow(selected)
            val states = mutableListOf<Map<ReadoutItemKey, Boolean>>()
            val orders = mutableListOf<List<ReadoutItemKey>>()
            val requestedIds = mutableListOf<String>()
            val requestedOrders = mutableListOf<Simulator>()
            val stateFlow =
                flow.listEnabledStates { id ->
                    requestedIds += id
                    flowOf(mapOf(IracingWindowsReadoutItemKey.Flag.Root to (id == Simulator.IracingWindows.id)))
                }
            val orderFlow =
                flow.autoReadoutOrder { simulator ->
                    requestedOrders += simulator
                    flowOf(
                        if (simulator ==
                            Simulator.IracingWindows
                        ) {
                            listOf(IracingWindowsReadoutItemKey.Flag.Root)
                        } else {
                            emptyList<ReadoutItemKey>()
                        },
                    )
                }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { stateFlow.collect { states += it } }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { orderFlow.collect { orders += it } }
            runCurrent()
            selected.update { Simulator.IracingWindows }
            runCurrent()

            assertEquals(listOf(Simulator.LmuWindows.id, Simulator.IracingWindows.id), requestedIds)
            assertEquals(listOf(Simulator.LmuWindows, Simulator.IracingWindows), requestedOrders)
            assertEquals(false, states.first().getValue(IracingWindowsReadoutItemKey.Flag.Root))
            assertEquals(true, states.last().getValue(IracingWindowsReadoutItemKey.Flag.Root))
            assertEquals(
                listOf(emptyList<ReadoutItemKey>(), listOf<ReadoutItemKey>(IracingWindowsReadoutItemKey.Flag.Root)),
                orders,
            )
        }

    @Test
    fun `一覧と詳細のスイッチは詳細を優先して合成し更新を反映する`() =
        runTest {
            val list =
                MutableStateFlow<Map<ReadoutItemKey, Boolean>>(
                    mapOf(IracingWindowsReadoutItemKey.Flag.Root to true),
                )
            val detail = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val vehicle = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val engine = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
            val merged = mutableListOf<Map<ReadoutItemKey, Boolean>>()
            val flow =
                IracingWindowsNarratorFlow(
                    MutableStateFlow(Simulator.IracingWindows),
                ).mergedEnabledStates(list, detail, vehicle, engine)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect { merged += it } }
            runCurrent()
            detail.update {
                mapOf(
                    IracingWindowsReadoutItemKey.Flag.Root to false,
                    IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
                )
            }
            runCurrent()
            vehicle.update { mapOf(IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true) }
            runCurrent()
            engine.update { mapOf(IracingWindowsReadoutItemKey.EngineWarning.FuelPressure to false) }
            runCurrent()

            assertEquals(
                listOf<Map<ReadoutItemKey, Boolean>>(
                    mapOf(IracingWindowsReadoutItemKey.Flag.Root to true),
                    mapOf(
                        IracingWindowsReadoutItemKey.Flag.Root to false,
                        IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
                    ),
                    mapOf(
                        IracingWindowsReadoutItemKey.Flag.Root to false,
                        IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
                        IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true,
                    ),
                    mapOf(
                        IracingWindowsReadoutItemKey.Flag.Root to false,
                        IracingWindowsReadoutItemKey.Flag.GreenFlag to true,
                        IracingWindowsReadoutItemKey.VehicleApproach.Sustained to true,
                        IracingWindowsReadoutItemKey.EngineWarning.FuelPressure to false,
                    ),
                ),
                merged,
            )
        }
}
