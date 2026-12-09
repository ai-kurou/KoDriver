@file:Suppress("FunctionNaming")

package kurou.kodriver.data.device

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertTrue

class AndroidSimulatorProcessRepositoryTest {
    @Test
    fun `Androidでは起動したシミュレーターを何も流さない`() =
        runTest {
            assertTrue(AndroidSimulatorProcessRepository().observeLaunchedSimulators().toList().isEmpty())
        }
}
