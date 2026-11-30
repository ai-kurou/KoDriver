package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.lmuwindowsdata.mapper.LmuWindowsMapper
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassRepository
import java.nio.ByteBuffer

internal class LmuWindowsVehicleClassRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsVehicleClassRepository {
    // Narrator・UseCase 等が同時に購読するため、Scoring 更新ごとの変換結果を共有する。
    private val vehicleClass: Flow<LmuWindowsVehicleClassData> =
        source.sharedScoringMappedFlow { buffer -> readVehicleClass(buffer) }

    // プレイヤー車両が Scoring から見つからない間も空文字列を emit し続ける（mapNotNull で
    // フィルタすると、Narrator や LmuWindowsDebugStateDetailViewModel の combine が他の必須ソースと
    // 合わせて一度も発火しなくなるため）。
    override fun vehicleClassStream(): Flow<LmuWindowsVehicleClassData> = vehicleClass

    private fun readVehicleClass(buffer: ByteBuffer): LmuWindowsVehicleClassData {
        val vehicleScoringBase =
            LmuWindowsMapper.findPlayerVehicleScoringBase(buffer)
                ?: return LmuWindowsVehicleClassData.fromRawValue(raw = "")
        val name = LmuWindowsMapper.readVehicleClassName(buffer, vehicleScoringBase)
        return LmuWindowsVehicleClassData.fromRawValue(name)
    }
}
