package kurou.kodriver.domain.acrwindows.usecase

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository

public class ObserveAcrWindowsStageProgressUseCase(
    private val repository: AcrWindowsStageProgressRepository,
) {
    public operator fun invoke(): Flow<AcrWindowsStageProgressData> = repository.stageProgressStream()
}
