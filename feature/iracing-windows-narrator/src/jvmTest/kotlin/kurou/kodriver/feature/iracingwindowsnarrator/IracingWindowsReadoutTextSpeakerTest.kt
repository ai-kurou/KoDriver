package kurou.kodriver.feature.iracingwindowsnarrator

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
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsEngineWarningReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFfbClippingReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsFlagReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsIncidentPointReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsMyBestLapReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsPitLimiterReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsRemainingFuelReadoutTextUseCase
import kurou.kodriver.domain.iracingwindows.usecase.ObserveIracingWindowsVehicleApproachReadoutTextUseCase
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IracingWindowsReadoutTextSpeakerTest {
    private val observeFlagText: ObserveIracingWindowsFlagReadoutTextUseCase = mockk()
    private val observeVehicleText: ObserveIracingWindowsVehicleApproachReadoutTextUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val observeMyBestLapText: ObserveIracingWindowsMyBestLapReadoutTextUseCase = mockk()
    private val observeFuelText: ObserveIracingWindowsRemainingFuelReadoutTextUseCase = mockk()
    private val observeEngineWarningText: ObserveIracingWindowsEngineWarningReadoutTextUseCase = mockk()
    private val observeIncidentText: ObserveIracingWindowsIncidentPointReadoutTextUseCase = mockk()
    private val observeFuelLapsText: ObserveIracingWindowsRemainingFuelLapsReadoutTextUseCase = mockk()
    private val observeFuelLapsEmptyText: ObserveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase = mockk()
    private val observeFfbText: ObserveIracingWindowsFfbClippingReadoutTextUseCase = mockk()
    private val observePitLimiterText: ObserveIracingWindowsPitLimiterReadoutTextUseCase = mockk()
    private val speaker =
        IracingWindowsReadoutTextSpeaker(
            observeFlagText,
            observeVehicleText,
            observeMyBestLapText,
            observeFuelText,
            observeEngineWarningText,
            observeIncidentText,
            observeFuelLapsText,
            observeFuelLapsEmptyText,
            observeFfbText,
            observePitLimiterText,
            checkAvailable,
            speakText,
        )
    private val green = IracingWindowsFlagSpeechEvent(IracingWindowsFlagReadoutTextKey.GREEN)

    private object OtherEvent : SpeechEvent {
        override val readoutItemKey: ReadoutItemKey = IracingWindowsReadoutItemKey.Flag.Root
        override val narratedText: String = "other"
    }

    @Test
    fun `保存済みの文言を音量つきで読み上げる`() =
        runTest {
            every { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) } returns flowOf("発進")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("発進", volume = 70) } just Runs

            speaker(green, 70)

            verify(exactly = 1) { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("発進", volume = 70) }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `判定時に解決済みの文言は利用可否を再確認せず読み上げる`() =
        runTest {
            coEvery { speakText("停止", volume = 50) } just Runs

            speaker(green.withResolvedText("停止"), 50)

            coVerify(exactly = 1) { speakText("停止", volume = 50) }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `空白文言とTTS利用不可と対象外イベントは読み上げない`() =
        runTest {
            every { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) } returns flowOf("   ")
            speaker(green, 70)

            every { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) } returns flowOf("発進")
            coEvery { checkAvailable() } returns false
            speaker(green, 70)

            speaker(OtherEvent, 70)

            verify(exactly = 2) { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) }
            coVerify(exactly = 1) { checkAvailable() }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `読み上げ文言は利用可能で空白でないときだけ返す`() =
        runTest {
            every { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) } returnsMany
                listOf(flowOf("発進"), flowOf("発進"), flowOf(""))
            // 空白文言は利用可否を確認しないため、確認は発進・利用不可・解決済みの停止の3回だけ。
            coEvery { checkAvailable() } returnsMany listOf(true, false, true)

            assertEquals("発進", speaker.readoutText(green))
            assertNull(speaker.readoutText(green))
            assertNull(speaker.readoutText(green))
            assertEquals("停止", speaker.readoutText(green.withResolvedText("停止")))
            assertNull(speaker.readoutText(OtherEvent))

            verify(exactly = 3) { observeFlagText(IracingWindowsFlagReadoutTextKey.GREEN) }
            coVerify(exactly = 3) { checkAvailable() }
            confirmVerified(observeFlagText, checkAvailable, speakText)
        }

    @Test
    fun `車両接近は状況に対応する保存文言を読み上げる`() =
        runTest {
            val key = IracingWindowsVehicleApproachReadoutTextKey.LEFT_RIGHT
            val event = IracingWindowsVehicleApproachSpeechEvent(key)
            every { observeVehicleText(key) } returns flowOf("両側")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("両側", volume = 60) } just Runs

            speaker(event, 60)

            verify(exactly = 1) { observeVehicleText(key) }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("両側", volume = 60) }
            confirmVerified(observeFlagText, observeVehicleText, checkAvailable, speakText)
        }

    @Test
    fun `自己ベストラップは保存文言のプレースホルダーにタイムを展開して読み上げる`() =
        runTest {
            every { observeMyBestLapText() } returns flowOf("ベスト {laptime}")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("ベスト 1分23秒456", volume = 60) } just Runs

            speaker(IracingWindowsMyBestLapSpeechEvent(83_456), 60)

            verify(exactly = 1) { observeMyBestLapText() }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("ベスト 1分23秒456", volume = 60) }
            confirmVerified(observeFlagText, observeVehicleText, observeMyBestLapText, checkAvailable, speakText)
        }

    @Test
    fun `燃料残量は保存文言のプレースホルダーに残量を展開して読み上げる`() =
        runTest {
            every { observeFuelText() } returns flowOf("残り{percent}%")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("残り20%", volume = 60) } just Runs

            speaker(IracingWindowsRemainingFuelSpeechEvent(20), 60)

            verify(exactly = 1) { observeFuelText() }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("残り20%", volume = 60) }
            confirmVerified(observeFuelText, checkAvailable, speakText)
        }

    @Test
    fun `自由文言の対象はiRacingの読み上げイベントだけ`() {
        assertTrue(isIracingWindowsCustomSpeakEvent(IracingWindowsRemainingFuelSpeechEvent(1)))
        assertTrue(isIracingWindowsCustomSpeakEvent(IracingWindowsMyBestLapSpeechEvent(1)))
        assertTrue(isIracingWindowsCustomSpeakEvent(green))
        assertTrue(
            isIracingWindowsCustomSpeakEvent(
                IracingWindowsVehicleApproachSpeechEvent(IracingWindowsVehicleApproachReadoutTextKey.LEFT),
            ),
        )
        assertFalse(isIracingWindowsCustomSpeakEvent(OtherEvent))
    }

    @Test
    fun `手動読み上げは依頼時に確定した本文を読み上げる`() =
        runTest {
            val event = IracingWindowsManualReadoutText("本文", IracingWindowsReadoutItemKey.MyBestLap.Root)
            coEvery { checkAvailable() } returns true
            coEvery { speakText("本文", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            assertTrue(
                isIracingWindowsCustomSpeakEvent(DebugReadoutText(IracingWindowsReadoutItemKey.MyBestLap.Root, "本文")),
            )
            speaker(event, 60)

            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("本文", volume = 60) }
            confirmVerified(checkAvailable, speakText)
        }

    @Test
    fun `エンジン警告は種類に対応する保存文言を読み上げる`() =
        runTest {
            val type = IracingWindowsEngineWarningType.WATER_TEMPERATURE
            val event = IracingWindowsEngineWarningSpeechEvent(type)
            every { observeEngineWarningText(type) } returns flowOf("水温注意")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("水温注意", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            speaker(event, 60)

            verify(exactly = 1) { observeEngineWarningText(type) }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("水温注意", volume = 60) }
            confirmVerified(observeEngineWarningText, checkAvailable, speakText)
        }

    @Test
    fun `インシデントポイントは保存文言のプレースホルダーに累計を展開して読み上げる`() =
        runTest {
            val event = IracingWindowsIncidentPointSpeechEvent(8)
            every { observeIncidentText() } returns flowOf("合計{points}")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("合計8", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            speaker(event, 60)

            verify(exactly = 1) { observeIncidentText() }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("合計8", volume = 60) }
            confirmVerified(observeIncidentText, checkAvailable, speakText)
        }

    @Test
    fun `FFBクリッピングは保存文言を読み上げる`() =
        runTest {
            val event = IracingWindowsFfbClippingSpeechEvent()
            every { observeFfbText() } returns flowOf("頭打ち")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("頭打ち", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            speaker(event, 60)

            verify(exactly = 1) { observeFfbText() }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("頭打ち", volume = 60) }
            confirmVerified(observeFfbText, checkAvailable, speakText)
        }

    @Test
    fun `ピットリミッターは保存文言を読み上げる`() =
        runTest {
            val event = IracingWindowsPitLimiterSpeechEvent()
            every { observePitLimiterText() } returns flowOf("リミッター")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("リミッター", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            speaker(event, 60)

            verify(exactly = 1) { observePitLimiterText() }
            coVerify(exactly = 1) { checkAvailable() }
            coVerify(exactly = 1) { speakText("リミッター", volume = 60) }
            confirmVerified(observePitLimiterText, checkAvailable, speakText)
        }

    @Test
    fun `燃料の残り周回数は周回数を展開し0周は専用の文言を読み上げる`() =
        runTest {
            val event = IracingWindowsRemainingFuelLapsSpeechEvent(2)
            every { observeFuelLapsText() } returns flowOf("あと{laps}周")
            every { observeFuelLapsEmptyText() } returns flowOf("1周未満")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("あと2周", volume = 60) } just Runs
            coEvery { speakText("1周未満", volume = 60) } just Runs

            assertTrue(isIracingWindowsCustomSpeakEvent(event))
            speaker(event, 60)
            speaker(IracingWindowsRemainingFuelLapsSpeechEvent(0), 60)

            verify(exactly = 1) { observeFuelLapsText() }
            verify(exactly = 1) { observeFuelLapsEmptyText() }
            coVerify(exactly = 2) { checkAvailable() }
            coVerify(exactly = 1) { speakText("あと2周", volume = 60) }
            coVerify(exactly = 1) { speakText("1周未満", volume = 60) }
            confirmVerified(observeFuelLapsText, observeFuelLapsEmptyText, checkAvailable, speakText)
        }
}
