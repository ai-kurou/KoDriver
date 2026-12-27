package kurou.kodriver.core.websocketclient

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import io.sentry.Sentry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import java.io.EOFException
import java.net.ConnectException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * KoDriver サーバーの WebSocket エンドポイントへ接続し、テキストフレームを [decode] で
 * デシリアライズして emit する再接続付き [Flow] を生成する。
 *
 * デコード失敗（不正な JSON）はフレーム単位でスキップして次のフレームを待つ。配信形式が合わない間は
 * 失敗が続くため、デコード失敗の Sentry への送信は、返す [Flow] の収集ごとに最初の1件だけとする
 * （再接続やデコード成功の後も再送しない）。接続失敗・切断は
 * [retryDelayMs] 待機後にリトライする。接続拒否・タイムアウト・名前解決失敗・ソケット切断・
 * 接続中の EOF（サーバー側の切断）、存在しないエンドポイントの HTTP ハンドシェイク 404 による
 * 想定内のネットワーク利用不可は Sentry へ送信せず、それ以外の接続の失敗は発生のたびに送信する。
 * 下流（collector）が投げた例外は通信失敗として扱わず、そのまま再送出する（Flow の例外透過性）。
 */
public fun <T> HttpClient.webSocketFlow(
    host: String,
    port: Int,
    path: String,
    retryDelayMs: Long,
    decode: (String) -> T,
    captureException: (Throwable) -> Unit = { Sentry.captureException(it) },
): Flow<T> =
    flow {
        var decodeFailureReported = false
        val reportDecodeFailure: (Throwable) -> Unit = {
            if (!decodeFailureReported) {
                decodeFailureReported = true
                captureException(it)
            }
        }
        while (true) {
            connectOnce(this, host, port, path, decode, captureException, reportDecodeFailure)
            delay(retryDelayMs)
        }
    }

private suspend fun <T> HttpClient.connectOnce(
    collector: FlowCollector<T>,
    host: String,
    port: Int,
    path: String,
    decode: (String) -> T,
    captureException: (Throwable) -> Unit,
    reportDecodeFailure: (Throwable) -> Unit,
) {
    try {
        webSocket(host = host, port = port, path = path) {
            for (frame in incoming) {
                if (frame is Frame.Text) {
                    collector.emitDecoded(frame.readText(), decode, reportDecodeFailure)
                }
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: DownstreamException) {
        throw e.downstream
    } catch (e: Exception) {
        if (!e.isExpectedNetworkFailure()) {
            captureException(e)
        }
    }
}

private suspend fun <T> FlowCollector<T>.emitDecoded(
    text: String,
    decode: (String) -> T,
    reportDecodeFailure: (Throwable) -> Unit,
) {
    val value =
        try {
            decode(text)
        } catch (e: SerializationException) {
            reportDecodeFailure(e)
            return
        }
    try {
        emit(value)
    } catch (e: CancellationException) {
        throw e
    } catch (
        // 下流の失敗は Error を含めて通信失敗と区別して運ぶ
        @Suppress("TooGenericExceptionCaught") e: Throwable,
    ) {
        throw DownstreamException(e)
    }
}

/** 下流の例外を通信失敗と区別して [connectOnce] の外へ運ぶための包み。 */
private class DownstreamException(
    val downstream: Throwable,
) : Exception(downstream)

internal fun Throwable.isExpectedNetworkFailure(): Boolean =
    this is SocketTimeoutException ||
        this is ConnectException ||
        this is UnknownHostException ||
        this is SocketException ||
        this is EOFException ||
        isMissingWebSocketEndpoint()

// OkHttp のハンドシェイク失敗は構造化された HTTP ステータスを持たない ProtocolException になる。
// reason phrase はサーバーごとに異なるため、例外型・文言全体・ステータスコードを限定する。
private fun Throwable.isMissingWebSocketEndpoint(): Boolean =
    this is ProtocolException && message?.matches(MISSING_WEB_SOCKET_ENDPOINT_MESSAGE) == true

private val MISSING_WEB_SOCKET_ENDPOINT_MESSAGE =
    Regex("""Expected HTTP 101 response but was '404 [^\r\n]*'""")
