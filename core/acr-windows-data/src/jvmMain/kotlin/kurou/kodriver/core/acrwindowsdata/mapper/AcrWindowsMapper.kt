package kurou.kodriver.core.acrwindowsdata.mapper

import kurou.kodriver.core.acrwindowsdata.datasource.STATIC_TRACK_SPLINE_LENGTH_OFFSET
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusData
import kurou.kodriver.domain.acrwindows.model.AcrWindowsStatusType
import kurou.kodriver.domain.acrwindows.model.AcrWindowsVehicleData
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.KPA_PER_PSI
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.WheelIndex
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
    private const val OFF_PHYSICS_BRAKE_TEMP_FL = 348
    private const val OFF_GRAPHICS_STATUS = 4
    private const val OFF_GRAPHICS_DISTANCE_TRAVELED = 156

    // ホイールごとの値は FL, FR, RL, RR の順に float が並ぶ（WheelIndex の宣言順と同じ）。
    private const val WHEEL_VALUE_STRIDE = 4
    private const val KELVIN_OFFSET = 273.15f

    // 生値は 0=R, 1=N, 2以上=前進ギア。
    private const val NEUTRAL_RAW_GEAR = 1

    private val INACTIVE_VEHICLE =
        AcrWindowsVehicleData(
            isActive = false,
            speedKmh = 0f,
            engineRpm = 0,
            gear = 0,
            brakeTemperatures = emptyMap(),
            tyrePressures = emptyMap(),
        )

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
                brakeTemperatures =
                    physics.getWheelValues(OFF_PHYSICS_BRAKE_TEMP_FL) { CelsiusReading(it - KELVIN_OFFSET) },
                tyrePressures =
                    physics.getWheelValues(OFF_PHYSICS_WHEELS_PRESSURE_FL) { PressureKpa(it * KPA_PER_PSI) },
            )
        }

    private fun <T> ByteBuffer.getWheelValues(
        offset: Int,
        convert: (Float) -> T,
    ): Map<WheelIndex, T> =
        WheelIndex.entries.associateWith { convert(getFloat(offset + it.ordinal * WHEEL_VALUE_STRIDE)) }

    fun mapStatus(graphics: ByteBuffer): AcrWindowsStatusData =
        AcrWindowsStatusData(AcrWindowsStatusType.fromRaw(graphics.getInt(OFF_GRAPHICS_STATUS)))

    fun mapDistanceTraveled(graphics: ByteBuffer): Float = graphics.getFloat(OFF_GRAPHICS_DISTANCE_TRAVELED)

    fun mapStageLength(static: ByteBuffer): Float = static.getFloat(STATIC_TRACK_SPLINE_LENGTH_OFFSET)
}
