@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.lmuwindowsnarrator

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kurou.kodriver.domain.debug.model.DebugReadoutRequest
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.LmuWindowsCarLeft
import kurou.kodriver.domain.engine.LmuWindowsCarLeftSustained
import kurou.kodriver.domain.engine.LmuWindowsCarRight
import kurou.kodriver.domain.engine.LmuWindowsCarRightSustained
import kurou.kodriver.domain.engine.LmuWindowsManualReadoutText
import kurou.kodriver.domain.engine.LmuWindowsMyBestLap
import kurou.kodriver.domain.engine.LmuWindowsOverheating
import kurou.kodriver.domain.engine.LmuWindowsPartDetached
import kurou.kodriver.domain.engine.LmuWindowsPitTimingWarning
import kurou.kodriver.domain.engine.LmuWindowsRedFlag
import kurou.kodriver.domain.engine.LmuWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.LmuWindowsRemainingVirtualEnergyWarning
import kurou.kodriver.domain.engine.LmuWindowsTyreDetached
import kurou.kodriver.domain.engine.LmuWindowsTyreLow
import kurou.kodriver.domain.engine.LmuWindowsTyreOverheat
import kurou.kodriver.domain.engine.LmuWindowsTyreWearWarning
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearRemainingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearWheelRemaining
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEnergySource
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRemainingFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleApproachData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorReadoutSettings
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsNarratorState
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBlueFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeTemperatureReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsCheckeredFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRedFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureLowReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachStartRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageOverheatReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamagePartDetachedReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageTyreDetachedReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.TyreTemperatureReadoutInput
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.Celsius
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.LateralDistanceMeters
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.telemetrylog.model.NarrationOutcome
import kurou.kodriver.domain.telemetrylog.model.NarrationSource
import kurou.kodriver.domain.telemetrylog.model.NewTelemetryLog
import kurou.kodriver.domain.telemetrylog.repository.TelemetryLogRepository
import kurou.kodriver.domain.telemetrylog.usecase.SaveTelemetryLogUseCase
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LmuWindowsNarratorEventProcessorTest {
    private val telemetryLogRepository: TelemetryLogRepository = mockk()

    private val ttsEngine: TextToSpeechEngine = mockk()

    private val observeSectorYellow: ObserveLmuWindowsSectorYellowFlagReadoutTextUseCase = mockk()
    private val observeBlue: ObserveLmuWindowsBlueFlagReadoutTextUseCase = mockk()
    private val observeFullCourseYellow: ObserveLmuWindowsFullCourseYellowFlagReadoutTextUseCase = mockk()
    private val observeRed: ObserveLmuWindowsRedFlagReadoutTextUseCase = mockk()
    private val observeCheckered: ObserveLmuWindowsCheckeredFlagReadoutTextUseCase = mockk()
    private val observeLeft: ObserveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase = mockk()
    private val observeRight: ObserveLmuWindowsVehicleApproachStartRightReadoutTextUseCase = mockk()
    private val observeSustainedLeft: ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase = mockk()
    private val observeSustainedRight: ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase = mockk()
    private val observeThreeWide: ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase = mockk()
    private val observePitTimingVirtualEnergyReadoutText: ObserveLmuWindowsPitTimingVirtualEnergyReadoutTextUseCase =
        mockk()
    private val observePitTimingVirtualEnergyImminentReadoutText:
        ObserveLmuWindowsPitTimingVirtualEnergyImminentReadoutTextUseCase = mockk()
    private val observePitTimingTyreWearReadoutText: ObserveLmuWindowsPitTimingTyreWearReadoutTextUseCase = mockk()
    private val observePitTimingFuelReadoutText: ObserveLmuWindowsPitTimingFuelReadoutTextUseCase = mockk()
    private val observePitTimingTyreWearImminentReadoutText:
        ObserveLmuWindowsPitTimingTyreWearImminentReadoutTextUseCase = mockk()
    private val observePitTimingFuelImminentReadoutText:
        ObserveLmuWindowsPitTimingFuelImminentReadoutTextUseCase = mockk()
    private val observeRemainingText: ObserveLmuWindowsRemainingVirtualEnergyReadoutTextUseCase = mockk()
    private val observeRemainingFuelText: ObserveLmuWindowsRemainingFuelReadoutTextUseCase = mockk()
    private val observeBrakeText: ObserveLmuWindowsBrakeTemperatureReadoutTextUseCase = mockk()
    private val observeBrakeWearText: ObserveLmuWindowsBrakeWearReadoutTextUseCase = mockk()
    private val observeTyreWearText: ObserveLmuWindowsTyreWearReadoutTextUseCase = mockk()
    private val observeTyreOverheatReadoutText: ObserveLmuWindowsTyreTemperatureOverheatReadoutTextUseCase = mockk()
    private val observeTyreLowReadoutText: ObserveLmuWindowsTyreTemperatureLowReadoutTextUseCase = mockk()
    private val observeOverheatReadoutText: ObserveLmuWindowsVehicleDamageOverheatReadoutTextUseCase = mockk()
    private val observePartDetachedReadoutText: ObserveLmuWindowsVehicleDamagePartDetachedReadoutTextUseCase = mockk()
    private val observeTyreDetachedReadoutText: ObserveLmuWindowsVehicleDamageTyreDetachedReadoutTextUseCase = mockk()
    private val observeMyBestLapReadoutText: ObserveLmuWindowsMyBestLapReadoutTextUseCase = mockk()
    private val observeFfbClippingReadoutText: ObserveLmuWindowsFfbClippingReadoutTextUseCase = mockk()
    private val checkTextToSpeechAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val speaker =
        LmuWindowsReadoutTextSpeaker(
            readoutTexts =
                LmuWindowsReadoutTextUseCases(
                    flag =
                        LmuWindowsFlagReadoutTextUseCases(
                            sectorYellow = observeSectorYellow,
                            blue = observeBlue,
                            fullCourseYellow = observeFullCourseYellow,
                            red = observeRed,
                            checkered = observeCheckered,
                        ),
                    vehicleApproach =
                        LmuWindowsVehicleApproachReadoutTextUseCases(
                            startLeft = observeLeft,
                            startRight = observeRight,
                            sustainedLeft = observeSustainedLeft,
                            sustainedRight = observeSustainedRight,
                            threeWide = observeThreeWide,
                        ),
                    pitTiming =
                        LmuWindowsPitTimingReadoutTextUseCases(
                            virtualEnergy = observePitTimingVirtualEnergyReadoutText,
                            virtualEnergyImminent = observePitTimingVirtualEnergyImminentReadoutText,
                            tyreWear = observePitTimingTyreWearReadoutText,
                            fuel = observePitTimingFuelReadoutText,
                            tyreWearImminent = observePitTimingTyreWearImminentReadoutText,
                            fuelImminent = observePitTimingFuelImminentReadoutText,
                        ),
                    tyre =
                        LmuWindowsTyreReadoutTextUseCases(
                            wear = observeTyreWearText,
                            overheat = observeTyreOverheatReadoutText,
                            cold = observeTyreLowReadoutText,
                        ),
                    vehicleDamage =
                        LmuWindowsVehicleDamageReadoutTextUseCases(
                            overheat = observeOverheatReadoutText,
                            partDetached = observePartDetachedReadoutText,
                            tyreDetached = observeTyreDetachedReadoutText,
                        ),
                    brake =
                        LmuWindowsBrakeReadoutTextUseCases(
                            temperature = observeBrakeText,
                            wear = observeBrakeWearText,
                        ),
                    remainingVirtualEnergy = observeRemainingText,
                    remainingFuel = observeRemainingFuelText,
                    myBestLap = observeMyBestLapReadoutText,
                    ffbClipping = observeFfbClippingReadoutText,
                ),
            checkTextToSpeechAvailable = checkTextToSpeechAvailable,
            speakText = speakText,
        )

    @Test
    fun `手動読み上げで開始音なしを指定すると開始音を鳴らさない指定で読み上げる`() =
        runTest {
            val event = LmuWindowsManualReadoutText(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root, "残り42%")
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
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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
    fun `手動文言が空白なら読み上げずログにスキップを保存し読み上げていないことを返す`() =
        runTest {
            val event = LmuWindowsManualReadoutText(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root, " ")
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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
    fun `手動セットは先頭項目のRootキーで一回キューへ追加しログを保存する`() =
        runTest {
            val cases =
                listOf(
                    LmuWindowsReadoutItemKey.PitTiming.Root to "エネルギーは残り約3周、VE50%",
                    LmuWindowsReadoutItemKey.PitTiming.Root to "タイヤは残り約3周、VE50%",
                    LmuWindowsReadoutItemKey.MyBestLap.Root to "自己ベストラップ 1分23秒456、VE50%",
                    LmuWindowsReadoutItemKey.TyreTemperature.Root to "タイヤ温度は91℃、VE50%",
                    LmuWindowsReadoutItemKey.BrakeTemperature.Root to "ブレーキ温度は501℃、VE50%",
                    LmuWindowsReadoutItemKey.TyreWear.Root to "タイヤ80%、VE50%",
                )
            cases.forEach { (key, text) ->
                clearMocks(ttsEngine, telemetryLogRepository)
                val event = LmuWindowsManualReadoutText(key, text)
                val resolved = event.withResolvedText(text)
                val json = slot<String>()
                every { ttsEngine.currentReadoutItemKey } returns null
                every { ttsEngine.speak(resolved, false, true) } just Runs
                coEvery {
                    telemetryLogRepository.saveTelemetryLog(
                        match {
                            it ==
                                NewTelemetryLog(
                                    123L,
                                    Simulator.LmuWindows,
                                    key,
                                    text,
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
                    123L,
                    logContext(),
                )
                val root = Json.parseToJsonElement(json.captured).jsonObject
                assertEquals(setOf("state", "settings", "observedAtMs"), root.keys, "text=$text")
                assertEquals("123", root["observedAtMs"]!!.jsonPrimitive.content, "text=$text")
                verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
                verify(exactly = 1) { ttsEngine.speak(resolved, false, true) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            123L,
                            Simulator.LmuWindows,
                            key,
                            text,
                            NarrationOutcome.SPOKEN,
                            NarrationSource.MANUAL,
                            json.captured,
                        ),
                    )
                }
                confirmVerified(ttsEngine, telemetryLogRepository)
            }
        }

    @Test
    fun `手動連結イベントは自動タイヤ摩耗警告の前回値を変更しない`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.TyreWear.Root
            val processor = createProcessor()
            processor.processTyreWear(tyreWear(frontLeft = 0.9), emptyList(), emptyList(), emptyMap(), 0L, logContext())
            val manual = LmuWindowsManualReadoutText(key, "データがありません")
            val warning = LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT)
            val logs = mutableListOf<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(manual.withResolvedText(manual.narratedText), false, true) } just Runs
            every { ttsEngine.speak(warning.withResolvedText(warning.narratedText), true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.LmuWindows,
                                key,
                                manual.narratedText,
                                NarrationOutcome.SPOKEN,
                                NarrationSource.MANUAL,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                logs.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                123L,
                                Simulator.LmuWindows,
                                key,
                                warning.narratedText,
                                NarrationOutcome.QUEUED,
                                NarrationSource.AUTO,
                                it.telemetryJson,
                            )
                    },
                )
            } answers {
                logs.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            processor.processManualReadout(listOf(manual), 123L, logContext())
            processor.processTyreWear(
                tyreWear(frontLeft = 0.4),
                listOf(warning),
                emptyList(),
                mapOf(key to true),
                123L,
                logContext(),
            )
            val root = Json.parseToJsonElement(logs.last()).jsonObject
            assertWheelValues(root["previousTyreWear"]!!.jsonObject["wheels"]!!.jsonObject, 0.9, 0.9, 0.9, 0.9)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(manual.withResolvedText(manual.narratedText), false, true) }
            verify(exactly = 1) { ttsEngine.speak(warning.withResolvedText(warning.narratedText), true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123L,
                        Simulator.LmuWindows,
                        key,
                        manual.narratedText,
                        NarrationOutcome.SPOKEN,
                        NarrationSource.MANUAL,
                        logs[0],
                    ),
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        123L,
                        Simulator.LmuWindows,
                        key,
                        warning.narratedText,
                        NarrationOutcome.QUEUED,
                        NarrationSource.AUTO,
                        logs[1],
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `読み上げたイベントを直前と現在の接近データとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsCarLeft(resolvedText = "カーレフト"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 4.0),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarLeft()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            assertContains(telemetryJson, """"previousVehicleApproach":{"sideBySideLeftVehicleIds":[1]""")
            assertContains(telemetryJson, """"lateralDistanceLeftMeters":4.0""")
            assertContains(telemetryJson, """"vehicleApproach":{"sideBySideLeftVehicleIds":[1]""")
            assertContains(telemetryJson, """"lateralDistanceLeftMeters":3.0""")
            assertContains(telemetryJson, """"observedAtMs":200""")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsCarLeft(resolvedText = "カーレフト"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "カーレフト",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `テレメトリログの保存に失敗しても例外を投げない`() =
        runTest {
            val observedAtMs = 0L
            val readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root
            val narratedText = "カーレフト"
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsCarLeft(resolvedText = "カーレフト"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = observedAtMs,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = readoutItemKey,
                                narratedText = narratedText,
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
                throw RuntimeException("db error")
            }

            createProcessor().processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarLeft()),
                autoReadoutOrder = listOf(readoutItemKey),
                queueEnabledStates = emptyMap(),
                observedAtMs = observedAtMs,
                logContext = logContext(),
            )

            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsCarLeft(resolvedText = "カーレフト"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = observedAtMs,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = readoutItemKey,
                        narratedText = narratedText,
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたタイヤ摩耗イベントを直前と現在のタイヤ摩耗データとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT, resolvedText = "閾値50%です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.TyreWear.Root,
                                narratedText = "閾値50%です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "閾値50%です" }

            processor.processTyreWear(
                tyreWear = tyreWear(frontLeft = 0.9),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processTyreWear(
                tyreWear = tyreWear(frontLeft = 0.4),
                events = listOf(LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.TyreWear.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertWheelValues(
                root["previousTyreWear"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 0.9,
                frontRight = 0.9,
                rearLeft = 0.9,
                rearRight = 0.9,
            )
            assertWheelValues(
                root["tyreWear"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 0.4,
                frontRight = 0.9,
                rearLeft = 0.9,
                rearRight = 0.9,
            )
            assertContains(telemetryJson, """"observedAtMs":200""")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT, resolvedText = "閾値50%です"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.TyreWear.Root,
                        narratedText = "閾値50%です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたブレーキ温度イベントを直前と現在のブレーキ温度データとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsBrakeOverheat(950, WheelIndex.FRONT_LEFT, resolvedText = "閾値700℃です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                                narratedText = "閾値700℃です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "閾値700℃です" }

            processor.processBrakeTemperature(
                brakeTemperature = brakeTemperature(frontLeft = 600.0),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processBrakeTemperature(
                brakeTemperature = brakeTemperature(frontLeft = 950.0),
                events = listOf(LmuWindowsBrakeOverheat(950, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.BrakeTemperature.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertWheelValues(
                root["previousBrakeTemperature"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 600.0,
                frontRight = 600.0,
                rearLeft = 600.0,
                rearRight = 600.0,
            )
            assertWheelValues(
                root["brakeTemperature"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 950.0,
                frontRight = 600.0,
                rearLeft = 600.0,
                rearRight = 600.0,
            )
            assertContains(telemetryJson, """"observedAtMs":200""")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsBrakeOverheat(950, WheelIndex.FRONT_LEFT, resolvedText = "閾値700℃です"),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.BrakeTemperature.Root,
                        narratedText = "閾値700℃です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたバーチャルエネルギー残量イベントを直前と現在の残量データとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsRemainingVirtualEnergyWarning(50, resolvedText = "閾値50%です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                                narratedText = "閾値50%です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "閾値50%です" }

            processor.processRemainingVirtualEnergy(
                remainingVirtualEnergy =
                    LmuWindowsVirtualEnergyData(
                        remainingRatio = LmuWindowsVirtualEnergyRatio(0.8),
                    ),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processRemainingVirtualEnergy(
                remainingVirtualEnergy =
                    LmuWindowsVirtualEnergyData(
                        remainingRatio = LmuWindowsVirtualEnergyRatio(0.3),
                    ),
                events = listOf(LmuWindowsRemainingVirtualEnergyWarning(50)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertEquals(
                0.8,
                root["previousRemainingVirtualEnergy"]!!.jsonObject["remainingRatio"]!!.jsonPrimitive.double,
            )
            assertEquals(0.3, root["remainingVirtualEnergy"]!!.jsonObject["remainingRatio"]!!.jsonPrimitive.double)
            assertEquals(200L, root["observedAtMs"]!!.jsonPrimitive.long)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsRemainingVirtualEnergyWarning(50, resolvedText = "閾値50%です"),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = "閾値50%です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `バーチャルエネルギー残量が無い周期のイベントは状態と設定と観測時刻だけをログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsRemainingVirtualEnergyWarning(50, resolvedText = "閾値50%です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                                narratedText = "閾値50%です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "閾値50%です" }

            processor.processRemainingVirtualEnergy(
                remainingVirtualEnergy = null,
                events = listOf(LmuWindowsRemainingVirtualEnergyWarning(50)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertEquals(setOf("state", "settings", "observedAtMs"), root.keys)
            assertEquals(200L, root["observedAtMs"]!!.jsonPrimitive.long)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsRemainingVirtualEnergyWarning(50, resolvedText = "閾値50%です"),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingVirtualEnergy.Root,
                        narratedText = "閾値50%です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたフラッグイベントを直前と現在のフラッグデータとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                narratedText = "ブルーフラッグ",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.GREEN),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.BLUE),
                events = listOf(LmuWindowsBlueFlag()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertEquals("GREEN", root["previousRaceFlags"]!!.jsonObject["playerFlag"]!!.jsonPrimitive.content)
            assertEquals("BLUE", root["raceFlags"]!!.jsonObject["playerFlag"]!!.jsonPrimitive.content)
            assertEquals(200L, root["observedAtMs"]!!.jsonPrimitive.long)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "ブルーフラッグ",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前のフラッグデータがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                narratedText = "ブルーフラッグ",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor().processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.BLUE),
                events = listOf(LmuWindowsBlueFlag()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertContains(telemetryJsonSlot.captured, "\"previousRaceFlags\":null")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "ブルーフラッグ"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "ブルーフラッグ",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前のテレメトリデータがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsMyBestLap(83_456L, "自己ベストラップ更新 1分23秒456"), queue = false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.MyBestLap.Root,
                                narratedText = "自己ベストラップ更新 1分23秒456",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor().processMyBestLap(
                telemetry = fakeTelemetryData(),
                events = listOf(LmuWindowsMyBestLap(83_456L)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.MyBestLap.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertContains(telemetryJsonSlot.captured, "\"previousTelemetry\":null")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsMyBestLap(83_456L, "自己ベストラップ更新 1分23秒456"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.MyBestLap.Root,
                        narratedText = "自己ベストラップ更新 1分23秒456",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `直前の車両ダメージデータがないイベントはnullとして保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsOverheating(resolvedText = "オーバーヒート"), queue = false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                                narratedText = "オーバーヒート",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor().processVehicleDamage(
                vehicleDamage = vehicleDamage(overheating = true),
                events = listOf(LmuWindowsOverheating()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleDamage.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            assertContains(telemetryJsonSlot.captured, "\"previousVehicleDamage\":null")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsOverheating(resolvedText = "オーバーヒート"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        narratedText = "オーバーヒート",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたイベントを直前と現在の車両ダメージデータとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsOverheating(resolvedText = "オーバーヒート"), queue = false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                                narratedText = "オーバーヒート",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processVehicleDamage(
                vehicleDamage = vehicleDamage(overheating = false),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processVehicleDamage(
                vehicleDamage = vehicleDamage(overheating = true),
                events = listOf(LmuWindowsOverheating()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleDamage.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertEquals(false, root["previousVehicleDamage"]!!.jsonObject["overheating"]!!.jsonPrimitive.boolean)
            assertEquals(true, root["vehicleDamage"]!!.jsonObject["overheating"]!!.jsonPrimitive.boolean)
            assertEquals(200L, root["observedAtMs"]!!.jsonPrimitive.long)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsOverheating(resolvedText = "オーバーヒート"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        narratedText = "オーバーヒート",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたタイヤ脱落イベントを直前と現在のデータとともに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsTyreDetached(resolvedText = "タイヤ脱落"), queue = false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                                narratedText = "タイヤ脱落",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processTyreDetached(
                tyreDetached = tyreDetached(),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processTyreDetached(
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                events = listOf(LmuWindowsTyreDetached()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleDamage.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertEquals(
                false,
                root["previousTyreDetached"]!!
                    .jsonObject["wheels"]!!
                    .jsonObject["FRONT_LEFT"]!!
                    .jsonPrimitive.boolean,
            )
            assertEquals(
                true,
                root["tyreDetached"]!!
                    .jsonObject["wheels"]!!
                    .jsonObject["FRONT_LEFT"]!!
                    .jsonPrimitive.boolean,
            )
            assertEquals(200L, root["observedAtMs"]!!.jsonPrimitive.long)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsTyreDetached(resolvedText = "タイヤ脱落"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleDamage.Root,
                        narratedText = "タイヤ脱落",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `読み上げたピットタイミングイベントにタイヤ摩耗データがシリアライズされて保存される`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換まであと2周",
                    ),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                                narratedText = "タイヤ交換まであと2周",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "タイヤ交換まであと2周" }

            processor.processPitTiming(
                snapshot = pitTimingSnapshot(tyreWear = tyreWear(frontLeft = 0.3)),
                events = listOf(LmuWindowsPitTimingWarning(laps = 2, source = PitTimingSource.TyreWear)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.PitTiming.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = pitTimingLogContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertWheelValues(
                root["tyreWear"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 0.3,
                frontRight = 0.9,
                rearLeft = 0.9,
                rearRight = 0.9,
            )
            assertEquals(0.5, root["virtualEnergy"]!!.jsonObject["remainingRatio"]!!.jsonPrimitive.double)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.TyreWear,
                        resolvedText = "タイヤ交換まであと2周",
                    ),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                        narratedText = "タイヤ交換まであと2周",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `VEの自由文言で読み上げて本文をログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "あと2周でピットへ",
                    ),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                                narratedText = "あと2周でピットへ",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "あと2周でピットへ" }

            processor.processPitTiming(
                snapshot = pitTimingSnapshot(tyreWear = tyreWear(frontLeft = 0.3)),
                events =
                    listOf(
                        LmuWindowsPitTimingWarning(laps = 2, source = PitTimingSource.VirtualEnergy),
                    ),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.PitTiming.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = pitTimingLogContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertWheelValues(
                root["tyreWear"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 0.3,
                frontRight = 0.9,
                rearLeft = 0.9,
                rearRight = 0.9,
            )
            assertEquals(0.5, root["virtualEnergy"]!!.jsonObject["remainingRatio"]!!.jsonPrimitive.double)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.VirtualEnergy,
                        resolvedText = "あと2周でピットへ",
                    ),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                        narratedText = "あと2周でピットへ",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `VE本文がnullなら開始音と本文を要求せずスキップを記録する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor { null }.processPitTiming(
                snapshot = pitTimingSnapshot(tyreWear = tyreWear(frontLeft = 0.3)),
                events = listOf(LmuWindowsPitTimingWarning(0, PitTimingSource.VirtualEnergy)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.PitTiming.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = pitTimingLogContext(),
            )

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `優先度の高い項目を再生中なら読み上げずSKIPPEDとして保存する`() =
        runTest {
            val json = slot<String>()
            val currentKey = LmuWindowsReadoutItemKey.Flag.Root
            val newEvent = LmuWindowsCarLeft()
            every { ttsEngine.currentReadoutItemKey } returns currentKey
            every { ttsEngine.currentIsManual } returns false
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor()

            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(),
                events = listOf(newEvent),
                autoReadoutOrder =
                    listOf(
                        currentKey,
                        newEvent.readoutItemKey,
                    ),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 0) { ttsEngine.stop() }
            verify(exactly = 0) { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), false) }
            verify(exactly = 0) { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), true) }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "カーレフト",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `優先度で本来無視される項目でもキュー設定が有効ならキュー再生する`() =
        runTest {
            val currentKey = LmuWindowsReadoutItemKey.Flag.Root
            val newEvent = LmuWindowsCarLeft()
            every { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), queue = true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } just Runs
            val processor = createProcessor()

            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(),
                events = listOf(newEvent),
                autoReadoutOrder = listOf(currentKey, newEvent.readoutItemKey),
                queueEnabledStates = mapOf(newEvent.readoutItemKey to true),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 0) { ttsEngine.stop() }
            verify(exactly = 1) { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), queue = true) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `優先度の低い項目を再生中なら停止して読み上げる`() =
        runTest {
            val currentKey = LmuWindowsReadoutItemKey.TyreWear.Root
            val newEvent = LmuWindowsCarLeft()
            every { ttsEngine.currentReadoutItemKey } returns currentKey
            every { ttsEngine.currentIsManual } returns false
            every { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.INTERRUPTED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } just Runs
            val processor = createProcessor()

            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(),
                events = listOf(newEvent),
                autoReadoutOrder = listOf(newEvent.readoutItemKey, currentKey),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )

            verify(exactly = 1) { ttsEngine.speak(newEvent.withResolvedText("カーレフト"), queue = false) }
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.currentIsManual }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.INTERRUPTED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `ログ保存に失敗しても次の読み上げは継続する`() =
        runTest {
            val spokenEvents = mutableListOf<SpeechEvent>()
            var saveCount = 0
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(capture(spokenEvents), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 100L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                saveCount += 1
                error("failed")
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers { saveCount += 1 }
            val processor = createProcessor()

            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 4.0),
                events = listOf(LmuWindowsCarLeft()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarLeft()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            assertEquals(
                listOf<SpeechEvent>(LmuWindowsCarLeft("カーレフト"), LmuWindowsCarLeft("カーレフト")),
                spokenEvents,
            )
            assertEquals(2, saveCount)
            verify(exactly = 2) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 2) { ttsEngine.speak(LmuWindowsCarLeft(resolvedText = "カーレフト"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 100L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "カーレフト",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `フラッグの自由文字列をログに保存する`() =
        runTest {
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "後続に譲ってください"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                narratedText = "後続に譲ってください",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { "後続に譲ってください" }.processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.BLUE),
                events = listOf(LmuWindowsBlueFlag()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsBlueFlag(resolvedText = "後続に譲ってください"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "後続に譲ってください",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `本文を読み上げられないフラッグはスキップとして記録する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { null }.processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.BLUE),
                events = listOf(LmuWindowsBlueFlag()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `車両接近開始時の自由文字列をログに保存する`() =
        runTest {
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsCarRight(resolvedText = "後続に譲ってください"), false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "後続に譲ってください",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { "後続に譲ってください" }.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarRight()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsCarRight(resolvedText = "後続に譲ってください"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "後続に譲ってください",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `本文を読み上げられない車両接近開始時はスキップとして記録する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { null }.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarRight()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `車両接近継続時Leftの自由文字列をログに保存する`() =
        runTest {
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsCarLeftSustained(resolvedText = "後続に譲ってください"), false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "後続に譲ってください",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { "後続に譲ってください" }.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarLeftSustained()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsCarLeftSustained(resolvedText = "後続に譲ってください"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "後続に譲ってください",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `車両接近継続時Rightの自由文字列をログに保存する`() =
        runTest {
            val json = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(LmuWindowsCarRightSustained(resolvedText = "後続に譲ってください"), false)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                                narratedText = "後続に譲ってください",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { "後続に譲ってください" }.processVehicleApproach(
                vehicleApproach = leftVehicleApproach(distance = 3.0),
                events = listOf(LmuWindowsCarRightSustained()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.VehicleApproach.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = logContext(),
            )
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsCarRightSustained(resolvedText = "後続に譲ってください"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.VehicleApproach.Root,
                        narratedText = "後続に譲ってください",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `燃料残量警告はRemainingFuel Rootの優先度と開始音で処理する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                ttsEngine.speak(LmuWindowsRemainingFuelWarning(20, resolvedText = "燃料20%"), queue = true)
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.RemainingFuel.Root,
                                narratedText = "燃料20%",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { "燃料20%" }.processRemainingFuel(
                fuel = LmuWindowsRemainingFuelData(remainingPercent = 10),
                events = listOf(LmuWindowsRemainingFuelWarning(20)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.RemainingFuel.Root),
                queueEnabledStates = mapOf(LmuWindowsReadoutItemKey.RemainingFuel.Root to true),
                observedAtMs = 200L,
                logContext = logContext(),
            )
            coVerify(exactly = 1) {
                ttsEngine.speak(LmuWindowsRemainingFuelWarning(20, resolvedText = "燃料20%"), queue = true)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.RemainingFuel.Root,
                        narratedText = "燃料20%",
                        narrationOutcome = NarrationOutcome.QUEUED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `過熱警告は自由文言を読み上げてログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT, "タイヤを冷やして"),
                    queue = false,
                )
            } just
                Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.TyreTemperature.Root,
                                narratedText = "タイヤを冷やして",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val context = logContext()
            createProcessor { "タイヤを冷やして" }.processTyreTemperature(
                input =
                    TyreTemperatureReadoutInput(
                        tyreCarcassTemperature =
                            LmuWindowsTyreCarcassTemperatureData(
                                wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(100f)),
                            ),
                        raceFlags = raceFlags(PrimaryFlag.GREEN),
                    ),
                events = listOf(LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.TyreTemperature.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext =
                    LmuWindowsTyreTemperatureLogContext(
                        context.state,
                        context.settings,
                        context.state,
                        context.finalState,
                    ),
            )
            assertContains(telemetryJsonSlot.captured, "\"observedAtMs\":200")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(
                exactly = 1,
            ) { ttsEngine.speak(LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT, "タイヤを冷やして"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.TyreTemperature.Root,
                        narratedText = "タイヤを冷やして",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `低温警告は自由文言を読み上げてログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT, "タイヤを温めて"), queue = false) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.TyreTemperature.Root,
                                narratedText = "タイヤを温めて",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val context = logContext()
            createProcessor { "タイヤを温めて" }.processTyreTemperature(
                input =
                    TyreTemperatureReadoutInput(
                        tyreCarcassTemperature =
                            LmuWindowsTyreCarcassTemperatureData(
                                wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(100f)),
                            ),
                        raceFlags = raceFlags(PrimaryFlag.GREEN),
                    ),
                events = listOf(LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.TyreTemperature.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext =
                    LmuWindowsTyreTemperatureLogContext(
                        context.state,
                        context.settings,
                        context.state,
                        context.finalState,
                    ),
            )
            assertContains(telemetryJsonSlot.captured, "\"observedAtMs\":200")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) { ttsEngine.speak(LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT, "タイヤを温めて"), false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.TyreTemperature.Root,
                        narratedText = "タイヤを温めて",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `タイヤ温度警告はキュー待機中に設定が変わっても判定時の本文を発話してログと一致する`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.TyreTemperature.Root
            val template = MutableStateFlow("警告{celsius}℃")
            val queuedEvents = mutableListOf<SpeechEvent>()
            val telemetryJsonSlot = slot<String>()
            val events =
                listOf(
                    LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT),
                    LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT),
                )
            val resolvedEvents =
                listOf(
                    LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT, "警告100℃"),
                    LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT, "警告60℃"),
                )
            every { observeTyreOverheatReadoutText() } returns template
            every { observeTyreLowReadoutText() } returns template
            coEvery { checkTextToSpeechAvailable() } returns true
            resolvedEvents.forEach { event ->
                every { ttsEngine.speak(event, queue = true) } answers { queuedEvents += event }
            }
            listOf("警告100℃", "警告60℃").forEach { text ->
                coEvery { speakText(text, volume = 40) } just Runs
                coEvery {
                    telemetryLogRepository.saveTelemetryLog(
                        match {
                            it ==
                                NewTelemetryLog(
                                    createdAt = 200L,
                                    simulator = Simulator.LmuWindows,
                                    readoutItemKey = key,
                                    narratedText = text,
                                    narrationOutcome = NarrationOutcome.QUEUED,
                                    narrationSource = NarrationSource.AUTO,
                                    telemetryJson = it.telemetryJson,
                                )
                        },
                    )
                } answers {
                    telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
                }
            }
            val context = logContext()
            createProcessor(speaker::readoutText).processTyreTemperature(
                input =
                    TyreTemperatureReadoutInput(
                        LmuWindowsTyreCarcassTemperatureData(
                            wheels = mapOf(WheelIndex.FRONT_LEFT to CelsiusReading(100f)),
                        ),
                        raceFlags(PrimaryFlag.GREEN),
                    ),
                events = events,
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root, key),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 200L,
                logContext =
                    LmuWindowsTyreTemperatureLogContext(
                        context.state,
                        context.settings,
                        context.state,
                        context.finalState,
                    ),
            )
            template.update { "変更後{celsius}℃" }
            assertEquals<List<SpeechEvent>>(resolvedEvents, queuedEvents)
            queuedEvents.forEach { speaker(it, 40) }
            verify(exactly = 1) { observeTyreOverheatReadoutText() }
            verify(exactly = 1) { observeTyreLowReadoutText() }
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            resolvedEvents.forEach { event ->
                verify(exactly = 1) { ttsEngine.speak(event, queue = true) }
            }
            listOf("警告100℃", "警告60℃").forEach { text ->
                coVerify(exactly = 1) { speakText(text, volume = 40) }
                coVerify(exactly = 1) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            createdAt = 200L,
                            simulator = Simulator.LmuWindows,
                            readoutItemKey = key,
                            narratedText = text,
                            narrationOutcome = NarrationOutcome.QUEUED,
                            narrationSource = NarrationSource.AUTO,
                            telemetryJson = telemetryJsonSlot.captured,
                        ),
                    )
                }
            }
            coVerify(exactly = 4) { checkTextToSpeechAvailable() }
            confirmVerified(
                ttsEngine,
                telemetryLogRepository,
                observeTyreOverheatReadoutText,
                observeTyreLowReadoutText,
                checkTextToSpeechAvailable,
                speakText,
            )
        }

    @Test
    fun `車両故障はキュー待機中の設定変更でも判定時の本文を発話してログと一致する`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.VehicleDamage.Root
            val template = MutableStateFlow("判定時の本文")
            val queuedEvents = mutableListOf<SpeechEvent>()
            val telemetryJsons = mutableListOf<String>()
            val events =
                listOf(
                    LmuWindowsOverheating(),
                    LmuWindowsPartDetached(),
                    LmuWindowsTyreDetached(),
                )
            val resolvedEvents =
                listOf(
                    LmuWindowsOverheating("判定時の本文"),
                    LmuWindowsPartDetached("判定時の本文"),
                    LmuWindowsTyreDetached("判定時の本文"),
                )
            every { observeOverheatReadoutText() } returns template
            every { observePartDetachedReadoutText() } returns template
            every { observeTyreDetachedReadoutText() } returns template
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText("判定時の本文", volume = 40) } just Runs
            resolvedEvents.forEach { event ->
                every { ttsEngine.speak(event, queue = true) } answers { queuedEvents += event }
            }
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = key,
                                narratedText = "判定時の本文",
                                narrationOutcome = NarrationOutcome.QUEUED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsons.add(firstArg<NewTelemetryLog>().telemetryJson)
            }
            val processor = createProcessor(speaker::readoutText)
            processor.processVehicleDamage(
                vehicleDamage = vehicleDamage(overheating = true),
                events = events.take(2),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 200L,
                logContext = logContext(),
            )
            processor.processTyreDetached(
                tyreDetached = tyreDetached(WheelIndex.FRONT_LEFT),
                events = events.takeLast(1),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = mapOf(key to true),
                observedAtMs = 200L,
                logContext = logContext(),
            )
            template.update { "変更後の本文" }
            assertEquals<List<SpeechEvent>>(resolvedEvents, queuedEvents)
            queuedEvents.forEach { speaker(it, 40) }
            verify(exactly = 1) { observeOverheatReadoutText() }
            verify(exactly = 1) { observePartDetachedReadoutText() }
            verify(exactly = 1) { observeTyreDetachedReadoutText() }
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            resolvedEvents.forEach { event ->
                verify(exactly = 1) { ttsEngine.speak(event, queue = true) }
            }
            coVerify(exactly = 6) { checkTextToSpeechAvailable() }
            coVerify(exactly = 3) { speakText("判定時の本文", volume = 40) }
            telemetryJsons.distinct().forEach { telemetryJson ->
                coVerify(exactly = telemetryJsons.count { it == telemetryJson }) {
                    telemetryLogRepository.saveTelemetryLog(
                        NewTelemetryLog(
                            createdAt = 200L,
                            simulator = Simulator.LmuWindows,
                            readoutItemKey = key,
                            narratedText = "判定時の本文",
                            narrationOutcome = NarrationOutcome.QUEUED,
                            narrationSource = NarrationSource.AUTO,
                            telemetryJson = telemetryJson,
                        ),
                    )
                }
            }
            confirmVerified(
                ttsEngine,
                telemetryLogRepository,
                observeOverheatReadoutText,
                observePartDetachedReadoutText,
                observeTyreDetachedReadoutText,
                observeMyBestLapReadoutText,
                observeFfbClippingReadoutText,
                checkTextToSpeechAvailable,
                speakText,
            )
        }

    @Test
    fun `空白本文は共通処理で読み上げず空文字とSKIPPEDを保存する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            createProcessor { " \t\n" }.processRaceFlags(
                raceFlags = raceFlags(playerFlag = PrimaryFlag.BLUE),
                events = listOf(LmuWindowsBlueFlag()),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.Flag.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )
            verify(exactly = 0) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 0) { ttsEngine.speak(LmuWindowsBlueFlag(" \t\n"), queue = false) }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.Flag.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `文言解決に失敗しても同じ入力の後続イベントと次回処理を継続する`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.Flag.Root
            val failedEvent = LmuWindowsBlueFlag()
            val nextEvent = LmuWindowsRedFlag()
            val resolvedEvent = LmuWindowsRedFlag("復旧")
            val skippedJson = slot<String>()
            val spokenJsons = mutableListOf<String>()
            val resolvedEvents = mutableListOf<SpeechEvent>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every { ttsEngine.speak(resolvedEvent, false) } just Runs
            val expectedLog =
                NewTelemetryLog(
                    createdAt = 100L,
                    simulator = Simulator.LmuWindows,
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

            processor.processRaceFlags(
                raceFlags = raceFlags(PrimaryFlag.BLUE),
                events = listOf(failedEvent, nextEvent),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processRaceFlags(
                raceFlags = raceFlags(PrimaryFlag.GREEN),
                events = listOf(nextEvent),
                autoReadoutOrder = listOf(key),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            assertEquals(listOf<SpeechEvent>(failedEvent, nextEvent, nextEvent), resolvedEvents)
            assertEquals(2, spokenJsons.size)
            assertEquals(
                Json.parseToJsonElement(skippedJson.captured).jsonObject["raceFlags"],
                Json.parseToJsonElement(spokenJsons.last()).jsonObject["previousRaceFlags"],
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
            val key = LmuWindowsReadoutItemKey.Flag.Root
            val event = LmuWindowsBlueFlag()
            val cancellation = CancellationException("cancelled")
            val resolvedEvents = mutableListOf<SpeechEvent>()
            val processor =
                createProcessor { input ->
                    resolvedEvents += input
                    throw cancellation
                }

            val thrown =
                assertFailsWith<CancellationException> {
                    processor.processRaceFlags(
                        raceFlags = raceFlags(PrimaryFlag.BLUE),
                        events = listOf(event, LmuWindowsRedFlag()),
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
                                Simulator.LmuWindows,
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
    fun `ブレーキ残量警告は直前と現在の残量とともにログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT, resolvedText = "残量20%です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.BrakeWear.Root,
                                narratedText = "残量20%です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "残量20%です" }

            processor.processBrakeWear(
                brakeWear = brakeWear(frontLeft = 50),
                events = emptyList(),
                autoReadoutOrder = emptyList(),
                queueEnabledStates = emptyMap(),
                observedAtMs = 100L,
                logContext = logContext(),
            )
            processor.processBrakeWear(
                brakeWear = brakeWear(frontLeft = 18),
                events = listOf(LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.BrakeWear.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val root = Json.parseToJsonElement(telemetryJsonSlot.captured).jsonObject
            assertEquals(
                50f,
                root["previousBrakeWear"]!!
                    .jsonObject["wheels"]!!
                    .jsonObject["FRONT_LEFT"]!!
                    .jsonObject["remainingPercent"]!!
                    .jsonPrimitive.float,
            )
            assertEquals(
                18f,
                root["brakeWear"]!!
                    .jsonObject["wheels"]!!
                    .jsonObject["FRONT_LEFT"]!!
                    .jsonObject["remainingPercent"]!!
                    .jsonPrimitive.float,
            )
            assertContains(telemetryJsonSlot.captured, """"observedAtMs":200""")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT, resolvedText = "残量20%です"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.BrakeWear.Root,
                        narratedText = "残量20%です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `初回のブレーキ残量警告は直前の残量をnullとしてログに保存する`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT, resolvedText = "残量20%です"),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 200L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.BrakeWear.Root,
                                narratedText = "残量20%です",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "残量20%です" }

            processor.processBrakeWear(
                brakeWear = brakeWear(frontLeft = 18),
                events = listOf(LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.BrakeWear.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 200L,
                logContext = logContext(),
            )

            val root = Json.parseToJsonElement(telemetryJsonSlot.captured).jsonObject
            assertEquals(Json.parseToJsonElement("null"), root["previousBrakeWear"])
            assertEquals(
                18f,
                root["brakeWear"]!!
                    .jsonObject["wheels"]!!
                    .jsonObject["FRONT_LEFT"]!!
                    .jsonObject["remainingPercent"]!!
                    .jsonPrimitive.float,
            )
            assertContains(telemetryJsonSlot.captured, """"observedAtMs":200""")
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(LmuWindowsBrakeWearLow(20, WheelIndex.FRONT_LEFT, resolvedText = "残量20%です"), false)
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 200L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.BrakeWear.Root,
                        narratedText = "残量20%です",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJsonSlot.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }

    @Test
    fun `自動再生中の手動読み上げは割り込み再生する`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            val event = LmuWindowsManualReadoutText(key, "手動")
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
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            val event = LmuWindowsManualReadoutText(key, "手動")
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
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, "自動")
            every { ttsEngine.currentReadoutItemKey } returns key
            every { ttsEngine.currentIsManual } returns true
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                0L,
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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
            val key = LmuWindowsReadoutItemKey.RemainingFuel.Root
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, "自動")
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
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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

    private fun createProcessor(readoutText: suspend (SpeechEvent) -> String? = { it.narratedText }) =
        LmuWindowsNarratorEventProcessor(
            ttsEngine = ttsEngine,
            saveTelemetryLog = SaveTelemetryLogUseCase(telemetryLogRepository),
            readoutText = readoutText,
        )

    @Test
    fun `デバッグ要求はキュー設定を使い入力本文と状態設定をログに保存する`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.MyBestLap.Root
            val request = DebugReadoutRequest(Simulator.LmuWindows, key, " 入力 {laps} ")
            val event = DebugReadoutText(key, request.text)
            val telemetryJson = slot<String>()
            every { ttsEngine.speak(event, true) } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                100L,
                                Simulator.LmuWindows,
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
                        Simulator.LmuWindows,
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

    @Test
    fun `読み上げたピットタイミングイベントに燃料データがシリアライズされて保存される`() =
        runTest {
            val telemetryJsonSlot = slot<String>()
            every { ttsEngine.currentReadoutItemKey } returns null
            every {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.Fuel,
                        resolvedText = "給油まであと2周",
                    ),
                    queue = false,
                )
            } just Runs
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                                narratedText = "給油まであと2周",
                                narrationOutcome = NarrationOutcome.SPOKEN,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                telemetryJsonSlot.captured = firstArg<NewTelemetryLog>().telemetryJson
            }
            val processor = createProcessor { "給油まであと2周" }

            processor.processPitTiming(
                snapshot =
                    pitTimingSnapshot(tyreWear = tyreWear(frontLeft = 0.3)).copy(
                        fuel = LmuWindowsRemainingFuelData(25),
                    ),
                events = listOf(LmuWindowsPitTimingWarning(laps = 2, source = PitTimingSource.Fuel)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.PitTiming.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = pitTimingLogContext(),
            )

            val telemetryJson = telemetryJsonSlot.captured
            val root = Json.parseToJsonElement(telemetryJson).jsonObject
            assertWheelValues(
                root["tyreWear"]!!.jsonObject["wheels"]!!.jsonObject,
                frontLeft = 0.3,
                frontRight = 0.9,
                rearLeft = 0.9,
                rearRight = 0.9,
            )
            assertEquals(0.5, root["virtualEnergy"]!!.jsonObject["remainingRatio"]!!.jsonPrimitive.double)
            assertEquals(25, root["fuel"]!!.jsonObject["remainingPercent"]!!.jsonPrimitive.int)
            verify(exactly = 1) { ttsEngine.currentReadoutItemKey }
            verify(exactly = 1) {
                ttsEngine.speak(
                    LmuWindowsPitTimingWarning(
                        laps = 2,
                        source = PitTimingSource.Fuel,
                        resolvedText = "給油まであと2周",
                    ),
                    false,
                )
            }
            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                        narratedText = "給油まであと2周",
                        narrationOutcome = NarrationOutcome.SPOKEN,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = telemetryJson,
                    ),
                )
            }
            confirmVerified(telemetryLogRepository, ttsEngine)
        }

    @Test
    fun `燃料の本文がnullなら開始音と本文を要求せずスキップを記録する`() =
        runTest {
            val json = slot<String>()
            coEvery {
                telemetryLogRepository.saveTelemetryLog(
                    match {
                        it ==
                            NewTelemetryLog(
                                createdAt = 0L,
                                simulator = Simulator.LmuWindows,
                                readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                                narratedText = "",
                                narrationOutcome = NarrationOutcome.SKIPPED,
                                narrationSource = NarrationSource.AUTO,
                                telemetryJson = it.telemetryJson,
                            )
                    },
                )
            } answers {
                json.captured = firstArg<NewTelemetryLog>().telemetryJson
            }

            createProcessor { null }.processPitTiming(
                snapshot = pitTimingSnapshot(tyreWear = tyreWear(frontLeft = 0.3)),
                events = listOf(LmuWindowsPitTimingWarning(0, PitTimingSource.Fuel)),
                autoReadoutOrder = listOf(LmuWindowsReadoutItemKey.PitTiming.Root),
                queueEnabledStates = emptyMap(),
                observedAtMs = 0L,
                logContext = pitTimingLogContext(),
            )

            coVerify(exactly = 1) {
                telemetryLogRepository.saveTelemetryLog(
                    NewTelemetryLog(
                        createdAt = 0L,
                        simulator = Simulator.LmuWindows,
                        readoutItemKey = LmuWindowsReadoutItemKey.PitTiming.Root,
                        narratedText = "",
                        narrationOutcome = NarrationOutcome.SKIPPED,
                        narrationSource = NarrationSource.AUTO,
                        telemetryJson = json.captured,
                    ),
                )
            }
            confirmVerified(ttsEngine, telemetryLogRepository)
        }
}

private fun logContext() =
    LmuWindowsTelemetryLogContext(
        state = LmuWindowsNarratorState(),
        settings =
            LmuWindowsNarratorReadoutSettings(
                enabledStates = mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Root to true),
                currentLap = 1,
                skipFirstLap = false,
                vehicleApproachSustainedApproachDurationSeconds = 7,
                tyreTemperatureHighThresholdCelsius = Celsius(95),
                tyreTemperatureLowWarningPhases = emptySet(),
                tyreWearThresholdPercent = 50,
                brakeTemperatureHighThresholdCelsius = Celsius(700),
                brakeWearLowThresholdPercent = 20,
                remainingVirtualEnergyThresholdPercent = 50,
                remainingFuelThresholdPercent = 20,
                energySource = LmuWindowsEnergySource.Fuel,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
            ),
        finalState = LmuWindowsNarratorState(),
    )

private fun leftVehicleApproach(distance: Double = 3.0) =
    LmuWindowsVehicleApproachData(
        sideBySideLeftVehicleIds = setOf(1),
        sideBySideRightVehicleIds = emptySet(),
        lateralDistanceLeftMeters = LateralDistanceMeters(distance),
        lateralDistanceRightMeters = LateralDistanceMeters(Double.MAX_VALUE),
    )

private fun vehicleDamage(overheating: Boolean) =
    LmuWindowsVehicleDamageData(
        overheating = overheating,
        partDetached = false,
        lastImpactMagnitude = 0.0,
    )

private fun tyreDetached(vararg detachedWheels: WheelIndex) =
    LmuWindowsTyreDetachedData(
        wheels = WheelIndex.entries.associateWith { it in detachedWheels },
    )

private fun raceFlags(playerFlag: PrimaryFlag) =
    LmuWindowsRaceFlagsData(
        gamePhase = SessionPhase.GREEN_FLAG,
        yellowFlagState = SessionYellowFlagState.NONE,
        sectorFlags = emptyList(),
        playerFlag = playerFlag,
        playerUnderYellow = false,
    )

private fun tyreWear(frontLeft: Double) =
    LmuWindowsTyreWearData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to LmuWindowsTyreWearRatio(frontLeft),
                WheelIndex.FRONT_RIGHT to LmuWindowsTyreWearRatio(0.9),
                WheelIndex.REAR_LEFT to LmuWindowsTyreWearRatio(0.9),
                WheelIndex.REAR_RIGHT to LmuWindowsTyreWearRatio(0.9),
            ),
    )

private fun assertWheelValues(
    wheels: JsonObject,
    frontLeft: Double,
    frontRight: Double,
    rearLeft: Double,
    rearRight: Double,
) {
    assertEquals(frontLeft, wheels["FRONT_LEFT"]!!.jsonPrimitive.double)
    assertEquals(frontRight, wheels["FRONT_RIGHT"]!!.jsonPrimitive.double)
    assertEquals(rearLeft, wheels["REAR_LEFT"]!!.jsonPrimitive.double)
    assertEquals(rearRight, wheels["REAR_RIGHT"]!!.jsonPrimitive.double)
}

private fun pitTimingLogContext() =
    LmuWindowsPitTimingLogContext(
        state = LmuWindowsNarratorState(),
        settings =
            LmuWindowsNarratorReadoutSettings(
                enabledStates = mapOf(LmuWindowsReadoutItemKey.PitTiming.Root to true),
                currentLap = 1,
                skipFirstLap = false,
                vehicleApproachSustainedApproachDurationSeconds = 7,
                tyreTemperatureHighThresholdCelsius = Celsius(95),
                tyreTemperatureLowWarningPhases = emptySet(),
                tyreWearThresholdPercent = 50,
                brakeTemperatureHighThresholdCelsius = Celsius(700),
                brakeWearLowThresholdPercent = 20,
                remainingVirtualEnergyThresholdPercent = 50,
                remainingFuelThresholdPercent = 20,
                energySource = LmuWindowsEnergySource.Fuel,
                pitTimingVirtualEnergyLapsThreshold = 3,
                pitTimingTyreWearLapsThreshold = 3,
            ),
        finalState = LmuWindowsNarratorState(),
    )

private fun pitTimingSnapshot(tyreWear: LmuWindowsTyreWearData) =
    LmuWindowsPitTimingSnapshot(
        telemetry = fakeTelemetryData(),
        virtualEnergy = LmuWindowsVirtualEnergyData(remainingRatio = LmuWindowsVirtualEnergyRatio(0.5)),
        tyreWear = tyreWear,
    )

private fun fakeTelemetryData(bestLapTimeMs: Long = 0L) =
    LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyMap()),
        fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 0L,
                lastLapTimeMs = 0L,
                bestLapTimeMs = bestLapTimeMs,
                sector1Ms = 0L,
                sector1And2Ms = 0L,
                currentLap = 0,
                maxLaps = 0,
            ),
        vehicle =
            LmuWindowsVehicleData(
                localVelocityX = 0.0,
                localVelocityY = 0.0,
                localVelocityZ = 0.0,
                positionX = 0.0,
                positionY = 0.0,
                positionZ = 0.0,
            ),
    )

private fun brakeWear(frontLeft: Int) =
    LmuWindowsBrakeWearRemainingData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to
                    LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), frontLeft.toFloat()),
                WheelIndex.FRONT_RIGHT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), 80f),
                WheelIndex.REAR_LEFT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), 80f),
                WheelIndex.REAR_RIGHT to LmuWindowsBrakeWearWheelRemaining(BrakeThicknessMeters(0.03f), 80f),
            ),
    )

private fun brakeTemperature(frontLeft: Double) =
    LmuWindowsBrakeTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(frontLeft.toFloat()),
                WheelIndex.FRONT_RIGHT to CelsiusReading(600f),
                WheelIndex.REAR_LEFT to CelsiusReading(600f),
                WheelIndex.REAR_RIGHT to CelsiusReading(600f),
            ),
    )
