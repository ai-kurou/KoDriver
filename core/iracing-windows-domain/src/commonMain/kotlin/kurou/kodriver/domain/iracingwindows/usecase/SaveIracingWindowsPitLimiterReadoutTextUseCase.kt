package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsPitLimiterReadoutTextUseCase(
    private val repository: IracingWindowsPitLimiterPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveReadoutText(text.normalizeReadoutCustomText())
    }
}
