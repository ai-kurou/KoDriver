package kurou.kodriver.domain.acrwindows.usecase

import kurou.kodriver.domain.acrwindows.repository.AcrWindowsBrakeTemperaturePreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveAcrWindowsBrakeTemperatureOverheatReadoutTextUseCase(
    private val repository: AcrWindowsBrakeTemperaturePreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveOverheatReadoutText(text.normalizeReadoutCustomText())
    }
}
