@file:Suppress("FunctionNaming")

package kurou.kodriver.core.websocketclient

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ConnectWhenIpAvailableTest {
    @Test
    fun `ipがnullの間は接続せず値があるときだけ接続してnullに戻ると切断する`() =
        runTest(UnconfinedTestDispatcher()) {
            val ip = MutableStateFlow<String?>(null)
            val events = mutableListOf<String>()
            val job =
                launch {
                    ip
                        .connectWhenIpAvailable { host ->
                            flow {
                                events += "connect $host"
                                try {
                                    emit("frame $host")
                                    awaitCancellation()
                                } finally {
                                    events += "disconnect $host"
                                }
                            }
                        }.collect { events += it }
                }
            assertEquals(emptyList<String>(), events)

            ip.value = "192.0.2.1"
            ip.value = "192.0.2.2"
            ip.value = null

            assertEquals(
                listOf(
                    "connect 192.0.2.1",
                    "frame 192.0.2.1",
                    "disconnect 192.0.2.1",
                    "connect 192.0.2.2",
                    "frame 192.0.2.2",
                    "disconnect 192.0.2.2",
                ),
                events,
            )
            job.cancel()
        }
}
