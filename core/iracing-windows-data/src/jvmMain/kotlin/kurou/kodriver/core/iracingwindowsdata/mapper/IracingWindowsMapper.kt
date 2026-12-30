package kurou.kodriver.core.iracingwindowsdata.mapper

import kurou.kodriver.core.iracingwindowsdata.parser.IracingWindowsFrame
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsCarLeftRight
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsSessionState
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsStatusData
import kurou.kodriver.domain.iracingwindows.model.IracingWindowsTelemetryData

/**
 * パーサが読んだ iRacing の共有メモリをドメインモデルに変換する。
 * 変数が見つからない・型が違う場合は、型ごとの初期値（false・0）にする（iRacing のバージョンで変数が増減するため）。
 */
internal object IracingWindowsMapper {
    private const val VAR_SESSION_STATE = "SessionState"
    private const val VAR_IS_ON_TRACK = "IsOnTrack"
    private const val VAR_IS_IN_GARAGE = "IsInGarage"
    private const val VAR_ON_PIT_ROAD = "OnPitRoad"
    private const val VAR_SESSION_FLAGS = "SessionFlags"
    private const val VAR_CAR_LEFT_RIGHT = "CarLeftRight"
    private const val VAR_ENGINE_WARNINGS = "EngineWarnings"
    private const val VAR_MY_INCIDENT_COUNT = "PlayerCarMyIncidentCount"
    private const val VAR_DRIVER_INCIDENT_COUNT = "PlayerCarDriverIncidentCount"
    private const val VAR_TEAM_INCIDENT_COUNT = "PlayerCarTeamIncidentCount"
    private const val VAR_SPEED = "Speed"
    private const val VAR_RPM = "RPM"
    private const val VAR_GEAR = "Gear"
    private const val VAR_LAP = "Lap"
    private const val VAR_LAP_COMPLETED = "LapCompleted"
    private const val VAR_LAST_LAP_TIME = "LapLastLapTime"
    private const val VAR_BEST_LAP_TIME = "LapBestLapTime"
    private const val VAR_FUEL_LEVEL = "FuelLevel"
    private const val VAR_FUEL_LEVEL_PCT = "FuelLevelPct"
    private const val VAR_STEERING_WHEEL_PCT_TORQUE = "SteeringWheelPctTorque"

    fun mapStatus(frame: IracingWindowsFrame): IracingWindowsStatusData =
        IracingWindowsStatusData(
            isConnected = frame.header.isConnected,
            tickCount = frame.header.latestVarBuf.tickCount,
            sessionState = IracingWindowsSessionState.fromRaw(frame.getInt(VAR_SESSION_STATE) ?: 0),
            isOnTrack = frame.getBoolean(VAR_IS_ON_TRACK) ?: false,
            isInGarage = frame.getBoolean(VAR_IS_IN_GARAGE) ?: false,
            onPitRoad = frame.getBoolean(VAR_ON_PIT_ROAD) ?: false,
            sessionFlags = frame.getBitField(VAR_SESSION_FLAGS) ?: 0,
            carLeftRight = IracingWindowsCarLeftRight.fromRaw(frame.getInt(VAR_CAR_LEFT_RIGHT) ?: 0),
            engineWarnings = frame.getBitField(VAR_ENGINE_WARNINGS) ?: 0,
            myIncidentCount = frame.getInt(VAR_MY_INCIDENT_COUNT) ?: 0,
            driverIncidentCount = frame.getInt(VAR_DRIVER_INCIDENT_COUNT) ?: 0,
            teamIncidentCount = frame.getInt(VAR_TEAM_INCIDENT_COUNT) ?: 0,
            speedMetersPerSecond = frame.getFloat(VAR_SPEED) ?: 0f,
        )

    fun mapTelemetry(frame: IracingWindowsFrame): IracingWindowsTelemetryData =
        IracingWindowsTelemetryData(
            speedMetersPerSecond = frame.getFloat(VAR_SPEED) ?: 0f,
            rpm = frame.getFloat(VAR_RPM) ?: 0f,
            gear = frame.getInt(VAR_GEAR) ?: 0,
            lap = frame.getInt(VAR_LAP) ?: 0,
            lapCompleted = frame.getInt(VAR_LAP_COMPLETED) ?: 0,
            lastLapTimeSeconds = frame.getFloat(VAR_LAST_LAP_TIME) ?: 0f,
            bestLapTimeSeconds = frame.getFloat(VAR_BEST_LAP_TIME) ?: 0f,
            fuelLevelLiters = frame.getFloat(VAR_FUEL_LEVEL) ?: 0f,
            fuelLevelPercent = frame.getFloat(VAR_FUEL_LEVEL_PCT) ?: 0f,
            steeringWheelPctTorque = frame.getFloat(VAR_STEERING_WHEEL_PCT_TORQUE) ?: 0f,
        )
}
