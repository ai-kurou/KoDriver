package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration.Companion.milliseconds

/**
 * 同一値も送るエンドポイントの、送信間隔の下限。
 * 共有メモリの読み取り間隔を短くしても、1接続・1エンドポイントあたり毎秒10回までに抑える。
 */
private val ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL = 100.milliseconds

internal fun Route.aceWindowsRoutes(useCases: KoDriverServerUseCases) {
    telemetryWebSocket(
        KoDriverServerFeature.FUEL,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsFuel()
    }
    telemetryWebSocket(KoDriverServerFeature.FLAGS, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsFlag()
    }
    telemetryWebSocket(
        KoDriverServerFeature.STATUS,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsStatus()
    }
    telemetryWebSocket(
        KoDriverServerFeature.TYRE_CARCASS_TEMPERATURE,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsTyreCarcassTemperature()
    }
    telemetryWebSocket(
        KoDriverServerFeature.BRAKE_TEMPERATURE,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsBrakeTemperature()
    }
    telemetryWebSocket(KoDriverServerFeature.VEHICLE_APPROACH, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsVehicleApproach()
    }
    telemetryWebSocket(KoDriverServerFeature.MY_BEST_LAP, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsMyBestLap()
    }
    telemetryWebSocket(
        KoDriverServerFeature.REMAINING_FUEL_LAPS,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsRemainingFuelLaps()
    }
    telemetryWebSocket(
        KoDriverServerFeature.CAR_GAP,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsCarGap()
    }
    telemetryWebSocket(
        KoDriverServerFeature.OVERALL_POSITION,
        Simulator.AceWindows,
        distinct = false,
        minSendInterval = ACE_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.aceWindows.observeAceWindowsOverallPosition()
    }
    telemetryWebSocket(KoDriverServerFeature.FFB_CLIPPING, Simulator.AceWindows) {
        useCases.aceWindows.observeAceWindowsFfbClipping()
    }
}
