@file:Suppress("FunctionNaming")

package kurou.kodriver.core.websocketclient

import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.plugins.websocket.webSocket
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerializationException
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.ByteString.Companion.encodeUtf8
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.ProtocolException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class WebSocketFlowFactoryTest {
    private lateinit var server: MockWebServer

    @BeforeTest
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @AfterTest
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `404が複数回続いてもSentry送信せず再接続する`() =
        runTest {
            server.enqueue(MockResponse().setResponseCode(404))
            server.enqueue(MockResponse().setStatus("HTTP/1.1 404 Not Found"))
            enqueueHello()
            val client = createWebSocketHttpClient()
            val capturedExceptions = mutableListOf<Throwable>()
            try {
                val result =
                    client
                        .webSocketFlow(
                            host = "127.0.0.1",
                            port = server.port,
                            path = "/ws/test",
                            retryDelayMs = 100L,
                            decode = { it.uppercase() },
                            captureException = { capturedExceptions += it },
                        ).first()

                assertEquals("HELLO", result)
                assertEquals(3, server.requestCount)
                assertEquals(emptyList<Throwable>(), capturedExceptions)
            } finally {
                client.close()
            }
        }

    @Test
    fun `404以外のハンドシェイク失敗はSentry送信して再接続する`() =
        runTest {
            listOf(401, 403, 500).forEach { server.enqueue(MockResponse().setResponseCode(it)) }
            enqueueHello()
            val client = createWebSocketHttpClient()
            val capturedExceptions = mutableListOf<Throwable>()
            try {
                val result =
                    client
                        .webSocketFlow(
                            host = "127.0.0.1",
                            port = server.port,
                            path = "/ws/test",
                            retryDelayMs = 100L,
                            decode = { it.uppercase() },
                            captureException = { capturedExceptions += it },
                        ).first()

                assertEquals("HELLO", result)
                assertEquals(4, server.requestCount)
                assertEquals(3, capturedExceptions.size)
                assertTrue(capturedExceptions.none { it.isExpectedNetworkFailure() })
            } finally {
                client.close()
            }
        }

    @Test
    fun `decodeのキャンセルはSentry送信やリトライをせず再スローする`() =
        runTest {
            enqueueHello()
            val client = createWebSocketHttpClient()
            val exception = CancellationException("cancel")
            val capturedExceptions = mutableListOf<Throwable>()
            try {
                val thrown =
                    assertFailsWith<CancellationException> {
                        client
                            .webSocketFlow(
                                host = "127.0.0.1",
                                port = server.port,
                                path = "/ws/test",
                                retryDelayMs = 100L,
                                decode = { throw exception },
                                captureException = { capturedExceptions += it },
                            ).first()
                    }

                assertSame(exception, thrown)
                assertEquals(1, server.requestCount)
                assertEquals(emptyList<Throwable>(), capturedExceptions)
            } finally {
                client.close()
            }
        }

    @Test
    fun `下流が投げた例外はSentry送信やリトライをせず再スローする`() =
        runTest {
            enqueueHello()
            val client = createWebSocketHttpClient()
            val exception = IllegalStateException("downstream")
            val capturedExceptions = mutableListOf<Throwable>()
            try {
                val thrown =
                    assertFailsWith<IllegalStateException> {
                        client
                            .webSocketFlow(
                                host = "127.0.0.1",
                                port = server.port,
                                path = "/ws/test",
                                retryDelayMs = 100L,
                                decode = { it.uppercase() },
                                captureException = { capturedExceptions += it },
                            ).collect { throw exception }
                    }

                assertSame(exception, thrown)
                assertEquals(1, server.requestCount)
                assertEquals(emptyList<Throwable>(), capturedExceptions)
            } finally {
                client.close()
            }
        }

    @Test
    fun `404の除外はProtocolExceptionのハンドシェイク文言に限定する`() {
        val handshake = "Expected HTTP 101 response but was '404 Not Found'"
        assertTrue(ProtocolException(handshake).isExpectedNetworkFailure())
        assertTrue(ProtocolException("Expected HTTP 101 response but was '404 '").isExpectedNetworkFailure())
        assertFalse(IOException(handshake).isExpectedNetworkFailure())
        assertFalse(IllegalStateException(handshake).isExpectedNetworkFailure())
        assertFalse(ProtocolException("404 Not Found").isExpectedNetworkFailure())
        assertFalse(ProtocolException("Expected HTTP 101 response but was '4040 Not Found'").isExpectedNetworkFailure())
        assertFalse(ProtocolException("Expected HTTP 101 response but was '500 404'").isExpectedNetworkFailure())
        assertFalse(ProtocolException("$handshake extra").isExpectedNetworkFailure())
        assertFalse(ProtocolException().isExpectedNetworkFailure())
    }

    private fun enqueueHello() {
        server.enqueue(
            MockResponse().withWebSocketUpgrade(
                object : WebSocketListener() {
                    override fun onOpen(
                        webSocket: WebSocket,
                        response: Response,
                    ) {
                        webSocket.send("hello")
                        webSocket.close(1000, "done")
                    }
                },
            ),
        )
    }

    @Test
    fun `404ハンドシェイクの実クライアント例外を確認する`() =
        runTest {
            server.enqueue(MockResponse().setResponseCode(404))
            val client = createWebSocketHttpClient()
            try {
                val exception =
                    assertFailsWith<ProtocolException> {
                        client.webSocket(host = "127.0.0.1", port = server.port, path = "/ws/test") {}
                    }
                assertEquals("Expected HTTP 101 response but was '404 Client Error'", exception.message)
                assertEquals(ProtocolException::class, exception::class)
            } finally {
                client.close()
            }
        }

    @Test
    fun `有効なフレームを受信したときdecodeした値をemitする`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            // テキスト以外のフレームは読み飛ばす。
                            webSocket.send("binary".encodeUtf8())
                            webSocket.send("hello")
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            val client = createWebSocketHttpClient()

            val result =
                client
                    .webSocketFlow(
                        host = "127.0.0.1",
                        port = server.port,
                        path = "/ws/test",
                        retryDelayMs = 0L,
                        decode = { it.uppercase() },
                    ).first()

            assertEquals("HELLO", result)
            client.close()
        }

    @Test
    fun `decodeがSerializationExceptionを投げたフレームは無視されて次のフレームが処理される`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send("invalid")
                            webSocket.send("hello")
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            val client = createWebSocketHttpClient()
            val exception = SerializationException("invalid value 404")
            val capturedExceptions = mutableListOf<Throwable>()

            val result =
                client
                    .webSocketFlow(
                        host = "127.0.0.1",
                        port = server.port,
                        path = "/ws/test",
                        retryDelayMs = 0L,
                        decode = { if (it == "invalid") throw exception else it.uppercase() },
                        captureException = { capturedExceptions += it },
                    ).first()

            assertEquals("HELLO", result)
            assertEquals(listOf<Throwable>(exception), capturedExceptions)
            client.close()
        }

    @Test
    fun `デコード失敗が再接続やデコード成功をはさんで続いても収集ごとに最初の1件だけSentryへ送信する`() =
        runTest {
            repeat(2) {
                enqueueFrames("invalid1", "invalid2", "hello", "invalid3")
                enqueueFrames("invalid4", "world")
            }
            val client = createWebSocketHttpClient()
            val exceptions = (1..4).associate { "invalid$it" to SerializationException("invalid$it") }
            val capturedExceptions = mutableListOf<Throwable>()
            try {
                val flow =
                    client.webSocketFlow(
                        host = "127.0.0.1",
                        port = server.port,
                        path = "/ws/test",
                        retryDelayMs = 0L,
                        decode = { text -> exceptions[text]?.let { throw it } ?: text },
                        captureException = { capturedExceptions += it },
                    )

                assertEquals(listOf("hello", "world"), flow.take(2).toList())
                assertEquals(listOf<Throwable>(exceptions.getValue("invalid1")), capturedExceptions)

                assertEquals(listOf("hello", "world"), flow.take(2).toList())
                assertEquals(List<Throwable>(2) { exceptions.getValue("invalid1") }, capturedExceptions)
            } finally {
                client.close()
            }
        }

    private fun enqueueFrames(vararg frames: String) {
        server.enqueue(
            MockResponse().withWebSocketUpgrade(
                object : WebSocketListener() {
                    override fun onOpen(
                        webSocket: WebSocket,
                        response: Response,
                    ) {
                        frames.forEach { webSocket.send(it) }
                        webSocket.close(1000, "done")
                    }
                },
            ),
        )
    }

    @Test
    fun `接続に失敗した場合はretryDelayMs後にリトライして再接続する`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.close(1001, "drop")
                        }
                    },
                ),
            )
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send("hello")
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            val client = createWebSocketHttpClient()

            val result =
                client
                    .webSocketFlow(
                        host = "127.0.0.1",
                        port = server.port,
                        path = "/ws/test",
                        retryDelayMs = 0L,
                        decode = { it.uppercase() },
                    ).first()

            assertEquals("HELLO", result)
            client.close()
        }

    @Test
    fun `予期しない例外はSentryへ送信してリトライ後に再接続する`() =
        runTest {
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send("invalid")
                            webSocket.close(1001, "drop")
                        }
                    },
                ),
            )
            server.enqueue(
                MockResponse().withWebSocketUpgrade(
                    object : WebSocketListener() {
                        override fun onOpen(
                            webSocket: WebSocket,
                            response: Response,
                        ) {
                            webSocket.send("hello")
                            webSocket.close(1000, "done")
                        }
                    },
                ),
            )
            val client = createWebSocketHttpClient()
            val exception = IllegalStateException("unexpected 404")
            val capturedExceptions = mutableListOf<Throwable>()

            val result =
                client
                    .webSocketFlow(
                        host = "127.0.0.1",
                        port = server.port,
                        path = "/ws/test",
                        retryDelayMs = 0L,
                        decode = { if (it == "invalid") throw exception else it.uppercase() },
                        captureException = { capturedExceptions += it },
                    ).first()

            assertEquals("HELLO", result)
            assertEquals(listOf<Throwable>(exception), capturedExceptions)
            client.close()
        }

    @Test
    fun `接続を拒否されてもクラッシュせずリトライを継続する`() =
        runTest {
            val unusedPort = server.port
            server.shutdown()
            val client = createWebSocketHttpClient()
            val attempts = MutableStateFlow(0)
            client.plugin(HttpSend).intercept { request ->
                attempts.update { it + 1 }
                execute(request)
            }
            var emitted = false
            val capturedExceptions = mutableListOf<Throwable>()

            val job =
                launch {
                    client
                        .webSocketFlow(
                            host = "127.0.0.1",
                            port = unusedPort,
                            path = "/ws/test",
                            retryDelayMs = 0L,
                            decode = { it.uppercase() },
                            captureException = { capturedExceptions += it },
                        ).collect { emitted = true }
                }
            withContext(Dispatchers.Default) {
                withTimeout(5_000) { attempts.first { it >= 3 } }
            }
            job.cancel()
            job.join()

            assertFalse(emitted)
            assertEquals(emptyList<Throwable>(), capturedExceptions)
            client.close()
            server = MockWebServer().apply { start() }
        }

    @Test
    fun `想定内のネットワーク例外のみSentry送信対象から除外する`() {
        assertTrue(SocketTimeoutException("x").isExpectedNetworkFailure())
        assertTrue(ConnectException("x").isExpectedNetworkFailure())
        assertTrue(UnknownHostException("x").isExpectedNetworkFailure())
        assertTrue(SocketException("x").isExpectedNetworkFailure())
        assertTrue(EOFException("x").isExpectedNetworkFailure())
        assertFalse(IOException("x").isExpectedNetworkFailure())
        assertFalse(IllegalStateException("x").isExpectedNetworkFailure())
    }
}
