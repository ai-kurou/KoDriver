package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import java.io.IOException
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private const val PROBE_DURATION_MS = 20L

class UdpPs5ConsoleDiscoveryRepositoryTest {
    private var now = 0L

    private inner class FakeSocket(
        replies: List<Ps5DiscoveryReply?>,
        private val sendFailure: IOException? = null,
    ) : Ps5DiscoverySocket {
        private val pending = ArrayDeque(replies)
        var sendCount = 0
        var lastPayload: ByteArray? = null
        var closed = false

        override fun send(payload: ByteArray) {
            sendFailure?.let { throw it }
            sendCount++
            lastPayload = payload
        }

        override fun receive(): Ps5DiscoveryReply? {
            // 受信タイムアウトの分だけ時間を進める
            now += PS5_DISCOVERY_RECEIVE_TIMEOUT_MS
            return pending.removeFirstOrNull()
        }

        override fun close() {
            closed = true
        }
    }

    private fun reply(
        ip: String,
        statusLine: String = "HTTP/1.1 200 Ok",
        hostType: String = "PS5",
    ) = Ps5DiscoveryReply(ip, "$statusLine\nhost-type:$hostType\nhost-name:PS5-$ip\n")

    private class RecordingProbe(
        private val respondingIps: Set<String> = emptySet(),
    ) : Gt7ResponseProbe {
        // 確認は別のスレッドから呼ばれるため、スレッドセーフな集合で記録する
        val probedIps = ConcurrentLinkedQueue<String>()
        private val active = AtomicInteger(0)
        val maxConcurrent = AtomicInteger(0)

        override suspend fun isResponding(ipAddress: String): Boolean {
            probedIps += ipAddress
            maxConcurrent.accumulateAndGet(active.incrementAndGet(), ::maxOf)
            delay(PROBE_DURATION_MS)
            active.decrementAndGet()
            return ipAddress in respondingIps
        }
    }

    private fun repository(
        socket: Ps5DiscoverySocket,
        probe: Gt7ResponseProbe = RecordingProbe(),
    ) = UdpPs5ConsoleDiscoveryRepository({ socket }, probe) { now }

    @Test
    fun `見つかったPS5を重複なくまとめ、検索時間が過ぎたら完了してソケットを閉じる`() =
        runTest {
            val socket =
                FakeSocket(
                    listOf(
                        null,
                        reply("192.168.1.20"),
                        reply("192.168.1.20"),
                        reply("192.168.1.21", hostType = "PS4"),
                        Ps5DiscoveryReply("192.168.1.22", "garbage"),
                        reply("192.168.1.20", statusLine = "HTTP/1.1 620 Server Standby"),
                        reply("192.168.1.30"),
                    ),
                )

            val emissions = repository(socket).discover().toList()

            val ready20 = DiscoveredConsole("PS5-192.168.1.20", "192.168.1.20", DiscoveredConsoleStatus.Ready)
            val standby20 = ready20.copy(status = DiscoveredConsoleStatus.Standby)
            val ready30 = DiscoveredConsole("PS5-192.168.1.30", "192.168.1.30", DiscoveredConsoleStatus.Ready)
            assertEquals(listOf(listOf(ready20), listOf(standby20), listOf(standby20, ready30)), emissions)
            assertContentEquals(PS5_DISCOVERY_REQUEST, socket.lastPayload)
            // 0秒・1秒・2秒・3秒・4秒の5回、探索要求を再送する
            assertEquals(5, socket.sendCount)
            assertTrue(socket.closed)
        }

    @Test
    fun `応答がなければ何も流さずに完了する`() =
        runTest {
            val socket = FakeSocket(emptyList())

            assertEquals(emptyList(), repository(socket).discover().toList())
            assertTrue(socket.closed)
        }

    @Test
    fun `ソケットを開けない場合は見つからなかったものとして完了する`() =
        runTest {
            val repository = UdpPs5ConsoleDiscoveryRepository({ throw IOException("no network") }) { now }

            assertEquals(emptyList(), repository.discover().toList())
        }

    @Test
    fun `探索要求を送れない場合は見つからなかったものとして完了しソケットを閉じる`() =
        runTest {
            val socket = FakeSocket(emptyList(), sendFailure = IOException("network unreachable"))

            assertEquals(emptyList(), repository(socket).discover().toList())
            assertTrue(socket.closed)
        }

    @Test
    fun `IO例外以外の失敗は握りつぶさずに伝える`() =
        runTest {
            val repository = UdpPs5ConsoleDiscoveryRepository({ throw IllegalStateException("broken") }) { now }

            assertFailsWith<IllegalStateException> { repository.discover().toList() }
        }

    @Test
    fun `受信側が投げたIO例外は握りつぶさずに伝え、ソケットを閉じる`() =
        runTest {
            val socket = FakeSocket(listOf(reply("192.168.1.20")))

            assertFailsWith<IOException> {
                repository(socket).discover().collect { throw IOException("collector failed") }
            }
            assertTrue(socket.closed)
        }

    @Test
    fun `起動中のPS5だけGT7の応答を確認し、応答があれば一覧を更新する`() =
        runTest {
            val socket =
                FakeSocket(
                    listOf(
                        reply("192.168.1.20"),
                        reply("192.168.1.21", statusLine = "HTTP/1.1 620 Server Standby"),
                        reply("192.168.1.22"),
                        reply("192.168.1.20"),
                    ),
                )
            val probe = RecordingProbe(respondingIps = setOf("192.168.1.20"))

            val last = repository(socket, probe).discover().toList().last()

            // 確認は起動中の PS5 を1回ずつだけ、1台ずつ順に行い、スタンバイの PS5 は確認しない
            assertEquals(listOf("192.168.1.20", "192.168.1.22"), probe.probedIps.sorted())
            assertEquals(1, probe.maxConcurrent.get())
            assertEquals(
                mapOf("192.168.1.20" to true, "192.168.1.21" to false, "192.168.1.22" to false),
                last.associate { it.ipAddress to it.isGt7Running },
            )
        }
}
