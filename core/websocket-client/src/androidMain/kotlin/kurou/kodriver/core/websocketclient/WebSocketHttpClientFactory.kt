package kurou.kodriver.core.websocketclient

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.websocket.WebSockets
import java.util.concurrent.TimeUnit

/**
 * WebSocket ping 間隔（ミリ秒）。
 * Wi-Fi 瞬断などで TCP がサイレントに切れた（half-open になった）接続を検知するために使う。
 * pong がこの間隔内に返らないと OkHttp が接続を失敗として扱い、再接続できるようになる。
 */
internal const val WEB_SOCKET_PING_INTERVAL_MS: Long = 15_000L

/**
 * WebSocket 用の [HttpClient] を生成する。
 *
 * OkHttp エンジンでは Ktor プラグイン側の pingIntervalMillis は ping 送信に使われないため、
 * OkHttpClient 自体の pingInterval を設定する必要がある。
 */
public fun createWebSocketHttpClient(pingIntervalMs: Long = WEB_SOCKET_PING_INTERVAL_MS): HttpClient =
    HttpClient(OkHttp) {
        engine {
            config {
                pingInterval(pingIntervalMs, TimeUnit.MILLISECONDS)
            }
        }
        install(WebSockets)
    }
