@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingLapGateState
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsPitTimingTrackingState
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelLapTrackingTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `燃料周回追跡は自動設定に依存せずLMU選択中だけ状態を更新する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            createViewModel(
                telemetryChannel = telemetry,
                selectedSimulatorFlow = selected,
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false, LmuWindowsReadoutItemKey.PitTiming.Root to false),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, key)
            telemetry.send(fakeTelemetryData(currentLap = 2, fuelCurrentLiters = 75.25, fuelCapacityLiters = 100.0))
            assertEquals(emptyList<SpeechEvent>(), spoken)
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, "状態確認")
            debugRequests.emit(request)
            val initialTracking =
                Json.decodeFromJsonElement<LmuWindowsPitTimingTrackingState>(
                    Json
                        .parseToJsonElement(logs.single().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingFuel")
                        .jsonObject
                        .getValue("trackingState"),
                )
            assertEquals(LmuWindowsPitTimingTrackingState(), initialTracking)

            selected.value = Simulator.LmuWindows
            telemetry.send(fakeTelemetryData(currentLap = 2, fuelCurrentLiters = 75.25, fuelCapacityLiters = 100.0))
            assertEquals(1, spoken.size)
            debugRequests.emit(request)
            val tracking =
                Json.decodeFromJsonElement<LmuWindowsPitTimingTrackingState>(
                    Json
                        .parseToJsonElement(logs.last().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingFuel")
                        .jsonObject
                        .getValue("trackingState"),
                )
            assertEquals(2, tracking.currentLap)
            assertEquals(0.7525, tracking.currentValue)
            assertEquals(123L, tracking.observedAtMs)
            assertEquals(null, tracking.lastValidLapConsumption)
        }

    @Test
    fun `燃料周回追跡はLMUの選択解除で蓄積した消費量を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            createViewModel(
                telemetryChannel = telemetry,
                selectedSimulatorFlow = selected,
                ttsEngine = mockTts(mutableListOf()),
                enabledOverrides = mapOf(key to false, LmuWindowsReadoutItemKey.PitTiming.Root to false),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, key)
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, "状態確認")

            fun trackingFromLastLog(): LmuWindowsPitTimingTrackingState =
                Json.decodeFromJsonElement<LmuWindowsPitTimingTrackingState>(
                    Json
                        .parseToJsonElement(logs.last().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingFuel")
                        .jsonObject
                        .getValue("trackingState"),
                )

            listOf(2 to 80.0, 3 to 70.0, 3 to 60.0, 4 to 50.0).forEach { (lap, liters) ->
                telemetry.send(
                    fakeTelemetryData(currentLap = lap, fuelCurrentLiters = liters, fuelCapacityLiters = 100.0),
                )
            }
            debugRequests.emit(request)
            assertEquals(0.1, assertNotNull(trackingFromLastLog().lastValidLapConsumption), 1e-10)

            selected.value = Simulator.Gt7Ps5
            selected.value = Simulator.LmuWindows
            debugRequests.emit(request)
            assertEquals(
                LmuWindowsPitTimingLapGateState(),
                Json.decodeFromJsonElement<LmuWindowsPitTimingLapGateState>(
                    Json
                        .parseToJsonElement(logs.last().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingLapGate"),
                ),
            )
            telemetry.send(fakeTelemetryData(currentLap = 4, fuelCurrentLiters = 40.0, fuelCapacityLiters = 100.0))
            debugRequests.emit(request)
            val tracking = trackingFromLastLog()
            assertEquals(null, tracking.lastValidLapConsumption)
            assertEquals(0.4, tracking.currentLapStartValue)
        }

    @Test
    fun `バーチャルエネルギー周回追跡はLMUの選択解除で蓄積した消費量を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val root = LmuWindowsReadoutItemKey.PitTiming.Root
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                selectedSimulatorFlow = selected,
                manualRequestChannel = requests,
                manualSets =
                    listOf(ManualReadoutSet("laps", listOf(LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, root)
            val request = DebugReadoutRequest(Simulator.LmuWindows, root, "状態確認")

            fun trackingFromLastLog(): LmuWindowsPitTimingTrackingState =
                Json.decodeFromJsonElement<LmuWindowsPitTimingTrackingState>(
                    Json
                        .parseToJsonElement(logs.last().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingVirtualEnergy")
                        .jsonObject
                        .getValue("trackingState"),
                )

            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyres.send(tyreWear(fl = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            debugRequests.emit(request)
            assertEquals(0.2, assertNotNull(trackingFromLastLog().lastValidLapConsumption), 1e-10)

            selected.value = Simulator.Gt7Ps5
            selected.value = Simulator.LmuWindows
            debugRequests.emit(request)
            assertEquals(LmuWindowsPitTimingTrackingState(), trackingFromLastLog())
            val telemetryJson = logs.last().telemetryJson
            val jsonElement = Json.parseToJsonElement(telemetryJson)
            val jsonObject = jsonElement.jsonObject
            val resetState = jsonObject.getValue("state").jsonObject
            assertEquals(
                "-1",
                resetState
                    .getValue(
                        "pitTimingVirtualEnergy",
                    ).jsonObject
                    .getValue("lastAnnouncedLaps")
                    .jsonPrimitive.content,
            )
            assertEquals(
                "-1",
                resetState
                    .getValue(
                        "pitTimingVirtualEnergy",
                    ).jsonObject
                    .getValue("lastEvaluationLap")
                    .jsonPrimitive.content,
            )

            selected.value = Simulator.LmuWindows
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.6))
            debugRequests.emit(request)
            assertEquals(null, trackingFromLastLog().lastValidLapConsumption)
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "laps"))
            assertEquals("バーチャルエネルギーの残り周回数はデータがありません", spoken.last().narratedText)
        }

    @Test
    fun `タイヤ摩耗周回追跡はLMUの選択解除で蓄積した消費量を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val root = LmuWindowsReadoutItemKey.PitTiming.Root
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                selectedSimulatorFlow = selected,
                manualRequestChannel = requests,
                manualSets =
                    listOf(ManualReadoutSet("laps", listOf(LmuWindowsReadoutItemKey.PitTiming.TyreWear.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, root)
            val request = DebugReadoutRequest(Simulator.LmuWindows, root, "状態確認")

            fun trackingFromLastLog(): LmuWindowsPitTimingTrackingState =
                Json.decodeFromJsonElement<LmuWindowsPitTimingTrackingState>(
                    Json
                        .parseToJsonElement(logs.last().telemetryJson)
                        .jsonObject
                        .getValue("state")
                        .jsonObject
                        .getValue("pitTimingTyreWear")
                        .jsonObject
                        .getValue("trackingState"),
                )

            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyres.send(tyreWear(fl = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            tyres.send(tyreWear(fl = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            debugRequests.emit(request)
            assertEquals(0.2, assertNotNull(trackingFromLastLog().lastValidLapConsumption), 1e-10)

            selected.value = Simulator.Gt7Ps5
            selected.value = Simulator.LmuWindows
            debugRequests.emit(request)
            assertEquals(LmuWindowsPitTimingTrackingState(), trackingFromLastLog())
            val telemetryJson = logs.last().telemetryJson
            val jsonElement = Json.parseToJsonElement(telemetryJson)
            val jsonObject = jsonElement.jsonObject
            val resetState = jsonObject.getValue("state").jsonObject
            assertEquals(
                "-1",
                resetState
                    .getValue("pitTimingTyreWear")
                    .jsonObject
                    .getValue("lastAnnouncedLaps")
                    .jsonPrimitive.content,
            )
            assertEquals(
                "-1",
                resetState
                    .getValue("pitTimingTyreWear")
                    .jsonObject
                    .getValue("lastEvaluationLap")
                    .jsonPrimitive.content,
            )

            selected.value = Simulator.LmuWindows
            telemetry.send(fakeTelemetryData(currentLap = 3, bestLapTimeMs = 90_000L))
            tyres.send(tyreWear(fl = 0.6))
            debugRequests.emit(request)
            assertEquals(null, trackingFromLastLog().lastValidLapConsumption)
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "laps"))
            assertEquals("タイヤ摩耗の残り周回数はデータがありません", spoken.last().narratedText)
        }
}
