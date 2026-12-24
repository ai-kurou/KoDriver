package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsMyBestLapPreferencesRepository

public class ObserveIracingWindowsMyBestLapReadoutTextUseCase(
    private val repository: IracingWindowsMyBestLapPreferencesRepository,
) {
    public operator fun invoke(): Flow<String> = repository.observeReadoutText()
}
