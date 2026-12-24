package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.model.IracingWindowsVehicleApproachReadoutTextKey
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsVehicleApproachReadoutTextPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

/**
 * 車両接近のカスタム読み上げ文言を [IracingWindowsVehicleApproachReadoutTextKey] を指定して保存する。
 * 保存値の正規化は [normalizeReadoutCustomText] に従う。
 */
public class SaveIracingWindowsVehicleApproachReadoutTextUseCase(
    private val repository: IracingWindowsVehicleApproachReadoutTextPreferencesRepository,
) {
    public suspend operator fun invoke(
        key: IracingWindowsVehicleApproachReadoutTextKey,
        text: String,
    ) {
        repository.saveText(key, text.normalizeReadoutCustomText())
    }
}
