package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.model.Ps5Game
import kurou.kodriver.domain.serverconnection.repository.Ps5ConsoleDiscoveryRepository
import java.io.IOException

/** 探索要求を送り続けて検索する時間。この時間が過ぎたら Flow を完了する。 */
internal const val PS5_DISCOVERY_DURATION_MS: Long = 5_000L

/** 応答を取りこぼさないよう、探索要求を再送する間隔。 */
internal const val PS5_DISCOVERY_RESEND_INTERVAL_MS: Long = 1_000L

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * UDP ブロードキャストで LAN 内の PS5 を検出する。
 *
 * 同じ IPアドレスの応答は1件にまとめ、一覧が変わるたびに配信する。
 * 起動中の PS5 は、見つかり次第 [gameProbes] で各ゲームが動いているかを確認し、確認できたら一覧を更新する。
 * ネットワークが使えずソケットを開けない・送れない場合は、見つからなかったものとして完了する。
 * 経過時間は端末の時刻変更の影響を受けない単調な時計で測る。
 */
internal class UdpPs5ConsoleDiscoveryRepository(
    private val socketFactory: () -> Ps5DiscoverySocket = { UdpPs5DiscoverySocket() },
    private val gameProbes: List<Ps5GameProbe> = listOf(UdpGt7ResponseProbe()),
    private val monotonicMillis: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
) : Ps5ConsoleDiscoveryRepository {
    override fun discover(): Flow<List<DiscoveredConsole>> =
        channelFlow { socketFactory().use { socket -> search(socket) } }
            .catch { cause ->
                // ネットワーク未接続など上流のIO例外は、見つからなかったものとして完了する。下流の例外は握りつぶさない
                if (cause !is IOException) throw cause
            }.flowOn(Dispatchers.IO)

    private suspend fun ProducerScope<List<DiscoveredConsole>>.search(socket: Ps5DiscoverySocket) {
        val book = FoundConsoles(this)
        // 確認を始めた PS5。検索のループだけが読み書きする
        val probed = mutableSetOf<String>()
        // 確認はポートを使う（GT7 は33740番）ため、複数台・複数ゲームでも1件ずつ順に行う
        val probeLock = Mutex()
        val startedAt = monotonicMillis()
        var lastSentAt: Long? = null
        while (monotonicMillis() - startedAt < PS5_DISCOVERY_DURATION_MS) {
            // 応答が届かない間は send しないため、購読解除をここで検知する
            currentCoroutineContext().ensureActive()
            val sentAt = lastSentAt
            if (sentAt == null || monotonicMillis() - sentAt >= PS5_DISCOVERY_RESEND_INTERVAL_MS) {
                socket.send(PS5_DISCOVERY_REQUEST)
                lastSentAt = monotonicMillis()
            }
            val reply = socket.receive() ?: continue
            val console = parsePs5DiscoveryResponse(reply.text, reply.senderAddress) ?: continue
            book.record(console)
            if (console.status == DiscoveredConsoleStatus.Ready && probed.add(console.ipAddress)) {
                gameProbes.forEach { probe ->
                    launch {
                        if (probeLock.withLock { probe.isRunning(console.ipAddress) }) {
                            book.markRunning(console.ipAddress, probe.game)
                        }
                    }
                }
            }
        }
    }
}

/** 見つかった PS5 の一覧。検索とゲームの確認が別のコルーチンから更新するため、更新と配信を排他する。 */
private class FoundConsoles(
    private val output: SendChannel<List<DiscoveredConsole>>,
) {
    private val lock = Mutex()
    private val found = LinkedHashMap<String, DiscoveredConsole>()

    suspend fun record(console: DiscoveredConsole) =
        lock.withLock {
            val previous = found[console.ipAddress]
            // 確認済みの結果は、同じ PS5 の再応答で消さない
            val merged = console.copy(runningGames = previous?.runningGames.orEmpty())
            found[console.ipAddress] = merged
            if (previous != merged) output.send(found.values.toList())
        }

    suspend fun markRunning(
        ipAddress: String,
        game: Ps5Game,
    ) = lock.withLock {
        val console = found.getValue(ipAddress)
        found[ipAddress] = console.copy(runningGames = console.runningGames + game)
        output.send(found.values.toList())
    }
}
