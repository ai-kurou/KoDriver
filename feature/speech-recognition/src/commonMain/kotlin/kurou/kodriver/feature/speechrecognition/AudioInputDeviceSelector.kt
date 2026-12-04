package kurou.kodriver.feature.speechrecognition

import kotlinx.coroutines.flow.first
import kurou.kodriver.domain.microphone.model.SELECTED_AUDIO_INPUT_DEVICE_NAME_UNSPECIFIED
import kurou.kodriver.domain.microphone.usecase.GetAudioInputDevicesUseCase
import kurou.kodriver.domain.microphone.usecase.ObserveSelectedAudioInputDeviceNameUseCase
import kurou.kodriver.domain.microphone.usecase.SaveSelectedAudioInputDeviceNameUseCase

/** 入力デバイスの一覧と、その中で選択中のデバイス。 */
internal data class AudioInputDeviceList(
    /** 入力デバイス名の一覧。デバイスが無ければ空。 */
    val names: List<String>,
    /** 選択中のデバイス名。保存済みの名前が一覧にない場合や未選択の場合は先頭。一覧が空なら null。 */
    val selected: String?,
    /** ユーザーが一度でもデバイスを選んで保存しているか。保存済みの名前が一覧になくても true。 */
    val hasSavedSelection: Boolean,
)

/**
 * 入力デバイスの一覧取得と選択の保存を扱う。デスクトップだけが提供し、Android では使わない。
 * 保存済みの名前は初回の取得時に読み込み、一覧にない場合も保存値は書き換えない（そのデバイスが接続されれば次の取得で選ばれる）。
 * 音声認識は同じ規則（保存済みの名前が一覧にあればそれ、なければ先頭）で開くデバイスを決める。
 */
internal class AudioInputDeviceSelector(
    private val getAudioInputDevices: GetAudioInputDevicesUseCase,
    private val observeSelectedAudioInputDeviceName: ObserveSelectedAudioInputDeviceNameUseCase,
    private val saveSelectedAudioInputDeviceName: SaveSelectedAudioInputDeviceNameUseCase,
) {
    /** 保存済みまたはユーザーが選んだデバイス名。未選択は null。 */
    private var selectedDeviceName: String? = null

    /** 保存済みの名前を [selectedDeviceName] へ読み込み済み、またはユーザーが先に選んだため読み込み不要になったか。 */
    private var savedSelectionResolved = false

    /** 入力デバイスの一覧を取得し直し、選択中のデバイスを返す。保存値を読めなかった場合は例外を投げる。 */
    suspend fun refresh(): AudioInputDeviceList {
        val names = getAudioInputDevices().map { it.name }
        loadSavedSelection()
        return AudioInputDeviceList(
            names = names,
            selected = names.firstOrNull { it == selectedDeviceName } ?: names.firstOrNull(),
            hasSavedSelection = selectedDeviceName != null,
        )
    }

    /** デバイスを選んで保存する。保存に失敗した場合は選択を元に戻し、例外を投げる（認識は保存値でデバイスを開くため）。 */
    suspend fun select(name: String) {
        val previous = selectedDeviceName
        val previousResolved = savedSelectionResolved
        selectedDeviceName = name
        savedSelectionResolved = true
        try {
            saveSelectedAudioInputDeviceName(name)
        } catch (e: Exception) {
            selectedDeviceName = previous
            savedSelectionResolved = previousResolved
            throw e
        }
    }

    /** 初回だけ、保存済みのデバイス名を読み込む。読み込み中にユーザーが選んだ場合は選択を優先する。 */
    private suspend fun loadSavedSelection() {
        if (savedSelectionResolved) return
        val saved = observeSelectedAudioInputDeviceName().first()
        if (savedSelectionResolved) return
        savedSelectionResolved = true
        selectedDeviceName = saved.takeIf { it != SELECTED_AUDIO_INPUT_DEVICE_NAME_UNSPECIFIED }
    }
}
