package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.test.runTest
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UdpGt7ResponseProbeTest {
    private var now = 0L

    private inner class FakeSocket(
        replies: List<Gt7ProbeReply?>,
        private val sendFailure: IOException? = null,
    ) : Gt7ProbeSocket {
        private val pending = ArrayDeque(replies)
        var sendCount = 0
        var lastPayload: ByteArray? = null
        var closed = false

        override fun send(payload: ByteArray) {
            sendFailure?.let { throw it }
            sendCount++
            lastPayload = payload
        }

        override fun receive(): Gt7ProbeReply? {
            now += GT7_PROBE_RECEIVE_TIMEOUT_MS
            return pending.removeFirstOrNull()
        }

        override fun close() {
            closed = true
        }
    }

    private fun probe(socket: Gt7ProbeSocket) = UdpGt7ResponseProbe({ socket }) { now }

    @Test
    fun `対象のPS5からテレメトリのサイズの応答が返れば応答ありとしてソケットを閉じる`() =
        runTest {
            val socket =
                FakeSocket(
                    listOf(
                        null,
                        Gt7ProbeReply("192.168.1.30", 0x170),
                        Gt7ProbeReply("192.168.1.20", 12),
                        Gt7ProbeReply("192.168.1.20", 0x170),
                    ),
                )

            assertTrue(probe(socket).isResponding("192.168.1.20"))
            assertContentEquals(GT7_PROBE_HEARTBEAT, socket.lastPayload)
            assertTrue(socket.closed)
        }

    @Test
    fun `応答がなければ待ち時間が過ぎて応答なしになり、ハートビートを再送する`() =
        runTest {
            val socket = FakeSocket(listOf(Gt7ProbeReply("192.168.1.30", 0x170)))

            assertFalse(probe(socket).isResponding("192.168.1.20"))
            // 0秒・1秒の2回、ハートビートを送る
            assertEquals(2, socket.sendCount)
            assertTrue(socket.closed)
        }

    @Test
    fun `ソケットを開けない・送れない場合は応答なしとして扱う`() =
        runTest {
            assertFalse(UdpGt7ResponseProbe({ throw IOException("no network") }) { now }.isResponding("192.168.1.20"))

            val socket = FakeSocket(emptyList(), sendFailure = IOException("network unreachable"))
            assertFalse(probe(socket).isResponding("192.168.1.20"))
            assertTrue(socket.closed)
        }
}
