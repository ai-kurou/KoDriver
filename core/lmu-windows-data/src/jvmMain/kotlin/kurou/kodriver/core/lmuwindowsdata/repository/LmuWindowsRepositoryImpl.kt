package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository

internal class LmuWindowsRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsRepository {
    // Narrator・受信監視・サーバーが同時に購読するため、変換結果を共有する。
    private val telemetry: Flow<LmuWindowsTelemetryData> = source.sharedMappedFlow(LmuWindowsMapper::map)

    override fun telemetryStream(): Flow<LmuWindowsTelemetryData> = telemetry

    override suspend fun isConnected(): Boolean = source.isConnected()

    override suspend fun disconnect() = source.disconnect()
}
