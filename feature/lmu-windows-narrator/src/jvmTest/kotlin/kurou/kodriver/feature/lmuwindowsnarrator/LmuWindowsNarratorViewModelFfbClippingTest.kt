package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsFfbClipping
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelFfbClippingTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `FFBクリッピングが発生した瞬間だけ読み上げ継続中は読み上げない`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                ffbClippingChannel = ffbClippingChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.FfbClipping.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.FfbClipping.Root),
            )

            ffbClippingChannel.send(LmuWindowsFfbClippingData(0.5f))
            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))
            ffbClippingChannel.send(LmuWindowsFfbClippingData(-1.0f))

            assertEquals(
                listOf<SpeechEvent>(LmuWindowsFfbClipping("FFBクリッピング")),
                spokenTexts,
            )
        }

    @Test
    fun `LMU以外へ切り替えて戻ると自動読み上げの判定状態を取り直す`() =
        runTest(testDispatcher) {
            val selected = MutableStateFlow<Simulator>(Simulator.LmuWindows)
            val ffbClippingChannel = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                selectedSimulatorFlow = selected,
                ffbClippingChannel = ffbClippingChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.FfbClipping.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.FfbClipping.Root),
            )

            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))
            selected.value = Simulator.Gt7Ps5
            runCurrent()
            selected.value = Simulator.LmuWindows
            runCurrent()
            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))
            runCurrent()

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsFfbClipping("FFBクリッピング"),
                    LmuWindowsFfbClipping("FFBクリッピング"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `FFBクリッピングが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                ffbClippingChannel = ffbClippingChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf<ReadoutItemKey, Boolean>(LmuWindowsReadoutItemKey.FfbClipping.Root to false),
                orderOverride = listOf(LmuWindowsReadoutItemKey.FfbClipping.Root),
            )

            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `FFBクリッピングの読み上げが発生したら現在と直前の判定入力を保存する`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                ffbClippingChannel = ffbClippingChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.FfbClipping.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.FfbClipping.Root),
                currentTimeMs = { 456L },
            )
            stubTelemetryLogSave(logs, createdAt = 456L, LmuWindowsReadoutItemKey.FfbClipping.Root)

            ffbClippingChannel.send(LmuWindowsFfbClippingData(0.5f))
            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))

            assertEquals(1, logs.size)
            val log = logs.single()
            assertEquals(456L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.FfbClipping.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"previousFfbClipping":{"ffbTorque":0.5}""")
            assertContains(log.telemetryJson, """"ffbClipping":{"ffbTorque":1.0}""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }

    @Test
    fun `直前のFFB出力がNaNでもクリッピング発生時のログを保存する`() =
        runTest(testDispatcher) {
            val ffbClippingChannel = Channel<LmuWindowsFfbClippingData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                ffbClippingChannel = ffbClippingChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.FfbClipping.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.FfbClipping.Root),
                currentTimeMs = { 456L },
            )
            stubTelemetryLogSave(logs, createdAt = 456L, LmuWindowsReadoutItemKey.FfbClipping.Root)

            ffbClippingChannel.send(LmuWindowsFfbClippingData(Float.NaN))
            ffbClippingChannel.send(LmuWindowsFfbClippingData(1.0f))

            assertEquals(1, spokenTexts.size)
            assertContains(logs.single().telemetryJson, """"previousFfbClipping":{"ffbTorque":NaN}""")
        }
}
