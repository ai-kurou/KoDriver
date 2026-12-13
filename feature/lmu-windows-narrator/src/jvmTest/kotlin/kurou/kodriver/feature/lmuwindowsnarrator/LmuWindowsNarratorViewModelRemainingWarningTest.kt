@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.every
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsAllVehicleClasses
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelRemainingWarningTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `閾値以下のバーチャルエネルギー残量が来ると RemainingVirtualEnergyWarning を読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                remainingVirtualEnergyChannel = channel,
                ttsEngine = tts,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
            )

            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))

            assertEquals(listOf<SpeechEvent>(resolvedWarning), spokenTexts)
        }

    @Test
    fun `残量警告状態が継続しても2回目は読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                remainingVirtualEnergyChannel = channel,
                ttsEngine = tts,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
            )

            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))
            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))

            assertEquals(listOf<SpeechEvent>(resolvedWarning), spokenTexts)
        }

    @Test
    fun `車両クラスの購読はNarrator内の判定とブレーキ残量の計算の2つにまとめる`() =
        runTest(testDispatcher) {
            val subscriptionCount = AtomicInteger(0)
            createViewModel(
                ttsEngine = mockTts(mutableListOf()),
                vehicleClassStream =
                    MutableStateFlow<LmuWindowsVehicleClassData>(LmuWindowsVehicleClassData.P3)
                        .onStart { subscriptionCount.incrementAndGet() },
            )

            assertEquals(2, subscriptionCount.get())
        }

    @Test
    fun `車両クラスを受信するまで燃料警告を保留し受信後に読み上げる`() =
        runTest(testDispatcher) {
            val vehicleClass = MutableSharedFlow<LmuWindowsVehicleClassData>(replay = 1)
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                telemetryChannel = fuel,
                ttsEngine = mockTts(spoken),
                vehicleClassStream = vehicleClass,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                    ),
            )
            vehicleClass.emit(LmuWindowsVehicleClassData.Unknown(""))
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(emptyList<SpeechEvent>(), spoken)

            vehicleClass.emit(LmuWindowsVehicleClassData.P3)
            fuel.send(telemetryWithFuel(currentLiters = 9.0, capacityLiters = 100.0))
            assertEquals(listOf<SpeechEvent>(resolvedFuelWarning), spoken)
        }

    @Test
    fun `VEクラスのクラスが一時的に空になっても燃料警告とタイヤ過熱警告を出さない`() =
        runTest(testDispatcher) {
            val vehicleClass = MutableStateFlow<LmuWindowsVehicleClassData>(LmuWindowsVehicleClassData.Hypercar)
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val tyre = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flags = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                telemetryChannel = fuel,
                tyreTemperatureChannel = tyre,
                flagChannel = flags,
                ttsEngine = mockTts(spoken),
                vehicleClassStream = vehicleClass,
                tyreTemperatureHighThresholdByVehicleClass =
                    lmuWindowsAllVehicleClasses.associateWith {
                        if (it == LmuWindowsVehicleClassData.Hypercar) 100 else 90
                    },
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                        LmuWindowsReadoutItemKey.TyreTemperature.Root to true,
                    ),
            )
            flags.send(clearFlags())
            vehicleClass.update { LmuWindowsVehicleClassData.Unknown("") }

            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            tyre.send(tyreTemperature(fl = 95.0))

            assertEquals(emptyList<SpeechEvent>(), spoken)
        }

    @Test
    fun `車両クラスを受信するまでタイヤ過熱警告を保留し受信後に読み上げる`() =
        runTest(testDispatcher) {
            val vehicleClass = MutableSharedFlow<LmuWindowsVehicleClassData>(replay = 1)
            val tyre = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flags = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                tyreTemperatureChannel = tyre,
                flagChannel = flags,
                ttsEngine = mockTts(spoken),
                vehicleClassStream = vehicleClass,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
            )
            flags.send(clearFlags())
            tyre.send(tyreTemperature(fl = 95.0))
            assertEquals(emptyList<SpeechEvent>(), spoken)

            vehicleClass.emit(LmuWindowsVehicleClassData.P3)
            tyre.send(tyreTemperature(fl = 95.0))
            assertEquals(listOf<SpeechEvent>(LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤを冷やして")), spoken)
        }

    @Test
    fun `燃料クラスでは閾値以下で燃料警告を読み上げVE警告は出さない`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                telemetryChannel = fuel,
                remainingVirtualEnergyChannel = energy,
                ttsEngine = mockTts(spoken),
                vehicleClass = LmuWindowsVehicleClassData.P3,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true,
                    ),
            )
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.1))
            assertEquals(listOf<SpeechEvent>(resolvedFuelWarning), spoken)
        }

    @Test
    fun `手動読み上げ中に燃料警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val tts = mockTts(spoken)
            every { tts.currentReadoutItemKey } returns LmuWindowsReadoutItemKey.MyBestLap.Root
            every { tts.currentIsManual } returns true
            createViewModel(
                telemetryChannel = fuel,
                ttsEngine = tts,
                vehicleClass = LmuWindowsVehicleClassData.P3,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                    ),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingFuel.Root to false),
            )
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(emptyList<SpeechEvent>(), spoken)

            every { tts.currentReadoutItemKey } returns null
            every { tts.currentIsManual } returns false
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(listOf<SpeechEvent>(resolvedFuelWarning), spoken)

            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(listOf<SpeechEvent>(resolvedFuelWarning), spoken)
        }

    @Test
    fun `VEクラスではVE警告を出し燃料警告は出さない`() =
        runTest(testDispatcher) {
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                telemetryChannel = fuel,
                remainingVirtualEnergyChannel = energy,
                ttsEngine = mockTts(spoken),
                vehicleClass = LmuWindowsVehicleClassData.Gt3,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                        LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true,
                    ),
            )
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.1))
            assertEquals(listOf<SpeechEvent>(resolvedWarning), spoken)
        }

    @Test
    fun `手動読み上げ中にタイヤ摩耗警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            every { tts.currentReadoutItemKey } returns LmuWindowsReadoutItemKey.MyBestLap.Root
            every { tts.currentIsManual } returns true
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to false),
            )

            channel.send(tyreWear(fl = 0.4))
            assertEquals(emptyList<SpeechEvent>(), spokenTexts)

            every { tts.currentReadoutItemKey } returns null
            every { tts.currentIsManual } returns false
            channel.send(tyreWear(fl = 0.4))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT, resolvedText = "タイヤ摩耗 フロントレフト 残り40%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `手動読み上げ中にブレーキ摩耗警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            every { tts.currentReadoutItemKey } returns LmuWindowsReadoutItemKey.MyBestLap.Root
            every { tts.currentIsManual } returns true
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to false),
            )

            // 新品の厚みを先に受け取り、次の周期で残量20%以下の警告を発生させる。
            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))
            assertEquals(emptyList<SpeechEvent>(), spokenTexts)

            every { tts.currentReadoutItemKey } returns null
            every { tts.currentIsManual } returns false
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeWearLow(9, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ摩耗 フロントレフト 残り9%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `手動読み上げ中にVE警告が読まれなかった場合は手動の終了後に再度判定して読み上げる`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val tts = mockTts(spoken)
            every { tts.currentReadoutItemKey } returns LmuWindowsReadoutItemKey.MyBestLap.Root
            every { tts.currentIsManual } returns true
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                ttsEngine = tts,
                vehicleClass = LmuWindowsVehicleClassData.Gt3,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
            )

            energy.send(remainingVirtualEnergy(remainingRatio = 0.1))
            assertEquals(emptyList<SpeechEvent>(), spoken)

            every { tts.currentReadoutItemKey } returns null
            every { tts.currentIsManual } returns false
            energy.send(remainingVirtualEnergy(remainingRatio = 0.1))

            assertEquals(listOf<SpeechEvent>(resolvedWarning), spoken)
        }

    @Test
    fun `燃料警告のRootまたはWarningReadoutが無効なら通知しない`() =
        runTest(testDispatcher) {
            listOf<Map<ReadoutItemKey, Boolean>>(
                mapOf(LmuWindowsReadoutItemKey.RemainingFuel.Root to false),
                mapOf(
                    LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                    LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to false,
                ),
            ).forEach { overrides ->
                val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
                val spoken = mutableListOf<SpeechEvent>()
                createViewModel(
                    telemetryChannel = fuel,
                    ttsEngine = mockTts(spoken),
                    vehicleClass = LmuWindowsVehicleClassData.Unknown("UNKNOWN"),
                    enabledOverrides = overrides,
                )
                fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
                assertEquals(emptyList<SpeechEvent>(), spoken)
            }
        }

    @Test
    fun `他シミュレーター選択中は燃料を購読せず切り替え後に最新燃料から警告する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.Gt7Ps5)
            val fuel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            createViewModel(
                telemetryChannel = fuel,
                selectedSimulatorFlow = selected,
                ttsEngine = mockTts(spoken),
                vehicleClass = LmuWindowsVehicleClassData.P3,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.RemainingFuel.Root to true,
                        LmuWindowsReadoutItemKey.RemainingFuel.WarningReadout to true,
                    ),
            )
            fuel.send(telemetryWithFuel(currentLiters = 1.0, capacityLiters = 100.0))
            assertEquals(emptyList<SpeechEvent>(), spoken)
            selected.value = Simulator.LmuWindows
            fuel.send(telemetryWithFuel(currentLiters = 10.0, capacityLiters = 100.0))
            assertEquals(listOf<SpeechEvent>(resolvedFuelWarning), spoken)
        }

    @Test
    fun `残量が閾値より上に戻るとバーチャルエネルギー残量を再度読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                remainingVirtualEnergyChannel = channel,
                ttsEngine = tts,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
            )

            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))
            channel.send(remainingVirtualEnergy(remainingRatio = 0.6))
            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))

            assertEquals(
                listOf<SpeechEvent>(
                    resolvedWarning,
                    resolvedWarning,
                ),
                spokenTexts,
            )
        }

    @Test
    fun `バーチャルエネルギー残量項目が無効なら読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                remainingVirtualEnergyChannel = channel,
                ttsEngine = tts,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to false),
            )

            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `バーチャルエネルギー残量の読み上げでテレメトリログを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                remainingVirtualEnergyChannel = channel,
                ttsEngine = tts,
                remainingVirtualEnergyThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root)

            channel.send(remainingVirtualEnergy(remainingRatio = 0.4))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousRemainingVirtualEnergy":null""")
            assertContains(log.telemetryJson, """"remainingVirtualEnergy":{"remainingRatio":0.4""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
