package kurou.kodriver.domain.manualreadout.util

import kotlin.test.Test
import kotlin.test.assertEquals

class IsManualReadoutHotkeySupportedTest {
    @Test
    fun `WindowsのOS名だけ大文字小文字に関係なく対応する`() {
        listOf(
            "Windows 11" to true,
            "windows 10" to true,
            "Mac OS X" to false,
            "Linux" to false,
        ).forEach { (osName, expected) ->
            assertEquals(expected, isWindowsOsName(osName), "OS名=$osName")
        }
    }

    @Test
    fun `ホットキー対応は実行OSのWindows判定か疑似ホットキーの有効判定と一致する`() {
        val expected = isWindowsOsName(System.getProperty("os.name")) || isFakeHotkeyEnabled()

        assertEquals(expected, isManualReadoutHotkeySupported())
    }
}
