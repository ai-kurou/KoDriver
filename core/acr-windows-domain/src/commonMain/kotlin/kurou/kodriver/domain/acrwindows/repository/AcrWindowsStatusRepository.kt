package kurou.kodriver.domain.acrwindows.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData

public interface AcrWindowsStatusRepository {
    public fun statusStream(): Flow<AcrWindowsStatusData>
}
