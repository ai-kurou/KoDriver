package kurou.kodriver.core.acrwindowsdata

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository

/** ステージ進捗を受け取れない環境（Windows 以外・Android）で使う、何も流さない Repository。 */
internal class NoOpAcrWindowsStageProgressRepository : AcrWindowsStageProgressRepository {
    override fun stageProgressStream(): Flow<AcrWindowsStageProgressData> = emptyFlow()
}
