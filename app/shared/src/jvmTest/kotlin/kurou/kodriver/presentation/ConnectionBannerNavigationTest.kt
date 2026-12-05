package kurou.kodriver.presentation

import org.junit.Test
import kotlin.test.assertEquals

class ConnectionBannerNavigationTest {
    @Test
    fun `接続バナーの遷移先はシミュレーターとプラットフォームに応じて決まる`() {
        val cases =
            listOf(
                Triple("Android版LMU", false to true, ConnectionBannerNavigationTarget.ServerIp),
                Triple("Android版GT7", true to true, ConnectionBannerNavigationTarget.ConsoleIp),
                Triple("Desktop版LMU", false to false, null),
                Triple("Desktop版GT7", true to false, ConnectionBannerNavigationTarget.ConsoleIp),
            )

        cases.forEach { (name, flags, expected) ->
            val (isGt7, supportsLmuServerIpNavigation) = flags
            assertEquals(
                expected,
                connectionBannerNavigationTarget(
                    isGt7 = isGt7,
                    supportsLmuServerIpNavigation = supportsLmuServerIpNavigation,
                ),
                name,
            )
        }
    }
}
