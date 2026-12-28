package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsRemainingFuelLapsReadoutTextUseCase(
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveReadoutText(text.normalizeReadoutCustomText())
    }
}
