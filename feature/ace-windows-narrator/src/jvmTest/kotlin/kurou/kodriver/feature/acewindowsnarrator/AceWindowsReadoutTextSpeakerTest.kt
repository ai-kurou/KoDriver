@file:Suppress("TooManyFunctions")

package kurou.kodriver.feature.acewindowsnarrator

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
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagReadoutTextKey
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.engine.AceWindowsBlackFlag
import kurou.kodriver.domain.engine.AceWindowsBlackWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsBlueFlag
import kurou.kodriver.domain.engine.AceWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AceWindowsBrakeTemperatureCurrentValue
import kurou.kodriver.domain.engine.AceWindowsCarGapCurrentValue
import kurou.kodriver.domain.engine.AceWindowsCheckeredFlag
import kurou.kodriver.domain.engine.AceWindowsFfbClipping
import kurou.kodriver.domain.engine.AceWindowsGreenFlag
import kurou.kodriver.domain.engine.AceWindowsManualReadoutText
import kurou.kodriver.domain.engine.AceWindowsMyBestLap
import kurou.kodriver.domain.engine.AceWindowsMyBestLapCurrentValue
import kurou.kodriver.domain.engine.AceWindowsOrangeCircleFlag
import kurou.kodriver.domain.engine.AceWindowsRedFlag
import kurou.kodriver.domain.engine.AceWindowsRedYellowStripesFlag
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelCurrentValue
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsCurrentValue
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelLapsWarning
import kurou.kodriver.domain.engine.AceWindowsRemainingFuelWarning
import kurou.kodriver.domain.engine.AceWindowsTyreOverheat
import kurou.kodriver.domain.engine.AceWindowsTyreTemperatureCurrentValue
import kurou.kodriver.domain.engine.AceWindowsVehicleApproach
import kurou.kodriver.domain.engine.AceWindowsWhiteFlag
import kurou.kodriver.domain.engine.AceWindowsYellowFlag
import kurou.kodriver.domain.engine.DebugReadoutText
import kurou.kodriver.domain.engine.ReadoutTextEvent
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AceWindowsReadoutTextSpeakerTest {
    @BeforeTest
    fun `ReadoutItemKeyを登録する`() {
        registerAceWindowsReadoutItemKeys()
    }

    private val observeFlagText: ObserveAceWindowsFlagReadoutTextUseCase = mockk()
    private val observeBrakeOverheat: ObserveAceWindowsBrakeTemperatureOverheatReadoutTextUseCase = mockk()
    private val observeFfbClipping: ObserveAceWindowsFfbClippingReadoutTextUseCase = mockk()
    private val observeTyreOverheat: ObserveAceWindowsTyreTemperatureOverheatReadoutTextUseCase = mockk()
    private val observeVehicleApproach: ObserveAceWindowsVehicleApproachReadoutTextUseCase = mockk()
    private val observeRemainingFuel: ObserveAceWindowsRemainingFuelReadoutTextUseCase = mockk()
    private val observeRemainingFuelLaps: ObserveAceWindowsRemainingFuelLapsReadoutTextUseCase = mockk()
    private val observeEmptyFuelLaps: ObserveAceWindowsRemainingFuelLapsEmptyReadoutTextUseCase = mockk()
    private val observeMyBestLap: ObserveAceWindowsMyBestLapReadoutTextUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val speaker =
        AceWindowsReadoutTextSpeaker(
            readoutTexts =
                AceWindowsReadoutTextUseCases(
                    flag = observeFlagText,
                    remainingFuel =
                        AceWindowsRemainingFuelReadoutTextUseCases(
                            fuel = observeRemainingFuel,
                            fuelLaps = observeRemainingFuelLaps,
                            fuelLapsEmpty = observeEmptyFuelLaps,
                        ),
                    vehicleApproach = observeVehicleApproach,
                    tyreOverheat = observeTyreOverheat,
                    myBestLap = observeMyBestLap,
                    brakeOverheat = observeBrakeOverheat,
                    ffbClipping = observeFfbClipping,
                ),
            checkTextToSpeechAvailable = checkAvailable,
            speakText = speakText,
        )

    @Test
    fun `手動燃料周回数の本文と解決済み文言を再生する`() =
        runTest {
            val event = AceWindowsRemainingFuelLapsCurrentValue(5)
            coEvery { checkAvailable() } returns true
            coEvery { speakText(event.narratedText, volume = 80) } just Runs
            coEvery { speakText("解決済み", volume = 80) } just Runs

            assertEquals(event.narratedText, speaker.readoutText(event))
            speaker(event, 80)
            val resolved = event.withResolvedText("解決済み")
            assertEquals("解決済み", speaker.readoutText(resolved))
            speaker(resolved, 80)
            assertNull(speaker.readoutText(event.withResolvedText(" ")))
            speaker(event.withResolvedText(" "), 80)

            coVerify(exactly = 3) { checkAvailable() }
            coVerify(exactly = 1) { speakText(event.narratedText, volume = 80) }
            coVerify(exactly = 1) { speakText("解決済み", volume = 80) }
            confirmVerified(checkAvailable, speakText)
        }

    @Test
    fun `手動イベントの本文を再生する`() =
        runTest {
            listOf(
                AceWindowsTyreTemperatureCurrentValue(90, WheelIndex.FRONT_LEFT),
                AceWindowsBrakeTemperatureCurrentValue(500, WheelIndex.FRONT_LEFT),
                AceWindowsCarGapCurrentValue(AceWindowsCarGapData(1.5f, 2.3f)),
                AceWindowsMyBestLapCurrentValue(83_456),
                AceWindowsRemainingFuelCurrentValue(42),
            ).forEach { event ->
                coEvery { checkAvailable() } returns true
                coEvery { speakText(event.narratedText, volume = 80) } just Runs

                assertEquals(event.narratedText, speaker.readoutText(event))
                speaker(event, 80)

                coVerify(exactly = 1) { speakText(event.narratedText, volume = 80) }
            }
            coVerify(exactly = 10) { checkAvailable() }
            confirmVerified(checkAvailable, speakText)
        }

    @Test
    fun `手動イベントの本文と解決済み文言を再生する`() =
        runTest {
            val event = AceWindowsManualReadoutText(AceWindowsReadoutItemKey.RemainingFuel.Root, "読み上げる項目がありません")
            coEvery { checkAvailable() } returns true
            coEvery { speakText(event.text, volume = 80) } just Runs
            coEvery { speakText("解決済み", volume = 80) } just Runs

            assertEquals(event.text, speaker.readoutText(event))
            speaker(event, 80)
            val resolved = event.withResolvedText("解決済み")
            assertEquals("解決済み", speaker.readoutText(resolved))
            speaker(resolved, 80)
            assertNull(speaker.readoutText(event.withResolvedText(" ")))
            speaker(event.withResolvedText(" "), 80)

            coVerify(exactly = 3) { checkAvailable() }
            coVerify(exactly = 1) { speakText(event.text, volume = 80) }
            coVerify(exactly = 1) { speakText("解決済み", volume = 80) }
            confirmVerified(checkAvailable, speakText)
        }

    @Test
    fun `各フラッグは保存文言をそのまま指定音量で読み上げる`() =
        runTest {
            coEvery { checkAvailable() } returns true
            coEvery { speakText("チェッカー、完走", volume = 42) } just Runs
            listOf(
                AceWindowsFlagReadoutTextKey.CHECKERED to AceWindowsCheckeredFlag(),
                AceWindowsFlagReadoutTextKey.WHITE to AceWindowsWhiteFlag(),
                AceWindowsFlagReadoutTextKey.GREEN to AceWindowsGreenFlag(),
                AceWindowsFlagReadoutTextKey.RED to AceWindowsRedFlag(),
                AceWindowsFlagReadoutTextKey.BLUE to AceWindowsBlueFlag(),
                AceWindowsFlagReadoutTextKey.YELLOW to AceWindowsYellowFlag(),
                AceWindowsFlagReadoutTextKey.BLACK to AceWindowsBlackFlag(),
                AceWindowsFlagReadoutTextKey.BLACK_WHITE to AceWindowsBlackWhiteFlag(),
                AceWindowsFlagReadoutTextKey.ORANGE_CIRCLE to AceWindowsOrangeCircleFlag(),
                AceWindowsFlagReadoutTextKey.RED_YELLOW_STRIPES to AceWindowsRedYellowStripesFlag(),
            ).forEach { (key, event) ->
                every { observeFlagText(key) } returns flowOf("チェッカー、完走")

                assertEquals("チェッカー、完走", speaker.readoutText(event))
                speaker(event, 42)

                verify(exactly = 2) { observeFlagText(key) }
            }
            coVerify(exactly = 20) { checkAvailable() }
            coVerify(exactly = 10) { speakText("チェッカー、完走", volume = 42) }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `空文字と空白では利用可否を確認せず読み上げない`() =
        runTest {
            listOf("", " \t\n ").forEach { text ->
                every { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) } returns flowOf(text)
                assertNull(speaker.readoutText(AceWindowsCheckeredFlag()))
                speaker(AceWindowsCheckeredFlag(), 100)
                coVerify(exactly = 0) { speakText(text, volume = 100) }
            }
            verify(exactly = 4) { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) }
            coVerify(exactly = 0) { checkAvailable() }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `TTS利用不可なら読み上げない`() =
        runTest {
            every { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) } returns flowOf("完走")
            coEvery { checkAvailable() } returns false
            assertNull(speaker.readoutText(AceWindowsCheckeredFlag()))
            speaker(AceWindowsCheckeredFlag(), 100)
            verify(exactly = 2) { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) }
            coVerify(exactly = 2) { checkAvailable() }
            coVerify(exactly = 0) { speakText("完走", volume = 100) }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `対象外イベントは設定を参照しない`() =
        runTest {
            val event = ForeignReadoutTextEvent()
            assertFalse(isAceWindowsCustomSpeakEvent(event))
            assertNull(speaker.readoutText(event))
            speaker(event, 100)
            verify(exactly = 0) { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) }
            coVerify(exactly = 0) { checkAvailable() }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `他シミュレーターの解決済み本文も読み上げない`() =
        runTest {
            val text = "他シミュレーターの本文"
            val event = ForeignReadoutTextEvent(resolvedText = text)
            assertFalse(isAceWindowsCustomSpeakEvent(event))
            assertNull(speaker.readoutText(event))
            speaker(event, 42)
            verify(exactly = 0) { observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED) }
            coVerify(exactly = 0) { checkAvailable() }
            coVerify(exactly = 0) { speakText(text, volume = 42) }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `全ACEイベントは自由文言対象になる`() {
        listOf(
            AceWindowsRemainingFuelLapsWarning(3),
            AceWindowsRemainingFuelLapsCurrentValue(3),
            AceWindowsRemainingFuelWarning(20),
            AceWindowsWhiteFlag(),
            AceWindowsGreenFlag(),
            AceWindowsRedFlag(),
            AceWindowsBlueFlag(),
            AceWindowsYellowFlag(),
            AceWindowsBlackFlag(),
            AceWindowsBlackWhiteFlag(),
            AceWindowsCheckeredFlag(),
            AceWindowsOrangeCircleFlag(),
            AceWindowsRedYellowStripesFlag(),
            AceWindowsTyreOverheat(110, WheelIndex.FRONT_LEFT),
            AceWindowsVehicleApproach(),
            AceWindowsMyBestLap(83_456),
        ).forEach { assertTrue(isAceWindowsCustomSpeakEvent(it)) }
    }

    @Test
    fun `車両接近は保存文言をそのまま指定音量で読み上げる`() =
        runTest {
            every { observeVehicleApproach() } returns flowOf("周囲に注意")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("周囲に注意", volume = 42) } just Runs

            assertEquals("周囲に注意", speaker.readoutText(AceWindowsVehicleApproach()))
            speaker(AceWindowsVehicleApproach(), 42)

            verify(exactly = 2) { observeVehicleApproach() }
            coVerify(exactly = 2) { checkAvailable() }
            coVerify(exactly = 1) { speakText("周囲に注意", volume = 42) }
            confirmVerified(observeVehicleApproach, checkAvailable, speakText)
        }

    @Test
    fun `FFBクリッピングは保存文言を読み上げ空白なら読み上げない`() =
        runTest {
            every { observeFfbClipping() } returnsMany listOf(flowOf("ステアリング限界"), flowOf("ステアリング限界"), flowOf(" "))
            coEvery { checkAvailable() } returns true
            coEvery { speakText("ステアリング限界", volume = 42) } just Runs

            assertEquals("ステアリング限界", speaker.readoutText(AceWindowsFfbClipping()))
            speaker(AceWindowsFfbClipping(), 42)
            assertNull(speaker.readoutText(AceWindowsFfbClipping()))

            verify(exactly = 3) { observeFfbClipping() }
            coVerify(exactly = 2) { checkAvailable() }
            coVerify(exactly = 1) { speakText("ステアリング限界", volume = 42) }
            confirmVerified(observeFfbClipping, checkAvailable, speakText)
        }

    @Test
    fun `過熱・燃料・自己ベストは保存文言の値を整形して読み上げる`() =
        runTest {
            coEvery { checkAvailable() } returns true
            listOf(
                FormatCase(
                    event = AceWindowsTyreOverheat(111, WheelIndex.FRONT_LEFT),
                    template = "過熱 {wheel} {celsius}度、{celsius}",
                    expected = "過熱 フロントレフト 111度、111",
                    stub = { every { observeTyreOverheat() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeTyreOverheat() } },
                ),
                FormatCase(
                    event = AceWindowsBrakeOverheat(850, WheelIndex.REAR_RIGHT),
                    template = "過熱 {wheel} {celsius}度、{celsius}",
                    expected = "過熱 リアライト 850度、850",
                    stub = { every { observeBrakeOverheat() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeBrakeOverheat() } },
                ),
                FormatCase(
                    event = AceWindowsRemainingFuelWarning(20),
                    template = "残り{percent}%、{percent}",
                    expected = "残り20%、20",
                    stub = { every { observeRemainingFuel() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeRemainingFuel() } },
                ),
                FormatCase(
                    event = AceWindowsRemainingFuelLapsWarning(20),
                    template = "残り{laps}周、{laps}",
                    expected = "残り20周、20",
                    stub = { every { observeRemainingFuelLaps() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeRemainingFuelLaps() } },
                ),
                FormatCase(
                    event = AceWindowsMyBestLap(83_456),
                    template = "更新 {laptime}、{laptime}",
                    expected = "更新 1分23秒456、1分23秒456",
                    stub = { every { observeMyBestLap() } returns flowOf(it) },
                    verifyObserved = { verify(exactly = 2) { observeMyBestLap() } },
                ),
            ).forEach { case ->
                case.stub(case.template)
                coEvery { speakText(case.expected, volume = 42) } just Runs

                assertEquals(case.expected, speaker.readoutText(case.event))
                speaker(case.event, 42)

                assertTrue(isAceWindowsCustomSpeakEvent(case.event))
                case.verifyObserved()
                coVerify(exactly = 1) { speakText(case.expected, volume = 42) }
            }
            coVerify(exactly = 10) { checkAvailable() }
            confirmVerified(
                observeTyreOverheat,
                observeBrakeOverheat,
                observeRemainingFuel,
                observeRemainingFuelLaps,
                observeMyBestLap,
                checkAvailable,
                speakText,
            )
        }

    @Test
    fun `過熱の解決済み本文は観測文言より優先し発話時にTTS利用可否を再確認しない`() =
        runTest {
            coEvery { speakText("判定時の本文", volume = 42) } just Runs
            listOf(
                AceWindowsTyreOverheat(111, WheelIndex.FRONT_LEFT, "判定時の本文"),
                AceWindowsBrakeOverheat(850, WheelIndex.FRONT_LEFT, "判定時の本文"),
            ).forEach { event ->
                coEvery { checkAvailable() } returns true
                assertEquals("判定時の本文", speaker.readoutText(event))
                coEvery { checkAvailable() } returns false
                speaker(event, 42)
            }
            verify(exactly = 0) {
                observeTyreOverheat()
                observeBrakeOverheat()
            }
            coVerify(exactly = 2) { checkAvailable() }
            coVerify(exactly = 2) { speakText("判定時の本文", volume = 42) }
            confirmVerified(observeTyreOverheat, observeBrakeOverheat, checkAvailable, speakText)
        }

    @Test
    fun `0周以下は燃料なし用文言をそのまま読み上げる`() =
        runTest {
            every { observeEmptyFuelLaps() } returns flowOf("燃料なし {laps}")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("燃料なし {laps}", volume = 42) } just Runs
            listOf(0, -1).forEach { laps ->
                val event = AceWindowsRemainingFuelLapsWarning(laps)
                assertEquals("燃料なし {laps}", speaker.readoutText(event))
                speaker(event, 42)
            }
            verify(exactly = 4) { observeEmptyFuelLaps() }
            verify(exactly = 0) { observeRemainingFuelLaps() }
            coVerify(exactly = 4) { checkAvailable() }
            coVerify(exactly = 2) { speakText("燃料なし {laps}", volume = 42) }
            confirmVerified(observeEmptyFuelLaps, observeRemainingFuelLaps, checkAvailable, speakText)
        }

    @Test
    fun `解決済みフラッグと車両接近は保存文言とTTS可否を再取得せず読み上げる`() =
        runTest {
            val events =
                listOf(
                    AceWindowsCheckeredFlag("判定時の本文"),
                    AceWindowsWhiteFlag("判定時の本文"),
                    AceWindowsGreenFlag("判定時の本文"),
                    AceWindowsRedFlag("判定時の本文"),
                    AceWindowsBlueFlag("判定時の本文"),
                    AceWindowsYellowFlag("判定時の本文"),
                    AceWindowsBlackFlag("判定時の本文"),
                    AceWindowsBlackWhiteFlag("判定時の本文"),
                    AceWindowsOrangeCircleFlag("判定時の本文"),
                    AceWindowsRedYellowStripesFlag("判定時の本文"),
                    AceWindowsVehicleApproach("判定時の本文"),
                )
            coEvery { speakText("判定時の本文", volume = 42) } just Runs

            coEvery { checkAvailable() } returns true
            events.forEach { event ->
                assertEquals("判定時の本文", speaker.readoutText(event))
            }
            coEvery { checkAvailable() } returns false
            events.forEach { event -> speaker(event, 42) }

            coVerify(exactly = 11) { speakText("判定時の本文", volume = 42) }
            coVerify(exactly = 11) { checkAvailable() }
            verify(exactly = 0) {
                observeFlagText(AceWindowsFlagReadoutTextKey.CHECKERED)
                observeFlagText(AceWindowsFlagReadoutTextKey.WHITE)
                observeFlagText(AceWindowsFlagReadoutTextKey.GREEN)
                observeFlagText(AceWindowsFlagReadoutTextKey.RED)
                observeFlagText(AceWindowsFlagReadoutTextKey.BLUE)
                observeFlagText(AceWindowsFlagReadoutTextKey.YELLOW)
                observeFlagText(AceWindowsFlagReadoutTextKey.BLACK)
                observeFlagText(AceWindowsFlagReadoutTextKey.BLACK_WHITE)
                observeFlagText(AceWindowsFlagReadoutTextKey.ORANGE_CIRCLE)
                observeFlagText(AceWindowsFlagReadoutTextKey.RED_YELLOW_STRIPES)
                observeVehicleApproach()
            }
            confirmVerified(
                speakText,
                checkAvailable,
                observeFlagText,
                observeVehicleApproach,
            )
        }

    @Test
    fun `デバッグ要求の本文はテンプレート置換せずTTSで再生する`() =
        runTest {
            val key = ReadoutItemKey.topLevelEntriesOf(Simulator.AceWindows).first()
            val event = DebugReadoutText(key, "入力 {laps}")
            assertTrue(isAceWindowsCustomSpeakEvent(event))
            coEvery { checkAvailable() } returns true
            coEvery { speakText(event.resolvedText, volume = 42) } just Runs

            assertEquals(event.resolvedText, speaker.readoutText(event))
            speaker(event, 42)
            assertNull(speaker.readoutText(event.copy(resolvedText = " ")))
            speaker(event.copy(resolvedText = " "), 42)
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText(event.resolvedText, volume = 42) }
            confirmVerified(checkAvailable, speakText)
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

private data class FormatCase(
    val event: ReadoutTextEvent,
    val template: String,
    val expected: String,
    val stub: (String) -> Unit,
    val verifyObserved: () -> Unit,
)
