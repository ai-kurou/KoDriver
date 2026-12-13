package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWheelDoubleField
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.model.CelsiusReading
import java.nio.ByteBuffer

internal class LmuWindowsTyreCarcassTemperatureRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsTyreCarcassTemperatureRepository {
    override fun tyreCarcassTemperatureStream(): Flow<LmuWindowsTyreCarcassTemperatureData> =
        source.telemetryBufferFlow.mapNotNull { readTyreCarcassTemperature(it) }.convertOnDefaultDispatcher()

    private fun readTyreCarcassTemperature(buffer: ByteBuffer): LmuWindowsTyreCarcassTemperatureData? {
        val vehicleBase = LmuWindowsMapper.findPlayerVehicleBase(buffer) ?: return null
        val wheels =
            LmuWindowsMapper
                .readWheelDoubles(buffer, vehicleBase, LmuWheelDoubleField.CARCASS_TEMPERATURE)
                .mapValues { (_, kelvin) -> CelsiusReading((kelvin - KELVIN_OFFSET).toFloat()) }
        return LmuWindowsTyreCarcassTemperatureData(wheels)
    }

    private companion object {
        const val KELVIN_OFFSET = 273.15
    }
}
