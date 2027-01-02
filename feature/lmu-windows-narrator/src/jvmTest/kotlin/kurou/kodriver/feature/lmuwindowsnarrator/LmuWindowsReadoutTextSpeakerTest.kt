package kurou.kodriver.feature.lmuwindowsnarrator

import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.LmuWindowsBlueFlag
import kurou.kodriver.domain.engine.LmuWindowsBrakeOverheat
import kurou.kodriver.domain.engine.LmuWindowsBrakeWearLow
import kurou.kodriver.domain.engine.LmuWindowsCheckeredFlag
import kurou.kodriver.domain.engine.LmuWindowsFfbClipping
import kurou.kodriver.domain.engine.LmuWindowsFullCourseYellow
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
import kurou.kodriver.domain.engine.LmuWindowsYellowFlag
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.lmuwindows.model.PitTimingSource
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
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Suppress("TooManyFunctions")
class LmuWindowsReadoutTextSpeakerTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerLmuWindowsReadoutItemKeys()
    }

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
    fun `手動セットは連結本文を一回だけ読み上げる`() =
        runTest {
            val text = "VE50%、タイヤ80%"
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText(text, volume = VOLUME) } just Runs
            speaker(LmuWindowsManualReadoutText(LmuWindowsReadoutItemKey.TyreWear.Root, text), VOLUME)
            coVerify(exactly = 1) { checkTextToSpeechAvailable() }
            coVerify(exactly = 1) { speakText(text, volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `手動セットは解決済み本文を読み設定を取得しない`() =
        runTest {
            val event = LmuWindowsManualReadoutText(LmuWindowsReadoutItemKey.TyreWear.Root, "元の文", "解決済み")
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText("解決済み", volume = VOLUME) } just Runs
            assertEquals("解決済み", speaker.readoutText(event))
            speaker(event, VOLUME)
            verify(exactly = 0) { observeTyreWearText() }
            verify(exactly = 0) { observeRemainingText() }
            coVerify(exactly = 2) { checkTextToSpeechAvailable() }
            coVerify(exactly = 1) { speakText("解決済み", volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `手動セットは未解決と解決済みの空文字や空白を読み上げない`() =
        runTest {
            val key = LmuWindowsReadoutItemKey.TyreWear.Root
            listOf("", " ").forEach { text ->
                listOf(
                    LmuWindowsManualReadoutText(key, text),
                    LmuWindowsManualReadoutText(key, "元の文", text),
                ).forEach { event ->
                    assertNull(speaker.readoutText(event))
                    speaker(event, VOLUME)
                }
            }
            coVerify(exactly = 0) { checkTextToSpeechAvailable() }
            coVerify(exactly = 0) { speakText("", volume = VOLUME) }
            coVerify(exactly = 0) { speakText(" ", volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `自由文言対象はデバッグ要求とLMUイベントだけ`() {
        val key = ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows).first()
        assertTrue(isLmuWindowsCustomSpeakEvent(DebugReadoutText(key, "入力文言")))
        assertTrue(isLmuWindowsCustomSpeakEvent(LmuWindowsBlueFlag()))
        assertFalse(isLmuWindowsCustomSpeakEvent(ForeignReadoutTextEvent()))
    }

    @Test
    fun `他シミュレーターのイベントは解決済み本文があっても読み上げない`() =
        runTest {
            val text = "他シミュレーターの本文"
            val events =
                listOf(
                    ForeignReadoutTextEvent(),
                    ForeignReadoutTextEvent(resolvedText = text),
                )
            events.forEach { event ->
                assertNull(speaker.readoutText(event))
                speaker(event, VOLUME)
            }
            coVerify(exactly = 0) { checkTextToSpeechAvailable() }
            coVerify(exactly = 0) { speakText(text, volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `閾値付きの文言は警告値を置換して読み上げる`() =
        runTest {
            assertSpeaksEach(
                SpeakCase(
                    event = LmuWindowsRemainingVirtualEnergyWarning(50),
                    template = "閾値{percent}%、{percent}",
                    expected = "閾値50%、50",
                    stub = { every { observeRemainingText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeRemainingText() } },
                ),
                SpeakCase(
                    event = LmuWindowsRemainingFuelWarning(20),
                    template = "燃料{percent}%以下",
                    expected = "燃料20%以下",
                    stub = { every { observeRemainingFuelText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeRemainingFuelText() } },
                ),
                SpeakCase(
                    event = LmuWindowsBrakeOverheat(50, WheelIndex.FRONT_LEFT),
                    template = "閾値{celsius}℃、{celsius}、{wheel}、{unknown}",
                    expected = "閾値50℃、50、フロントレフト、{unknown}",
                    stub = { every { observeBrakeText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeBrakeText() } },
                ),
                SpeakCase(
                    event = LmuWindowsBrakeWearLow(50, WheelIndex.FRONT_LEFT),
                    template = "閾値{percent}%、{percent}、{wheel}、{unknown}",
                    expected = "閾値50%、50、フロントレフト、{unknown}",
                    stub = { every { observeBrakeWearText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeBrakeWearText() } },
                ),
                SpeakCase(
                    event = LmuWindowsTyreWearWarning(50, WheelIndex.FRONT_LEFT),
                    template = "閾値{percent}%、{percent}、{wheel}、{unknown}",
                    expected = "閾値50%、50、フロントレフト、{unknown}",
                    stub = { every { observeTyreWearText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeTyreWearText() } },
                ),
                SpeakCase(
                    event = LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT),
                    template = "{wheel}温度{celsius}℃、{unknown}",
                    expected = "フロントレフト温度100℃、{unknown}",
                    stub = { every { observeTyreOverheatReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeTyreOverheatReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsTyreLow(60, WheelIndex.FRONT_LEFT),
                    template = "{wheel}温度{celsius}℃、{unknown}",
                    expected = "フロントレフト温度60℃、{unknown}",
                    stub = { every { observeTyreLowReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeTyreLowReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsMyBestLap(lapTimeMs = 83_456L),
                    template = "更新{laptime}{literal}",
                    expected = "更新1分23秒456{literal}",
                    stub = { every { observeMyBestLapReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeMyBestLapReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsFfbClipping(),
                    template = "クリッピング{literal}",
                    expected = "クリッピング{literal}",
                    stub = { every { observeFfbClippingReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeFfbClippingReadoutText() } },
                ),
            )
        }

    @Test
    fun `残量警告の空白文言ではTTSを確認せず読み上げない`() =
        runTest {
            every { observeRemainingText() } returns flowOf(" ")
            assertNull(speaker.readoutText(LmuWindowsRemainingVirtualEnergyWarning(30)))
            speaker(LmuWindowsRemainingVirtualEnergyWarning(30), VOLUME)
            verify(exactly = 2) { observeRemainingText() }
            coVerify(exactly = 0) { checkTextToSpeechAvailable() }
            coVerify(exactly = 0) { speakText(" ", volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `残量警告のTTS利用不可では読み上げ文言を返さず読み上げない`() =
        runTest {
            every { observeRemainingText() } returns flowOf("残り{percent}%")
            coEvery { checkTextToSpeechAvailable() } returns false
            assertNull(speaker.readoutText(LmuWindowsRemainingVirtualEnergyWarning(70)))
            speaker(LmuWindowsRemainingVirtualEnergyWarning(70), VOLUME)
            verify(exactly = 2) { observeRemainingText() }
            coVerify(exactly = 2) { checkTextToSpeechAvailable() }
            coVerify(exactly = 0) { speakText("残り70%", volume = VOLUME) }
            confirmAllMocksVerified()
        }

    @Test
    fun `過熱警告の読み上げ文言は保存値を返す`() =
        runTest {
            every { observeTyreOverheatReadoutText() } returns flowOf("タイヤを冷やして")
            coEvery { checkTextToSpeechAvailable() } returns true
            assertEquals("タイヤを冷やして", speaker.readoutText(LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT)))
            verify(exactly = 1) { observeTyreOverheatReadoutText() }
            coVerify(exactly = 1) { checkTextToSpeechAvailable() }
            confirmAllMocksVerified()
        }

    private suspend fun assertSpeaksEach(vararg cases: SpeakCase) {
        coEvery { checkTextToSpeechAvailable() } returns true
        cases.forEach { case ->
            case.stub(case.template)
            coEvery { speakText(case.expected, volume = VOLUME) } just Runs

            assertEquals(case.expected, speaker.readoutText(case.event), "event=${case.event}")
            speaker(case.event, VOLUME)

            case.verifyObserved()
        }
        coVerify(exactly = cases.size * 2) { checkTextToSpeechAvailable() }
        cases.groupingBy { it.expected }.eachCount().forEach { (text, count) ->
            coVerify(exactly = count) { speakText(text, volume = VOLUME) }
        }
        confirmAllMocksVerified()
    }

    private fun confirmAllMocksVerified() {
        confirmVerified(
            observeSectorYellow,
            observeBlue,
            observeFullCourseYellow,
            observeRed,
            observeCheckered,
            observeLeft,
            observeRight,
            observeSustainedLeft,
            observeSustainedRight,
            observeThreeWide,
            observePitTimingVirtualEnergyReadoutText,
            observePitTimingVirtualEnergyImminentReadoutText,
            observePitTimingTyreWearReadoutText,
            observePitTimingFuelReadoutText,
            observePitTimingTyreWearImminentReadoutText,
            observePitTimingFuelImminentReadoutText,
            observeRemainingText,
            observeRemainingFuelText,
            observeBrakeText,
            observeBrakeWearText,
            observeTyreWearText,
            observeTyreOverheatReadoutText,
            observeTyreLowReadoutText,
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
    fun `保存した自由文言をそのまま読み上げる`() =
        runTest {
            assertSpeaksEach(
                SpeakCase(
                    event = LmuWindowsYellowFlag(),
                    template = "イエロー、前方注意",
                    expected = "イエロー、前方注意",
                    stub = { every { observeSectorYellow() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeSectorYellow() } },
                ),
                SpeakCase(
                    event = LmuWindowsBlueFlag(),
                    template = "ブルー、譲って",
                    expected = "ブルー、譲って",
                    stub = { every { observeBlue() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeBlue() } },
                ),
                SpeakCase(
                    event = LmuWindowsFullCourseYellow(),
                    template = "フルコースイエロー、減速",
                    expected = "フルコースイエロー、減速",
                    stub = { every { observeFullCourseYellow() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeFullCourseYellow() } },
                ),
                SpeakCase(
                    event = LmuWindowsRedFlag(),
                    template = "赤旗、停止",
                    expected = "赤旗、停止",
                    stub = { every { observeRed() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeRed() } },
                ),
                SpeakCase(
                    event = LmuWindowsCheckeredFlag(),
                    template = "チェッカー、完走",
                    expected = "チェッカー、完走",
                    stub = { every { observeCheckered() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeCheckered() } },
                ),
                SpeakCase(
                    event = LmuWindowsOverheating(),
                    template = "自由文言{literal}",
                    expected = "自由文言{literal}",
                    stub = { every { observeOverheatReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeOverheatReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPartDetached(),
                    template = "自由文言{literal}",
                    expected = "自由文言{literal}",
                    stub = { every { observePartDetachedReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePartDetachedReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsTyreDetached(),
                    template = "自由文言{literal}",
                    expected = "自由文言{literal}",
                    stub = { every { observeTyreDetachedReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeTyreDetachedReadoutText() } },
                ),
            )
        }

    @Test
    fun `ピット周回の文言は残り周回数に対応して読み上げる`() =
        runTest {
            assertSpeaksEach(
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(1, PitTimingSource.VirtualEnergy),
                    template = "残り{laps}周",
                    expected = "残り1周",
                    stub = { every { observePitTimingVirtualEnergyReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingVirtualEnergyReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(0, PitTimingSource.VirtualEnergy),
                    template = "必ず{laps}ピットイン",
                    expected = "必ず{laps}ピットイン",
                    stub = { every { observePitTimingVirtualEnergyImminentReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingVirtualEnergyImminentReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(1, PitTimingSource.TyreWear),
                    template = "残り{laps}周",
                    expected = "残り1周",
                    stub = { every { observePitTimingTyreWearReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingTyreWearReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(0, PitTimingSource.TyreWear),
                    template = "必ず{laps}ピットイン",
                    expected = "必ず{laps}ピットイン",
                    stub = { every { observePitTimingTyreWearImminentReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingTyreWearImminentReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(1, PitTimingSource.Fuel),
                    template = "残り{laps}周",
                    expected = "残り1周",
                    stub = { every { observePitTimingFuelReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingFuelReadoutText() } },
                ),
                SpeakCase(
                    event = LmuWindowsPitTimingWarning(0, PitTimingSource.Fuel),
                    template = "必ず{laps}ピットイン",
                    expected = "必ず{laps}ピットイン",
                    stub = { every { observePitTimingFuelImminentReadoutText() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observePitTimingFuelImminentReadoutText() } },
                ),
            )
        }

    @Test
    fun `対象外イベントの文言はnullで読み上げない`() =
        runTest {
            val events = listOf(ForeignReadoutTextEvent())
            events.forEach { event ->
                assertNull(speaker.readoutText(event))
                speaker(event, VOLUME)
            }
            confirmAllMocksVerified()
        }

    @Test
    fun `過熱警告は解決済み文言を保存値より優先する`() =
        runTest {
            val event = LmuWindowsTyreOverheat(100, WheelIndex.FRONT_LEFT, resolvedText = "判定時{celsius}")
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText("判定時{celsius}", volume = VOLUME) } just Runs
            assertEquals("判定時{celsius}", speaker.readoutText(event))
            speaker(event, VOLUME)
            verify(exactly = 0) { observeTyreOverheatReadoutText() }
            coVerify(exactly = 2) { checkTextToSpeechAvailable() }
            coVerify(exactly = 1) { speakText("判定時{celsius}", volume = VOLUME) }
            confirmAllMocksVerified()
        }

    private companion object {
        const val VOLUME = 40
    }

    @Test
    fun `デバッグ要求の本文はテンプレート置換せずTTSで再生する`() =
        runTest {
            val key = ReadoutItemKey.topLevelEntriesOf(Simulator.LmuWindows).first()
            val event = DebugReadoutText(key, "入力 {laps}")
            coEvery { checkTextToSpeechAvailable() } returns true
            coEvery { speakText(event.resolvedText, volume = 42) } just Runs

            assertEquals(event.resolvedText, speaker.readoutText(event))
            speaker(event, 42)
            assertNull(speaker.readoutText(event.copy(resolvedText = " ")))
            speaker(event.copy(resolvedText = " "), 42)
            coVerify(exactly = 2) { checkTextToSpeechAvailable() }
            coVerify(exactly = 1) { speakText(event.resolvedText, volume = 42) }
            confirmVerified(checkTextToSpeechAvailable, speakText)
        }
}

/** 他シミュレーターのイベントを表すテスト用ダブル。他モジュールのイベント型には依存できないため、共通の [ReadoutTextEvent] で代用する。 */
private data class ForeignReadoutTextEvent(
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val readoutItemKey: ReadoutItemKey = ReadoutItemKey.entries.first()
    override val narratedText: String = "他シミュレーターのイベント"

    override fun withResolvedText(text: String): ForeignReadoutTextEvent = copy(resolvedText = text)
}

private data class SpeakCase(
    val event: ReadoutTextEvent,
    val template: String,
    val expected: String,
    val stub: (String) -> Unit,
    val verifyObserved: () -> Unit,
)
