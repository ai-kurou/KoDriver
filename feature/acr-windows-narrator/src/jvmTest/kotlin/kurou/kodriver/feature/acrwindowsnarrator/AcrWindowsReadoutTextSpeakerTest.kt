package kurou.kodriver.feature.acrwindowsnarrator

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.engine.AcrWindowsBrakeOverheat
import kurou.kodriver.domain.engine.AcrWindowsManualReadoutText
import kurou.kodriver.domain.engine.AcrWindowsRemainingDistance
import kurou.kodriver.domain.engine.AcrWindowsStageProgressMilestone
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureHigh
import kurou.kodriver.domain.engine.AcrWindowsTyrePressureLow
import kurou.kodriver.domain.engine.SpeechEvent
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.model.pressureKpaFromPsi
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AcrWindowsReadoutTextSpeakerTest {
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository = mockk()
    private val tyreTextRepository: AcrWindowsTyrePressureReadoutTextPreferencesRepository = mockk()
    private val distanceRepository: AcrWindowsRemainingDistancePreferencesRepository = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val speaker =
        AcrWindowsReadoutTextSpeaker(
            ObserveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(repository),
            ObserveAcrWindowsTyrePressureLowReadoutTextUseCase(tyreTextRepository),
            ObserveAcrWindowsTyrePressureHighReadoutTextUseCase(tyreTextRepository),
            ObserveAcrWindowsRemainingDistanceReadoutTextUseCase(distanceRepository),
            ObserveAcrWindowsStageProgressReadoutTextUseCase(distanceRepository),
            checkAvailable,
            speakText,
        )

    @Test
    fun `保存文言の温度を置換して読み上げ解決済み本文はそのまま再生する`() =
        runTest {
            every { repository.observeOverheatReadoutText() } returns flowOf("{wheel}ブレーキ{celsius}度")
            coEvery { checkAvailable() } returns true
            coEvery { speakText("フロントレフトブレーキ600度", volume = 50) } returns Unit
            coEvery { speakText("確定済み", volume = 50) } returns Unit

            assertEquals("フロントレフトブレーキ600度", speaker.readoutText(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT)))
            // 手動読み上げは保存文言を参照せず、依頼時点で確定した本文を使う。
            val manual = AcrWindowsManualReadoutText("現在値", AcrWindowsReadoutItemKey.BrakeTemperature.Root)
            assertEquals("現在値", speaker.readoutText(manual))
            speaker(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT), 50)
            speaker(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT, resolvedText = "確定済み"), 50)

            verify(exactly = 2) { repository.observeOverheatReadoutText() }
            coVerify(exactly = 3) { checkAvailable() }
            coVerify(exactly = 1) { speakText("フロントレフトブレーキ600度", volume = 50) }
            coVerify(exactly = 1) { speakText("確定済み", volume = 50) }
            confirmVerified(repository, checkAvailable, speakText)
        }

    @Test
    fun `残り距離とコースの区切りは保存文言のプレースホルダーを置換する`() =
        runTest {
            every { distanceRepository.observeDistanceReadoutText() } returns flowOf("あと{distance}")
            every { distanceRepository.observeProgressReadoutText() } returns flowOf("{progress}まで来ました")
            coEvery { checkAvailable() } returns true

            assertEquals("あと1キロ", speaker.readoutText(AcrWindowsRemainingDistance(1000)))
            assertEquals("半分まで来ました", speaker.readoutText(AcrWindowsStageProgressMilestone(1, 2)))
            assertEquals("3分の2まで来ました", speaker.readoutText(AcrWindowsStageProgressMilestone(2, 3)))

            verify(exactly = 1) { distanceRepository.observeDistanceReadoutText() }
            verify(exactly = 2) { distanceRepository.observeProgressReadoutText() }
            coVerify(exactly = 3) { checkAvailable() }
            confirmVerified(distanceRepository, checkAvailable)
        }

    @Test
    fun `空気圧の低下と上昇は保存文言の値を置換する`() =
        runTest {
            every { tyreTextRepository.observeLowReadoutText() } returns flowOf("{wheel}低下{kpa}")
            every { tyreTextRepository.observeHighReadoutText() } returns flowOf("{wheel}上昇{kpa}")
            coEvery { checkAvailable() } returns true

            assertEquals(
                "フロントレフト低下26.0",
                speaker.readoutText(AcrWindowsTyrePressureLow(pressureKpaFromPsi(26.0), WheelIndex.FRONT_LEFT)),
            )
            assertEquals(
                "リアライト上昇35.0",
                speaker.readoutText(AcrWindowsTyrePressureHigh(pressureKpaFromPsi(35.0), WheelIndex.REAR_RIGHT)),
            )

            verify(exactly = 1) { tyreTextRepository.observeLowReadoutText() }
            verify(exactly = 1) { tyreTextRepository.observeHighReadoutText() }
            coVerify(exactly = 2) { checkAvailable() }
            confirmVerified(tyreTextRepository, checkAvailable, speakText)
        }

    @Test
    fun `空白とTTS利用不可と対象外イベントは読み上げない`() =
        runTest {
            val other: SpeechEvent = mockk()
            every { repository.observeOverheatReadoutText() } returnsMany listOf(flowOf(" "), flowOf("過熱"))
            coEvery { checkAvailable() } returns false

            assertNull(speaker.readoutText(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT)))
            speaker(AcrWindowsBrakeOverheat(600, WheelIndex.FRONT_LEFT), 50)
            speaker(other, 50)

            verify(exactly = 2) { repository.observeOverheatReadoutText() }
            coVerify(exactly = 1) { checkAvailable() }
            confirmVerified(repository, checkAvailable, speakText, other)
        }
}
