package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/** ACR のタイヤ空気圧上昇警告の読み上げ文言を保存する。 */
public class SaveAcrWindowsTyrePressureHighReadoutTextUseCase(
    private val repository: AcrWindowsTyrePressureReadoutTextPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveHighReadoutText(text.normalizeReadoutCustomText())
    }
}
