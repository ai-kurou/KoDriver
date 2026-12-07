package kurou.kodriver.feature.acewindowsautoreadout.ffbclippingdetail

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** UI 状態の合成だけを担う cold Flow。共有・初期値は ViewModel が管理する。 */
internal class AceWindowsAutoReadoutFfbClippingDetailFlow(
    readoutText: Flow<String>,
    isTextToSpeechAvailable: Flow<Boolean>,
) {
    val uiState: Flow<AceWindowsAutoReadoutFfbClippingDetailUiState> =
        combine(readoutText, isTextToSpeechAvailable) { readoutText, isTextToSpeechAvailable ->
            AceWindowsAutoReadoutFfbClippingDetailUiState(
                readoutText = readoutText,
                isTextToSpeechAvailable = isTextToSpeechAvailable,
            )
        }
}
