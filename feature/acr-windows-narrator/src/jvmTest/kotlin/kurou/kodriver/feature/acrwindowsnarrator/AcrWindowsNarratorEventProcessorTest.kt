package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutDecision
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acrwindows.usecase.AcrWindowsNarratorState
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kotlin.test.Test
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
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "過熱",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = capture(json),
                )
            } returns Unit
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
                            ),
                        decision =
                            AcrWindowsNarratorReadoutDecision(
                                AcrWindowsNarratorState(brakeOverheating = true),
                                listOf(AcrWindowsBrakeOverheat(600)),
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
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "過熱",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = json.captured,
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
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.MANUAL,
                    telemetryJson = "{\"vehicle\":null,\"observedAtMs\":1000}",
                )
            } returns Unit
            val processor =
                AcrWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { " " }

            assertFalse(
                processor.processManualReadout(
                    event = AcrWindowsManualReadoutText(" ", AcrWindowsReadoutItemKey.BrakeTemperature.Root),
                    vehicle = null,
                    observedAtMs = 1000L,
                    playStartSound = true,
                ),
            )

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    createdAt = 1000L,
                    simulator = Simulator.AcrWindows,
                    readoutItemKey = root,
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.MANUAL,
                    telemetryJson = "{\"vehicle\":null,\"observedAtMs\":1000}",
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }
}
