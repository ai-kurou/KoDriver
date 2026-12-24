package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutDecision
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorState
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class AcrWindowsNarratorEventProcessorTest {
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val telemetryLogRepository: TelemetryLogRepository = mockk()

    @Test
    fun `キュー無効で同じ優先度の自動読み上げが再生中ならスキップする`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns root
            every { ttsEngine.currentIsManual } returns false
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "過熱",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor =
                AcrWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { "過熱" }

            processor.processVehicle(
                vehicle =
                    AcrWindowsVehicleData(
                        isActive = true,
                        speedKmh = 0f,
                        engineRpm = 0,
                        gear = 0,
                        brakeTemperatures = emptyMap(),
                        tyrePressures = emptyMap(),
                    ),
                run =
                    AcrWindowsReadoutRun(
                        state = AcrWindowsNarratorState(),
                        settings =
                            AcrWindowsNarratorReadoutSettings(
                                emptyMap(),
                                Celsius(600),
                                PressureKpa(180.0),
                                PressureKpa(240.0),
                                1000,
                            ),
                        decision =
                            AcrWindowsNarratorReadoutDecision(
                                AcrWindowsNarratorState(brakeOverheating = true),
                                listOf(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT)),
                            ),
                        observedAtMs = 1000L,
                    ),
                autoReadoutOrder = listOf(root),
                queueEnabledStates = emptyMap(),
            )

            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "過熱",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動読み上げの本文が空白なら再生せずスキップを記録して未読み上げを返す`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.BrakeTemperature.Root
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = "{\"vehicle\":null,\"stageProgress\":null,\"observedAtMs\":1000}",
                    ),
                )
            } returns Unit
            val processor =
                AcrWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { " " }

            assertFalse(
                processor.processManualReadout(
                    event = AcrWindowsManualReadoutText(" ", AcrWindowsReadoutItemKey.BrakeTemperature.Root),
                    vehicle = null,
                    stageProgress = null,
                    observedAtMs = 1000L,
                    playStartSound = true,
                ),
            )

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 1000L,
                        simulator = Simulator.AcrWindows,
                        readoutItemKey = root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.MANUAL,
                        telemetryJson = "{\"vehicle\":null,\"stageProgress\":null,\"observedAtMs\":1000}",
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `ステージ進捗の本文が空白なら再生せずスキップを記録し前回の進捗をログに残す`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            val jsons = mutableListOf<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 1000L,
                                simulator = Simulator.AcrWindows,
                                readoutItemKey = root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            var resolveCount = 0
            val processor =
                AcrWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) {
                    // 本文の解決に失敗（例外）した場合も、空白と同じくスキップしてログを残す。
                    if (resolveCount++ == 0) " " else error("文言を取得できない")
                }
            val state = AcrWindowsNarratorState()
            val run =
                AcrWindowsReadoutRun(
                    state = state,
                    settings =
                        AcrWindowsNarratorReadoutSettings(
                            emptyMap(),
                            Celsius(600),
                            PressureKpa(180.0),
                            PressureKpa(240.0),
                            1000,
                        ),
                    decision = AcrWindowsNarratorReadoutDecision(state, listOf(AcrWindowsRemainingDistance(1000))),
                    observedAtMs = 1000L,
                )

            // 1回目は前回の進捗がなく、2回目は直前の進捗が残る。破棄すると前回の進捗はなくなる。
            processor.processStageProgress(AcrWindowsStageProgressData(0f, 5000f), run, listOf(root), emptyMap())
            processor.processStageProgress(AcrWindowsStageProgressData(4000f, 5000f), run, listOf(root), emptyMap())
            processor.resetStageProgress()
            processor.processStageProgress(AcrWindowsStageProgressData(4500f, 5000f), run, listOf(root), emptyMap())

            assertContains(jsons[0], "\"previousStageProgress\":null")
            assertContains(jsons[1], "\"previousStageProgress\":{")
            assertContains(jsons[2], "\"previousStageProgress\":null")
            assertEquals(3, jsons.size)
            jsons.forEach { json ->
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            createdAt = 1000L,
                            simulator = Simulator.AcrWindows,
                            readoutItemKey = root,
                            narratedText = "",
                            narrationOutcome = NarrationOutcome.SKIPPED,
                            narrationSource = NarrationSource.AUTO,
                            telemetryJson = json,
                        ),
                    )
                }
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }
}
