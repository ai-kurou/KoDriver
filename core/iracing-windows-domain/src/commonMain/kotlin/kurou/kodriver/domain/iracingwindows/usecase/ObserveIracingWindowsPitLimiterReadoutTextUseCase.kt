package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsPitLimiterPreferencesRepository

public class ObserveIracingWindowsPitLimiterReadoutTextUseCase(
    private val repository: IracingWindowsPitLimiterPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
