package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository
import kurou.kodriver.domain.model.normalizeReadoutCustomText

public class SaveIracingWindowsMyBestLapReadoutTextUseCase(
    private val repository: IracingWindowsMyBestLapPreferencesRepository,
) {
    public suspend operator fun invoke(text: String) {
        repository.saveReadoutText(text.normalizeReadoutCustomText())
    }
}
