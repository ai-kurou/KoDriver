package kurou.kodriver.core.serverdiscoverydata

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UdpPs5DiscoverySocketTest {
    private val loopback = InetAddress.getByName("127.0.0.1")

    @Test
    fun `送った要求が相手に届き、返ってきた応答を送信元IP付きで受け取る`() {
        DatagramSocket(0, loopback).use { console ->
            UdpPs5DiscoverySocket(loopback, console.localPort).use { socket ->
                socket.send(PS5_DISCOVERY_REQUEST)

                val buffer = ByteArray(1024)
                val request = DatagramPacket(buffer, buffer.size)
                console.soTimeout = 3_000
                console.receive(request)
                assertContentEquals(PS5_DISCOVERY_REQUEST, buffer.copyOf(request.length))

                val body = "HTTP/1.1 200 Ok\nhost-type:PS5\n".toByteArray()
                console.send(DatagramPacket(body, body.size, request.address, request.port))

                assertEquals(Ps5DiscoveryReply("127.0.0.1", "HTTP/1.1 200 Ok\nhost-type:PS5\n"), socket.receive())
            }
        }
    }

    @Test
    fun `応答が届かなければ受信タイムアウトでnullを返す`() {
        DatagramSocket(0, loopback).use { console ->
            UdpPs5DiscoverySocket(loopback, console.localPort).use { socket ->
                assertNull(socket.receive())
            }
        }
    }

    @Test
    fun `既定ではブロードキャストアドレスのPS5探索ポートへ送る設定でソケットを開ける`() {
        UdpPs5DiscoverySocket().close()
    }
}
