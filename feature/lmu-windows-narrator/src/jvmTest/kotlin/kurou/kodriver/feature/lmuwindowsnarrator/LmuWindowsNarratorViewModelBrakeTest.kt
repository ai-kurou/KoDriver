@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelBrakeTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `閾値以上のブレーキ温度が来ると BrakeOverheat を読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeTemperatureChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to true),
            )

            channel.send(brakeTemperature(fl = 850.0))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ過熱 フロントレフト 850度"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ブレーキ過熱状態が継続しても2回目は読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeTemperatureChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to true),
            )

            channel.send(brakeTemperature(fl = 850.0))
            channel.send(brakeTemperature(fl = 850.0))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ過熱 フロントレフト 850度"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `全ブレーキが冷えると再度読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeTemperatureChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to true),
            )

            channel.send(brakeTemperature(fl = 850.0))
            channel.send(brakeTemperature(fl = 20.0))
            channel.send(brakeTemperature(fl = 850.0))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ過熱 フロントレフト 850度"),
                    LmuWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ過熱 フロントレフト 850度"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ブレーキ温度項目が無効なら読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeTemperatureChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to false),
            )

            channel.send(brakeTemperature(fl = 850.0))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキ過熱の読み上げでテレメトリログを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeTemperatureData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeTemperatureChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.BrakeTemperature.Root)

            channel.send(brakeTemperature(fl = 850.0))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.BrakeTemperature.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousBrakeTemperature":null""")
            assertContains(log.telemetryJson, """"brakeTemperature":{"wheels":{"FRONT_LEFT":850.0""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }

    @Test
    fun `ブレーキ残量が閾値以下になると BrakeWearLow を読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
            )

            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeWearLow(9, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ摩耗 フロントレフト 残り9%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ブレーキ残量の低下が継続しても2回目は読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
            )

            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeWearLow(9, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ摩耗 フロントレフト 残り9%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ブレーキ交換後に再び閾値以下になると再度読み上げる`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
            )

            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))
            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBrakeWearLow(9, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ摩耗 フロントレフト 残り9%"),
                    LmuWindowsBrakeWearLow(9, WheelIndex.FRONT_LEFT, resolvedText = "ブレーキ摩耗 フロントレフト 残り9%"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `ブレーキ残量を取得できない周期は読み上げに影響しない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
            )

            channel.send(null)

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキ摩耗項目が無効なら読み上げない`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to false),
            )

            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブレーキ残量低下の読み上げでテレメトリログを保存する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsBrakeWearData?>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                brakeWearChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.BrakeWear.Root to true),
                currentTimeMs = { 123L },
            )
            stubTelemetryLogSave(logs, createdAt = 123L, LmuWindowsReadoutItemKey.BrakeWear.Root)

            channel.send(brakeWearData(thickness = 0.036f))
            channel.send(brakeWearData(thickness = 0.026f))

            assertEquals(1, logs.size)
            val log = logs.first()
            assertEquals(123L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.BrakeWear.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"previousBrakeWear":{""")
            assertContains(log.telemetryJson, """"brakeWear":{"wheels":{"FRONT_LEFT":""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
