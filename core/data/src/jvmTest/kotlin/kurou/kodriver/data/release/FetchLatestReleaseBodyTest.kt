package kurou.kodriver.data.release

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.domain.model.APP_RELEASE_CHECK_TIMEOUT_MS
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FetchLatestReleaseBodyTest {
    private val latestReleaseUri = URI("https://api.github.com/repos/ai-kurou/KoDriver/releases/latest")
    private val connection: HttpURLConnection = mockk(relaxUnitFun = true)
    private val openConnection: (URI) -> HttpURLConnection = mockk()

    @Test
    fun `200のときボディを返し、Acceptヘッダーとタイムアウトを設定する`() {
        every { openConnection(latestReleaseUri) } returns connection
        every { connection.responseCode } returns HttpURLConnection.HTTP_OK
        every { connection.inputStream } returns ByteArrayInputStream("""{"tag_name":"v1.2.3"}""".toByteArray())

        val body = fetchLatestReleaseBody(openConnection = openConnection)

        assertEquals("""{"tag_name":"v1.2.3"}""", body)
        verify(exactly = 1) { openConnection(latestReleaseUri) }
        verify(exactly = 1) { connection.setRequestProperty("Accept", "application/vnd.github+json") }
        verify(exactly = 1) { connection.connectTimeout = APP_RELEASE_CHECK_TIMEOUT_MS }
        verify(exactly = 1) { connection.readTimeout = APP_RELEASE_CHECK_TIMEOUT_MS }
        verify(exactly = 1) { connection.responseCode }
        verify(exactly = 1) { connection.inputStream }
        confirmVerified(openConnection, connection)
    }

    @Test
    fun `404のときnullを返し、ボディを読まない`() {
        every { openConnection(latestReleaseUri) } returns connection
        every { connection.responseCode } returns HttpURLConnection.HTTP_NOT_FOUND

        assertNull(fetchLatestReleaseBody(openConnection = openConnection))

        verify(exactly = 1) { openConnection(latestReleaseUri) }
        verifyConnectionSetup()
        verify(exactly = 1) { connection.responseCode }
        verify(exactly = 0) { connection.inputStream }
        confirmVerified(openConnection, connection)
    }

    @Test
    fun `500のときnullを返し、ボディを読まない`() {
        every { openConnection(latestReleaseUri) } returns connection
        every { connection.responseCode } returns HttpURLConnection.HTTP_INTERNAL_ERROR

        assertNull(fetchLatestReleaseBody(openConnection = openConnection))

        verify(exactly = 1) { openConnection(latestReleaseUri) }
        verifyConnectionSetup()
        verify(exactly = 1) { connection.responseCode }
        verify(exactly = 0) { connection.inputStream }
        confirmVerified(openConnection, connection)
    }

    @Test
    fun `許可されないURIのときnullを返し、接続を開かない`() {
        val disallowedUris =
            listOf(
                URI("http://api.github.com/repos/ai-kurou/KoDriver/releases/latest"),
                URI("https://example.com/repos/ai-kurou/KoDriver/releases/latest"),
            )

        disallowedUris.forEach { uri ->
            assertNull(fetchLatestReleaseBody(releaseUri = uri, openConnection = openConnection))

            verify(exactly = 0) { openConnection(uri) }
        }
        confirmVerified(openConnection)
    }

    @Test
    fun `responseCodeがIOExceptionを投げるときnullを返す`() {
        every { openConnection(latestReleaseUri) } returns connection
        every { connection.responseCode } throws IOException("network error")

        assertNull(fetchLatestReleaseBody(openConnection = openConnection))

        verify(exactly = 1) { openConnection(latestReleaseUri) }
        verifyConnectionSetup()
        verify(exactly = 1) { connection.responseCode }
        verify(exactly = 0) { connection.inputStream }
        confirmVerified(openConnection, connection)
    }

    @Test
    fun `openConnectionが例外を投げるときnullを返す`() {
        every { openConnection(latestReleaseUri) } throws IOException("connect error")

        assertNull(fetchLatestReleaseBody(openConnection = openConnection))

        verify(exactly = 1) { openConnection(latestReleaseUri) }
        confirmVerified(openConnection)
    }

    @Test
    fun `inputStreamの読み取りが例外を投げるときnullを返す`() {
        every { openConnection(latestReleaseUri) } returns connection
        every { connection.responseCode } returns HttpURLConnection.HTTP_OK
        every { connection.inputStream } throws IOException("read error")

        assertNull(fetchLatestReleaseBody(openConnection = openConnection))

        verify(exactly = 1) { openConnection(latestReleaseUri) }
        verifyConnectionSetup()
        verify(exactly = 1) { connection.responseCode }
        verify(exactly = 1) { connection.inputStream }
        confirmVerified(openConnection, connection)
    }

    private fun verifyConnectionSetup() {
        verify(exactly = 1) { connection.setRequestProperty("Accept", "application/vnd.github+json") }
        verify(exactly = 1) { connection.connectTimeout = APP_RELEASE_CHECK_TIMEOUT_MS }
        verify(exactly = 1) { connection.readTimeout = APP_RELEASE_CHECK_TIMEOUT_MS }
    }
}
