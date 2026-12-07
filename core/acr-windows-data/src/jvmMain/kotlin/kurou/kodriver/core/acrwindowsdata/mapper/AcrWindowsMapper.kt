package kurou.kodriver.core.acrwindowsdata.mapper

import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import java.nio.ByteBuffer

/**
 * ACR の共有メモリの ByteBuffer をドメインモデルに変換する。
 * オフセットは `docs/acr-windows-telemetry.md` を参照（実機での確認は未実施）。
 */
internal object AcrWindowsMapper {
    private const val OFF_PHYSICS_GEAR = 16
    private const val OFF_PHYSICS_RPMS = 20
    private const val OFF_PHYSICS_SPEED_KMH = 28
    private const val OFF_PHYSICS_WHEELS_PRESSURE_FL = 88
    private const val OFF_GRAPHICS_STATUS = 4

    // 生値は 0=R, 1=N, 2以上=前進ギア。
    private const val NEUTRAL_RAW_GEAR = 1

    private val INACTIVE_VEHICLE = AcrWindowsVehicleData(isActive = false, speedKmh = 0f, engineRpm = 0, gear = 0)

    // Physics が空（全 0）の間も packetId は進むため、走行中は 0 にならない空気圧で判定する。
    fun mapVehicle(physics: ByteBuffer): AcrWindowsVehicleData =
        if (physics.getFloat(OFF_PHYSICS_WHEELS_PRESSURE_FL) == 0f) {
            INACTIVE_VEHICLE
        } else {
            AcrWindowsVehicleData(
                isActive = true,
                speedKmh = physics.getFloat(OFF_PHYSICS_SPEED_KMH),
                engineRpm = physics.getInt(OFF_PHYSICS_RPMS),
                gear = physics.getInt(OFF_PHYSICS_GEAR) - NEUTRAL_RAW_GEAR,
            )
        }

    fun mapStatus(graphics: ByteBuffer): AcrWindowsStatusData =
        AcrWindowsStatusData(AcrWindowsStatusType.fromRaw(graphics.getInt(OFF_GRAPHICS_STATUS)))
}
