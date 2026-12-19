package kurou.kodriver.core.serverdiscoverydata

import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class Ps5DiscoveryProtocolTest {
    private fun response(
        statusLine: String,
        hostType: String = "PS5",
        hostName: String? = "PS5-001",
    ): String =
        buildString {
            appendLine(statusLine)
            appendLine("host-id:1234567890AB")
            appendLine("host-type:$hostType")
            if (hostName != null) appendLine("host-name:$hostName")
            appendLine("host-request-port:997")
            appendLine("device-discovery-protocol-version:00030010")
            appendLine("no separator line")
        }

    @Test
    fun `探索要求はPS5用のバージョンを添えたSRCH行になる`() {
        assertEquals(
            "SRCH * HTTP/1.1\ndevice-discovery-protocol-version:00030010\n",
            PS5_DISCOVERY_REQUEST.toString(Charsets.US_ASCII),
        )
        assertEquals(9302, PS5_DISCOVERY_PORT)
    }

    @Test
    fun `応答を機器名・送信元IP・電源状態に変換する`() {
        val cases =
            listOf(
                response("HTTP/1.1 200 Ok") to
                    DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready),
                response("HTTP/1.1 620 Server Standby") to
                    DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Standby),
                response("HTTP/1.1 200 Ok", hostName = null) to
                    DiscoveredConsole("192.168.1.20", "192.168.1.20", DiscoveredConsoleStatus.Ready),
            )
        cases.forEach { (text, expected) ->
            assertEquals(expected, parsePs5DiscoveryResponse(text, "192.168.1.20"), text)
        }
    }

    @Test
    fun `PS5以外や解釈できない応答はnullを返す`() {
        val cases =
            listOf(
                response("HTTP/1.1 200 Ok", hostType = "PS4"),
                response("HTTP/1.1 500 Error"),
                response("HTTP/1.1 abc"),
                response("garbage"),
                response("garbage 200"),
                response("HTTP/1.1"),
                "SRCH * HTTP/1.1\n",
                "",
            )
        cases.forEach { text ->
            assertNull(parsePs5DiscoveryResponse(text, "192.168.1.20"), text)
        }
    }
}
