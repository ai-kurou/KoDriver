package kurou.kodriver.core.acrwindowsdata.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kurou.kodriver.core.acrwindowsdata.FakeSharedMemoryReader
import kurou.kodriver.core.acrwindowsdata.acrBuffer
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemoryBlock
import kurou.kodriver.core.acrwindowsdata.datasource.AcrWindowsSharedMemorySource
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStageProgressData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrWindowsRepositoryImplTest {
    private fun makeSource(block: AcrWindowsSharedMemoryBlock) =
        AcrWindowsSharedMemorySource(
            block = block,
            scope = CoroutineScope(SupervisorJob()),
            readerFactory = { _, _ ->
                FakeSharedMemoryReader(
                    buffer =
                        acrBuffer().apply {
                            putInt(4, 2)
                            putFloat(88, 30f)
                        },
                )
            },
        )

    @Test
    fun `車両の Repository は Physics を変換して配信し接続状態を返す`() =
        runBlocking {
            val repository = AcrWindowsVehicleRepositoryImpl(makeSource(AcrWindowsSharedMemoryBlock.PHYSICS))

            assertEquals(true, repository.vehicleStream().first().isActive)
            assertEquals(true, repository.isConnected())
        }

    @Test
    fun `状態の Repository は Graphics を変換して配信する`() =
        runBlocking {
            val repository = AcrWindowsStatusRepositoryImpl(makeSource(AcrWindowsSharedMemoryBlock.GRAPHICS))

            assertEquals(AcrWindowsStatusType.LIVE, repository.statusStream().first().status)
        }

    @Test
    fun `ステージ進捗の Repository は Graphics の走行距離と Static のステージ長を合わせて配信する`() =
        runBlocking {
            val repository =
                AcrWindowsStageProgressRepositoryImpl(
                    graphicsSource = makeSource(AcrWindowsSharedMemoryBlock.GRAPHICS),
                    staticSource = makeSource(AcrWindowsSharedMemoryBlock.STATIC),
                )

            assertEquals(
                AcrWindowsStageProgressData(distanceTraveledMeters = 0f, stageLengthMeters = 0f),
                repository.stageProgressStream().first(),
            )
        }
}
