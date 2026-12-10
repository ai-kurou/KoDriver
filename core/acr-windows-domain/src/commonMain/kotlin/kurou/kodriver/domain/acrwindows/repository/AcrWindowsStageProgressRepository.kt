package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData

public interface AcrWindowsStageProgressRepository {
    public fun stageProgressStream(): Flow<AcrWindowsStageProgressData>
}
