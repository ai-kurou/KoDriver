package kurou.kodriver.feature.speechrecognition

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kurou.kodriver.domain.microphone.model.AudioInputDevice
import kurou.kodriver.domain.microphone.model.SELECTED_AUDIO_INPUT_DEVICE_NAME_UNSPECIFIED
import kurou.kodriver.domain.microphone.repository.AudioInputDeviceRepository
import kurou.kodriver.domain.microphone.repository.SelectedAudioInputDevicePreferencesRepository
import kurou.kodriver.domain.microphone.usecase.GetAudioInputDevicesUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.microphone.usecase.SaveSelectedAudioInputDeviceNameUseCase

/** 選択したマイク名をメモリ上に保持するテスト用の Repository。 */
internal class FakeSelectedAudioInputDevicePreferencesRepository(
    initial: String = SELECTED_AUDIO_INPUT_DEVICE_NAME_UNSPECIFIED,
    var readError: Throwable? = null,
) : SelectedAudioInputDevicePreferencesRepository {
    val saved = MutableStateFlow(initial)
    var saveError: Throwable? = null

    override fun selectedDeviceName(): Flow<String> = readError?.let { error -> flow { throw error } } ?: saved

    override suspend fun saveSelectedDeviceName(name: String) {
        saveError?.let { throw it }
        saved.value = name
    }
}

/** 入力デバイスの一覧をメモリ上に保持するテスト用の Repository。 */
internal class FakeAudioInputDeviceRepository(
    var devices: List<AudioInputDevice> = emptyList(),
    var error: Throwable? = null,
) : AudioInputDeviceRepository {
    var getCount = 0
        private set

    /** 設定すると、解除されるまで一覧の取得を待たせる。取得中の操作を試すためのもの。 */
    var gate: CompletableDeferred<Unit>? = null

    /** true にすると、待機中に呼び出し元が取り消されても待ち続け、解除後に結果（または例外）を返す。 */
    var gateIgnoresCancellation = false

    override suspend fun getDevices(): List<AudioInputDevice> {
        getCount++
        if (gateIgnoresCancellation) withContext(NonCancellable) { gate?.await() } else gate?.await()
        error?.let { throw it }
        return devices
    }
}

internal fun audioInputDeviceSelector(
    deviceRepository: AudioInputDeviceRepository,
    selectedRepository: SelectedAudioInputDevicePreferencesRepository =
        FakeSelectedAudioInputDevicePreferencesRepository(),
) = AudioInputDeviceSelector(
    getAudioInputDevices = GetAudioInputDevicesUseCase(deviceRepository),
    observeSelectedAudioInputDeviceName = ObserveSelectedAudioInputDeviceNameUseCase(selectedRepository),
    saveSelectedAudioInputDeviceName = SaveSelectedAudioInputDeviceNameUseCase(selectedRepository),
)
