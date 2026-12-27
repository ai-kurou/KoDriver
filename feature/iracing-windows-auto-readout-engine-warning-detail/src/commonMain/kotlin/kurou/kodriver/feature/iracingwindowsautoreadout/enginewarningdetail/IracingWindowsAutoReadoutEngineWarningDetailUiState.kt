package kurou.kodriver.feature.iracingwindowsautoreadout.enginewarningdetail

import kurou.kodriver.domain.model.ReadoutItemKey

internal data class IracingWindowsAutoReadoutEngineWarningDetailUiState(
    val enabledStates: Map<ReadoutItemKey, Boolean> = emptyMap(),
    /** 警告ごとの読み上げ文言。空白の場合は読み上げない。 */
    val warningTexts: Map<EngineWarningReadoutItem, String> = emptyMap(),
    /** OS標準のTTSを利用できるか。利用できない場合は文言の入力を受け付けない。 */
    val isTextToSpeechAvailable: Boolean = false,
) {
    /** [item] の読み上げ文言。未設定なら [EngineWarningReadoutItem.defaultText]。 */
    fun warningText(item: EngineWarningReadoutItem): String = warningTexts[item] ?: item.defaultText
}
