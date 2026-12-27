package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsEngineWarningType
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/**
 * エンジン警告のカスタム読み上げ文言を保存する。
 * 保存値の正規化は [normalizeReadoutCustomText] に従う。
 */
public class SaveIracingWindowsEngineWarningReadoutTextUseCase(
    private val repository: IracingWindowsEngineWarningPreferencesRepository,
) {
    public suspend operator fun invoke(
        type: IracingWindowsEngineWarningType,
        text: String,
    ) {
        repository.saveReadoutText(type, text.normalizeReadoutCustomText())
    }
}
