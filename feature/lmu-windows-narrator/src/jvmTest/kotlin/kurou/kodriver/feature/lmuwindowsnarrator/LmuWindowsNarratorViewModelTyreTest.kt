@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsTyreCold
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsAllVehicleClasses
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelTyreTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `閾値以上のタイヤ温度が来ると TyreOverheat を読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(
                listOf<SpeechEvent>(LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤを冷やして")),
                spokenTexts,
            )
        }

    @Test
    fun `走行中の車両クラスに対応する閾値未満では TyreOverheat を読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                vehicleClass = LmuWindowsVehicleClassData.Gt3,
                tyreTemperatureHighThresholdByVehicleClass =
                    lmuWindowsAllVehicleClasses.associateWith { vehicleClass ->
                        if (vehicleClass == LmuWindowsVehicleClassData.Gt3) 100 else 90
                    },
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `高温状態が継続しても2回目は読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))
            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(
                listOf<SpeechEvent>(LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤを冷やして")),
                spokenTexts,
            )
        }

    @Test
    fun `全タイヤが閾値以下に戻ると再度読み上げ可能になる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))
            channel.send(tyreTemperature(fl = 20.0))
            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤを冷やして"),
                    LmuWindowsTyreOverheat(95, WheelIndex.FRONT_LEFT, "タイヤを冷やして"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `タイヤ温度項目が無効なら読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to false),
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `過熱警告スイッチがOFFのときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                tyreTemperatureOverheatWarningEnabled = false,
            )
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `タイヤ温度読み上げが発生したらテレメトリを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                tyreTemperatureHighThreshold = 90,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.TyreTemperature.Root)
            flagChannel.send(clearFlags())

            channel.send(tyreTemperature(fl = 95.0))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals("タイヤを冷やして", log.narratedText)
            assertEquals(NarrationOutcome.QUEUED, log.narrationOutcome)
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.TyreTemperature.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(
                log.telemetryJson,
                """"input":{"tyreCarcassTemperature":{"wheels":{"FRONT_LEFT":95.0,"FRONT_RIGHT":20.0,""" +
                    """"REAR_LEFT":20.0,"REAR_RIGHT":20.0}},"raceFlags":{""",
            )
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123""")
            assertContains(log.telemetryJson, """"overheatState":{""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }

    @Test
    fun `閾値以下のタイヤ残存率が来ると TyreWearWarning を読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
            )

            channel.send(tyreWear(fl = 0.4))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT, resolvedText = "タイヤ摩耗 フロントレフト 残り40%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `摩耗警告状態が継続しても2回目は読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
            )

            channel.send(tyreWear(fl = 0.4))
            channel.send(tyreWear(fl = 0.4))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT, resolvedText = "タイヤ摩耗 フロントレフト 残り40%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `全タイヤが閾値未満に戻るとタイヤ摩耗を再度読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
            )

            channel.send(tyreWear(fl = 0.4))
            channel.send(tyreWear(fl = 0.6))
            channel.send(tyreWear(fl = 0.4))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT, resolvedText = "タイヤ摩耗 フロントレフト 残り40%"),
                    LmuWindowsTyreWearWarning(40, WheelIndex.FRONT_LEFT, resolvedText = "タイヤ摩耗 フロントレフト 残り40%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `タイヤ摩耗項目が無効なら読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to false),
            )

            channel.send(tyreWear(fl = 0.4))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `タイヤ摩耗の読み上げでテレメトリログを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreWearData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreWearChannel = channel,
                ttsEngine = tts,
                tyreWearThresholdPercentage = 50,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreWear.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.TyreWear.Root)

            channel.send(tyreWear(fl = 0.4))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.TyreWear.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousTyreWear":null""")
            assertContains(log.telemetryJson, """"tyreWear":{"wheels":{"FRONT_LEFT":0.4""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }

    @Test
    fun `ガレージに遷移した瞬間に低温タイヤがあるとTyreColdを読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to true),
            )
            flagChannel.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            channel.send(tyreTemperature(fl = 55.0, fr = 80.0, rl = 80.0, rr = 80.0))

            flagChannel.send(clearFlags(gamePhase = SessionPhase.GARAGE))

            assertEquals(listOf<SpeechEvent>(LmuWindowsTyreCold(55, WheelIndex.FRONT_LEFT, "タイヤを温めて")), spokenTexts)
        }

    @Test
    fun `gamePhaseが変化しなければ低温でも読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to true),
            )
            flagChannel.send(clearFlags(gamePhase = SessionPhase.GARAGE))
            channel.send(tyreTemperature(fl = 55.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `低温警告スイッチがOFFのときは読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                tyreTemperatureLowWarningEnabled = false,
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to true),
            )
            flagChannel.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            channel.send(tyreTemperature(fl = 55.0))

            flagChannel.send(clearFlags(gamePhase = SessionPhase.GARAGE))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `detailPaneで選択解除したgamePhaseに遷移しても読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to false),
            )
            flagChannel.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            channel.send(tyreTemperature(fl = 55.0))

            flagChannel.send(clearFlags(gamePhase = SessionPhase.GARAGE))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `低温警告読み上げが発生したらテレメトリを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreTemperatureChannel = channel,
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.TyreTemperature.Root to true),
                currentTimeMs = { 123L },
                tyreTemperatureLowWarningPhasesOverride = mapOf(SessionPhase.GARAGE to true),
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.TyreTemperature.Root)
            flagChannel.send(clearFlags(gamePhase = SessionPhase.GREEN_FLAG))
            channel.send(tyreTemperature(fl = 55.0))

            flagChannel.send(clearFlags(gamePhase = SessionPhase.GARAGE))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.TyreTemperature.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(
                log.telemetryJson,
                """"input":{"tyreCarcassTemperature":{"wheels":{"FRONT_LEFT":55.0,"FRONT_RIGHT":20.0,""" +
                    """"REAR_LEFT":20.0,"REAR_RIGHT":20.0}},"raceFlags":{""",
            )
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123""")
            assertContains(log.telemetryJson, """"overheatState":{""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
