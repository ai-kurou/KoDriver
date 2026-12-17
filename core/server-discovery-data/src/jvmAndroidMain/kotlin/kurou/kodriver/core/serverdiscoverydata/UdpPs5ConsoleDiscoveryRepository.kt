package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository
import java.io.IOException

/** 探索要求を送り続けて検索する時間。この時間が過ぎたら Flow を完了する。 */
internal const val PS5_DISCOVERY_DURATION_MS: Long = 5_000L

/** 応答を取りこぼさないよう、探索要求を再送する間隔。 */
internal const val PS5_DISCOVERY_RESEND_INTERVAL_MS: Long = 1_000L

/**
 * UDP ブロードキャストで LAN 内の PS5 を検出する。
 *
 * 同じ IPアドレスの応答は1件にまとめ、一覧が変わるたびに配信する。
 * ネットワークが使えずソケットを開けない・送れない場合は、見つからなかったものとして完了する。
 */
internal class UdpPs5ConsoleDiscoveryRepository(
    private val socketFactory: () -> Ps5DiscoverySocket = { UdpPs5DiscoverySocket() },
    private val currentTimeMillis: () -> Long = System::currentTimeMillis,
) : Ps5ConsoleDiscoveryRepository {
    override fun discover(): Flow<List<DiscoveredConsole>> =
        flow {
            try {
                socketFactory().use { socket ->
                    val found = LinkedHashMap<String, DiscoveredConsole>()
                    val startedAt = currentTimeMillis()
                    var lastSentAt: Long? = null
                    while (currentTimeMillis() - startedAt < PS5_DISCOVERY_DURATION_MS) {
                        // 応答が届かない間は emit しないため、購読解除をここで検知する
                        currentCoroutineContext().ensureActive()
                        val sentAt = lastSentAt
                        if (sentAt == null || currentTimeMillis() - sentAt >= PS5_DISCOVERY_RESEND_INTERVAL_MS) {
                            socket.send(PS5_DISCOVERY_REQUEST)
                            lastSentAt = currentTimeMillis()
                        }
                        val reply = socket.receive() ?: continue
                        val console = parsePs5DiscoveryResponse(reply.text, reply.senderAddress) ?: continue
                        if (found.put(console.ipAddress, console) != console) emit(found.values.toList())
                    }
                }
            } catch (e: IOException) {
                // ネットワーク未接続など。見つからなかったものとして完了する
            }
        }.flowOn(Dispatchers.IO)
}
