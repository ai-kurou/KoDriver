package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsIncidentPointPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsIncidentPointReadoutTextUseCase(
    private val repository: IracingWindowsIncidentPointPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveReadoutText(text.normalizeReadoutCustomText())
    }
}
