package kurou.kodriver.domain.iracingwindows.usecase

import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsFlagPreferencesRepository
import kurou.kodriver.domain.model.ReadoutItemKey

public class SaveIracingWindowsFlagEnabledStateUseCase(
    private val repository: IracingWindowsFlagPreferencesRepository,
) {
    public suspend operator fun invoke(
        key: ReadoutItemKey,
        enabled: Boolean,
    ): Unit = repository.saveFlagEnabledState(key, enabled)
}
