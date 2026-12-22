package kurou.kodriver.core.iracingwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.iracingwindowsdata.datasource.IracingWindowsSharedMemorySource
import kurou.kodriver.core.iracingwindowsdata.mapper.IracingWindowsMapper
import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsLayoutParser
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository

internal class IracingWindowsTelemetryRepositoryImpl(
    source: IracingWindowsSharedMemorySource,
) : IracingWindowsTelemetryRepository {
    // パーサは状態（変数表）を持つので、この Repository 専用の1つを使う。変換は購読の数によらず1回だけ行われる。
    private val parser = IracingWindowsLayoutParser()
    private val telemetryFlow =
        source.sharedMappedFlow { buffer -> parser.parse(buffer)?.let(IracingWindowsMapper::mapTelemetry) }

    override fun telemetryStream(): Flow<IracingWindowsTelemetryData> = telemetryFlow
}
