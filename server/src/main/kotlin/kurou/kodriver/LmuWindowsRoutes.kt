package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration.Companion.milliseconds

/**
 * 共有メモリのフレーム更新（頻度は読み取り間隔の設定で変わる）のたびに同一値も送るエンドポイントの、送信間隔の下限。
 * 1接続・1エンドポイントあたり毎秒10回までに抑える。
 */
private val LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL = 100.milliseconds

internal fun Route.lmuWindowsRoutes(useCases: KoDriverServerUseCases) {
    telemetryWebSocket(
        KoDriverServerFeature.TELEMETRY,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindows()
    }
    telemetryWebSocket(KoDriverServerFeature.FLAGS, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsRaceFlags()
    }
    telemetryWebSocket(KoDriverServerFeature.VEHICLE_APPROACH, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsNearbyVehicles()
    }
    telemetryWebSocket(KoDriverServerFeature.DAMAGE, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsVehicleDamage()
    }
    telemetryWebSocket(
        KoDriverServerFeature.TYRE_CARCASS_TEMPERATURE,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsTyreCarcassTemperature()
    }
    telemetryWebSocket(
        KoDriverServerFeature.BRAKE_TEMPERATURE,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsBrakeTemperature()
    }
    telemetryWebSocket(KoDriverServerFeature.VEHICLE_CLASS, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsVehicleClass()
    }
    telemetryWebSocket(
        KoDriverServerFeature.TYRE_WEAR,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsTyreWear()
    }
    telemetryWebSocket(
        KoDriverServerFeature.VIRTUAL_ENERGY,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsVirtualEnergy()
    }
    telemetryWebSocket(KoDriverServerFeature.PIT_STATUS, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsPitStatus()
    }
    telemetryWebSocket(KoDriverServerFeature.BRAKE_WEAR, Simulator.LmuWindows, distinct = false) {
        useCases.lmuWindows.observeLmuWindowsBrakeWear()
    }
    telemetryWebSocket(KoDriverServerFeature.TYRE_DETACHED, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsTyreDetached()
    }
    telemetryWebSocket(
        KoDriverServerFeature.CAR_GAP,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsCarGap()
    }
    telemetryWebSocket(
        KoDriverServerFeature.CLASS_CAR_GAP,
        Simulator.LmuWindows,
        distinct = false,
        minSendInterval = LMU_CONTINUOUS_TELEMETRY_MIN_SEND_INTERVAL,
    ) {
        useCases.lmuWindows.observeLmuWindowsClassCarGap()
    }
    telemetryWebSocket(KoDriverServerFeature.FFB_CLIPPING, Simulator.LmuWindows) {
        useCases.lmuWindows.observeLmuWindowsFfbClipping()
    }
}
