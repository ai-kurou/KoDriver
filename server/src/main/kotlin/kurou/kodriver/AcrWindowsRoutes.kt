package kurou.kodriver

import io.ktor.server.routing.Route
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration.Companion.milliseconds

/**
 * 車両の状態は共有メモリのフレーム更新（頻度は読み取り間隔の設定で変わる）のたびに同一値も送るため、送信間隔に下限を設ける。
 * 1接続あたり毎秒10回までに抑える。
 */
private val ACR_VEHICLE_MIN_SEND_INTERVAL = 100.milliseconds

/** ステージ進捗も共有メモリの更新ごとに送るため、車両の状態と同じ下限を設ける。 */
private val ACR_STAGE_PROGRESS_MIN_SEND_INTERVAL = 100.milliseconds

internal fun Route.acrWindowsRoutes(useCases: KoDriverServerUseCases) {
    telemetryWebSocket(
        KoDriverServerFeature.VEHICLE,
        Simulator.AcrWindows,
        distinct = false,
        minSendInterval = ACR_VEHICLE_MIN_SEND_INTERVAL,
    ) {
        useCases.acrWindows.observeAcrWindowsVehicle()
    }
    // 受信側は受信から5秒以内を有効とみなすため、停車中も途切れないよう同一値も送る。
    telemetryWebSocket(
        KoDriverServerFeature.STAGE_PROGRESS,
        Simulator.AcrWindows,
        distinct = false,
        minSendInterval = ACR_STAGE_PROGRESS_MIN_SEND_INTERVAL,
    ) {
        useCases.acrWindows.observeAcrWindowsStageProgress()
    }
    telemetryWebSocket(KoDriverServerFeature.STATUS, Simulator.AcrWindows, distinct = false) {
        useCases.acrWindows.observeAcrWindowsStatus()
    }
}
