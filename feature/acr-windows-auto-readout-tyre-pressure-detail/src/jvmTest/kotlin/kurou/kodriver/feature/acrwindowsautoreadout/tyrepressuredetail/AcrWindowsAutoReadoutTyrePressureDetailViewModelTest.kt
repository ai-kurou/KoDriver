package kurou.kodriver.feature.acrwindowsautoreadout.tyrepressuredetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressurePreferencesRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureEnabledStatesUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureEnabledStateUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureHighThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsTyrePressureLowThresholdUseCase
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.pressureKpaFromPsi
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsAutoReadoutTyrePressureDetailViewModelTest {
    private val repository: AcrWindowsTyrePressurePreferencesRepository = mockk()
    private val textRepository: AcrWindowsTyrePressureReadoutTextPreferencesRepository = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val playStartSound: PlayStartSoundForKeyUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()

    private val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val lowThreshold = MutableStateFlow(pressureKpaFromPsi(26.0))
    private val highThreshold = MutableStateFlow(pressureKpaFromPsi(35.0))
    private val lowText = MutableStateFlow("低下")
    private val highText = MutableStateFlow("上昇")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repository.observeEnabledStates() } returns enabledStates
        every { repository.observeLowThresholdKpa() } returns lowThreshold
        every { repository.observeHighThresholdKpa() } returns highThreshold
        every { textRepository.observeLowReadoutText() } returns lowText
        every { textRepository.observeHighReadoutText() } returns highText
        coEvery { checkAvailable() } returns true
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        AcrWindowsAutoReadoutTyrePressureDetailViewModel(
            TyrePressureEnabledStateUseCases(
                ObserveAcrWindowsTyrePressureEnabledStatesUseCase(repository),
                SaveAcrWindowsTyrePressureEnabledStateUseCase(repository),
            ),
            TyrePressureThresholdUseCases(
                ObserveAcrWindowsTyrePressureLowThresholdUseCase(repository),
                SaveAcrWindowsTyrePressureLowThresholdUseCase(repository),
                ObserveAcrWindowsTyrePressureHighThresholdUseCase(repository),
                SaveAcrWindowsTyrePressureHighThresholdUseCase(repository),
            ),
            TyrePressureTextUseCases(
                ObserveAcrWindowsTyrePressureLowReadoutTextUseCase(textRepository),
                SaveAcrWindowsTyrePressureLowReadoutTextUseCase(textRepository),
                ObserveAcrWindowsTyrePressureHighReadoutTextUseCase(textRepository),
                SaveAcrWindowsTyrePressureHighReadoutTextUseCase(textRepository),
            ),
            TyrePressurePreviewUseCases(speakText, playStartSound, checkAvailable, observeVolume),
        )

    @Test
    fun `保存値をUiStateに反映し操作を保存する`() =
        runTest {
            val low = AcrWindowsReadoutItemKey.TyrePressure.LowWarning
            val high = AcrWindowsReadoutItemKey.TyrePressure.HighWarning
            coEvery { repository.saveEnabledState(low, false) } answers { enabledStates.value = mapOf(low to false) }
            coEvery { repository.saveEnabledState(high, false) } returns Unit
            coEvery { repository.saveLowThresholdKpa(pressureKpaFromPsi(22.0)) } answers
                { lowThreshold.value = pressureKpaFromPsi(22.0) }
            coEvery { repository.saveHighThresholdKpa(pressureKpaFromPsi(40.0)) } answers
                { highThreshold.value = pressureKpaFromPsi(40.0) }
            coEvery { repository.saveLowThresholdKpa(pressureKpaFromPsi(26.0)) } returns Unit
            coEvery { repository.saveHighThresholdKpa(pressureKpaFromPsi(35.0)) } returns Unit
            coEvery { textRepository.saveLowReadoutText("新低下") } answers { lowText.value = "新低下" }
            coEvery { textRepository.saveHighReadoutText("新上昇") } answers { highText.value = "新上昇" }
            val viewModel = createViewModel()

            viewModel.onLowWarningEnabledChanged(false)
            viewModel.onHighWarningEnabledChanged(false)
            viewModel.onLowThresholdChanged(22.04f)
            viewModel.onHighThresholdChanged(40f)
            viewModel.onLowReadoutTextChanged("新低下")
            viewModel.onHighReadoutTextChanged("新上昇")

            assertEquals(
                AcrWindowsAutoReadoutTyrePressureDetailUiState(
                    low = TyrePressureWarningUiState(false, 22f, "新低下"),
                    high = TyrePressureWarningUiState(true, 40f, "新上昇"),
                    isTextToSpeechAvailable = true,
                ),
                viewModel.uiState.first { it.isTextToSpeechAvailable },
            )
            viewModel.onLowThresholdReset()
            viewModel.onHighThresholdReset()

            coVerify(exactly = 1) { repository.saveEnabledState(low, false) }
            coVerify(exactly = 1) { repository.saveEnabledState(high, false) }
            coVerify(exactly = 1) { repository.saveLowThresholdKpa(pressureKpaFromPsi(22.0)) }
            coVerify(exactly = 1) { repository.saveHighThresholdKpa(pressureKpaFromPsi(40.0)) }
            coVerify(exactly = 1) { repository.saveLowThresholdKpa(pressureKpaFromPsi(26.0)) }
            coVerify(exactly = 1) { repository.saveHighThresholdKpa(pressureKpaFromPsi(35.0)) }
            coVerify(exactly = 1) { textRepository.saveLowReadoutText("新低下") }
            coVerify(exactly = 1) { textRepository.saveHighReadoutText("新上昇") }
            // 低下と上昇の2系統がそれぞれ有効状態を購読する
            verify(exactly = 2) { repository.observeEnabledStates() }
            verify(exactly = 1) { repository.observeLowThresholdKpa() }
            verify(exactly = 1) { repository.observeHighThresholdKpa() }
            verify(exactly = 1) { textRepository.observeLowReadoutText() }
            verify(exactly = 1) { textRepository.observeHighReadoutText() }
            confirmVerified(repository, textRepository)
        }

    @Test
    fun `試聴は渡された閾値に置換して開始音の後に再生し停止すると再生しない`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.TyrePressure.Root
            every { observeVolume() } returns flowOf(60)
            coEvery { playStartSound(root) } returns Unit
            coEvery { speakText("注意フロントレフト22.0", volume = 60) } returns Unit
            val viewModel = createViewModel()

            viewModel.onPreviewClicked("注意{wheel}{psi}", 22f)
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { playStartSound(root) } coAnswers { pendingStartSound.await() }
            viewModel.onPreviewClicked("停止{psi}", 22f)
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)

            verify(exactly = 2) { observeVolume() }
            coVerify(exactly = 2) { playStartSound(root) }
            coVerify(exactly = 1) { speakText("注意フロントレフト22.0", volume = 60) }
            confirmVerified(observeVolume, playStartSound, speakText)
        }
}
