package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration.Companion.milliseconds

/**
 * 車両の状態は共有メモリのフレーム更新（最大で毎秒40回）のたびに同一値も送るため、送信間隔に下限を設ける。
 * 1接続あたり毎秒10回までに抑える。
 */
private val ACR_VEHICLE_MIN_SEND_INTERVAL = 100.milliseconds

internal fun Route.acrWindowsRoutes(useCases: KoDriverServerUseCases) {
    telemetryWebSocket(
        KoDriverServerFeature.VEHICLE,
        Simulator.AcrWindows,
        distinct = false,
        minSendInterval = ACR_VEHICLE_MIN_SEND_INTERVAL,
    ) {
        useCases.acrWindows.observeAcrWindowsVehicle()
    }
    telemetryWebSocket(KoDriverServerFeature.STATUS, Simulator.AcrWindows, distinct = false) {
        useCases.acrWindows.observeAcrWindowsStatus()
    }
}
