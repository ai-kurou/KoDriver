@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelPriorityTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `フラッグ読み上げ中に車両接近イベントが来ても読み上げない`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.Flag.Root,
                )
            createViewModel(vehicleApproachChannel = channel, ttsEngine = tts, currentTimeMs = { fakeTime })

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `優先度制御で読み上げなかったイベントはSKIPPEDとして保存する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.Flag.Root,
                )
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                currentTimeMs = { fakeTime },
            )
            stubTelemetryLogSave(logs, createdAt = 50L, LmuWindowsReadoutItemKey.VehicleApproach.Root)

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(1, logs.size)
            assertEquals(NarrationOutcome.SKIPPED, logs.single().narrationOutcome)
        }

    @Test
    fun `車両接近読み上げ中にフラッグイベントが来ると読み上げを停止して割り込む`() =
        runTest(testDispatcher) {
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                )
            createViewModel(flagChannel = flagChannel, ttsEngine = tts)

            flagChannel.send(clearFlags())
            flagChannel.send(clearFlags(playerFlag = PrimaryFlag.BLUE))

            assertEquals(listOf<SpeechEvent>(LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ")), spokenTexts)
        }

    @Test
    fun `再生中の項目が優先度リストにないときは新しい読み上げで割り込む`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.Flag.Root,
                )
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                orderOverride = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(listOf<SpeechEvent>(LmuWindowsCarLeft(resolvedText = "カーレフト")), spokenTexts)
        }

    @Test
    fun `新しい項目が優先度リストにないときは再生中の読み上げを優先する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.Flag.Root,
                )
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                orderOverride = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `キュー設定が有効なら優先度で本来無視される項目もキュー再生する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val channel = Channel<LmuWindowsVehicleApproachData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts =
                mockPriorityAwareTts(
                    spokenTexts = spokenTexts,
                    initialKey = LmuWindowsReadoutItemKey.Flag.Root,
                )
            createViewModel(
                vehicleApproachChannel = channel,
                ttsEngine = tts,
                orderOverride =
                    listOf(
                        LmuWindowsReadoutItemKey.Flag.Root,
                        LmuWindowsReadoutItemKey.VehicleApproach.Root,
                    ),
                queueEnabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to true),
                currentTimeMs = { fakeTime },
            )

            channel.send(noVehicleApproach())
            channel.send(leftVehicleApproach(vehicleId = 1))
            fakeTime = 50L
            channel.send(leftVehicleApproach(vehicleId = 1))

            assertEquals(listOf<SpeechEvent>(LmuWindowsCarLeft(resolvedText = "カーレフト")), spokenTexts)
        }
}
