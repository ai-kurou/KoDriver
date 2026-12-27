package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsRemainingFuelReadoutTextUseCase(
    private val repository: IracingWindowsRemainingFuelPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveReadoutText(text.normalizeReadoutCustomText())
    }
}
