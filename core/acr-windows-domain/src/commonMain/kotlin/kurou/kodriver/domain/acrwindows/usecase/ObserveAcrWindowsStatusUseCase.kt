package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository

public class ObserveAcrWindowsStatusUseCase(
    private val repository: AcrWindowsStatusRepository,
) {
    public operator fun invoke(): Flow<AcrWindowsStatusData> = repository.statusStream()
}
