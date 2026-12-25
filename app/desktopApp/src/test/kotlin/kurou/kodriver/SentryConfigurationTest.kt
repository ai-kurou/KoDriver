package kurou.kodriver

import io.sentry.SentryOptions
import kotlin.test.Test
import kotlin.test.assertEquals

class SentryConfigurationTest {
    @Test
    fun `配布版だけ送信を有効にしアプリのバージョンをreleaseに設定する`() {
        listOf(
            "C:\\Users\\user\\AppData\\Local\\KoDriver\\KoDriver.exe" to true,
            null to false,
        ).forEach { (appPath, expectedEnabled) ->
            val options = SentryOptions()

            configureSentry(options, appPath = appPath, appVersion = "1.2.3")

            assertEquals(expectedEnabled, options.isEnabled, "appPath=$appPath")
            assertEquals("kurou.kodriver.desktop@1.2.3", options.release, "appPath=$appPath")
            assertEquals("desktop", options.environment, "appPath=$appPath")
        }
    }
}
