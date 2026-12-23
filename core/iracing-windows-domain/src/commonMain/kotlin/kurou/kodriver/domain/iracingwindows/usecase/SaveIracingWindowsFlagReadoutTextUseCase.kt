package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsFlagReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/**
 * フラッグごとのカスタム読み上げ文言を [IracingWindowsFlagReadoutTextKey] を指定して保存する。
 *
 * 前後の空白を除去し、空白のみの入力は未設定（空文字）として保存する。
 * 保存値の正規化は [normalizeReadoutCustomText] に従う。
 */
public class SaveIracingWindowsFlagReadoutTextUseCase(
    private val repository: IracingWindowsFlagReadoutTextPreferencesRepository,
) {
    public suspend operator fun invoke(
        key: IracingWindowsFlagReadoutTextKey,
        text: String,
    ) {
        repository.saveText(key, text.normalizeReadoutCustomText())
    }
}
