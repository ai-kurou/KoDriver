package kurou.kodriver.core.serverdiscoverydata

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UdpGt7ProbeSocketTest {
    private val loopback = InetAddress.getByName("127.0.0.1")

    @Test
    fun `送ったハートビートが相手に届き、返ってきた応答を送信元IPとサイズで受け取る`() {
        DatagramSocket(0, loopback).use { console ->
            UdpGt7ProbeSocket(loopback, console.localPort, preferredLocalPort = 0).use { socket ->
                socket.send(GT7_PROBE_HEARTBEAT)

                val buffer = ByteArray(1024)
                val request = DatagramPacket(buffer, buffer.size)
                console.soTimeout = 3_000
                console.receive(request)
                assertContentEquals(GT7_PROBE_HEARTBEAT, buffer.copyOf(request.length))

                val body = ByteArray(0x170)
                console.send(DatagramPacket(body, body.size, request.address, request.port))

                assertEquals(Gt7ProbeReply("127.0.0.1", 0x170), socket.receive())
            }
        }
    }

    @Test
    fun `応答が届かなければ受信タイムアウトでnullを返す`() {
        DatagramSocket(0, loopback).use { console ->
            UdpGt7ProbeSocket(loopback, console.localPort, preferredLocalPort = 0).use { socket ->
                assertNull(socket.receive())
            }
        }
    }

    @Test
    fun `希望のポートが使用中なら別のポートで待ち受ける`() {
        DatagramSocket(0).use { occupied ->
            UdpGt7ProbeSocket(loopback, preferredLocalPort = occupied.localPort).close()
        }
    }

    @Test
    fun `既定のポートで待ち受ける設定でソケットを開ける`() {
        UdpGt7ProbeSocket(loopback).close()
    }
}
