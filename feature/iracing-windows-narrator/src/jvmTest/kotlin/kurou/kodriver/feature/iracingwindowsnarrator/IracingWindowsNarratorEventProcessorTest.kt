package kurou.kodriver.feature.iracingwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.IracingWindowsEngineWarningSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFfbClippingSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsFlagSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsIncidentPointSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsManualReadoutText
import kurou.kodriver.domain.engine.IracingWindowsMyBestLapSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsPitLimiterSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelLapsSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsRemainingFuelSpeechEvent
import kurou.kodriver.domain.engine.IracingWindowsVehicleApproachSpeechEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsIncidentCountData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsPitLimiterData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.ReadoutStartSoundType
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class IracingWindowsNarratorEventProcessorTest {
    private val repository: TelemetryLogRepository = mockk()
    private val engine = RecordingEngine()
    private val root = IracingWindowsReadoutItemKey.Flag.Root
    private val other: ReadoutItemKey = IracingWindowsReadoutItemKey.Flag.CheckeredFlag
    private val green = IracingWindowsFlagData(setOf(IracingWindowsFlagType.GREEN))
    private val greenEvent = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.GREEN)

    private class RecordingEngine : TextToSpeechEngine {
        var currentKey: ReadoutItemKey? = null
        var manual = false
        val spoken = mutableListOf<Pair<SpeechEvent, Boolean>>()
        val startSounds = mutableListOf<Boolean>()
        var stopped = 0
        override val currentReadoutItemKey: ReadoutItemKey? get() = currentKey
        override val currentIsManual: Boolean get() = manual

        override fun speak(
            event: SpeechEvent,
            queue: Boolean,
            isManual: Boolean,
            playStartSound: Boolean,
        ) {
            spoken += event to queue
            startSounds += playStartSound
        }

        override fun stop() {
            stopped++
        }

        override fun previewStartSound(type: ReadoutStartSoundType) = Unit

        override suspend fun playStartSound(key: ReadoutItemKey) = Unit
    }

    private fun processor(readoutText: suspend (SpeechEvent) -> String?) =
        IracingWindowsNarratorEventProcessor(engine, SaveTelemetryLogUseCase(repository), readoutText)

    private fun expectLog(
        text: String,
        outcome: NarrationOutcome,
        json: String,
    ) {
        coEvery {
            repository.saveTelemetryLog(
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    root,
                    text,
                    outcome,
                    NarrationSource.AUTO,
                    json,
                ),
            )
        } just Runs
    }

    private fun verifyLog(
        text: String,
        outcome: NarrationOutcome,
        json: String,
    ) = coVerify(exactly = 1) {
        repository.saveTelemetryLog(
            NewTelemetryLog(
                5L,
                Simulator.IracingWindows,
                root,
                text,
                outcome,
                NarrationSource.AUTO,
                json,
            ),
        )
    }

    @Test
    fun `解決した文言で読み上げ直前と現在のフラッグとともに保存する`() =
        runTest {
            val json = """{"previousFlags":null,"currentFlags":["GREEN"],"observedAtMs":5}"""
            expectLog("発進", NarrationOutcome.SPOKEN, json)

            processor { "発進" }.processFlag(null, green, listOf(greenEvent), listOf(root), emptyMap(), 5L)

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(greenEvent.withResolvedText("発進") to false), engine.spoken)
            verifyLog("発進", NarrationOutcome.SPOKEN, json)
            confirmVerified(repository)
        }

    @Test
    fun `文言が空白か取得できないイベントは読み上げずスキップを保存する`() =
        runTest {
            val json = """{"previousFlags":["GREEN"],"currentFlags":["GREEN"],"observedAtMs":5}"""
            expectLog("", NarrationOutcome.SKIPPED, json)
            val events =
                listOf(
                    greenEvent.copy(flag = IracingWindowsFlagReadoutTextKey.WHITE),
                    greenEvent,
                    greenEvent.copy(flag = IracingWindowsFlagReadoutTextKey.RED),
                )

            processor { event ->
                when ((event as IracingWindowsFlagSpeechEvent).flag) {
                    IracingWindowsFlagReadoutTextKey.WHITE -> "  "
                    IracingWindowsFlagReadoutTextKey.GREEN -> null
                    else -> error("取得失敗")
                }
            }.processFlag(green, green, events, listOf(root), emptyMap(), 5L)

            assertEquals(emptyList(), engine.spoken)
            coVerify(exactly = 3) {
                repository.saveTelemetryLog(
                    NewTelemetryLog(
                        5L,
                        Simulator.IracingWindows,
                        root,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        json,
                    ),
                )
            }
            confirmVerified(repository)
        }

    @Test
    fun `再生中の項目との優先度で読み上げ方を切り替える`() =
        runTest {
            val json = """{"previousFlags":null,"currentFlags":["GREEN"],"observedAtMs":5}"""
            val order = listOf(other, root)
            engine.currentKey = other
            expectLog("発進", NarrationOutcome.QUEUED, json)
            processor { "発進" }.processFlag(null, green, listOf(greenEvent), order, mapOf(root to true), 5L)
            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(greenEvent.withResolvedText("発進") to true), engine.spoken)
            verifyLog("発進", NarrationOutcome.QUEUED, json)

            // キューが無効で優先度の低い項目は読み上げない。
            expectLog("発進", NarrationOutcome.SKIPPED, json)
            processor { "発進" }.processFlag(null, green, listOf(greenEvent), order, emptyMap(), 5L)
            assertEquals(1, engine.spoken.size)
            verifyLog("発進", NarrationOutcome.SKIPPED, json)

            // 優先度の高い項目は再生中の読み上げに割り込む。
            expectLog("発進", NarrationOutcome.INTERRUPTED, json)
            processor { "発進" }.processFlag(null, green, listOf(greenEvent), listOf(root, other), emptyMap(), 5L)
            assertEquals(2, engine.spoken.size)
            verifyLog("発進", NarrationOutcome.INTERRUPTED, json)
            confirmVerified(repository)
        }

    @Test
    fun `車両接近は値とコース上かどうかをログに保存して読み上げる`() =
        runTest {
            val vehicleRoot = IracingWindowsReadoutItemKey.VehicleApproach.Root
            val event = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.LEFT)
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    vehicleRoot,
                    "左",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"carLeftRight":"CAR_LEFT","isOnTrack":true,"sessionState":"UNKNOWN","observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "左" }.processVehicleApproach(
                IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_LEFT, true),
                listOf(event),
                listOf(vehicleRoot),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("左") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `接近と継続は再生中の車両接近に割り込み手動の再生中とキュー有効時は割り込まない`() =
        runTest {
            val vehicleRoot = IracingWindowsReadoutItemKey.VehicleApproach.Root
            val both = IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT)
            val sustained =
                IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.SUSTAINED_LEFT)
            engine.currentKey = vehicleRoot

            suspend fun verifyOutcome(
                event: IracingWindowsVehicleApproachSpeechEvent,
                outcome: NarrationOutcome,
                queueEnabled: Boolean = false,
                text: String = "文言",
            ) {
                val log =
                    NewTelemetryLog(
                        5L,
                        Simulator.IracingWindows,
                        vehicleRoot,
                        text,
                        outcome,
                        NarrationSource.AUTO,
                        """{"carLeftRight":"CAR_LEFT_RIGHT","isOnTrack":true,"sessionState":"UNKNOWN","observedAtMs":5}""",
                    )
                coEvery { repository.saveTelemetryLog(log) } just Runs
                processor { text }.processVehicleApproach(
                    IracingWindowsVehicleApproachData(IracingWindowsCarLeftRight.CAR_LEFT_RIGHT, true),
                    listOf(event),
                    listOf(vehicleRoot),
                    mapOf(vehicleRoot to queueEnabled),
                    5L,
                )
                coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            }

            verifyOutcome(both, NarrationOutcome.INTERRUPTED)
            verifyOutcome(sustained, NarrationOutcome.INTERRUPTED, text = "継続")
            verifyOutcome(both, NarrationOutcome.QUEUED, queueEnabled = true)
            engine.manual = true
            verifyOutcome(both, NarrationOutcome.SKIPPED, text = "手動中")

            assertEquals(
                listOf<Pair<SpeechEvent, Boolean>>(
                    both.withResolvedText("文言") to false,
                    sustained.withResolvedText("継続") to false,
                    both.withResolvedText("文言") to true,
                ),
                engine.spoken,
            )
            confirmVerified(repository)
        }

    @Test
    fun `自己ベストラップはタイムと周回番号をログに保存して読み上げる`() =
        runTest {
            val bestRoot = IracingWindowsReadoutItemKey.MyBestLap.Root
            val event = IracingWindowsMyBestLapSpeechEvent(83_000)
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    bestRoot,
                    "更新",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"bestLapTimeSeconds":83.0,"lap":3,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "更新" }.processMyBestLap(
                IracingWindowsTelemetryData(0f, 0f, 0, 3, 2, 83f, 83f, 0f, 0f),
                listOf(event),
                listOf(bestRoot),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("更新") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `燃料残量は残量の割合をログに保存して読み上げる`() =
        runTest {
            val fuelRoot = IracingWindowsReadoutItemKey.RemainingFuel.Root
            val event = IracingWindowsRemainingFuelSpeechEvent(20)
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    fuelRoot,
                    "燃料",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"fuelLevelPercent":0.2,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "燃料" }.processRemainingFuel(
                IracingWindowsTelemetryData(0f, 0f, 0, 3, 2, 0f, 0f, 0f, 0.2f),
                listOf(event),
                listOf(fuelRoot),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("燃料") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `FFBクリッピングはFFB出力の割合をログに保存して読み上げる`() =
        runTest {
            val root = IracingWindowsReadoutItemKey.FfbClipping.Root
            val event = IracingWindowsFfbClippingSpeechEvent()
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    root,
                    "頭打ち",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"steeringWheelPctTorque":1.0,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "頭打ち" }.processFfbClipping(
                IracingWindowsTelemetryData(0f, 0f, 0, 3, 2, 0f, 0f, 0f, 0f, 1f),
                listOf(event),
                listOf(root),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("頭打ち") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `ピットリミッターは走行の値をログに保存して読み上げる`() =
        runTest {
            val root = IracingWindowsReadoutItemKey.PitLimiter.Root
            val event = IracingWindowsPitLimiterSpeechEvent()
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    root,
                    "リミッター",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"onPitRoad":true,"isLimiterActive":false,"speedMetersPerSecond":5.0,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "リミッター" }.processPitLimiter(
                IracingWindowsPitLimiterData(true, true, false, 5f),
                listOf(event),
                listOf(root),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("リミッター") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `デバッグ読み上げは入力した文言を読み上げ最後のテレメトリの有無に応じて保存する`() =
        runTest {
            val withoutTelemetry =
                """{"bestLapTimeSeconds":null,"fuelLevelPercent":null,"observedAtMs":5,"debugReadout":true}"""
            val withTelemetry =
                """{"bestLapTimeSeconds":83.0,"fuelLevelPercent":0.5,"observedAtMs":5,"debugReadout":true}"""
            val telemetry = IracingWindowsTelemetryData(0f, 0f, 0, 2, 1, 0f, 83f, 0f, 0.5f)
            val request = DebugReadoutRequest(Simulator.IracingWindows, root, "文言")
            expectLog("文言", NarrationOutcome.SPOKEN, withoutTelemetry)
            expectLog("文言", NarrationOutcome.SPOKEN, withTelemetry)
            val processor = processor { (it as DebugReadoutText).resolvedText }

            processor.processDebugReadout(request, listOf(root), emptyMap(), null, 5L)
            processor.processDebugReadout(request, listOf(root), emptyMap(), telemetry, 5L)

            val spoken: Pair<SpeechEvent, Boolean> = DebugReadoutText(root, "文言") to false
            assertEquals(listOf(spoken, spoken), engine.spoken)
            verifyLog("文言", NarrationOutcome.SPOKEN, withoutTelemetry)
            verifyLog("文言", NarrationOutcome.SPOKEN, withTelemetry)
            confirmVerified(repository)
        }

    @Test
    fun `ログの保存に失敗しても例外を伝播しない`() =
        runTest {
            val json = """{"previousFlags":null,"currentFlags":["GREEN"],"observedAtMs":5}"""
            coEvery {
                repository.saveTelemetryLog(
                    NewTelemetryLog(
                        5L,
                        Simulator.IracingWindows,
                        root,
                        "発進",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        json,
                    ),
                )
            } throws IllegalStateException("保存失敗")

            processor { "発進" }.processFlag(null, green, listOf(greenEvent), listOf(root), emptyMap(), 5L)

            assertEquals(1, engine.spoken.size)
            verifyLog("発進", NarrationOutcome.SPOKEN, json)
            confirmVerified(repository)
        }

    @Test
    fun `手動と音声の読み上げは指定の開始音と読み上げ元で処理し本文がなければ再生せず false を返す`() =
        runTest {
            val bestRoot = IracingWindowsReadoutItemKey.MyBestLap.Root
            val event = IracingWindowsManualReadoutText("本文", bestRoot)
            val spoken =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    bestRoot,
                    "本文",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.MANUAL,
                    """{"bestLapTimeSeconds":83.0,"fuelLevelPercent":0.0,"observedAtMs":5}""",
                )
            val skipped =
                spoken.copy(
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    telemetryJson = """{"bestLapTimeSeconds":null,"fuelLevelPercent":null,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(spoken) } just Runs
            coEvery { repository.saveTelemetryLog(skipped) } just Runs
            val voice =
                spoken.copy(
                    narrationSource = NarrationSource.VOICE,
                    telemetryJson = """{"bestLapTimeSeconds":null,"fuelLevelPercent":null,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(voice) } just Runs

            val manualSpoken =
                processor { "本文" }.processManualReadout(
                    event,
                    IracingWindowsTelemetryData(0f, 0f, 0, 3, 2, 83f, 83f, 0f, 0f),
                    5L,
                    playStartSound = true,
                )
            val manualSkipped = processor { null }.processManualReadout(event, null, 5L, playStartSound = true)
            val voiceSpoken =
                processor { "本文" }.processManualReadout(
                    event,
                    null,
                    5L,
                    playStartSound = false,
                    narrationSource = NarrationSource.VOICE,
                )

            assertEquals(listOf(true, false, true), listOf(manualSpoken, manualSkipped, voiceSpoken))
            val resolved = event.withResolvedText("本文") to false
            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(resolved, resolved), engine.spoken)
            assertEquals(listOf(true, false), engine.startSounds)
            coVerify(exactly = 1) { repository.saveTelemetryLog(voice) }
            coVerify(exactly = 1) { repository.saveTelemetryLog(spoken) }
            coVerify(exactly = 1) { repository.saveTelemetryLog(skipped) }
            confirmVerified(repository)
        }

    @Test
    fun `インシデントポイントは全対象の累計をログに保存して読み上げる`() =
        runTest {
            val incidentRoot = IracingWindowsReadoutItemKey.IncidentPoint.Root
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    incidentRoot,
                    "4ポイント",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"myIncidentCount":1,"driverIncidentCount":2,"teamIncidentCount":4,""" +
                        """"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "4ポイント" }.processIncidentPoint(
                IracingWindowsIncidentCountData(1, 2, 4),
                listOf(IracingWindowsIncidentPointSpeechEvent(4)),
                listOf(incidentRoot),
                emptyMap(),
                5L,
            )

            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }

    @Test
    fun `エンジン警告は直前と現在の警告をログに保存して読み上げる`() =
        runTest {
            val engineRoot = IracingWindowsReadoutItemKey.EngineWarning.Root
            val event = IracingWindowsEngineWarningSpeechEvent(IracingWindowsEngineWarningType.OIL_PRESSURE)

            fun log(json: String) =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    engineRoot,
                    "油圧",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    json,
                )
            val first = log("""{"previousWarnings":null,"currentWarnings":["OIL_PRESSURE"],"observedAtMs":5}""")
            val second = log("""{"previousWarnings":[],"currentWarnings":["OIL_PRESSURE"],"observedAtMs":5}""")
            val current = IracingWindowsEngineWarningData(setOf(IracingWindowsEngineWarningType.OIL_PRESSURE))
            coEvery { repository.saveTelemetryLog(first) } just Runs
            coEvery { repository.saveTelemetryLog(second) } just Runs
            val processor = processor { "油圧" }

            processor.processEngineWarning(null, current, listOf(event), listOf(engineRoot), emptyMap(), 5L)
            processor.processEngineWarning(
                IracingWindowsEngineWarningData(emptySet()),
                current,
                listOf(event),
                listOf(engineRoot),
                emptyMap(),
                5L,
            )

            coVerify(exactly = 1) { repository.saveTelemetryLog(first) }
            coVerify(exactly = 1) { repository.saveTelemetryLog(second) }
            confirmVerified(repository)
        }

    @Test
    fun `燃料の残り周回数は残量と消費量と周回をログに保存して読み上げる`() =
        runTest {
            val key = IracingWindowsReadoutItemKey.RemainingFuelLaps.Root
            val event = IracingWindowsRemainingFuelLapsSpeechEvent(3)
            val log =
                NewTelemetryLog(
                    5L,
                    Simulator.IracingWindows,
                    key,
                    "周回",
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    """{"fuelLevelLiters":8.0,"consumptionLiters":2.0,"lap":3,"observedAtMs":5}""",
                )
            coEvery { repository.saveTelemetryLog(log) } just Runs

            processor { "周回" }.processRemainingFuelLaps(
                IracingWindowsTelemetryData(0f, 0f, 0, 3, 2, 0f, 0f, 8f, 0.2f),
                2f,
                listOf(event),
                listOf(key),
                emptyMap(),
                5L,
            )

            assertEquals(listOf<Pair<SpeechEvent, Boolean>>(event.withResolvedText("周回") to false), engine.spoken)
            coVerify(exactly = 1) { repository.saveTelemetryLog(log) }
            confirmVerified(repository)
        }
}
