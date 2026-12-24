@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.acewindowsnarrator

import io.mockk.Runs
import io.mockk.clearMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kurou.kodriver.domain.acewindows.model.AceWindowsBestLapTimeData
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsNearbyVehicleData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorReadoutSettings
import kurou.kodriver.domain.acewindows.usecase.AceWindowsNarratorState
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.AceWindowsBlackFlag
import kurou.kodriver.domain.engine.AceWindowsBlackWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AceWindowsCheckeredFlag
import kurou.kodriver.domain.engine.AceWindowsGreenFlag
import kurou.kodriver.domain.engine.AceWindowsManualReadoutText
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.engine.AceWindowsOrangeCircleFlag
import kurou.kodriver.domain.engine.AceWindowsRedFlag
import kurou.kodriver.domain.engine.AceWindowsRedYellowStripesFlag
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsWarning
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.AceWindowsTyreOverheat
import kurou.kodriver.domain.engine.AceWindowsVehicleApproach
import kurou.kodriver.domain.engine.AceWindowsWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsYellowFlag
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class AceWindowsNarratorEventProcessorTest {
    private val telemetryLogRepository: TelemetryLogRepository = mockk()

    private val ttsEngine: TextToSpeechEngine = mockk()

    @Test
    fun `手動読み上げで開始音なしを指定すると開始音を鳴らさない指定で読み上げる`() =
        runTest {
            val event = AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, "残り42%")
            val resolved = event.withResolvedText(event.text)
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(resolved, false, true, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                event.readoutItemKey,
                                event.text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            val spoken =
                createProcessor().processManualReadout(
                    listOf(event),
                    100L,
                    logContext(),
                    playStartSound = false,
                )

            assertTrue(spoken)

            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(resolved, false, true, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        100L,
                        Simulator.AceWindows,
                        event.readoutItemKey,
                        event.text,
                        NarrationOutcome.SPOKEN,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動イベントをキューに追加しテレメトリなしのログを保存する`() =
        runTest {
            val event = AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, "読み上げる項目がありません")
            val resolved = event.withResolvedText(event.text)
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(resolved, false, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                event.readoutItemKey,
                                event.text,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor().processManualReadout(
                listOf(event),
                100L,
                logContext(),
            )

            val logged = Json.parseToJsonElement(json.captured).jsonObject
            assertEquals(setOf("state", "settings", "observedAtMs"), logged.keys)
            assertEquals("100", logged.getValue("observedAtMs").toString())
            assertEquals(true, logged.getValue("state").jsonObject.containsKey("raw"))
            assertEquals(true, logged.getValue("settings").jsonObject.containsKey("raw"))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(resolved, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        100L,
                        Simulator.AceWindows,
                        event.readoutItemKey,
                        event.text,
                        NarrationOutcome.SPOKEN,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動文言が空白なら読み上げずログにスキップを保存する`() =
        runTest {
            val event = AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, " ")
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                event.readoutItemKey,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            assertFalse(createProcessor().processManualReadout(listOf(event), 0L, logContext()))
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        event.readoutItemKey,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動文言が解決できなければ読み上げずログにスキップを保存する`() =
        runTest {
            val event = AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, "読み上げる項目がありません")
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                event.readoutItemKey,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { null }.processManualReadout(listOf(event), 0L, logContext())
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        event.readoutItemKey,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自動再生中の手動読み上げは割り込み再生する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val event = AceWindowsManualReadoutText(key, "手動")
            val resolved = event.withResolvedText("手動")
            every { ttsEngine.currentReadoutItemKey } returns key
            every { ttsEngine.currentIsManual } returns false
            every { ttsEngine.speak(resolved, false, true) } just Runs
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "手動",
                                NarrationOutcome.INTERRUPTED,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor().processManualReadout(listOf(event), 0L, logContext())
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            verify(exactly = 1) { ttsEngine.speak(resolved, false, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "手動",
                        NarrationOutcome.INTERRUPTED,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動再生中の手動読み上げはキュー末尾へ追加する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val event = AceWindowsManualReadoutText(key, "手動")
            val resolved = event.withResolvedText("手動")
            every { ttsEngine.currentReadoutItemKey } returns key
            every { ttsEngine.currentIsManual } returns true
            every { ttsEngine.speak(resolved, true, true) } just Runs
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "手動",
                                NarrationOutcome.QUEUED,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor().processManualReadout(listOf(event), 0L, logContext())
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            verify(exactly = 1) { ttsEngine.speak(resolved, true, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "手動",
                        NarrationOutcome.QUEUED,
                        NarrationSource.MANUAL,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動再生中にキュー無効の自動読み上げが来たら読み上げずスキップを保存する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.AceWindows, key, "自動")
            every { ttsEngine.currentReadoutItemKey } returns key
            every { ttsEngine.currentIsManual } returns true
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "自動",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor().processDebugReadout(
                request = request,
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "自動",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動再生中にキュー有効の自動読み上げが来たら手動の後ろに追加する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.AceWindows, key, "自動")
            val event = DebugReadoutText(key, "自動")
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns key
            every { ttsEngine.currentIsManual } returns true
            every { ttsEngine.speak(event, true, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "自動",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor().processDebugReadout(
                request = request,
                autoReadoutOrder = listOf(key),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.speak(event, true, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "自動",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `手動イベントがなければ発話もログ保存もしない`() =
        runTest {
            createProcessor().processManualReadout(emptyList(), 0L, logContext())
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `直前の燃料データがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processRemainingFuel(
                fuel = fuel(20.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().startsWith("{\"state\":{\"raw\":"))
            assertEquals(true, telemetryJsons.single().contains("\"previousFuel\":null"))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたイベントを直前と現在の燃料データとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processRemainingFuel(fuel(50.0), emptyList(), emptyList(), emptyMap(), 100L, logContext())
            processor.processRemainingFuel(
                fuel(20.0),
                listOf(AceWindowsRemainingFuelWarning(20)),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(true, telemetryJsons.single().contains(""""previousFuel":{"remainingPercent":50.0}"""))
            assertEquals(true, telemetryJsons.single().contains(""""fuel":{"remainingPercent":20.0}"""))
            assertEquals(true, telemetryJsons.single().contains(""""observedAtMs":200"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `優先度の高い項目を再生中なら読み上げずSKIPPEDとして保存する`() =
        runTest {
            val json = slot<String>()
            val currentKey = AceWindowsReadoutItemKey.RemainingFuel.Root
            val otherKey = OtherSimulatorReadoutItemKey
            every { ttsEngine.currentReadoutItemKey } returns currentKey
            every { ttsEngine.currentIsManual } returns false
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                currentKey,
                                "燃料は残り20%",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processRemainingFuel(
                fuel = fuel(20.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(currentKey, otherKey),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 0) { ttsEngine.stop() }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        currentKey,
                        "燃料は残り20%",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        json.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `優先度で本来無視される項目でもキュー設定が有効ならキュー再生する`() =
        runTest {
            val currentKey = OtherSimulatorReadoutItemKey
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "残り20%"), queue = true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "残り20%",
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val processor = createProcessor { "残り20%" }

            processor.processRemainingFuel(
                fuel = fuel(20.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(currentKey, key),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 0) { ttsEngine.stop() }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "残り20%"), queue = true)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "残り20%",
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `優先度の低い項目を再生中なら停止して読み上げる`() =
        runTest {
            val currentKey = OtherSimulatorReadoutItemKey
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns currentKey
            every { ttsEngine.currentIsManual } returns false
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.INTERRUPTED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val processor = createProcessor()

            processor.processRemainingFuel(
                fuel = fuel(20.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(key, currentKey),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.INTERRUPTED,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `テレメトリログの保存に失敗しても例外を投げない`() =
        runTest {
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
                throw RuntimeException("db error")
            }

            createProcessor().processRemainingFuel(
                fuel = fuel(20.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            coVerify(
                exactly = 1,
            ) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        json.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `燃料残量がNaNでも保存に失敗しない`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processRemainingFuel(
                fuel = fuel(Double.NaN),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains(""""fuel":{"remainingPercent":NaN}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `イベントがないときは読み上げも保存もしないが直前の燃料データは更新する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.RemainingFuel.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り20%",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val processor = createProcessor()

            processor.processRemainingFuel(
                fuel = fuel(20.0),
                events = emptyList(),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processRemainingFuel(
                fuel = fuel(80.0),
                events = listOf(AceWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains(""""previousFuel":{"remainingPercent":20.0}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelWarning(20, "燃料は残り20%"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り20%",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前の自己ベストラップデータがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.MyBestLap.Root
            val event = AceWindowsMyBestLap(89_000)
            val resolvedEvent = event.withResolvedText("自己ベストラップ更新 1分29秒000")
            every { ttsEngine.speak(resolvedEvent, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "自己ベストラップ更新 1分29秒000",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processMyBestLap(
                bestLapTime = bestLapTime(89_000),
                events = listOf(event),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains("\"previousBestLapTime\":null"))
            assertEquals(
                true,
                telemetryJsons.single().contains(""""bestLapTime":{"bestLapTimeMs":89000,"currentLap":0}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(resolvedEvent, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "自己ベストラップ更新 1分29秒000",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げた自己ベストラップイベントを直前と現在のベストラップデータとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.MyBestLap.Root
            val event = AceWindowsMyBestLap(89_000)
            val resolvedEvent = event.withResolvedText("自己ベストラップ更新 1分29秒000")
            every { ttsEngine.speak(resolvedEvent, false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "自己ベストラップ更新 1分29秒000",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processMyBestLap(
                bestLapTime(90_000),
                emptyList(),
                emptyList(),
                emptyMap(),
                100L,
                logContext(),
            )
            processor.processMyBestLap(
                bestLapTime(89_000),
                listOf(event),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(""""previousBestLapTime":{"bestLapTimeMs":90000,"currentLap":0}"""),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(""""bestLapTime":{"bestLapTimeMs":89000,"currentLap":0}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(resolvedEvent, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "自己ベストラップ更新 1分29秒000",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `自己ベストラップの本文が空白または取得できない場合は読み上げずSKIPPEDで保存する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.MyBestLap.Root
            val event = AceWindowsMyBestLap(89_000)
            val jsons = mutableListOf<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            listOf<suspend (SpeechEvent) -> String?>({ " " }, { null }).forEach { readoutText ->
                createProcessor(readoutText).processMyBestLap(
                    bestLapTime = bestLapTime(89_000),
                    events = listOf(event),
                    autoReadoutOrder = listOf(key),
                    queueEnabledStates = emptyMap(),
                    observedAtMs = 0L,
                    logContext = logContext(),
                )
            }

            assertEquals(2, jsons.size)
            coVerify(exactly = 2) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        jsons.first(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前の燃料残り周回数データがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.RemainingFuelLaps.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り約2周",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processRemainingFuelLaps(
                remainingFuelLaps = remainingFuelLaps(2.5f),
                events = listOf(AceWindowsRemainingFuelLapsWarning(2)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains("\"previousRemainingFuelLaps\":null"))
            assertEquals(true, telemetryJsons.single().contains(""""remainingFuelLaps":{"remainingLaps":2.5}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り約2周",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げた燃料残り周回数イベントを直前と現在の燃料残り周回数データとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.RemainingFuelLaps.Root
            every { ttsEngine.speak(AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "燃料は残り約2周",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processRemainingFuelLaps(
                remainingFuelLaps(3.5f),
                emptyList(),
                emptyList(),
                emptyMap(),
                100L,
                logContext(),
            )
            processor.processRemainingFuelLaps(
                remainingFuelLaps(2.5f),
                listOf(AceWindowsRemainingFuelLapsWarning(2)),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(""""previousRemainingFuelLaps":{"remainingLaps":3.5}"""),
            )
            assertEquals(true, telemetryJsons.single().contains(""""remainingFuelLaps":{"remainingLaps":2.5}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsRemainingFuelLapsWarning(2, "燃料は残り約2周"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "燃料は残り約2周",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前のフラッグデータがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.Flag.Root
            every { ttsEngine.speak(AceWindowsBlueFlag("ブルーフラッグ"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "ブルーフラッグ",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processFlag(
                flag = flag(AceWindowsFlagType.BLUE_FLAG),
                events = listOf(AceWindowsBlueFlag()),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains("\"previousFlag\":null"))
            assertEquals(true, telemetryJsons.single().contains(""""flag":{"flag":"BLUE_FLAG"}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(AceWindowsBlueFlag("ブルーフラッグ"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "ブルーフラッグ",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたフラッグイベントを直前と現在のフラッグデータとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.Flag.Root
            every { ttsEngine.speak(AceWindowsBlueFlag("ブルーフラッグ"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "ブルーフラッグ",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processFlag(
                flag(AceWindowsFlagType.NO_FLAG),
                emptyList(),
                emptyList(),
                emptyMap(),
                100L,
                logContext(),
            )
            processor.processFlag(
                flag(AceWindowsFlagType.BLUE_FLAG),
                listOf(AceWindowsBlueFlag()),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(true, telemetryJsons.single().contains(""""previousFlag":{"flag":"NO_FLAG"}"""))
            assertEquals(true, telemetryJsons.single().contains(""""flag":{"flag":"BLUE_FLAG"}"""))
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(AceWindowsBlueFlag("ブルーフラッグ"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "ブルーフラッグ",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前のタイヤカーカス温度データがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.TyreTemperature.Root
            every {
                ttsEngine.speak(
                    AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 110度"),
                    false,
                )
            } just
                Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "タイヤ過熱 フロントレフト 110度",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processTyreTemperature(
                tyreCarcassTemperature = tyreCarcassTemperature(110.0f),
                events = listOf(AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains("\"previousTyreCarcassTemperature\":null"))
            assertEquals(
                true,
                telemetryJsons.single().contains(""""tyreCarcassTemperature":{"wheels":{"FRONT_LEFT":110.0}}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(
                exactly = 1,
            ) { ttsEngine.speak(AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 110度"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "タイヤ過熱 フロントレフト 110度",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前のブレーキ温度データがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val key = AceWindowsReadoutItemKey.BrakeTemperature.Root
            every {
                ttsEngine.speak(
                    AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 110度"),
                    false,
                )
            } just
                Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                key,
                                "ブレーキ過熱 フロントレフト 110度",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            createProcessor().processBrakeTemperature(
                brakeTemperature = brakeTemperature(110.0f),
                events = listOf(AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertEquals(true, telemetryJsons.single().contains("\"previousBrakeTemperature\":null"))
            assertEquals(
                true,
                telemetryJsons.single().contains(""""brakeTemperature":{"wheels":{"FRONT_LEFT":110.0}}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 110度"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        key,
                        "ブレーキ過熱 フロントレフト 110度",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたブレーキ温度イベントを直前と現在のブレーキ温度データとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.BrakeTemperature.Root
            every {
                ttsEngine.speak(
                    AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 110度"),
                    false,
                )
            } just
                Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "ブレーキ過熱 フロントレフト 110度",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processBrakeTemperature(
                brakeTemperature(90.0f),
                emptyList(),
                emptyList(),
                emptyMap(),
                100L,
                logContext(),
            )
            processor.processBrakeTemperature(
                brakeTemperature(110.0f),
                listOf(AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT)),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(""""previousBrakeTemperature":{"wheels":{"FRONT_LEFT":90.0}}"""),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(""""brakeTemperature":{"wheels":{"FRONT_LEFT":110.0}}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(AceWindowsBrakeOverheat(110, WheelIndex.FRONT_LEFT, "ブレーキ過熱 フロントレフト 110度"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "ブレーキ過熱 フロントレフト 110度",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたタイヤカーカス温度イベントを直前と現在のタイヤカーカス温度データとともに保存する`() =
        runTest {
            val telemetryJsons = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            val processor = createProcessor()
            val key = AceWindowsReadoutItemKey.TyreTemperature.Root
            every {
                ttsEngine.speak(
                    AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 110度"),
                    false,
                )
            } just
                Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                200L,
                                Simulator.AceWindows,
                                key,
                                "タイヤ過熱 フロントレフト 110度",
                                NarrationOutcome.SPOKEN,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processTyreTemperature(
                tyreCarcassTemperature(90.0f),
                emptyList(),
                emptyList(),
                emptyMap(),
                100L,
                logContext(),
            )
            processor.processTyreTemperature(
                tyreCarcassTemperature(110.0f),
                listOf(AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT)),
                listOf(key),
                emptyMap(),
                200L,
                logContext(),
            )

            assertEquals(1, telemetryJsons.size)
            assertEquals(
                true,
                telemetryJsons.single().contains(""""previousTyreCarcassTemperature":{"wheels":{"FRONT_LEFT":90.0}}"""),
            )
            assertEquals(
                true,
                telemetryJsons.single().contains(""""tyreCarcassTemperature":{"wheels":{"FRONT_LEFT":110.0}}"""),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(
                exactly = 1,
            ) { ttsEngine.speak(AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT, "タイヤ過熱 フロントレフト 110度"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        200L,
                        Simulator.AceWindows,
                        key,
                        "タイヤ過熱 フロントレフト 110度",
                        NarrationOutcome.SPOKEN,
                        NarrationSource.AUTO,
                        telemetryJsons.single(),
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `自由文言10種の保存文言を読み上げログに記録する`() =
        runTest {
            val events =
                listOf<ReadoutTextEvent>(
                    AceWindowsCheckeredFlag(),
                    AceWindowsWhiteFlag(),
                    AceWindowsGreenFlag(),
                    AceWindowsRedFlag(),
                    AceWindowsBlueFlag(),
                    AceWindowsYellowFlag(),
                    AceWindowsBlackFlag(),
                    AceWindowsBlackWhiteFlag(),
                    AceWindowsOrangeCircleFlag(),
                    AceWindowsRedYellowStripesFlag(),
                )
            val readouts = mutableListOf<SpeechEvent>()
            val processor =
                AceWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { event ->
                    readouts += event
                    "完走"
                }
            every { ttsEngine.currentReadoutItemKey } returns null
            events.forEach { event ->
                val jsons = mutableListOf<String>()
                val text: String? = "完走"
                every { ttsEngine.speak(event.withResolvedText("完走"), false) } just Runs
                coEvery {
                    telemetryLogRepository.saveTelemetryLog(
                        match {
                            it ==
                                NewTelemetryLog(
                                    0L,
                                    Simulator.AceWindows,
                                    event.readoutItemKey,
                                    text.orEmpty(),
                                    NarrationOutcome.SPOKEN,
                                    NarrationSource.AUTO,
                                    it.telemetryJson,
                                )
                        },
                    )
                } answers {
                    jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
                }
                processor.processFlag(
                    flag(
                        when (event) {
                            AceWindowsCheckeredFlag() -> AceWindowsFlagType.CHECKERED_FLAG
                            AceWindowsWhiteFlag() -> AceWindowsFlagType.WHITE_FLAG
                            AceWindowsGreenFlag() -> AceWindowsFlagType.GREEN_FLAG
                            AceWindowsRedFlag() -> AceWindowsFlagType.RED_FLAG
                            AceWindowsBlueFlag() -> AceWindowsFlagType.BLUE_FLAG
                            AceWindowsYellowFlag() -> AceWindowsFlagType.YELLOW_FLAG
                            AceWindowsBlackFlag() -> AceWindowsFlagType.BLACK_FLAG
                            AceWindowsBlackWhiteFlag() -> AceWindowsFlagType.BLACK_WHITE_FLAG
                            AceWindowsOrangeCircleFlag() -> AceWindowsFlagType.ORANGE_CIRCLE_FLAG
                            AceWindowsRedYellowStripesFlag() -> AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG
                            else -> error("Unexpected flag event")
                        },
                    ),
                    listOf(event),
                    listOf(event.readoutItemKey),
                    emptyMap(),
                    0L,
                    logContext(),
                )
                verify(exactly = 1) { ttsEngine.speak(event.withResolvedText("完走"), false) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            0L,
                            Simulator.AceWindows,
                            event.readoutItemKey,
                            text.orEmpty(),
                            NarrationOutcome.SPOKEN,
                            NarrationSource.AUTO,
                            jsons.single(),
                        ),
                    )
                }
            }
            assertEquals<List<SpeechEvent>>(events, readouts)
            verify(exactly = events.size) { ttsEngine.currentReadoutItemKey }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `自由文言10種の文言がnullなら空文字とSKIPPEDを記録する`() =
        runTest {
            val events =
                listOf(
                    AceWindowsCheckeredFlag(),
                    AceWindowsWhiteFlag(),
                    AceWindowsGreenFlag(),
                    AceWindowsRedFlag(),
                    AceWindowsBlueFlag(),
                    AceWindowsYellowFlag(),
                    AceWindowsBlackFlag(),
                    AceWindowsBlackWhiteFlag(),
                    AceWindowsOrangeCircleFlag(),
                    AceWindowsRedYellowStripesFlag(),
                )
            val readouts = mutableListOf<SpeechEvent>()
            val processor =
                AceWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { event ->
                    readouts += event
                    null
                }

            events.forEach { event ->
                val jsons = mutableListOf<String>()
                val text: String? = null

                coEvery {
                    telemetryLogRepository.saveTelemetryLog(
                        match {
                            it ==
                                NewTelemetryLog(
                                    0L,
                                    Simulator.AceWindows,
                                    event.readoutItemKey,
                                    text.orEmpty(),
                                    NarrationOutcome.SKIPPED,
                                    NarrationSource.AUTO,
                                    it.telemetryJson,
                                )
                        },
                    )
                } answers {
                    jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
                }
                processor.processFlag(
                    flag(
                        when (event) {
                            AceWindowsCheckeredFlag() -> AceWindowsFlagType.CHECKERED_FLAG
                            AceWindowsWhiteFlag() -> AceWindowsFlagType.WHITE_FLAG
                            AceWindowsGreenFlag() -> AceWindowsFlagType.GREEN_FLAG
                            AceWindowsRedFlag() -> AceWindowsFlagType.RED_FLAG
                            AceWindowsBlueFlag() -> AceWindowsFlagType.BLUE_FLAG
                            AceWindowsYellowFlag() -> AceWindowsFlagType.YELLOW_FLAG
                            AceWindowsBlackFlag() -> AceWindowsFlagType.BLACK_FLAG
                            AceWindowsBlackWhiteFlag() -> AceWindowsFlagType.BLACK_WHITE_FLAG
                            AceWindowsOrangeCircleFlag() -> AceWindowsFlagType.ORANGE_CIRCLE_FLAG
                            AceWindowsRedYellowStripesFlag() -> AceWindowsFlagType.RED_YELLOW_STRIPES_FLAG
                            else -> error("Unexpected flag event")
                        },
                    ),
                    listOf(event),
                    listOf(event.readoutItemKey),
                    emptyMap(),
                    0L,
                    logContext(),
                )
                verify(exactly = 0) { ttsEngine.speak(event, false) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            0L,
                            Simulator.AceWindows,
                            event.readoutItemKey,
                            text.orEmpty(),
                            NarrationOutcome.SKIPPED,
                            NarrationSource.AUTO,
                            jsons.single(),
                        ),
                    )
                }
            }
            assertEquals<List<SpeechEvent>>(events, readouts)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `自由文言の文言が空白なら読み上げず空文字とSKIPPEDを記録する`() =
        runTest {
            val event = AceWindowsGreenFlag()
            val jsons = mutableListOf<String>()
            val processor =
                AceWindowsNarratorEventProcessor(ttsEngine, SaveTelemetryLogUseCase(telemetryLogRepository)) { "  " }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.AceWindows,
                                event.readoutItemKey,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                jsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }

            processor.processFlag(
                flag(AceWindowsFlagType.GREEN_FLAG),
                listOf(event),
                listOf(event.readoutItemKey),
                emptyMap(),
                0L,
                logContext(),
            )

            verify(exactly = 0) { ttsEngine.speak(event, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        0L,
                        Simulator.AceWindows,
                        event.readoutItemKey,
                        "",
                        NarrationOutcome.SKIPPED,
                        NarrationSource.AUTO,
                        jsons.single(),
                    ),
                )
            }
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    private fun brakeTemperature(frontLeftCelsius: Float) =
        AceWindowsBrakeTemperatureData(wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(frontLeftCelsius)))

    private fun tyreCarcassTemperature(frontLeftCelsius: Float) =
        AceWindowsTyreCarcassTemperatureData(wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(frontLeftCelsius)))

    private fun flag(flagType: AceWindowsFlagType) = AceWindowsFlagData(flag = flagType)

    private fun bestLapTime(bestLapTimeMs: Int) = AceWindowsBestLapTimeData(bestLapTimeMs = bestLapTimeMs)

    @Test
    fun `文言解決に失敗しても同じ入力の後続イベントと次回処理を継続する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.Flag.Root
            val failedEvent = AceWindowsBlueFlag()
            val nextEvent = AceWindowsRedFlag()
            val resolvedEvent = AceWindowsRedFlag("復旧")
            val skippedJson = slot<String>()
            val spokenJsons = mutableListOf<String>()
            val resolvedEvents = mutableListOf<SpeechEvent>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(resolvedEvent, false) } just Runs
            val expectedLog =
                NewTelemetryLog(
                    createdAt = 100L,
                    simulator = Simulator.AceWindows,
                    readoutItemKey = key,
                    narratedText = "",
                    narrationOutcome = NarrationOutcome.SKIPPED,
                    narrationSource = NarrationSource.AUTO,
                    telemetryJson = "",
                )
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            expectedLog.copy(telemetryJson = it.telemetryJson)
                    },
                )
            } answers {
                skippedJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            listOf(100L, 200L).forEach { time ->
                coEvery {
                    telemetryLogRepository.saveTelemetryLog(
                        match {
                            it ==
                                expectedLog.copy(
                                    createdAt = time,
                                    narratedText = "復旧",
                                    narrationOutcome = NarrationOutcome.SPOKEN,
                                    telemetryJson = it.telemetryJson,
                                )
                        },
                    )
                } answers {
                    spokenJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
                }
            }
            val processor =
                createProcessor { event ->
                    resolvedEvents += event
                    if (event == failedEvent) error("preference error")
                    "復旧"
                }

            processor.processFlag(
                flag = flag(AceWindowsFlagType.BLUE_FLAG),
                events = listOf(failedEvent, nextEvent),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processFlag(
                flag = flag(AceWindowsFlagType.RED_FLAG),
                events = listOf(nextEvent),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            assertEquals(listOf<SpeechEvent>(failedEvent, nextEvent, nextEvent), resolvedEvents)
            assertEquals(2, spokenJsons.size)
            assertEquals(
                Json.parseToJsonElement(skippedJson.captured).jsonObject["flag"],
                Json.parseToJsonElement(spokenJsons.last()).jsonObject["previousFlag"],
            )
            verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 2) { ttsEngine.speak(resolvedEvent, false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    expectedLog.copy(telemetryJson = skippedJson.captured),
                )
            }
            listOf(100L, 200L).forEachIndexed { index, time ->
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        expectedLog.copy(
                            createdAt = time,
                            narratedText = "復旧",
                            narrationOutcome = NarrationOutcome.SPOKEN,
                            telemetryJson = spokenJsons[index],
                        ),
                    )
                }
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `文言解決のキャンセルは再スローしログ保存と後続処理を行わない`() =
        runTest {
            val key = AceWindowsReadoutItemKey.Flag.Root
            val event = AceWindowsBlueFlag()
            val cancellation = CancellationException("cancelled")
            val resolvedEvents = mutableListOf<SpeechEvent>()
            val processor =
                createProcessor { input ->
                    resolvedEvents += input
                    throw cancellation
                }

            val thrown =
                assertFailsWith<CancellationException> {
                    processor.processFlag(
                        flag = flag(AceWindowsFlagType.BLUE_FLAG),
                        events = listOf(event, AceWindowsRedFlag()),
                        autoReadoutOrder = listOf(key),
                        queueEnabledStates = emptyMap(),
                        observedAtMs = 100L,
                        logContext = logContext(),
                    )
                }

            assertSame(cancellation, thrown)
            assertEquals(listOf<SpeechEvent>(event), resolvedEvents)
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) { ttsEngine.speak(event, false) }
            coVerify(exactly = 0) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                key,
                                "",
                                NarrationOutcome.SKIPPED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            ) && it.telemetryJson.let { it.isNotEmpty() }
                    },
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自動読み上げは解決した保存文言をRootのログに記録する`() =
        runTest {
            autoLogCases().forEach { case -> assertSpokenAndLogged(case) }
        }

    @Test
    fun `自動読み上げは空白またはTTS不可の解決結果なら開始音を要求せず空文字でSKIPPEDを記録する`() =
        runTest {
            autoLogCases().forEach { case ->
                listOf<String?>(null, " ").forEach { resolved -> assertSkippedAndLogged(case, resolved) }
            }
        }

    @Test
    fun `デバッグ要求はキュー設定を使い入力本文と状態設定をログに保存する`() =
        runTest {
            val key = AceWindowsReadoutItemKey.MyBestLap.Root
            val request = DebugReadoutRequest(Simulator.AceWindows, key, " 入力 {laps} ")
            val event = DebugReadoutText(key, request.text)
            val telemetryJson = slot<String>()
            every { ttsEngine.speak(event, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.AceWindows,
                                key,
                                request.text,
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJson.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val context = logContext()
            createProcessor().processDebugReadout(
                request = request,
                autoReadoutOrder = emptyList(),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 100L,
                logContext = context,
            )
            val json = Json.parseToJsonElement(telemetryJson.captured).jsonObject
            assertEquals(setOf("state", "settings", "observedAtMs", "debugReadout"), json.keys)
            assertEquals("true", json.getValue("debugReadout").toString())
            assertEquals("100", json.getValue("observedAtMs").toString())
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(event, true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        100L,
                        Simulator.AceWindows,
                        key,
                        request.text,
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        telemetryJson.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    private data class AutoLogCase(
        val event: ReadoutTextEvent,
        val key: ReadoutItemKey,
        val text: String,
        val process: suspend (AceWindowsNarratorEventProcessor) -> Unit,
    )

    private fun autoLogCases(): List<AutoLogCase> {
        val vehicleApproach = AceWindowsVehicleApproach()
        val tyreOverheat = AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT)
        val fuelWarning = AceWindowsRemainingFuelWarning(20)
        val fuelLapsWarning = AceWindowsRemainingFuelLapsWarning(20)
        val brakeOverheat = AceWindowsBrakeOverheat(800, WheelIndex.FRONT_LEFT)
        val vehicleApproachKey = AceWindowsReadoutItemKey.VehicleApproach.Root
        val tyreKey = AceWindowsReadoutItemKey.TyreTemperature.Root
        val fuelKey = AceWindowsReadoutItemKey.RemainingFuel.Root
        val fuelLapsKey = AceWindowsReadoutItemKey.RemainingFuelLaps.Root
        val brakeKey = AceWindowsReadoutItemKey.BrakeTemperature.Root
        return listOf(
            AutoLogCase(vehicleApproach, vehicleApproachKey, "周囲に注意") {
                it.processVehicleApproach(
                    AceWindowsVehicleApproachData(nearbyVehicles = listOf(AceWindowsNearbyVehicleData(5.0))),
                    listOf(vehicleApproach),
                    listOf(vehicleApproachKey),
                    emptyMap(),
                    0L,
                    logContext(),
                )
            },
            AutoLogCase(tyreOverheat, tyreKey, "過熱 110度") {
                it.processTyreTemperature(
                    tyreCarcassTemperature(110.0f),
                    listOf(tyreOverheat),
                    listOf(tyreKey),
                    emptyMap(),
                    0L,
                    logContext(),
                )
            },
            AutoLogCase(fuelWarning, fuelKey, "燃料残り20%") {
                it.processRemainingFuel(fuel(20.0), listOf(fuelWarning), listOf(fuelKey), emptyMap(), 0L, logContext())
            },
            AutoLogCase(fuelLapsWarning, fuelLapsKey, "残り20周") {
                it.processRemainingFuelLaps(
                    remainingFuelLaps(20.0f),
                    listOf(fuelLapsWarning),
                    listOf(fuelLapsKey),
                    emptyMap(),
                    0L,
                    logContext(),
                )
            },
            AutoLogCase(brakeOverheat, brakeKey, "過熱 850度") {
                it.processBrakeTemperature(
                    brakeTemperature = brakeTemperature(850.0f),
                    events = listOf(brakeOverheat),
                    autoReadoutOrder = listOf(brakeKey),
                    queueEnabledStates = emptyMap(),
                    observedAtMs = 0L,
                    logContext = logContext(),
                )
            },
        )
    }

    private suspend fun assertSpokenAndLogged(case: AutoLogCase) {
        clearMocks(ttsEngine, telemetryLogRepository)
        val json = slot<String>()
        every { ttsEngine.currentReadoutItemKey } returns null
        every { ttsEngine.speak(case.event.withResolvedText(case.text), false) } just Runs
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            0L,
                            Simulator.AceWindows,
                            case.key,
                            case.text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            json.captured = firstArg<NewTelemetryLog>().telemetryJson
        }
        val resolvedEvents = mutableListOf<SpeechEvent>()

        case.process(
            createProcessor {
                resolvedEvents += it
                case.text
            },
        )

        assertEquals(listOf<SpeechEvent>(case.event), resolvedEvents, "event=${case.event}")
        verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
        verify(exactly = 1) { ttsEngine.speak(case.event.withResolvedText(case.text), false) }
        coVerify(exactly = 1) {
            telemetryLogRepository.saveTelemetryLog(
                NewTelemetryLog(
                    0L,
                    Simulator.AceWindows,
                    case.key,
                    case.text,
                    NarrationOutcome.SPOKEN,
                    NarrationSource.AUTO,
                    json.captured,
                ),
            )
        }
        confirmVerified(ttsEngine, telemetryLogRepository)
    }

    private suspend fun assertSkippedAndLogged(
        case: AutoLogCase,
        resolved: String?,
    ) {
        clearMocks(ttsEngine, telemetryLogRepository)
        val json = slot<String>()
        coEvery {
            telemetryLogRepository.saveTelemetryLog(
                match {
                    it ==
                        NewTelemetryLog(
                            0L,
                            Simulator.AceWindows,
                            case.key,
                            "",
                            NarrationOutcome.SKIPPED,
                            NarrationSource.AUTO,
                            it.telemetryJson,
                        )
                },
            )
        } answers {
            json.captured = firstArg<NewTelemetryLog>().telemetryJson
        }
        val resolvedEvents = mutableListOf<SpeechEvent>()

        case.process(
            createProcessor {
                resolvedEvents += it
                resolved
            },
        )

        assertEquals(
            listOf<SpeechEvent>(case.event),
            resolvedEvents,
            "event=${case.event}, resolved=${resolved ?: "null"}",
        )
        verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
        verify(exactly = 0) { ttsEngine.speak(case.event, false) }
        coVerify(exactly = 1) {
            telemetryLogRepository.saveTelemetryLog(
                NewTelemetryLog(
                    0L,
                    Simulator.AceWindows,
                    case.key,
                    "",
                    NarrationOutcome.SKIPPED,
                    NarrationSource.AUTO,
                    json.captured,
                ),
            )
        }
        confirmVerified(ttsEngine, telemetryLogRepository)
    }

    private fun createProcessor(readoutText: suspend (SpeechEvent) -> String? = { it.narratedText }) =
        AceWindowsNarratorEventProcessor(
            ttsEngine = ttsEngine,
            saveTelemetryLog = SaveTelemetryLogUseCase(telemetryLogRepository),
            readoutText = readoutText,
        )

    private fun fuel(remainingPercent: Double) = AceWindowsFuelData(remainingPercent = FuelPercent(remainingPercent))

    private fun logContext() =
        AceWindowsTelemetryLogContext(
            state = AceWindowsNarratorState(),
            settings =
                AceWindowsNarratorReadoutSettings(
                    enabledStates = emptyMap(),
                    remainingFuelThresholdPercentage = 0,
                ),
            finalState = AceWindowsNarratorState(),
        )

    private fun remainingFuelLaps(remainingLaps: Float) = AceWindowsRemainingFuelLapsData(remainingLaps = remainingLaps)
}

/** 他シミュレーターの読み上げキーを表す、このテスト専用のキー。 */
private data object OtherSimulatorReadoutItemKey : ReadoutItemKey.TopLevel {
    override val value = "other_simulator_flag"
    override val autoReadoutEnabledDefault = true
    override val startSoundEnabledDefault = true
    override val queueEnabledDefault: Boolean? = null
}
