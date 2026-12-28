package kurou.kodriver

import io.sentry.SentryOptions
import kotlin.test.Test
import kotlin.test.assertEquals

class SentryConfigurationTest {
    @Test
    fun `配布版だけ送信を有効にしアプリのバージョンをreleaseに設定する`() {
        val exePath = "C:\\Users\\user\\AppData\\Local\\KoDriver\\KoDriver.exe"
        listOf(
            Triple(exePath, null, true),
            Triple(exePath, "false", true),
            Triple(exePath, "true", false),
            Triple(null, null, false),
        ).forEach { (appPath, disableSentry, expectedEnabled) ->
            val options = SentryOptions()
            val case = "appPath=$appPath, disableSentry=$disableSentry"

            configureSentry(options, appPath = appPath, appVersion = "1.2.3", disableSentry = disableSentry)

            assertEquals(expectedEnabled, options.isEnabled, case)
            assertEquals("kurou.kodriver.desktop@1.2.3", options.release, case)
            assertEquals("desktop", options.environment, case)
        }
    }
}
