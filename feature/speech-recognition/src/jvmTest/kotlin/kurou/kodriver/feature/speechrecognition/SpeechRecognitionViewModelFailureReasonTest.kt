package kurou.kodriver.feature.speechrecognition

import androidx.lifecycle.viewModelScope
import io.mockk.every
import io.mockk.mockk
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
import kurou.kodriver.domain.speechrecognition.model.SpeechRecognitionFailureReason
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SpeechRecognitionViewModelFailureReasonTest {
    private val speechRepository: SpeechRecognitionRepository = mockk()
    private val permissionRepository: RecordAudioPermissionRepository = mockk()
    private val events = MutableSharedFlow<SpeechRecognitionEvent>(extraBufferCapacity = 16)
    private var viewModel: SpeechRecognitionViewModel? = null

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        viewModel?.viewModelScope?.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `無音の間は聞き取りを続けたまま案内を表示し、復帰や停止で消す`() {
        val viewModel = startListening()
        events.tryEmit(SpeechRecognitionEvent.Listening)

        events.tryEmit(SpeechRecognitionEvent.NoSignal)

        assertTrue(viewModel.uiState.value.enabled)
        assertEquals(SpeechRecognitionStatus.NoSignal, viewModel.uiState.value.displayStatus)

        events.tryEmit(SpeechRecognitionEvent.SignalRestored)

        assertEquals(SpeechRecognitionStatus.Listening, viewModel.uiState.value.displayStatus)

        events.tryEmit(SpeechRecognitionEvent.NoSignal)
        viewModel.stop()

        assertEquals(SpeechRecognitionStatus.Stopped, viewModel.uiState.value.displayStatus)
    }

    private fun assertFailureStatus(
        reason: SpeechRecognitionFailureReason,
        expected: SpeechRecognitionStatus,
    ) {
        val viewModel = startListening()

        events.tryEmit(SpeechRecognitionEvent.Failed(reason))

        assertFalse(viewModel.uiState.value.enabled, "reason=$reason")
        assertEquals(expected, viewModel.uiState.value.status, "reason=$reason")
    }

    private fun startListening(): SpeechRecognitionViewModel {
        this.viewModel?.viewModelScope?.cancel()
        every { permissionRepository.isGranted() } returns true
        every { speechRepository.observeRecognition() } returns events
        val viewModel =
            SpeechRecognitionViewModel(
                observeSpeechRecognition = ObserveSpeechRecognitionUseCase(speechRepository),
                checkRecordAudioPermissionGranted = CheckRecordAudioPermissionGrantedUseCase(permissionRepository),
                requestManualReadoutItem = RequestManualReadoutItemUseCase(FakeManualReadoutItemRequestRepository()),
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
            ).also { this.viewModel = it }
        viewModel.onEnabledChange(true) {}
        return viewModel
    }

    @Test
    fun `失敗の理由ごとに対応する状態として表示する`() {
        listOf(
            SpeechRecognitionFailureReason.MicrophoneUnavailable to SpeechRecognitionStatus.MicrophoneUnavailable,
            SpeechRecognitionFailureReason.RecognitionFailed to SpeechRecognitionStatus.RecognitionFailed,
        ).forEach { (reason, expected) -> assertFailureStatus(reason, expected) }
    }
}
