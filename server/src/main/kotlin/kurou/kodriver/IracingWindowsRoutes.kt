package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration.Companion.milliseconds

/**
 * iRacing は 60Hz で更新され、受信側のポーリング（25ms）でも毎秒最大40回の同一値を送ることになるため、
 * 状態もテレメトリも送信間隔に下限を設ける。1接続あたり毎秒10回までに抑える。
 */
private val IRACING_MIN_SEND_INTERVAL = 100.milliseconds

internal fun Route.iracingWindowsRoutes(useCases: KoDriverServerUseCases) {
    // 受信側は受信から一定時間内を有効とみなすため、停車中・停止中も途切れないよう同一値も送る。
    telemetryWebSocket(
        KoDriverServerFeature.STATUS,
        Simulator.IracingWindows,
        distinct = false,
        minSendInterval = IRACING_MIN_SEND_INTERVAL,
    ) {
        useCases.iracingWindows.observeIracingWindowsStatus()
    }
    telemetryWebSocket(
        KoDriverServerFeature.TELEMETRY,
        Simulator.IracingWindows,
        distinct = false,
        minSendInterval = IRACING_MIN_SEND_INTERVAL,
    ) {
        useCases.iracingWindows.observeIracingWindowsTelemetry()
    }
}
