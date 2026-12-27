package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsEngineWarningPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

public class SaveIracingWindowsEngineWarningEnabledStateUseCase(
    private val repository: IracingWindowsEngineWarningPreferencesRepository,
) {
    public suspend operator fun invoke(
        key: ReadoutItemKey,
        enabled: Boolean,
    ): Unit = repository.saveEnabledState(key, enabled)
}
