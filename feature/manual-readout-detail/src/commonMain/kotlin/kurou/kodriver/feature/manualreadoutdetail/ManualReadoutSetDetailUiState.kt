package kurou.kodriver.feature.manualreadoutdetail

import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.MANUAL_READOUT_HOTKEY_MODIFIERS_DEFAULT
import kurou.kodriver.domain.model.ManualReadoutHotkeyModifiers
import kurou.kodriver.domain.model.Simulator

internal data class ManualReadoutSetDetailUiState(
    val simulator: Simulator,
    val setNumber: Int? = null,
    val name: String = "",
    val availableItemKeys: List<String> = emptyList(),
    val selectedItemKeys: List<String> = emptyList(),
    val itemTexts: Map<String, String> = emptyMap(),
    val hotkeyModifiers: ManualReadoutHotkeyModifiers = MANUAL_READOUT_HOTKEY_MODIFIERS_DEFAULT,
    val hotkeyVirtualKeyCode: Int? = null,
    val hotkeyRegistrationState: HotkeyRegistrationState = HotkeyRegistrationState.Unsupported,
    val hotkeyConflict: ManualReadoutHotkeyConflict? = null,
    val isTextToSpeechAvailable: Boolean = false,
    val isPreviewing: Boolean = false,
    val loadStatus: SetLoadStatus = SetLoadStatus.Loading,
) {
    val isLoading: Boolean get() = loadStatus == SetLoadStatus.Loading
    val deleted: Boolean get() = loadStatus == SetLoadStatus.Deleted
}

/** セットの読み込みから削除までの状態。読み込み中のまま削除済みになる、のような矛盾を作れないようにする。 */
internal enum class SetLoadStatus {
    /** セットの読み込み前。 */
    Loading,

    /** 読み込み済み。セットが存在しない場合も含む。 */
    Loaded,

    /** このセットが削除された。 */
    Deleted,
}
