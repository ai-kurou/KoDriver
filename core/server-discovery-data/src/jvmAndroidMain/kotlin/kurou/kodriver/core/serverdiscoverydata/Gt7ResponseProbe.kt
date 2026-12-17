package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketException
import java.net.SocketTimeoutException

/** GT7 のハートビートを待ち受ける PS5 側のポート（`Gt7Ps5UdpSource` の送信先と同じ。GT7 の仕様で固定）。 */
internal const val GT7_HEARTBEAT_PORT = 33739

/** GT7 のテレメトリを受け取る既定のポート（`GT7_PS5_UDP_PORT_DEFAULT` と同じ値）。 */
internal const val GT7_TELEMETRY_PORT = 33740

/** GT7 が応答するまで待つ時間。この時間が過ぎたら応答なしとする。 */
internal const val GT7_PROBE_DURATION_MS: Long = 2_000L

/** 応答を取りこぼさないよう、ハートビートを再送する間隔。 */
internal const val GT7_PROBE_RESEND_INTERVAL_MS: Long = 1_000L

internal const val GT7_PROBE_RECEIVE_TIMEOUT_MS: Int = 500

/** パケット種別 A / B / ~ / C のテレメトリのサイズ。復号せず、このサイズの UDP 応答を GT7 のテレメトリとみなす。 */
internal val GT7_TELEMETRY_PACKET_SIZES: Set<Int> = setOf(0x128, 0x13C, 0x158, 0x170)

/** GT7 のハートビート。`Gt7Ps5UdpSource` と同じく、最大のパケット種別 C を要求する。 */
internal val GT7_PROBE_HEARTBEAT: ByteArray = "C".toByteArray(Charsets.UTF_8)

private const val RECEIVE_BUFFER_SIZE = 1024

/** PS5 で GT7 が動いていて、テレメトリを返すかを確認する。 */
internal fun interface Gt7ResponseProbe {
    suspend fun isResponding(ipAddress: String): Boolean
}

/** GT7 の確認で受け取った応答。[size] は UDP データの長さ。 */
internal data class Gt7ProbeReply(
    val senderAddress: String,
    val size: Int,
)

/** GT7 の確認用の UDP ソケット。テストで差し替えられるようにする。 */
internal interface Gt7ProbeSocket : AutoCloseable {
    fun send(payload: ByteArray)

    /** 応答を1件受け取る。受信タイムアウトまでに届かなければ null。 */
    fun receive(): Gt7ProbeReply?
}

/**
 * 通常のテレメトリ受信と同じ 33740 番で待ち受ける。使用中なら（ポートを共有せずに）任意のポートで待ち受ける。
 * 任意のポートでも応答が届くかは実機で未確認のため、応答がなくても GT7 が動いていないとは限らない。
 */
internal class UdpGt7ProbeSocket(
    private val targetAddress: InetAddress,
    private val targetPort: Int = GT7_HEARTBEAT_PORT,
    preferredLocalPort: Int = GT7_TELEMETRY_PORT,
) : Gt7ProbeSocket {
    private val socket =
        (
            try {
                DatagramSocket(preferredLocalPort)
            } catch (_: SocketException) {
                DatagramSocket()
            }
        ).apply { soTimeout = GT7_PROBE_RECEIVE_TIMEOUT_MS }

    override fun send(payload: ByteArray) {
        socket.send(DatagramPacket(payload, payload.size, targetAddress, targetPort))
    }

    override fun receive(): Gt7ProbeReply? {
        val buffer = ByteArray(RECEIVE_BUFFER_SIZE)
        val packet = DatagramPacket(buffer, buffer.size)
        return try {
            socket.receive(packet)
            Gt7ProbeReply(senderAddress = packet.address.hostAddress!!, size = packet.length)
        } catch (e: SocketTimeoutException) {
            null
        }
    }

    override fun close() {
        socket.close()
    }
}

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * ハートビートを送り、対象の PS5 から GT7 のテレメトリが返るかを確認する。
 * ネットワークが使えない場合は、応答なしとして扱う。
 */
internal class UdpGt7ResponseProbe(
    private val socketFactory: (String) -> Gt7ProbeSocket = { UdpGt7ProbeSocket(InetAddress.getByName(it)) },
    private val monotonicMillis: () -> Long = { System.nanoTime() / NANOS_PER_MILLI },
) : Gt7ResponseProbe {
    override suspend fun isResponding(ipAddress: String): Boolean =
        try {
            socketFactory(ipAddress).use { socket -> waitForTelemetry(socket, ipAddress) }
        } catch (_: IOException) {
            false
        }

    private suspend fun waitForTelemetry(
        socket: Gt7ProbeSocket,
        ipAddress: String,
    ): Boolean {
        val startedAt = monotonicMillis()
        var lastSentAt: Long? = null
        while (monotonicMillis() - startedAt < GT7_PROBE_DURATION_MS) {
            currentCoroutineContext().ensureActive()
            val sentAt = lastSentAt
            if (sentAt == null || monotonicMillis() - sentAt >= GT7_PROBE_RESEND_INTERVAL_MS) {
                socket.send(GT7_PROBE_HEARTBEAT)
                lastSentAt = monotonicMillis()
            }
            val reply = socket.receive() ?: continue
            if (reply.senderAddress == ipAddress && reply.size in GT7_TELEMETRY_PACKET_SIZES) return true
        }
        return false
    }
}
