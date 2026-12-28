@file:Suppress("TooManyFunctions", "LargeClass")

package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.coEvery
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.model.TelemetryLog
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
internal class LmuWindowsNarratorViewModelFlagAndDamageTest : LmuWindowsNarratorViewModelTestBase() {
    @Test
    fun `OVERHEATが無効のときはオーバーヒートを読み上げない`() =
        runTest(testDispatcher) {
            val damageChannel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = damageChannel,
                ttsEngine = tts,
                vehicleDamageEnabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.VehicleDamage.Overheat to false,
                    ),
            )

            damageChannel.send(noDamage())
            damageChannel.send(noDamage(overheating = true))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `オーバーヒートが発生すると解決済みの文言を読み上げる`() =
        runTest(testDispatcher) {
            val damageChannel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = damageChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
            )

            damageChannel.send(noDamage())
            damageChannel.send(noDamage(overheating = true))

            assertEquals(listOf<SpeechEvent>(LmuWindowsOverheating(resolvedText = "オーバーヒート")), spokenTexts)
        }

    @Test
    fun `オーバーヒートの自由文言を判定時に解決する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
                overheatReadoutText = "カスタム",
            )
            channel.send(noDamage())
            channel.send(noDamage(overheating = true))
            assertEquals(listOf<SpeechEvent>(LmuWindowsOverheating(resolvedText = "カスタム")), spokenTexts)
        }

    @Test
    fun `自己ベストラップの自由文言を判定時に解決する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTelemetryData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                telemetryChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.MyBestLap.Root to true),
                myBestLapReadoutText = "カスタム{laptime}",
            )
            channel.send(fakeTelemetryData(bestLapTimeMs = 60_000L))
            channel.send(fakeTelemetryData(bestLapTimeMs = 59_000L))
            assertEquals(
                listOf<SpeechEvent>(LmuWindowsMyBestLap(59_000L, resolvedText = "カスタム59秒000")),
                spokenTexts,
            )
        }

    @Test
    fun `部品脱落の自由文言を判定時に解決する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
                partDetachedReadoutText = "カスタム",
            )
            channel.send(noDamage())
            channel.send(noDamage(partDetached = true))
            assertEquals(listOf<SpeechEvent>(LmuWindowsPartDetached(resolvedText = "カスタム")), spokenTexts)
        }

    @Test
    fun `タイヤ脱落の自由文言を判定時に解決する`() =
        runTest(testDispatcher) {
            val channel = Channel<LmuWindowsTyreDetachedData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreDetachedChannel = channel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
                tyreDetachedReadoutText = "カスタム",
            )
            channel.send(noTyreDetached())
            channel.send(noTyreDetached(WheelIndex.FRONT_LEFT))
            assertEquals(listOf<SpeechEvent>(LmuWindowsTyreDetached(resolvedText = "カスタム")), spokenTexts)
        }

    @Test
    fun `部品脱落が発生するとPartDetachedを読み上げる`() =
        runTest(testDispatcher) {
            val damageChannel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = damageChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
            )

            damageChannel.send(noDamage())
            damageChannel.send(noDamage(partDetached = true))

            assertEquals(listOf<SpeechEvent>(LmuWindowsPartDetached(resolvedText = "部品脱落")), spokenTexts)
        }

    @Test
    fun `PART_DETACHEDが無効のときは部品脱落を読み上げない`() =
        runTest(testDispatcher) {
            val damageChannel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = damageChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
                vehicleDamageEnabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.VehicleDamage.PartDetached to false,
                    ),
            )

            damageChannel.send(noDamage())
            damageChannel.send(noDamage(partDetached = true))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `タイヤ脱落が発生するとTyreDetachedを読み上げる`() =
        runTest(testDispatcher) {
            val tyreDetachedChannel = Channel<LmuWindowsTyreDetachedData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreDetachedChannel = tyreDetachedChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
            )

            tyreDetachedChannel.send(noTyreDetached())
            tyreDetachedChannel.send(noTyreDetached(WheelIndex.FRONT_LEFT))

            assertEquals(listOf<SpeechEvent>(LmuWindowsTyreDetached(resolvedText = "タイヤ脱落")), spokenTexts)
        }

    @Test
    fun `TYRE_DETACHEDが無効のときはタイヤ脱落を読み上げない`() =
        runTest(testDispatcher) {
            val tyreDetachedChannel = Channel<LmuWindowsTyreDetachedData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                tyreDetachedChannel = tyreDetachedChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
                vehicleDamageEnabledOverrides =
                    mapOf<ReadoutItemKey, Boolean>(
                        LmuWindowsReadoutItemKey.VehicleDamage.TyreDetached to false,
                    ),
            )

            tyreDetachedChannel.send(noTyreDetached())
            tyreDetachedChannel.send(noTyreDetached(WheelIndex.FRONT_LEFT))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `BLUE_FLAGが無効のときはブルーフラッグを読み上げない`() =
        runTest(testDispatcher) {
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                flagChannel = flagChannel,
                ttsEngine = tts,
                flagEnabledOverrides = mapOf<ReadoutItemKey, Boolean>(LmuWindowsReadoutItemKey.Flag.BlueFlag to false),
            )

            flagChannel.send(clearFlags())
            flagChannel.send(clearFlags(playerFlag = PrimaryFlag.BLUE))

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `フラッグが無効のときは詳細フラッグ設定が有効でも読み上げない`() =
        runTest(testDispatcher) {
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                flagChannel = flagChannel,
                ttsEngine = tts,
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.Flag.Root to false),
                flagEnabledOverrides =
                    mapOf(
                        LmuWindowsReadoutItemKey.Flag.BlueFlag to true,
                        LmuWindowsReadoutItemKey.Flag.SectorYellowFlag to true,
                        LmuWindowsReadoutItemKey.Flag.FullCourseYellowFlag to true,
                        LmuWindowsReadoutItemKey.Flag.RedFlag to true,
                    ),
            )

            flagChannel.send(clearFlags())
            flagChannel.send(
                clearFlags(
                    gamePhase = SessionPhase.FULL_COURSE_YELLOW,
                    playerFlag = PrimaryFlag.BLUE,
                    sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.CLEAR, SectorFlagState.CLEAR),
                ),
            )

            assertEquals(emptyList<SpeechEvent>(), spokenTexts)
        }

    @Test
    fun `ブルーフラッグ読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                flagChannel = flagChannel,
                ttsEngine = tts,
                currentTimeMs = { fakeTime },
            )
            stubTelemetryLogSave(logs, createdAt = 789L, LmuWindowsReadoutItemKey.Flag.Root)

            flagChannel.send(clearFlags())
            fakeTime = 789L
            flagChannel.send(clearFlags(playerFlag = PrimaryFlag.BLUE))

            assertEquals(1, logs.size)
            val log = logs.single()
            assertEquals(789L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.Flag.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousRaceFlags":{"gamePhase":"GREEN_FLAG"""")
            assertContains(log.telemetryJson, """"raceFlags":{"gamePhase":"GREEN_FLAG"""")
            assertContains(log.telemetryJson, """"playerFlag":"BLUE"""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":789""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }

    @Test
    fun `レッドフラッグイベントを読み上げる`() =
        runTest(testDispatcher) {
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                flagChannel = flagChannel,
                ttsEngine = tts,
            )

            flagChannel.send(clearFlags())
            flagChannel.send(clearFlags(gamePhase = SessionPhase.RED_FLAG))

            assertEquals(listOf<SpeechEvent>(LmuWindowsRedFlag(resolvedText = "レッドフラッグ")), spokenTexts)
        }

    @Test
    fun `ログ保存に失敗しても以後の読み上げは継続する`() =
        runTest(testDispatcher) {
            val flagChannel = Channel<LmuWindowsRaceFlagsData>(Channel.UNLIMITED)
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                flagChannel = flagChannel,
                ttsEngine = tts,
            )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                // ブルーとレッドの2種類のフラッグ文言が保存されるため比較対象から外す
                                narratedText = it.narratedText,
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } throws IllegalStateException("Failed to save")

            flagChannel.send(clearFlags())
            flagChannel.send(clearFlags(playerFlag = PrimaryFlag.BLUE))
            flagChannel.send(clearFlags())
            flagChannel.send(clearFlags(gamePhase = SessionPhase.RED_FLAG))

            assertEquals(
                listOf<SpeechEvent>(
                    LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ"),
                    LmuWindowsRedFlag(resolvedText = "レッドフラッグ"),
                ),
                spokenTexts,
            )
        }

    @Test
    fun `オーバーヒート読み上げが発生したら現在と直前のテレメトリを保存する`() =
        runTest(testDispatcher) {
            var fakeTime = 0L
            val damageChannel = Channel<LmuWindowsVehicleDamageData>(Channel.UNLIMITED)
            val logs = mutableListOf<TelemetryLog>()
            val spokenTexts = mutableListOf<SpeechEvent>()
            val tts = mockTts(spokenTexts)
            createViewModel(
                damageChannel = damageChannel,
                ttsEngine = tts,
                currentTimeMs = { fakeTime },
                enabledOverrides = mapOf(LmuWindowsReadoutItemKey.VehicleDamage.Root to true),
            )
            stubTelemetryLogSave(logs, createdAt = 987L, LmuWindowsReadoutItemKey.VehicleDamage.Root)

            damageChannel.send(noDamage())
            fakeTime = 987L
            damageChannel.send(noDamage(overheating = true))

            assertEquals(1, logs.size)
            val log = logs.single()
            assertEquals(987L, log.createdAt)
            assertEquals(Simulator.LmuWindows, log.simulator)
            assertEquals(LmuWindowsReadoutItemKey.VehicleDamage.Root, log.readoutItemKey)
            assertContains(log.telemetryJson, """"state":{""")
            assertContains(log.telemetryJson, """"previousVehicleDamage":{"overheating":false""")
            assertContains(log.telemetryJson, """"vehicleDamage":{"overheating":true""")
            assertContains(log.telemetryJson, """"settings":{""")
            assertContains(log.telemetryJson, """"observedAtMs":987""")
            assertContains(log.telemetryJson, """"finalState":{""")
        }
}
