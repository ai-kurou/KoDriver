@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemTextDefault
import kurou.kodriver.domain.manualreadout.model.ManualReadoutItemRequest
import kurou.kodriver.domain.manualreadout.model.ManualReadoutRequest
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelManualReadoutItemTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `手動エネルギー周回数は蓄積前と鮮度切れをデータ無しにし自動スイッチに依存しない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value
            val root = LmuWindowsReadoutItemKey.PitTiming.Root
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("laps", listOf(key))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false),
                pitTimingEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy to false),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = 0L, root)
            val request = ManualReadoutRequest(Simulator.LmuWindows, "laps")
            requests.send(request)
            tyres.send(tyreWear())
            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            requests.send(request)
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            requests.send(request)
            requests.send(request)
            assertEquals(logs[2].telemetryJson, logs[3].telemetryJson)
            currentTime = 5_000L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            currentTime = 5_001L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            assertEquals(
                listOf(
                    "バーチャルエネルギーの残り周回数はデータがありません",
                    "バーチャルエネルギーの残り周回数はデータがありません",
                    "バーチャルエネルギーは残り約4周",
                    "バーチャルエネルギーは残り約4周",
                    "バーチャルエネルギーは残り約4周",
                    "バーチャルエネルギーの残り周回数はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(6) { root }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動エネルギー周回数を読んでも同じ周回の自動ピット判定を抑制しない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                manualRequestChannel = requests,
                manualSets =
                    listOf(ManualReadoutSet("laps", listOf(LmuWindowsReadoutItemKey.PitTiming.VirtualEnergy.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )
            tyres.send(tyreWear())
            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.5))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "laps"))
            currentTime = 60_000L
            energy.send(remainingVirtualEnergy(remainingRatio = 0.5))
            assertEquals(
                listOf("バーチャルエネルギーは残り約2周", "バーチャルエネルギー切れのため2周以内にピットイン"),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動クラス内ギャップは未受信と5秒超をデータ無しにし鮮度内は自動スイッチに関係なく読む`() =
        runTest(testDispatcher) {
            val gaps = Channel<LmuWindowsClassCarGapData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val gap = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
            val root = LmuWindowsReadoutItemKey.VehicleApproach.Root
            var time = 0L
            createViewModel(
                classCarGapChannel = gaps,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("gap", listOf(gap))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false),
                queueEnabledOverrides = mapOf(root to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "gap")
            requests.send(request)
            gaps.send(
                LmuWindowsClassCarGapData(
                    gapAheadSeconds = 1.26,
                    gapBehindSeconds = 3.04,
                    classPosition = 2,
                    classVehicleCount = 5,
                ),
            )
            requests.send(request)
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            assertEquals(
                listOf(
                    "クラス内前後車とのギャップはデータがありません",
                    "前方1.3秒、後方3.0秒",
                    "前方1.3秒、後方3.0秒",
                    "クラス内前後車とのギャップはデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(4) { root }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動FFB出力は未受信と5秒超をデータ無しにし鮮度内は自動スイッチに関係なく出力値の絶対値を読む`() =
        runTest(testDispatcher) {
            val ffb = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.FfbClipping.Root
            var time = 0L
            createViewModel(
                ffbClippingChannel = ffb,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("ffb", listOf(key.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "ffb")
            requests.send(request)
            ffb.send(LmuWindowsFfbClippingData(-0.456f))
            requests.send(request)
            time = 5_000L
            requests.send(request)
            time = 5_001L
            requests.send(request)
            assertEquals(
                listOf("FFB出力はデータがありません", "FFB出力は46%", "FFB出力は46%", "FFB出力はデータがありません"),
                spoken.map { it.narratedText },
            )
            assertEquals(List(4) { key }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動クラス内ギャップはトップと最後尾の固定文言を読みシミュレーター切り替えで古い値を破棄する`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val gaps = Channel<LmuWindowsClassCarGapData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val gap = LmuWindowsReadoutItemKey.ClassCarGap.Root.value
            createViewModel(
                classCarGapChannel = gaps,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("gap", listOf(gap))),
                selectedSimulatorFlow = selected,
                ttsEngine = mockTts(spoken),
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "gap")
            gaps.send(LmuWindowsClassCarGapData(null, null, classPosition = 1, classVehicleCount = 1))
            requests.send(request)
            selected.update { Simulator.Gt7Ps5 }
            requests.send(request)
            selected.update { Simulator.LmuWindows }
            requests.send(request)
            assertEquals(
                listOf("クラス内先頭です、クラス内最後尾です", "クラス内前後車とのギャップはデータがありません"),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動燃料周回数は追跡前と燃料の鮮度切れをデータ無しにし自動設定に依存しない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Laps.value
            val root = LmuWindowsReadoutItemKey.RemainingFuel.Root
            // ピットタイミングの未受信・鮮度切れに依存しないことも確認する。
            var currentTime = 10_000L
            createViewModel(
                telemetryChannel = telemetry,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("fuel-laps", listOf(key))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false, LmuWindowsReadoutItemKey.PitTiming.Root to false),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            val request = ManualReadoutRequest(Simulator.LmuWindows, "fuel-laps")
            requests.send(request)
            telemetry.send(fakeTelemetryData(currentLap = 2, fuelCurrentLiters = 80.0, fuelCapacityLiters = 100.0))
            requests.send(request)
            listOf(3 to 70.0, 3 to 60.0, 4 to 50.0).forEach { (lap, liters) ->
                telemetry.send(
                    fakeTelemetryData(currentLap = lap, fuelCurrentLiters = liters, fuelCapacityLiters = 100.0),
                )
            }
            requests.send(request)
            requests.send(request)
            assertEquals(logs[2].telemetryJson, logs[3].telemetryJson)
            currentTime = 15_000L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            currentTime = 15_001L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            assertEquals(
                listOf(
                    "燃料残り周回数はデータがありません",
                    "燃料残り周回数はデータがありません",
                    "燃料は残り約5周",
                    "燃料は残り約5周",
                    "燃料は残り約5周",
                    "燃料残り周回数はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(6) { root }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動タイヤ摩耗周回数は蓄積前と鮮度切れをデータ無しにし自動スイッチに依存しない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val key = LmuWindowsReadoutItemKey.PitTiming.TyreWear.value
            val root = LmuWindowsReadoutItemKey.PitTiming.Root
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("laps", listOf(key))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(root to false),
                pitTimingEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.TyreWear to false),
                currentTimeMs = { currentTime },
            )
            stubTelemetryLogSave(logs, createdAt = 0L, root)
            val request = ManualReadoutRequest(Simulator.LmuWindows, "laps")
            requests.send(request)
            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyres.send(tyreWear(fl = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            requests.send(request)
            tyres.send(tyreWear(fl = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            requests.send(request)
            requests.send(request)
            assertEquals(logs[2].telemetryJson, logs[3].telemetryJson)
            currentTime = 5_000L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            currentTime = 5_001L
            stubTelemetryLogSave(logs, createdAt = currentTime, root)
            requests.send(request)
            assertEquals(
                listOf(
                    "タイヤ摩耗の残り周回数はデータがありません",
                    "タイヤ摩耗の残り周回数はデータがありません",
                    "タイヤは残り約4周",
                    "タイヤは残り約4周",
                    "タイヤは残り約4周",
                    "タイヤ摩耗の残り周回数はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(6) { root }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `手動タイヤ摩耗周回数を読んでも同じ周回の自動ピット判定を抑制しない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val tyres = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            var currentTime = 0L
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = tyres,
                manualRequestChannel = requests,
                manualSets =
                    listOf(ManualReadoutSet("laps", listOf(LmuWindowsReadoutItemKey.PitTiming.TyreWear.value))),
                pitTimingTyreWearLapsThreshold = 3,
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentTimeMs = { currentTime },
            )
            energy.send(remainingVirtualEnergy(remainingRatio = 1.0))
            tyres.send(tyreWear(fl = 1.0))
            telemetry.send(fakeTelemetryData(currentLap = 0, bestLapTimeMs = 90_000L))
            telemetry.send(fakeTelemetryData(currentLap = 1, bestLapTimeMs = 90_000L))
            tyres.send(tyreWear(fl = 0.8))
            telemetry.send(fakeTelemetryData(currentLap = 2, bestLapTimeMs = 90_000L))
            tyres.send(tyreWear(fl = 0.5))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "laps"))
            currentTime = 60_000L
            tyres.send(tyreWear(fl = 0.5))
            assertEquals(
                listOf("タイヤは残り約2周", "タイヤ摩耗のため2周以内にピットイン"),
                spoken.map { it.narratedText },
            )
        }

    @Test
    fun `手動タイヤ温度は過熱と低温の自動警告状態を維持しフラッグ通知で鮮度を更新しない`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flags = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            var time = 0L
            createViewModel(
                tyreTemperatureChannel = temperature,
                flagChannel = flags,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("temperature", listOf(key.value))),
                enabledOverrides = mapOf(key to true),
                tyreTemperatureHighThreshold = 90,
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to true),
                ttsEngine = mockTts(spoken),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "temperature")
            flags.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            temperature.send(tyreTemperature(fl = 95.0))
            requests.send(request)
            temperature.send(tyreTemperature(fl = 100.0))
            assertEquals(listOf("タイヤ過熱 フロントレフト 95℃", "フロントレフトのタイヤ温度は95℃"), spoken.map { it.narratedText })
            temperature.send(tyreTemperature(fl = 55.0))
            flags.send(clearFlags(gamePhase = SessionPhase.GARAGE))
            requests.send(request)
            temperature.send(tyreTemperature(fl = 55.0))
            assertEquals(
                listOf("タイヤ過熱 フロントレフト 95℃", "フロントレフトのタイヤ温度は95℃", "タイヤ低温 フロントライト 20℃", "フロントレフトのタイヤ温度は55℃"),
                spoken.map { it.narratedText },
            )
            time = 5_001L
            flags.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            requests.send(request)
            assertEquals("タイヤ温度はデータがありません", spoken.last().narratedText)
            temperature.send(tyreTemperature(fl = 95.0))
            assertEquals("タイヤ過熱 フロントレフト 95℃", spoken.last().narratedText)
            assertEquals(6, spoken.size)
        }

    @Test
    fun `音声の項目依頼は保存済みセットに関係なく指定項目を既定文言で読む`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val itemRequests = Channel<ManualReadoutItemRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            createViewModel(
                telemetryChannel = telemetry,
                manualItemRequestChannel = itemRequests,
                manualSets = emptyList(),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            itemRequests.send(ManualReadoutItemRequest(Simulator.LmuWindows, key.value))
            assertEquals(
                listOf(lmuWindowsManualReadoutItemTextDefault(key.value).replace("{laptime}", "1分23秒456")),
                spoken.map { it.narratedText },
            )
            assertEquals(key, spoken.single().readoutItemKey)
        }

    @Test
    fun `音声の項目依頼が開始音なしの指定なら開始音を鳴らさず読み上げる`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val itemRequests = Channel<ManualReadoutItemRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.currentIsManual } returns false
            every { ttsEngine.speak(capture(spoken), false, true, false) } just Runs
            val logJson = slot<String>()
            val expectedText = lmuWindowsManualReadoutItemTextDefault(key.value).replace("{laptime}", "1分23秒456")
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.LmuWindows,
                                key,
                                expectedText,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.VOICE,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                logJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createViewModel(
                telemetryChannel = telemetry,
                manualItemRequestChannel = itemRequests,
                manualSets = emptyList(),
                ttsEngine = ttsEngine,
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            val request =
                ManualReadoutItemRequest(
                    Simulator.LmuWindows,
                    key.value,
                    playStartSound = false,
                    matchedPhrase = "自己ベスト",
                )
            itemRequests.send(request)
            assertEquals(listOf(request), notifiedSpoken)
            assertEquals(
                listOf(lmuWindowsManualReadoutItemTextDefault(key.value).replace("{laptime}", "1分23秒456")),
                spoken.map { it.narratedText },
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(spoken.single(), false, true, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.LmuWindows,
                        key,
                        expectedText,
                        NarrationOutcome.SPOKEN,
                        NarrationSource.VOICE,
                        logJson.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `音声の項目依頼はLMU以外のシミュレーター宛てなら読まない`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val itemRequests = Channel<ManualReadoutItemRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            createViewModel(
                telemetryChannel = telemetry,
                manualItemRequestChannel = itemRequests,
                manualSets = emptyList(),
                ttsEngine = mockTts(spoken),
            )
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            itemRequests.send(ManualReadoutItemRequest(Simulator.AceWindows, key.value))
            assertEquals(emptyList(), spoken)
            assertEquals(emptyList(), notifiedSpoken)
        }

    @Test
    fun `音声の項目依頼の読み上げが例外で失敗しても記録して次の依頼を処理する`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val itemRequests = Channel<ManualReadoutItemRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
            val tts = mockTts(spoken)
            var failSpeak = true
            val attempted = mutableListOf<SpeechEvent>()
            listOf(false, true).forEach { queue ->
                every { ttsEngine.speak(capture(attempted), queue = queue, isManual = true) } answers {
                    check(!failSpeak) { "speak failed" }
                    spoken.add(firstArg())
                }
            }
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                manualItemRequestChannel = itemRequests,
                manualSets = emptyList(),
                ttsEngine = tts,
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            val errorCapture = Class.forName("kurou.kodriver.domain.ErrorCaptureKt").kotlin
            val captured = slot<Throwable>()
            mockkStatic(errorCapture)
            every { captureError(capture(captured)) } returns Unit
            try {
                energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
                itemRequests.send(ManualReadoutItemRequest(Simulator.LmuWindows, key.value))
                assertTrue(captured.isCaptured)
                assertEquals(emptyList(), spoken)
                failSpeak = false
                itemRequests.send(ManualReadoutItemRequest(Simulator.LmuWindows, key.value))
                assertEquals(
                    listOf(lmuWindowsManualReadoutItemTextDefault(key.value).replace("{percent}", "80")),
                    spoken.map { it.narratedText },
                )
                // 例外で読めなかった1回目は通知せず、読めた2回目だけ通知する
                assertEquals(1, notifiedSpoken.size)
                verify(exactly = 1) { captureError(captured.captured) }
                confirmVerified(errorCapture)
            } finally {
                unmockkStatic(errorCapture)
            }
        }

    @Test
    fun `手動セットは自己ベストとVEとタイヤを保存順に連結する`() =
        runTest(testDispatcher) {
            val telemetry = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            createViewModel(
                telemetryChannel = telemetry,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "mixed",
                            listOf(
                                key.value,
                                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            ),
                            mapOf(key.value to "記録{laptime}"),
                        ),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            telemetry.send(fakeTelemetryData(bestLapTimeMs = 83_456L))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            wear.send(tyreWear(fl = 0.7))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "mixed"))
            assertEquals(
                listOf("記録1分23秒456、バーチャルエネルギーは残り80%、フロントレフトのタイヤは残り70%"),
                spoken.map { it.narratedText },
            )
            assertEquals(key, spoken.single().readoutItemKey)
        }

    @Test
    fun `手動セットはタイヤ温度とVEとタイヤを保存順に連結する`() =
        runTest(testDispatcher) {
            val temperature = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            createViewModel(
                tyreTemperatureChannel = temperature,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "mixed",
                            listOf(
                                key.value,
                                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            ),
                            mapOf(key.value to "温度{celsius}℃"),
                        ),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            temperature.send(tyreTemperature(fl = 80.0, fr = 90.5, rl = 85.0, rr = 75.0))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            wear.send(tyreWear(fl = 0.7))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "mixed"))
            assertEquals(
                listOf("温度91℃、バーチャルエネルギーは残り80%、フロントレフトのタイヤは残り70%"),
                spoken.map { it.narratedText },
            )
            assertEquals(key, spoken.single().readoutItemKey)
        }

    @Test
    fun `手動セットはブレーキ温度とVEとタイヤを保存順に連結する`() =
        runTest(testDispatcher) {
            val brake = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeTemperature.Root
            createViewModel(
                brakeTemperatureChannel = brake,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "mixed",
                            listOf(
                                key.value,
                                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            ),
                            mapOf(key.value to "温度{celsius}℃"),
                        ),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            brake.send(brakeTemperature(fl = 400.0, fr = 500.5, rl = 450.0, rr = 350.0))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            wear.send(tyreWear(fl = 0.7))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "mixed"))
            assertEquals(
                listOf("温度501℃、バーチャルエネルギーは残り80%、フロントレフトのタイヤは残り70%"),
                spoken.map { it.narratedText },
            )
            assertEquals(key, spoken.single().readoutItemKey)
        }

    @Test
    fun `手動セットはブレーキ残量とVEとタイヤを保存順に連結する`() =
        runTest(testDispatcher) {
            val brake = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val key = LmuWindowsReadoutItemKey.BrakeWear.Root
            createViewModel(
                brakeWearChannel = brake,
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets =
                    listOf(
                        ManualReadoutSet(
                            "mixed",
                            listOf(
                                key.value,
                                LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root.value,
                                LmuWindowsReadoutItemKey.TyreWear.Root.value,
                            ),
                            mapOf(key.value to "{wheel}のブレーキ{percent}%"),
                        ),
                    ),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(key to false),
                queueEnabledOverrides = mapOf(key to false),
            )
            brake.send(brakeWearData(thickness = 0.035f))
            brake.send(brakeWearData(thickness = 0.03f))
            energy.send(remainingVirtualEnergy(remainingRatio = 0.8))
            wear.send(tyreWear(fl = 0.7))
            requests.send(ManualReadoutRequest(Simulator.LmuWindows, "mixed"))
            assertEquals(
                listOf("フロントレフトのブレーキ50%、バーチャルエネルギーは残り80%、フロントレフトのタイヤは残り70%"),
                spoken.map { it.narratedText },
            )
            assertEquals(key, spoken.single().readoutItemKey)
        }

    @Test
    fun `複数項目の手動依頼は欠損と鮮度を反映し依頼ごとに一発話にする`() =
        runTest(testDispatcher) {
            val energy = Channel<LmuWindowsVirtualEnergyData>(Channel.UNLIMITED)
            val wear = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val requests = Channel<ManualReadoutRequest>(Channel.UNLIMITED)
            val spoken = mutableListOf<SpeechEvent>()
            val energyKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root
            val tyreKey = LmuWindowsReadoutItemKey.TyreWear.Root
            var time = 0L
            createViewModel(
                remainingVirtualEnergyChannel = energy,
                tyreWearChannel = wear,
                manualRequestChannel = requests,
                manualSets = listOf(ManualReadoutSet("both", listOf("unknown", energyKey.value, tyreKey.value))),
                ttsEngine = mockTts(spoken),
                enabledOverrides = mapOf(energyKey to false, tyreKey to false),
                queueEnabledOverrides = mapOf(energyKey to false, tyreKey to false),
                currentTimeMs = { time },
            )
            val request = ManualReadoutRequest(Simulator.LmuWindows, "both")
            requests.send(request)
            energy.send(remainingVirtualEnergy(remainingRatio = 0.5))
            requests.send(request)
            time = 1L
            wear.send(tyreWear(fl = 0.795))
            requests.send(request)
            time = 5_001L
            requests.send(request)
            time = 5_002L
            requests.send(request)
            assertEquals(
                listOf(
                    "バーチャルエネルギー残量はデータがありません、タイヤ摩耗はデータがありません",
                    "バーチャルエネルギーは残り50%、タイヤ摩耗はデータがありません",
                    "バーチャルエネルギーは残り50%、フロントレフトのタイヤは残り80%",
                    "バーチャルエネルギー残量はデータがありません、フロントレフトのタイヤは残り80%",
                    "バーチャルエネルギー残量はデータがありません、タイヤ摩耗はデータがありません",
                ),
                spoken.map { it.narratedText },
            )
            assertEquals(List(5) { energyKey }, spoken.map { it.readoutItemKey })
        }

    @Test
    fun `自由文言の解決に失敗しても次のテレメトリを収集して読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            val key = LmuWindowsReadoutItemKey.Flag.Root
            val skippedJson = slot<String>()
            val spokenJson = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.LmuWindows,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                skippedJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.LmuWindows,
                                key,
                                "復旧",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                spokenJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createViewModel(
                flagChannel = channel,
                ttsEngine = tts,
                readoutTextOverride = {
                    if (it is LmuWindowsBlueFlag) error("preference error")
                    "復旧"
                },
            )

            channel.send(clearFlags())
            channel.send(clearFlags(playerFlag = PrimaryFlag.BLUE))
            channel.send(clearFlags(gamePhase = SessionPhase.RED_FLAG))

            assertEquals(listOf<SpeechEvent>(LmuWindowsRedFlag("復旧")), spokenTexts)
            verify(exactly = 1) { tts.currentReadoutItemKey }
            verify(exactly = 1) { tts.speak(LmuWindowsRedFlag("復旧"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.LmuWindows,
                        key,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        skippedJson.captured,
                    ),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.LmuWindows,
                        key,
                        "復旧",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        spokenJson.captured,
                    ),
                )
            }
            confirmVerified(tts, telemetryLogRepository)
        }
}
