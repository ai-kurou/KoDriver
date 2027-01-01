package kurou.kodriver.core.lmuwindowsdata.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kurou.kodriver.core.lmuwindowsdata.datasource.LmuWindowsSharedMemorySource
import kurou.kodriver.core.windowssharedmemory.datasource.convertOnDefaultDispatcher
import kurou.kodriver.domain.lmuwindows.model.FinishStatus
import kurou.kodriver.domain.lmuwindows.model.LMU_WINDOWS_MAX_SCORING_VEHICLES
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagRepository
import java.nio.ByteBuffer

internal class LmuWindowsFlagRepositoryImpl(
    private val source: LmuWindowsSharedMemorySource,
) : LmuWindowsFlagRepository {
    override fun flagStream(): Flow<LmuWindowsRaceFlagsData> =
        source.scoringBufferFlow
            .mapNotNull {
                readFlags(it)
            }.convertOnDefaultDispatcher()

    private fun readFlags(buffer: ByteBuffer): LmuWindowsRaceFlagsData? {
        val vehicleCount = buffer.getInt(SCORING_BASE + OFF_NUM_VEHICLES).coerceIn(0, LMU_WINDOWS_MAX_SCORING_VEHICLES)
        val playerVehicleBase = findPlayerVehicleBase(buffer, vehicleCount) ?: return null

        return LmuWindowsRaceFlagsData(
            gamePhase = SessionPhase.fromRaw(buffer[SCORING_BASE + OFF_GAME_PHASE].toInt() and 0xFF),
            yellowFlagState = SessionYellowFlagState.fromRaw(buffer[SCORING_BASE + OFF_YELLOW_FLAG_STATE].toInt()),
            sectorFlags =
                listOf(
                    SectorFlagState.fromRaw(buffer[SCORING_BASE + OFF_SECTOR_FLAGS].toInt()),
                    SectorFlagState.fromRaw(buffer[SCORING_BASE + OFF_SECTOR_FLAGS + 1].toInt()),
                    SectorFlagState.fromRaw(buffer[SCORING_BASE + OFF_SECTOR_FLAGS + 2].toInt()),
                ),
            playerFlag = PrimaryFlag.fromRaw(buffer[playerVehicleBase + OFF_PLAYER_FLAG].toInt() and 0xFF),
            playerUnderYellow = buffer[playerVehicleBase + OFF_PLAYER_UNDER_YELLOW].toInt() != 0,
            playerFinishStatus = FinishStatus.fromRaw(buffer[playerVehicleBase + OFF_PLAYER_FINISH_STATUS].toInt()),
        )
    }

    private fun findPlayerVehicleBase(
        buffer: ByteBuffer,
        vehicleCount: Int,
    ): Int? {
        for (index in 0 until vehicleCount) {
            val vehicleBase = VEHICLE_SCORING_BASE + index * VEHICLE_SCORING_STRIDE
            if (buffer[vehicleBase + OFF_IS_PLAYER].toInt() != 0) {
                return vehicleBase
            }
        }
        return null
    }

    companion object {
        private const val SCORING_BASE = 1_632
        private const val VEHICLE_SCORING_BASE = 2_192
        private const val VEHICLE_SCORING_STRIDE = 584

        private const val OFF_NUM_VEHICLES = 104
        private const val OFF_GAME_PHASE = 108
        private const val OFF_YELLOW_FLAG_STATE = 109
        private const val OFF_SECTOR_FLAGS = 110

        private const val OFF_PLAYER_FINISH_STATUS = 103
        private const val OFF_IS_PLAYER = 196
        private const val OFF_PLAYER_FLAG = 504
        private const val OFF_PLAYER_UNDER_YELLOW = 505
    }
}
