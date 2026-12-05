package kurou.kodriver.feature.otherserveripdetail

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidateServerIpAddressUseCaseTest {
    private val useCase = ValidateServerIpAddressUseCase()

    @Test
    fun `各区切りが0から255のIPv4アドレスは有効`() {
        assertTrue(useCase("0.0.0.0"))
        assertTrue(useCase("192.168.1.1"))
        assertTrue(useCase("255.255.255.255"))
    }

    @Test
    fun `区切りが4つでない・数値でない・範囲外・符号や全角数字や先頭ゼロがある区切りは無効`() {
        val cases =
            listOf(
                "区切りが3つ" to "192.168.1",
                "区切りが5つ" to "192.168.1.1.1",
                "数値でない区切り" to "192.168.a.1",
                "負の区切り" to "192.168.1.-1",
                "256以上の区切り" to "192.168.1.256",
                "符号付きの区切り" to "+1.+2.+3.+4",
                "符号付きの0" to "-0.0.0.0",
                "全角数字の区切り" to "１９２.168.1.2",
                "先頭ゼロの区切り" to "010.0.0.1",
            )

        cases.forEach { (name, address) ->
            assertFalse(useCase(address), "$name: $address")
        }
    }
}
