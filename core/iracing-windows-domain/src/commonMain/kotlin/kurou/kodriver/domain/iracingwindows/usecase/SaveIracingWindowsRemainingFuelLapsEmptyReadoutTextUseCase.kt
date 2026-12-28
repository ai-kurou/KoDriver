package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsRemainingFuelLapsPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsRemainingFuelLapsEmptyReadoutTextUseCase(
    private val repository: IracingWindowsRemainingFuelLapsPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveEmptyReadoutText(text.normalizeReadoutCustomText())
    }
}
