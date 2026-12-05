package kurou.kodriver.core.texttospeechdata.repository

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals

class WindowsSpeechSettingsSenderRepositoryTest {
    @Test
    fun `Windowsではms-settingsの音声設定をrundll32で開く`() {
        val commands = mutableListOf<List<String>>()

        WindowsSpeechSettingsSenderRepository(
            isWindows = true,
            startProcess = { commands += it },
        ).openWindowsSpeechSettings()

        assertEquals(
            listOf(listOf("rundll32", "url.dll,FileProtocolHandler", "ms-settings:speech")),
            commands,
        )
    }

    @Test
    fun `Windows以外では何も起動しない`() {
        val commands = mutableListOf<List<String>>()

        WindowsSpeechSettingsSenderRepository(
            isWindows = false,
            startProcess = { commands += it },
        ).openWindowsSpeechSettings()

        assertEquals(emptyList(), commands)
    }

    @Test
    fun `プロセス起動で例外が発生しても伝播せずSentryへ記録する`() {
        listOf<Throwable>(IOException("failed"), SecurityException("denied")).forEach { error ->
            val captured = mutableListOf<Throwable>()

            WindowsSpeechSettingsSenderRepository(
                isWindows = true,
                startProcess = { throw error },
                captureException = { captured += it },
            ).openWindowsSpeechSettings()

            assertEquals(listOf(error), captured, "例外=${error::class.simpleName}")
        }
    }

    @Test
    fun `Windows以外では例外を記録しない`() {
        val captured = mutableListOf<Throwable>()

        WindowsSpeechSettingsSenderRepository(
            isWindows = false,
            startProcess = {},
            captureException = { captured += it },
        ).openWindowsSpeechSettings()

        assertEquals(emptyList(), captured)
    }
}
