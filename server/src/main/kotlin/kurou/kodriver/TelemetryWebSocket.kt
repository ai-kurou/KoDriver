package kurou.kodriver

import io.ktor.http.HttpHeaders
import io.ktor.server.request.header
import io.ktor.server.routing.Route
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.close
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transform
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer
import kurou.kodriver.domain.model.KoDriverServerFeature
import kurou.kodriver.domain.model.Simulator
import kotlin.time.Duration

/**
 * [feature] / [simulator] から求まる WebSocket パスへ、[flow] が返す Flow を JSON として配信する。
 *
 * 既定では同一値の連続送信を抑制する。受信側が値の変化ではなく到着自体を契機に状態を組み立てる
 * エンドポイント（車両クラスの受信順に依存するブレーキ摩耗など）は、[distinct] を false にして毎回送信する。
 *
 * [minSendInterval] を指定すると、接続ごとの送信間隔に下限を設ける（[limitSendRate]）。
 *
 * 接続ごとに独立した Flow を生成する（cold flow）ため、[flow] は毎回呼び出す関数として受け取る。
 * ここで固定の `Flow<T>` を受け取ると、複数クライアントが同一の Flow インスタンスを共有してしまう。
 *
 * WebSocket はブラウザの CORS（Same-Origin Policy）の対象外のため、`Origin` ヘッダを検証しないと
 * LAN 内の別端末で開かれた悪意あるページの JavaScript から接続され、走行中のテレメトリ情報を
 * 読み取られる恐れがある（CSWSH: Cross-Site WebSocket Hijacking）。ブラウザ以外のクライアント
 * （Android アプリ等）は通常 `Origin` ヘッダを送らないため、`Origin` ヘッダを持つ接続のみ拒否する。
 */
internal inline fun <reified T> Route.telemetryWebSocket(
    feature: KoDriverServerFeature,
    simulator: Simulator,
    distinct: Boolean = true,
    minSendInterval: Duration = Duration.ZERO,
    noinline flow: () -> Flow<T>,
) {
    telemetryWebSocketRoute(feature, simulator, distinct, minSendInterval, serializer<T>(), flow)
}

/**
 * [telemetryWebSocket] の本体。`inline` にすると呼び出し元ごとに分岐がコピーされ、Kover の分岐カバレッジが
 * コピーごとに集計されてしまうため、分岐ロジックはこの非 inline 関数に集約する。
 */
internal fun <T> Route.telemetryWebSocketRoute(
    feature: KoDriverServerFeature,
    simulator: Simulator,
    distinct: Boolean,
    minSendInterval: Duration,
    serializer: KSerializer<T>,
    flow: () -> Flow<T>,
) {
    webSocket(feature.webSocketPath(simulator)) {
        if (call.request.header(HttpHeaders.Origin) != null) {
            close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Origin header is not allowed"))
            return@webSocket
        }
        flow()
            .let { if (distinct) it.distinctUntilChanged() else it }
            .let { if (minSendInterval.isPositive()) it.limitSendRate(minSendInterval) else it }
            .let { sendJsonMessages(it, serializer) }
    }
}

/**
 * 値を流す間隔を [minInterval] 以上に空ける。最初の値はすぐに流し、待機中に届いた値は最新の1件だけを残す。
 * 古い値は捨てるが、最後に届いた値は必ず流す（`sample` と違い、更新が止まる直前の値も失わない）。
 */
internal fun <T> Flow<T>.limitSendRate(minInterval: Duration): Flow<T> =
    conflate().transform { value ->
        emit(value)
        delay(minInterval)
    }
