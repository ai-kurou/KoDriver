@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsCarLeftSustained
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelVehicleApproachTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `接近開始時の読み上げが無効のときは接近アナウンスをしない`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                startReadoutEnabled = false,
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `VEHICLE_APPROACHが無効のときはアナウンスしない`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                enabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(LmuWindowsReadoutItemKey.VehicleApproach.Root to false),
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `1周目スキップONかつ現在ラップが0のときはアナウンスしない`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val vehicleApproachChannel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = vehicleApproachChannel,
                telemetryChannel = telemetryChannel,
                ttsEngine = tts,
                skipFirstLap = true,
                currentTimeMs = { fakeTime },
            )

            // mLapNumber は 0 スタートのため、1周目（最初の計測周）は 0
            telemetryChannel.send(fakeTelemetryData(currentLap = 0))
            vehicleApproachChannel.send(noVehicleApproach())
            vehicleApproachChannel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            vehicleApproachChannel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `1周目スキップONでも2周目以降はアナウンスする`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val vehicleApproachChannel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val telemetryChannel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = vehicleApproachChannel,
                telemetryChannel = telemetryChannel,
                ttsEngine = tts,
                skipFirstLap = true,
                currentTimeMs = { fakeTime },
            )

            // mLapNumber は 0 スタートのため、2周目は 1
            telemetryChannel.send(fakeTelemetryData(currentLap = 1))
            vehicleApproachChannel.send(noVehicleApproach())
            vehicleApproachChannel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            vehicleApproachChannel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(listOf<SpeechEvent>(LmuWindowsCarLeft(resolvedText = "カーレフト")), spokenTexts)
        }

    @Test
    fun `左接近が閾値秒数継続するとCarLeftSustainedを読み上げる`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                sustainedApproachDurationSeconds = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 7_000L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsCarLeft(resolvedText = "カーレフト"),
                    LmuWindowsCarLeftSustained(resolvedText = "キープライト"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `接近継続時の読み上げが無効のときは継続接近を読み上げない`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                sustainedReadoutEnabled = false,
                sustainedApproachDurationSeconds = LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_DURATION_SECONDS_DEFAULT,
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 7_000L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(listOf<SpeechEvent>(LmuWindowsCarLeft(resolvedText = "カーレフト")), spokenTexts)
        }

    @Test
    fun `接近読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                sustainedReadoutEnabled = false,
                currentTimeMs = { fakeTime },
            )
            stubTelemetryLogSave(logs, createdAt = 123_456L, LmuWindowsReadoutItemKey.VehicleApproach.Root)

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 123_456L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(1, logs.size)
            val log = logs.single()
            assertEquals(123_456L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.VehicleApproach.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousVehicleApproach":{"sideBySideLeftVehicleIds":[1]""")
            assertContains(log.telemetryJson, """"vehicleApproach":{"sideBySideLeftVehicleIds":[1]""")
            assertContains(log.telemetryJson, """"lateralDistanceLeftMeters":3.0""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":123456""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
