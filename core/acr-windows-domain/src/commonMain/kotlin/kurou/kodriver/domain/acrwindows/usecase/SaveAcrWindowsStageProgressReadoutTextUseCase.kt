package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsRemainingDistancePreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/** ACR のコースの区切りの読み上げ文言を保存する。 */
public class SaveAcrWindowsStageProgressReadoutTextUseCase(
    private val repository: AcrWindowsRemainingDistancePreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveProgressReadoutText(text.normalizeReadoutCustomText())
    }
}
