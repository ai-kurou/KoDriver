package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWheelDoubleField
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearRepository
import java.nio.ByteBuffer

internal class LmuWindowsTyreWearRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsTyreWearRepository {
    override fun tyreWearStream(): Flow<LmuWindowsTyreWearData> =
        source.telemetryBufferFlow.mapNotNull { readTyreWear(it) }.convertOnDefaultDispatcher()

    private fun readTyreWear(buffer: ByteBuffer): LmuWindowsTyreWearData? {
        val vehicleBase = LmuWindowsMapper.findPlayerVehicleBase(buffer) ?: return null
        val wheels =
            LmuWindowsMapper
                .readWheelDoubles(buffer, vehicleBase, LmuWheelDoubleField.WEAR)
                .mapValues { (_, fraction) -> LmuWindowsTyreWearRatio(fraction) }
        return LmuWindowsTyreWearData(wheels)
    }
}
