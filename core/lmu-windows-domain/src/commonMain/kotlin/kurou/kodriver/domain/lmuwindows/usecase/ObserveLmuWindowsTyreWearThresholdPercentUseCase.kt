package kurou.kodriver.domain.lmuwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearPreferencesRepository

public class ObserveLmuWindowsTyreWearThresholdPercentUseCase(
    private val repository: LmuWindowsTyreWearPreferencesRepository,
) {
    public operator fun invoke(): Flow<Int> = repository.observeThresholdPercent()
}
