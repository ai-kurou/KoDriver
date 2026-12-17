package kurou.kodriver.core.serverdiscoverydata

import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException

/** PS5 探索で受け取った応答。[senderAddress] は応答の送信元 IPアドレス。 */
internal data class Ps5DiscoveryReply(
    val senderAddress: String,
    val text: String,
)

/** PS5 探索用の UDP ソケット。テストで差し替えられるようにする。 */
internal interface Ps5DiscoverySocket : AutoCloseable {
    fun send(payload: ByteArray)

    /** 応答を1件受け取る。受信タイムアウトまでに届かなければ null。 */
    fun receive(): Ps5DiscoveryReply?
}

private const val RECEIVE_BUFFER_SIZE = 1024
internal const val PS5_DISCOVERY_RECEIVE_TIMEOUT_MS: Int = 500

/** ブロードキャストで要求を送り、PS5 からのユニキャスト応答を同じソケットで受け取る。 */
internal class UdpPs5DiscoverySocket(
    private val targetAddress: InetAddress = InetAddress.getByAddress(byteArrayOf(-1, -1, -1, -1)),
    private val targetPort: Int = PS5_DISCOVERY_PORT,
) : Ps5DiscoverySocket {
    private val socket =
        DatagramSocket().apply {
            broadcast = true
            soTimeout = PS5_DISCOVERY_RECEIVE_TIMEOUT_MS
        }

    override fun send(payload: ByteArray) {
        socket.send(DatagramPacket(payload, payload.size, targetAddress, targetPort))
    }

    override fun receive(): Ps5DiscoveryReply? {
        val buffer = ByteArray(RECEIVE_BUFFER_SIZE)
        val packet = DatagramPacket(buffer, buffer.size)
        return try {
            socket.receive(packet)
            Ps5DiscoveryReply(
                senderAddress = packet.address.hostAddress.orEmpty(),
                text = String(packet.data, packet.offset, packet.length, Charsets.UTF_8),
            )
        } catch (e: SocketTimeoutException) {
            null
        }
    }

    override fun close() {
        socket.close()
    }
}
