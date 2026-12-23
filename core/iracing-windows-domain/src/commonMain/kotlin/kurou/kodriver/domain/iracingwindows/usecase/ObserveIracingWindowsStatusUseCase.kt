package kurou.kodriver.domain.iracingwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository

public class ObserveIracingWindowsStatusUseCase(
    private val repository: IracingWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<IracingWindowsStatusData> = repository.statusStream()
}
