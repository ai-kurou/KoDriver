package kurou.kodriver.feature.speechrecognition

import androidx.lifecycle.viewModelScope
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kurou.kodriver.domain.manualreadout.usecase.RequestManualReadoutItemUseCase
import kurou.kodriver.domain.microphone.repository.RecordAudioPermissionRepository
import kurou.kodriver.domain.microphone.usecase.CheckRecordAudioPermissionGrantedUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundInCommandUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveMicrophoneCutQuietSoundLevelUseCase
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionEvent
import kurou.kodriver.domain.speechrecognition.repository.SpeechRecognitionRepository
import kurou.kodriver.domain.speechrecognition.usecase.ObserveSpeechRecognitionUseCase
import kurou.kodriver.domain.speechrecognition.usecase.PlaySpeechRecognitionChimeUseCase
import kurou.kodriver.domain.speechrecognition.usecase.ReportSpeechRecognitionTranscriptUseCase
import kurou.kodriver.domain.speechrecognition.usecase.SetSpeechRecognitionModeUseCase
import kurou.kodriver.domain.usecase.ObserveSelectedSimulatorUseCase
import kurou.kodriver.domain.usecase.ObserveSpeechPlaybackActiveUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalCoroutinesApi::class)
class SpeechRecognitionViewModelLifecycleTest {
    private val speechRepository: SpeechRecognitionRepository = mockk()
    private val permissionRepository: RecordAudioPermissionRepository = mockk()
    private val itemRequestRepository = FakeManualReadoutItemRequestRepository()
    private val events = MutableSharedFlow<SpeechRecognitionEvent>(extraBufferCapacity = 16)
    private val dispatcher = UnconfinedTestDispatcher()
    private var viewModel: SpeechRecognitionViewModel? = null

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        viewModel?.viewModelScope?.cancel()
        Dispatchers.resetMain()
    }

    private fun createViewModel(granted: Boolean): SpeechRecognitionViewModel {
        every { permissionRepository.isGranted() } returns granted
        every { speechRepository.observeRecognition() } returns events
        return SpeechRecognitionViewModel(
            observeSpeechRecognition = ObserveSpeechRecognitionUseCase(speechRepository),
            checkRecordAudioPermissionGranted = CheckRecordAudioPermissionGrantedUseCase(permissionRepository),
            requestManualReadoutItem = RequestManualReadoutItemUseCase(itemRequestRepository),
            setSpeechRecognitionMode = SetSpeechRecognitionModeUseCase(FakeSpeechRecognitionModeRepository()),
            observeMicrophoneCutQuietSoundLevel =
                ObserveMicrophoneCutQuietSoundLevelUseCase(FakeMicrophoneCutQuietSoundPreferencesRepository()),
            observeMicrophoneCutQuietSoundInCommand =
                ObserveMicrophoneCutQuietSoundInCommandUseCase(FakeMicrophoneCutQuietSoundPreferencesRepository()),
            observeSpeechPlaybackActive = ObserveSpeechPlaybackActiveUseCase(FakeSpeechPlaybackStateRepository()),
            observeSelectedSimulator = ObserveSelectedSimulatorUseCase(FakeSelectedSimulatorRepository()),
            playChime = PlaySpeechRecognitionChimeUseCase(FakeSpeechRecognitionChimePlayer()),
            observeWakeWordHotkeyPresses = fakeObserveWakeWordHotkeyPresses(),
            reportSpeechRecognitionEnabled = fakeReportSpeechRecognitionEnabled(),
            reportSpeechRecognitionTranscript =
                ReportSpeechRecognitionTranscriptUseCase(FakeSpeechRecognitionTranscriptRepository()),
        ).also { viewModel = it }
    }

    @Test
    fun `見えなくなると止めて前面に戻ると再開する`() {
        val viewModel = createViewModel(granted = true)
        viewModel.onEnabledChange(true) {}

        viewModel.onAppBackgrounded()

        assertFalse(viewModel.uiState.value.enabled)

        viewModel.onAppForegrounded()

        assertEquals(
            SpeechRecognitionUiState(enabled = true, status = SpeechRecognitionStatus.Starting),
            viewModel.uiState.value,
        )
        verify(exactly = 2) { permissionRepository.isGranted() }
        verify(exactly = 2) { speechRepository.observeRecognition() }
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `停止中に見えなくなっても前面に戻って再開しない`() {
        val viewModel = createViewModel(granted = true)

        viewModel.onAppBackgrounded()
        viewModel.onAppForegrounded()

        assertEquals(SpeechRecognitionUiState(), viewModel.uiState.value)
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `スイッチでOFFにした後は前面に戻っても再開しない`() {
        val viewModel = createViewModel(granted = true)
        viewModel.onEnabledChange(true) {}
        viewModel.onAppBackgrounded()

        viewModel.onEnabledChange(false) {}
        viewModel.onAppForegrounded()

        assertFalse(viewModel.uiState.value.enabled)
        verify(exactly = 1) { permissionRepository.isGranted() }
        verify(exactly = 1) { speechRepository.observeRecognition() }
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `前面に戻ったときに権限が外されていれば再開しない`() {
        val viewModel = createViewModel(granted = true)
        viewModel.onEnabledChange(true) {}
        viewModel.onAppBackgrounded()
        every { permissionRepository.isGranted() } returns false

        viewModel.onAppForegrounded()

        assertFalse(viewModel.uiState.value.enabled)
        verify(exactly = 2) { permissionRepository.isGranted() }
        verify(exactly = 1) { speechRepository.observeRecognition() }
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `再開時に拒否の表示のまま権限が許可されていれば拒否の表示を解くが聞き取りは始めない`() {
        val viewModel = createViewModel(granted = false)
        viewModel.onEnabledChange(true) {}
        viewModel.onPermissionResult(false)
        assertEquals(SpeechRecognitionStatus.PermissionDenied, viewModel.uiState.value.status)

        viewModel.onAppResumed()
        assertEquals(SpeechRecognitionStatus.PermissionDenied, viewModel.uiState.value.status)

        every { permissionRepository.isGranted() } returns true
        viewModel.onAppResumed()

        assertEquals(
            SpeechRecognitionUiState(enabled = false, status = SpeechRecognitionStatus.Stopped),
            viewModel.uiState.value,
        )
        verify(exactly = 3) { permissionRepository.isGranted() }
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `再開時に拒否の表示でなければ権限を確認しない`() {
        val viewModel = createViewModel(granted = true)

        viewModel.onAppResumed()

        assertEquals(SpeechRecognitionUiState(), viewModel.uiState.value)
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `起動時に権限があれば聞き取りを始め二度目の呼び出しは無視する`() {
        val viewModel = createViewModel(granted = true)

        viewModel.onAppLaunched()
        viewModel.onAppLaunched()

        assertEquals(
            SpeechRecognitionUiState(enabled = true, status = SpeechRecognitionStatus.Starting),
            viewModel.uiState.value,
        )
        verify(exactly = 1) { permissionRepository.isGranted() }
        verify(exactly = 1) { speechRepository.observeRecognition() }
        confirmVerified(permissionRepository, speechRepository)
    }

    @Test
    fun `起動時に権限がなければ何もしない`() {
        val viewModel = createViewModel(granted = false)

        viewModel.onAppLaunched()

        assertEquals(SpeechRecognitionUiState(), viewModel.uiState.value)
        verify(exactly = 1) { permissionRepository.isGranted() }
        confirmVerified(permissionRepository, speechRepository)
    }
}
