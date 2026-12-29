package kurou.kodriver.feature.lmuwindowsautoreadout.vehicleapproachdetail

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.engine.TextToSpeechEngine
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachReadoutTextPreferencesRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachThresholdsPreferencesRepository
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsVehicleApproachPreferencesUseCases
import kurou.kodriver.domain.lmuwindows.usecase.LmuWindowsVehicleApproachThresholdsUseCases
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachEnabledStatesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleApproachEnabledStateUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleApproachStartRightReadoutTextUseCase
import kurou.kodriver.domain.lmuwindows.usecase.SaveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.SpeechOptions
import kurou.kodriver.domain.model.VOICE_ID_UNSPECIFIED
import kurou.kodriver.domain.repository.SoundVolumePreferencesRepository
import kurou.kodriver.domain.repository.TextToSpeechRepository
import kurou.kodriver.domain.usecase.CheckTextToSpeechAvailableUseCase
import kurou.kodriver.domain.usecase.ObserveSoundVolumeUseCase
import kurou.kodriver.domain.usecase.ObserveVoicePitchUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceSpeedUseCase
import kurou.kodriver.domain.usecase.ObserveVoiceUseCase
import kurou.kodriver.domain.usecase.PlayStartSoundForKeyUseCase
import kurou.kodriver.domain.usecase.SpeakTextUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsAutoReadoutVehicleApproachDetailViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private val thresholdsRepository: LmuWindowsVehicleApproachThresholdsPreferencesRepository = mockk()

    private val vehicleApproachPreferencesRepository: LmuWindowsVehicleApproachPreferencesRepository = mockk()
    private val vehicleApproachReadoutTextPreferencesRepository:
        LmuWindowsVehicleApproachReadoutTextPreferencesRepository = mockk(relaxUnitFun = true)

    private val volumes: SoundVolumePreferencesRepository = mockk()
    private val ttsEngine: TextToSpeechEngine = mockk()
    private val textToSpeechRepository: TextToSpeechRepository = mockk()
    private val observeVoice: ObserveVoiceUseCase = mockk()
    private val observeVoiceSpeed: ObserveVoiceSpeedUseCase = mockk()
    private val observeVoicePitch: ObserveVoicePitchUseCase = mockk()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() =
        LmuWindowsAutoReadoutVehicleApproachDetailViewModel(
            thresholds = LmuWindowsVehicleApproachThresholdsUseCases(thresholdsRepository),
            vehicleApproachPreferences =
                LmuWindowsVehicleApproachPreferencesUseCases(
                    vehicleApproachPreferencesRepository,
                    vehicleApproachReadoutTextPreferencesRepository,
                ),
            observeEnabledStates =
                ObserveLmuWindowsVehicleApproachEnabledStatesUseCase(
                    vehicleApproachPreferencesRepository,
                ),
            saveEnabledState = SaveLmuWindowsVehicleApproachEnabledStateUseCase(vehicleApproachPreferencesRepository),
            readoutTextUseCases =
                ReadoutTextSettingsUseCases(
                    vehicleApproachPreferences =
                        LmuWindowsVehicleApproachPreferencesUseCases(
                            vehicleApproachPreferencesRepository,
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    observeSustainedLeftText =
                        ObserveLmuWindowsVehicleApproachSustainedLeftReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    observeSustainedRightText =
                        ObserveLmuWindowsVehicleApproachSustainedRightReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    saveStartLeftText =
                        SaveLmuWindowsVehicleApproachStartLeftReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    saveStartRightText =
                        SaveLmuWindowsVehicleApproachStartRightReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    observeThreeWideText =
                        ObserveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    saveThreeWideText =
                        SaveLmuWindowsVehicleApproachThreeWideReadoutTextUseCase(
                            vehicleApproachReadoutTextPreferencesRepository,
                        ),
                    checkTextToSpeechAvailable = CheckTextToSpeechAvailableUseCase(textToSpeechRepository),
                    observeSoundVolume = ObserveSoundVolumeUseCase(volumes),
                    playStartSoundForKey = PlayStartSoundForKeyUseCase(ttsEngine),
                    speakText =
                        SpeakTextUseCase(textToSpeechRepository, observeVoice, observeVoiceSpeed, observeVoicePitch),
                ),
        )

    @Test
    fun `設定Flowは親UiStateの購読終了から5秒後に停止する`() =
        runTest {
            val startLeftTextFlow = MutableStateFlow("左注意")
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(
                        LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true,
                        LmuWindowsReadoutItemKey.VehicleApproach.Sustained to true,
                    ),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                startLeftTextFlow
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("右注意")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("左継続")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("右継続")
            coEvery { textToSpeechRepository.isAvailable() } returns true
            val viewModel = createViewModel()

            val subscription =
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.uiState.collect()
                }
            runCurrent()

            assertEquals(1, startLeftTextFlow.subscriptionCount.value)
            subscription.cancel()
            runCurrent()
            advanceTimeBy(4_999)
            runCurrent()
            assertEquals(1, startLeftTextFlow.subscriptionCount.value)
            advanceTimeBy(1)
            runCurrent()
            assertEquals(0, startLeftTextFlow.subscriptionCount.value)

            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `初期状態はリポジトリのデフォルト値を反映した UiState を返す`() =
        runTest {
            val sustainedLeft = MutableStateFlow("左継続")
            val sustainedRight = MutableStateFlow("右継続")
            val lateralFlow = MutableStateFlow(5.0)
            val longitudinalFlow = MutableStateFlow(5.0)
            val skipFirstLapFlow = MutableStateFlow(true)
            val startReadoutEnabledFlow = MutableStateFlow(true)

            every { thresholdsRepository.observeLateralThresholdMeters() } returns lateralFlow
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns longitudinalFlow
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns skipFirstLapFlow
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                startReadoutEnabledFlow.map {
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to it)
                }
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("左注意")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("右注意")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                sustainedLeft
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                sustainedRight
            coEvery { textToSpeechRepository.isAvailable() } returns true
            val viewModel = createViewModel()

            assertEquals(
                LmuWindowsAutoReadoutVehicleApproachDetailUiState(
                    lateralThresholdMeters = 5.0,
                    longitudinalThresholdMeters = 5.0,
                    sustainedApproachDurationSeconds = 4,
                    skipFirstLap = true,
                    startReadoutEnabled = true,
                    isTextToSpeechAvailable = true,
                    startLeftText = "左注意",
                    startRightText = "右注意",
                    sustainedLeftText = "左継続",
                    sustainedRightText = "右継続",
                ),
                viewModel.uiState.first(),
            )
            sustainedLeft.update { "左変更" }
            sustainedRight.update { "" }
            assertEquals("左変更", viewModel.uiState.first().sustainedLeftText)
            assertEquals("", viewModel.uiState.first().sustainedRightText)

            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `onSkipFirstLapChanged を呼ぶと UiState の skipFirstLap が更新される`() =
        runTest {
            val skipFirstLapFlow = MutableStateFlow(false)
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns skipFirstLapFlow
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery { vehicleApproachPreferencesRepository.saveSkipFirstLap(true) } answers {
                skipFirstLapFlow.update { true }
            }
            coEvery { textToSpeechRepository.isAvailable() } returns true
            val viewModel = createViewModel()

            viewModel.onSkipFirstLapChanged(true)

            assertEquals(true, viewModel.uiState.first().skipFirstLap)
            coVerify(exactly = 1) { vehicleApproachPreferencesRepository.saveSkipFirstLap(true) }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
                thresholdsRepository,
            )
        }

    @Test
    fun `onStartReadoutEnabledChanged を呼ぶと UiState の startReadoutEnabled が更新される`() =
        runTest {
            val startReadoutEnabledFlow = MutableStateFlow(true)
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                startReadoutEnabledFlow.map {
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to it)
                }
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery {
                vehicleApproachPreferencesRepository.saveEnabledState(
                    LmuWindowsReadoutItemKey.VehicleApproach.StartReadout,
                    false,
                )
            } answers {
                startReadoutEnabledFlow.update { false }
            }
            coEvery { textToSpeechRepository.isAvailable() } returns true
            val viewModel = createViewModel()

            viewModel.onStartReadoutEnabledChanged(false)

            assertEquals(false, viewModel.uiState.first().startReadoutEnabled)
            coVerify(exactly = 1) {
                vehicleApproachPreferencesRepository.saveEnabledState(
                    LmuWindowsReadoutItemKey.VehicleApproach.StartReadout,
                    false,
                )
            }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
                thresholdsRepository,
            )
        }

    @Test
    fun `onSustainedReadoutEnabledChanged を呼ぶと UiState の sustainedReadoutEnabled が更新される`() =
        runTest {
            val sustainedReadoutEnabledFlow = MutableStateFlow(false)
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                sustainedReadoutEnabledFlow.map {
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.Sustained to it)
                }
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery {
                vehicleApproachPreferencesRepository.saveEnabledState(
                    LmuWindowsReadoutItemKey.VehicleApproach.Sustained,
                    true,
                )
            } answers {
                sustainedReadoutEnabledFlow.update { true }
            }
            coEvery { textToSpeechRepository.isAvailable() } returns true
            val viewModel = createViewModel()

            viewModel.onSustainedReadoutEnabledChanged(true)

            assertEquals(true, viewModel.uiState.first().sustainedReadoutEnabled)
            coVerify(exactly = 1) {
                vehicleApproachPreferencesRepository.saveEnabledState(
                    LmuWindowsReadoutItemKey.VehicleApproach.Sustained,
                    true,
                )
            }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
                thresholdsRepository,
            )
        }

    @Test
    fun `TTS利用不可では試聴せずUiStateへ反映する`() =
        runTest {
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery { textToSpeechRepository.isAvailable() } returns false
            val viewModel = createViewModel()
            assertEquals(false, viewModel.uiState.first().isTextToSpeechAvailable)
            viewModel.readoutTextSettings.onPreviewClicked("注意")
            viewModel.readoutTextSettings.onPreviewClicked("注意")
            coVerify(exactly = 0) { ttsEngine.playStartSound(LmuWindowsReadoutItemKey.VehicleApproach.Root) }
            coVerify(
                exactly = 0,
            ) { textToSpeechRepository.speak("注意", false, SpeechOptions(60, VOICE_ID_UNSPECIFIED, 1.0f, 1.0f)) }
            verify(exactly = 0) { volumes.volume() }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                ttsEngine,
                volumes,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `左右文言の変更を保存しUiStateへ反映する`() =
        runTest {
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            val left = MutableStateFlow("カーレフト")
            val right = MutableStateFlow("カーライト")
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns left
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns right
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery { textToSpeechRepository.isAvailable() } returns true
            coEvery { vehicleApproachReadoutTextPreferencesRepository.saveStartLeftReadoutText("左注意") } answers
                { left.update { "左注意" } }
            coEvery { vehicleApproachReadoutTextPreferencesRepository.saveStartRightReadoutText("") } answers
                { right.update { "" } }
            val viewModel = createViewModel()
            viewModel.readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.StartLeft, "左注意")
            viewModel.readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.StartRight, "")
            assertEquals("左注意", viewModel.uiState.first().startLeftText)
            assertEquals("", viewModel.uiState.first().startRightText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            coVerify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.saveStartLeftReadoutText("左注意") }
            coVerify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.saveStartRightReadoutText("") }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `継続時の左右文言の変更を保存しUiStateへ反映する`() =
        runTest {
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            val left = MutableStateFlow("キープライト")
            val right = MutableStateFlow("キープレフト")
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns left
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns right
            coEvery { textToSpeechRepository.isAvailable() } returns true
            coEvery { vehicleApproachReadoutTextPreferencesRepository.saveSustainedLeftReadoutText("左注意") } answers
                { left.update { "左注意" } }
            coEvery { vehicleApproachReadoutTextPreferencesRepository.saveSustainedRightReadoutText("") } answers
                { right.update { "" } }
            val viewModel = createViewModel()
            viewModel.readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.SustainedLeft, "左注意")
            viewModel.readoutTextSettings.onTextChanged(VehicleApproachReadoutTextSlot.SustainedRight, "")
            assertEquals("左注意", viewModel.uiState.first().sustainedLeftText)
            assertEquals("", viewModel.uiState.first().sustainedRightText)
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            coVerify(
                exactly = 1,
            ) { vehicleApproachReadoutTextPreferencesRepository.saveSustainedLeftReadoutText("左注意") }
            coVerify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.saveSustainedRightReadoutText("") }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `開始時の左右文言を既定値へ戻して保存しUiStateへ反映する`() =
        runTest {
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            val left = MutableStateFlow("左編集済み")
            val right = MutableStateFlow("右編集済み")
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns left
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns right
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns
                MutableStateFlow("キープライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns
                MutableStateFlow("キープレフト")
            coEvery { textToSpeechRepository.isAvailable() } returns true
            coEvery {
                vehicleApproachReadoutTextPreferencesRepository.saveStartLeftReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT,
                )
            } answers { left.update { LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT } }
            coEvery {
                vehicleApproachReadoutTextPreferencesRepository.saveStartRightReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT,
                )
            } answers { right.update { LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT } }
            val viewModel = createViewModel()
            viewModel.readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.StartLeft)
            viewModel.readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.StartRight)
            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT,
                viewModel.uiState.first().startLeftText,
            )
            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT,
                viewModel.uiState.first().startRightText,
            )
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            coVerify(exactly = 1) {
                vehicleApproachReadoutTextPreferencesRepository.saveStartLeftReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_START_LEFT_READOUT_TEXT_DEFAULT,
                )
            }
            coVerify(exactly = 1) {
                vehicleApproachReadoutTextPreferencesRepository.saveStartRightReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_START_RIGHT_READOUT_TEXT_DEFAULT,
                )
            }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }

    @Test
    fun `継続時の左右文言を既定値へ戻して保存しUiStateへ反映する`() =
        runTest {
            every { thresholdsRepository.observeLateralThresholdMeters() } returns MutableStateFlow(5.0)
            every { thresholdsRepository.observeLongitudinalThresholdMeters() } returns MutableStateFlow(1.0)
            val left = MutableStateFlow("左編集済み")
            val right = MutableStateFlow("右編集済み")
            every { thresholdsRepository.observeSustainedApproachDurationSeconds() } returns MutableStateFlow(4)
            every { vehicleApproachPreferencesRepository.observeSkipFirstLap() } returns MutableStateFlow(true)
            every { vehicleApproachPreferencesRepository.observeEnabledStates() } returns
                MutableStateFlow(
                    mapOf(LmuWindowsReadoutItemKey.VehicleApproach.StartReadout to true),
                )
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() } returns
                MutableStateFlow("カーレフト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() } returns
                MutableStateFlow("カーライト")
            every { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() } returns
                flowOf("スリーワイド")
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() } returns left
            every { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() } returns right
            coEvery { textToSpeechRepository.isAvailable() } returns true
            coEvery {
                vehicleApproachReadoutTextPreferencesRepository.saveSustainedLeftReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
                )
            } answers { left.update { LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT } }
            coEvery {
                vehicleApproachReadoutTextPreferencesRepository.saveSustainedRightReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
                )
            } answers { right.update { LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT } }
            val viewModel = createViewModel()
            viewModel.readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.SustainedLeft)
            viewModel.readoutTextSettings.onTextReset(VehicleApproachReadoutTextSlot.SustainedRight)
            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
                viewModel.uiState.first().sustainedLeftText,
            )
            assertEquals(
                LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
                viewModel.uiState.first().sustainedRightText,
            )
            assertEquals(true, viewModel.uiState.first().isTextToSpeechAvailable)
            coVerify(exactly = 1) {
                vehicleApproachReadoutTextPreferencesRepository.saveSustainedLeftReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_LEFT_READOUT_TEXT_DEFAULT,
                )
            }
            coVerify(exactly = 1) {
                vehicleApproachReadoutTextPreferencesRepository.saveSustainedRightReadoutText(
                    LMU_WINDOWS_VEHICLE_APPROACH_SUSTAINED_RIGHT_READOUT_TEXT_DEFAULT,
                )
            }
            verify(exactly = 1) { thresholdsRepository.observeLateralThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeLongitudinalThresholdMeters() }
            verify(exactly = 1) { thresholdsRepository.observeSustainedApproachDurationSeconds() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeSkipFirstLap() }
            verify(exactly = 1) { vehicleApproachPreferencesRepository.observeEnabledStates() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeStartRightReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeThreeWideReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedLeftReadoutText() }
            verify(exactly = 1) { vehicleApproachReadoutTextPreferencesRepository.observeSustainedRightReadoutText() }
            coVerify(exactly = 1) { textToSpeechRepository.isAvailable() }
            confirmVerified(
                observeVoice,
                observeVoiceSpeed,
                observeVoicePitch,
                textToSpeechRepository,
                thresholdsRepository,
                vehicleApproachPreferencesRepository,
                vehicleApproachReadoutTextPreferencesRepository,
            )
        }
}
