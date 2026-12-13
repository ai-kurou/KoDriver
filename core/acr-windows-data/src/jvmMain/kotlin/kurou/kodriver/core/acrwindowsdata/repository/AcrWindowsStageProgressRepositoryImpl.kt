package kurou.kodriver.core.acrwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemorySource
import kurou.kodriver.core.acrwindowsdata.mapper.AcrWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository

/** 走行距離は Graphics、ステージ長は Static から読み取り、どちらも届いたあとは片方の更新ごとに配信する。 */
internal class AcrWindowsStageProgressRepositoryImpl(
    private val graphicsSource: AcrWindowsSharedMemorySource,
    private val staticSource: AcrWindowsSharedMemorySource,
) : AcrWindowsStageProgressRepository {
    override fun stageProgressStream(): Flow<AcrWindowsStageProgressData> =
        combine(
            graphicsSource.bufferFlow.map(AcrWindowsMapper::mapDistanceTraveled),
            staticSource.bufferFlow.map(AcrWindowsMapper::mapStageLength),
        ) { distance, length -> AcrWindowsStageProgressData(distance, length) }
            .convertOnDefaultDispatcher()
}
