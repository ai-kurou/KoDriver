package kurou.kodriver.core.lmuwindowsrestapidata.repository

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import kurou.kodriver.core.lmuwindowsrestapidata.datasource.LmuWindowsRestApiRepairAndRefuelDataSource
import kurou.kodriver.domain.captureErrorTypeOnly
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.WheelIndex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val BODY = """{"wearables":{"brakes":[0.036,0.035,0.032,0.031]}}"""

@OptIn(ExperimentalCoroutinesApi::class)
class LmuWindowsRestApiBrakeWearRepositoryTest {
    @Test
    fun `wearables_brakesを4輪分のブレーキ残り厚さとして流す`() =
        runTest {
            val repository = repository { plainText(BODY) }

            val result = repository.brakeWearStream().first()

            assertEquals(BrakeThicknessMeters(0.036f), result?.wheels?.getValue(WheelIndex.FRONT_LEFT))
            assertEquals(BrakeThicknessMeters(0.031f), result?.wheels?.getValue(WheelIndex.REAR_RIGHT))
        }

    @Test
    fun `取得に失敗した回はnullを流し次の周期で再取得する`() =
        runTest {
            var calls = 0
            val repository =
                repository {
                    calls++
                    if (calls == 1) respondError(HttpStatusCode.InternalServerError) else plainText(BODY)
                }

            val results = repository.brakeWearStream().take(2).toList()

            assertNull(results[0])
            assertNotNull(results[1])
            assertEquals(2, calls)
        }

    @Test
    fun `4輪分が揃っていない回はnullを流し次の周期で再取得する`() =
        runTest {
            var calls = 0
            val repository =
                repository {
                    calls++
                    if (calls == 1) plainText("""{"wearables":{"brakes":[0.036]}}""") else plainText(BODY)
                }

            val results = repository.brakeWearStream().take(2).toList()

            assertNull(results[0])
            assertNotNull(results[1])
            assertEquals(2, calls)
        }

    @Test
    fun `既定のポーリング間隔は3秒で再取得する`() =
        runTest {
            var calls = 0
            val repository =
                virtualTimeRepository(testScheduler) {
                    calls++
                    plainText(BODY)
                }

            val results = repository.brakeWearStream().take(2).toList()

            assertNotNull(results[0])
            assertNotNull(results[1])
            assertEquals(2, calls)
            assertEquals(3_000L, testScheduler.currentTime)
        }

    @Test
    fun `応答時間はポーリング間隔に上乗せしない`() =
        runTest {
            val repository =
                virtualTimeRepository(testScheduler) {
                    delay(1_500L)
                    plainText(BODY)
                }

            val receivedAt =
                repository
                    .brakeWearStream()
                    .take(2)
                    .map { testScheduler.currentTime }
                    .toList()

            assertEquals(listOf(1_500L, 4_500L), receivedAt)
        }

    @Test
    fun `取得中のCancellationExceptionは握りつぶさず再スローする`() =
        runTest {
            val repository = repository { throw CancellationException("cancelled") }

            assertFailsWith<CancellationException> { repository.brakeWearStream().first() }
        }

    @Test
    fun `想定外の形式は種類だけを記録し正常値を挟んだ再発でだけ再度記録する`() =
        runTest {
            var calls = 0
            val repository =
                repository {
                    calls++
                    when (calls) {
                        1, 2 -> plainText("not json")
                        3 -> plainText(BODY)
                        4 -> plainText("""{"wearables":{"brakes":[0.036]}}""")
                        else -> plainText("""{}""")
                    }
                }

            val captured = mutableListOf<Throwable>()
            withTypeOnlyCapture(captured) {
                val results = repository.brakeWearStream().take(5).toList()

                assertEquals(listOf(false, false, true, false, false), results.map { it != null })
                verify(exactly = 2) { captureErrorTypeOnly(capture(captured)) }
            }
            val capturedTypes = captured.map { it::class.simpleName }.distinct()
            assertEquals(listOf("LmuWindowsRestApiUnexpectedResponseException"), capturedTypes)
        }

    @Test
    fun `接続できない失敗は記録しない`() =
        runTest {
            val repository = repository { respondError(HttpStatusCode.InternalServerError) }

            val captured = mutableListOf<Throwable>()
            withTypeOnlyCapture(captured) {
                repository.brakeWearStream().take(2).toList()

                verify(exactly = 0) { captureErrorTypeOnly(capture(captured)) }
            }
        }

    private inline fun withTypeOnlyCapture(
        captured: MutableList<Throwable>,
        block: () -> Unit,
    ) {
        val file = "kurou.kodriver.domain.ErrorCaptureTypeOnlyKt"
        mockkStatic(file)
        every { captureErrorTypeOnly(capture(captured)) } returns Unit
        try {
            block()
        } finally {
            unmockkStatic(file)
        }
    }

    private fun repository(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): LmuWindowsRestApiBrakeWearRepository {
        val client = HttpClient(MockEngine(handler)) { expectSuccess = true }
        return LmuWindowsRestApiBrakeWearRepository(
            dataSource = LmuWindowsRestApiRepairAndRefuelDataSource(client),
            pollIntervalMillis = 1_000L,
        )
    }

    /** 既定のポーリング間隔の Repository を、[scheduler] の仮想時間上で応答する MockEngine と組み合わせる。 */
    private fun virtualTimeRepository(
        scheduler: TestCoroutineScheduler,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): LmuWindowsRestApiBrakeWearRepository {
        val config =
            MockEngineConfig().apply {
                dispatcher = StandardTestDispatcher(scheduler)
                addHandler(handler)
            }
        val client = HttpClient(MockEngine(config)) { expectSuccess = true }
        return LmuWindowsRestApiBrakeWearRepository(LmuWindowsRestApiRepairAndRefuelDataSource(client))
    }

    private fun MockRequestHandleScope.plainText(body: String): HttpResponseData =
        respond(
            content = body,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "text/plain"),
        )
}
