package kurou.kodriver.core.windowssharedmemory.datasource

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class PollingIntervalProviderTest {
    @Test
    fun `値が届くまでは初期値を返し、以降は最新の値を返す`() =
        runTest(UnconfinedTestDispatcher()) {
            val intervals = MutableSharedFlow<Long>()
            val provider = intervals.asIntervalProvider(backgroundScope, 100L)

            assertEquals(100L, provider())
            listOf(25L, 500L).forEach {
                intervals.emit(it)
                assertEquals(it, provider())
            }
        }
}
