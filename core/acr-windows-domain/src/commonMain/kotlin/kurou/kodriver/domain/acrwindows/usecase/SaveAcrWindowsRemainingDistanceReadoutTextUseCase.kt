package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/** ACR の残り距離の読み上げ文言を保存する。 */
public class SaveAcrWindowsRemainingDistanceReadoutTextUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveDistanceReadoutText(text.normalizeReadoutCustomText())
    }
}
