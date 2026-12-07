@file:Suppress("FunctionNaming")

package kurou.kodriver.feature.main

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AcrServerBannerConnectionCheckerTest {
    @Test
    fun `サーバーが未対応のためDISCONNECTEDだけを返して完了する`() =
        runTest {
            val statuses = AcrServerBannerConnectionChecker().statusFlow().toList()

            assertEquals(listOf(ConnectionBannerVmStatus.DISCONNECTED), statuses)
        }
}
