package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsTyrePressureReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/** ACR のタイヤ空気圧低下警告の読み上げ文言を保存する。 */
public class SaveAcrWindowsTyrePressureLowReadoutTextUseCase(
    private val repository: AcrWindowsTyrePressureReadoutTextPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveLowReadoutText(text.normalizeReadoutCustomText())
    }
}
