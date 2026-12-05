@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelBestLapTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `自己ベストラップの更新タイムを解決して読み上げる`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                telemetryChannel = telemetryChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.MyBestLap.Root),
            )

            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 60_000L))
            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 59_000L))

            assertEquals(
                listOf<SpeechEvent>(LmuWindowsMyBestLap(59_000L, "自己ベストラップ更新 59秒000")),
                spokenTexts,
            )
        }

    @Test
    fun `自己ベストラップが無効のときは読み上げない`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                telemetryChannel = telemetryChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf<ReadoutItemKey, Boolean>(LmuWindowsReadoutItemKey.MyBestLap.Root to false),
                orderOverride = listOf(LmuWindowsReadoutItemKey.MyBestLap.Root),
            )

            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 60_000L))
            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 59_000L))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `自己ベストラップ読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val logs = mutableListOf<TelemetryLog>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                telemetryChannel = telemetryChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to true),
                orderOverride = listOf(LmuWindowsReadoutItemKey.MyBestLap.Root),
                currentTimeMs = { 456L },
            )
            stubTelemetryLogSave(logs, createdAt = 456L, LmuWindowsReadoutItemKey.MyBestLap.Root)

            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 60_000L, currentLap = 1))
            telemetryChannel.send(fakeTelemetryData(bestLapTimeMs = 59_000L, currentLap = 2))

            assertEquals(1, logs.size)
            val log = logs.single()
            assertEquals(456L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.MyBestLap.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousTelemetry":{"currentLapTimeMs":0""")
            assertContains(log.telemetryJson, """"bestLapTimeMs":60000""")
            assertContains(log.telemetryJson, """"telemetry":{"currentLapTimeMs":0""")
            assertContains(log.telemetryJson, """"bestLapTimeMs":59000""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":456""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
