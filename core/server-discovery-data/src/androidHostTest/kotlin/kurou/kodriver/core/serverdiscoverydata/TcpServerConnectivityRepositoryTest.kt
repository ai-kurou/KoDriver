@file:Suppress("FunctionNaming")

package kurou.kodriver.core.serverdiscoverydata

import kotlinx.coroutines.runBlocking
import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TcpServerConnectivityRepositoryTest {
    @Test
    fun `IPv4アドレスを4つのオクテットに変換して接続に渡す`() =
        runBlocking {
            var connectedAddress: InetAddress? = null
            var connectedPort: Int? = null
            var connectedTimeoutMs: Int? = null
            val checker =
                TcpServerConnectivityRepository(port = 4321) { address, port, timeoutMs ->
                    connectedAddress = address
                    connectedPort = port
                    connectedTimeoutMs = timeoutMs
                }

            assertTrue(checker.isReachable("0.1.255.254"))
            assertEquals("0.1.255.254", connectedAddress?.hostAddress)
            assertEquals(4321, connectedPort)
            assertEquals(3000, connectedTimeoutMs)
        }

    @Test
    fun `不正なIPv4アドレスは接続せずfalseを返す`() =
        runBlocking {
            var connectCalled = false
            val checker = TcpServerConnectivityRepository(connect = { _, _, _ -> connectCalled = true })
            val cases =
                listOf(
                    "要素数が4未満" to "127.0.1",
                    "要素数が4を超える" to "127.0.0.1.2",
                    "数値に変換できないオクテット" to "127.x.0.1",
                    "空のオクテット" to "127..0.1",
                    "負のオクテット" to "-1.0.0.1",
                    "範囲外のオクテット" to "256.0.0.1",
                )

            cases.forEach { (name, address) ->
                assertFalse(checker.isReachable(address), "$name: $address")
            }
            assertFalse(connectCalled)
        }
}
