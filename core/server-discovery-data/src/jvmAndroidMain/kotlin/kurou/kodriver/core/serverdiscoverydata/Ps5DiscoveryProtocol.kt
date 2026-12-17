package kurou.kodriver.core.serverdiscoverydata

import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus

/** PS5 が Remote Play の探索用に待ち受ける UDP ポート。PS4 の 987 とは異なる。 */
internal const val PS5_DISCOVERY_PORT: Int = 9302

private const val PS5_DISCOVERY_PROTOCOL_VERSION = "00030010"
private const val PS5_RESPONSE_PROTOCOL = "HTTP/1.1"
private const val PS5_HOST_TYPE = "PS5"
private const val STATUS_CODE_READY = 200
private const val STATUS_CODE_STANDBY = 620

/** PS5 の探索要求。`SRCH * HTTP/1.1` に探索プロトコルのバージョンを添える。 */
internal val PS5_DISCOVERY_REQUEST: ByteArray =
    buildString {
        append("SRCH * HTTP/1.1\n")
        append("device-discovery-protocol-version:$PS5_DISCOVERY_PROTOCOL_VERSION\n")
    }.toByteArray(Charsets.US_ASCII)

/**
 * PS5 の探索応答を [DiscoveredConsole] に変換する。
 *
 * 1行目は `HTTP/1.1 200 Ok`（起動中）または `HTTP/1.1 620 Server Standby`（スタンバイ）、
 * 2行目以降は `key:value` 形式。PS5 以外（PS4 など）の応答や、解釈できない応答は null を返す。
 */
internal fun parsePs5DiscoveryResponse(
    text: String,
    senderAddress: String,
): DiscoveredConsole? {
    val lines = text.lines()
    // lines() は空文字列でも要素を1つ返すため、先頭行は必ず存在する
    val statusTokens = lines.first().trim().split(' ')
    val isHttpResponse = statusTokens.first() == PS5_RESPONSE_PROTOCOL
    val statusCode = if (isHttpResponse) statusTokens.getOrNull(1)?.toIntOrNull() else null
    val status =
        when (statusCode) {
            STATUS_CODE_READY -> DiscoveredConsoleStatus.Ready
            STATUS_CODE_STANDBY -> DiscoveredConsoleStatus.Standby
            else -> return null
        }
    val fields =
        lines
            .drop(1)
            .mapNotNull { line ->
                val separator = line.indexOf(':')
                if (separator < 0) null else line.substring(0, separator).trim() to line.substring(separator + 1).trim()
            }.toMap()
    if (fields["host-type"] != PS5_HOST_TYPE) return null
    return DiscoveredConsole(
        hostName = fields["host-name"].orEmpty().ifEmpty { senderAddress },
        ipAddress = senderAddress,
        status = status,
    )
}
