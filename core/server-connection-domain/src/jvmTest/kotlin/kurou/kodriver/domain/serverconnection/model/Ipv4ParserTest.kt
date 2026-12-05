package kurou.kodriver.domain.serverconnection.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class Ipv4ParserTest {
    @Test
    fun `正しいIPv4アドレスは4つのオクテットに変換する`() {
        assertEquals(listOf(0, 0, 0, 0), parseIpv4Octets("0.0.0.0"))
        assertEquals(listOf(192, 168, 10, 1), parseIpv4Octets("192.168.10.1"))
        assertEquals(listOf(255, 255, 255, 255), parseIpv4Octets("255.255.255.255"))
    }

    @Test
    fun `不正な形式はnullを返す`() {
        mapOf(
            "区切りが4つでない" to listOf("", "192.168.1", "192.168.1.1.1", "192.168.1.1."),
            "範囲外や数字以外を含む" to
                listOf("192.168.1.256", "192.168.1.1000", "192.168.a.1", "192..1.1", " 192.168.1.1", "192.168.1.1\n"),
            "符号が付いている" to listOf("+1.+2.+3.+4", "-0.0.0.0", "192.168.1.-1"),
            "ASCII以外の数字" to listOf("１９２.168.1.2", "192.168.1.٢"),
            "先頭ゼロがある" to listOf("010.0.0.1", "192.168.1.01", "00.0.0.0"),
        ).forEach { (reason, inputs) ->
            inputs.forEach { assertNull(parseIpv4Octets(it), "$reason: $it") }
        }
    }
}
