package kurou.kodriver.feature.acrwindowsautoreadout.remainingdistancedetail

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
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.ObserveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceReadoutTextUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsRemainingDistanceThresholdUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressDivisionsUseCase
import kurou.kodriver.domain.acrwindows.usecase.SaveAcrWindowsStageProgressReadoutTextUseCase
import kurou.kodriver.domain.autoreadout.repository.AutoReadoutPreferencesRepository
import kurou.kodriver.domain.autoreadout.usecase.ObserveAutoReadoutEnabledStatesUseCase
import kurou.kodriver.domain.autoreadout.usecase.SaveAutoReadoutEnabledStateUseCase
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.ReadoutItemKey
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AcrWindowsAutoReadoutRemainingDistanceDetailViewModelTest {
    private val repository: AcrWindowsRemainingDistancePreferencesRepository = mockk()
    private val autoReadoutRepository: AutoReadoutPreferencesRepository = mockk()
    private val speakText: SpeakTextUseCase = mockk()
    private val playStartSound: PlayStartSoundForKeyUseCase = mockk()
    private val checkAvailable: CheckTextToSpeechAvailableUseCase = mockk()
    private val observeVolume: ObserveSoundVolumeUseCase = mockk()
    private val distanceText = MutableStateFlow("残り{distance}です")
    private val progressText = MutableStateFlow("コースの{progress}です")
    private val threshold = MutableStateFlow(1500)
    private val enabledStates = MutableStateFlow<Map<ReadoutItemKey, Boolean>>(emptyMap())
    private val divisions = MutableStateFlow(3)
    private val detailEnabled = AcrWindowsReadoutItemKey.RemainingDistance.DetailEnabled
    private val progressEnabled = AcrWindowsReadoutItemKey.RemainingDistance.ProgressDetailEnabled

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repository.observeThresholdMeters() } returns threshold
        every { repository.observeProgressDivisions() } returns divisions
        every { repository.observeDistanceReadoutText() } returns distanceText
        every { repository.observeProgressReadoutText() } returns progressText
        coEvery { checkAvailable() } returns true
        every { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) } returns enabledStates
        coEvery { repository.saveThresholdMeters(2500) } returns Unit
        coEvery { repository.saveThresholdMeters(1000) } returns Unit
        coEvery { repository.saveProgressDivisions(5) } returns Unit
        coEvery { repository.saveProgressDivisions(2) } returns Unit
        coEvery { repository.saveDistanceReadoutText("あと{distance}") } returns Unit
        coEvery { repository.saveProgressReadoutText("{progress}") } returns Unit
        coEvery {
            autoReadoutRepository.saveAutoReadoutEnabledState(Simulator.AcrWindows.id, progressEnabled, false)
        } returns Unit
        coEvery {
            autoReadoutRepository.saveAutoReadoutEnabledState(Simulator.AcrWindows.id, detailEnabled, false)
        } returns Unit
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        AcrWindowsAutoReadoutRemainingDistanceDetailViewModel(
            RemainingDistanceUseCases(
                ObserveAcrWindowsRemainingDistanceThresholdUseCase(repository),
                SaveAcrWindowsRemainingDistanceThresholdUseCase(repository),
                ObserveAcrWindowsRemainingDistanceReadoutTextUseCase(repository),
                SaveAcrWindowsRemainingDistanceReadoutTextUseCase(repository),
                ObserveAcrWindowsStageProgressDivisionsUseCase(repository),
                SaveAcrWindowsStageProgressDivisionsUseCase(repository),
                ObserveAcrWindowsStageProgressReadoutTextUseCase(repository),
                SaveAcrWindowsStageProgressReadoutTextUseCase(repository),
                ObserveAutoReadoutEnabledStatesUseCase(autoReadoutRepository),
                SaveAutoReadoutEnabledStateUseCase(autoReadoutRepository),
            ),
            RemainingDistancePreviewUseCases(speakText, playStartSound, checkAvailable, observeVolume),
        )

    @Test
    fun `保存済みの有効状態と読み上げ距離を表示し、変更とリセットを保存する`() =
        runTest {
            val viewModel = createViewModel()

            // 保存されていない有効状態は有効として表示する。
            assertEquals(
                AcrWindowsAutoReadoutRemainingDistanceDetailUiState(
                    enabled = true,
                    thresholdMeters = 1500,
                    progressEnabled = true,
                    progressDivisions = 3,
                    isTextToSpeechAvailable = true,
                ),
                viewModel.uiState.first { it.thresholdMeters == 1500 && it.isTextToSpeechAvailable },
            )
            enabledStates.value = mapOf(detailEnabled to false, progressEnabled to false)
            assertEquals(
                listOf(false, false),
                viewModel.uiState.first { !it.enabled }.let { listOf(it.enabled, it.progressEnabled) },
            )

            viewModel.onEnabledChanged(false)
            viewModel.onThresholdChanged(2500)
            viewModel.onThresholdReset()
            viewModel.onProgressEnabledChanged(false)
            viewModel.onProgressDivisionsChanged(5)
            viewModel.onProgressDivisionsReset()
            viewModel.onDistanceReadoutTextChanged("あと{distance}")
            viewModel.onProgressReadoutTextChanged("{progress}")

            verify(exactly = 1) { repository.observeDistanceReadoutText() }
            verify(exactly = 1) { repository.observeProgressReadoutText() }
            coVerify(exactly = 1) { repository.saveDistanceReadoutText("あと{distance}") }
            coVerify(exactly = 1) { repository.saveProgressReadoutText("{progress}") }
            verify(exactly = 1) { repository.observeThresholdMeters() }
            verify(exactly = 1) { repository.observeProgressDivisions() }
            verify(exactly = 1) { autoReadoutRepository.observeAutoReadoutEnabledStates(Simulator.AcrWindows.id) }
            coVerify(exactly = 1) {
                autoReadoutRepository.saveAutoReadoutEnabledState(Simulator.AcrWindows.id, detailEnabled, false)
            }
            coVerify(exactly = 1) { repository.saveThresholdMeters(2500) }
            coVerify(exactly = 1) { repository.saveThresholdMeters(1000) }
            coVerify(exactly = 1) {
                autoReadoutRepository.saveAutoReadoutEnabledState(Simulator.AcrWindows.id, progressEnabled, false)
            }
            coVerify(exactly = 1) { repository.saveProgressDivisions(5) }
            coVerify(exactly = 1) { repository.saveProgressDivisions(2) }
            confirmVerified(repository, autoReadoutRepository)
        }

    @Test
    fun `試聴は渡された距離と等分数で置換し開始音の後に再生し停止すると再生しない`() =
        runTest {
            val root = AcrWindowsReadoutItemKey.RemainingDistance.Root
            every { observeVolume() } returns flowOf(60)
            coEvery { playStartSound(root) } returns Unit
            coEvery { speakText("あと1.5キロ", volume = 60) } returns Unit
            coEvery { speakText("3分の1です", volume = 60) } returns Unit
            val viewModel = createViewModel()

            viewModel.onDistancePreviewClicked("あと{distance}", 1500)
            viewModel.onProgressPreviewClicked("{progress}です", 3)
            val pendingStartSound = CompletableDeferred<Unit>()
            coEvery { playStartSound(root) } coAnswers { pendingStartSound.await() }
            viewModel.onDistancePreviewClicked("停止{distance}", 1000)
            viewModel.onPreviewStopped()
            pendingStartSound.complete(Unit)

            verify(exactly = 3) { observeVolume() }
            coVerify(exactly = 3) { playStartSound(root) }
            coVerify(exactly = 1) { speakText("あと1.5キロ", volume = 60) }
            coVerify(exactly = 1) { speakText("3分の1です", volume = 60) }
            confirmVerified(observeVolume, playStartSound, speakText)
        }
}
