package kurou.kodriver.domain.manualreadout.util

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsFakeHotkeyEnabledTest {
    @Test
    fun `Windows以外の開発起動で環境変数がtrueなら有効にする`() {
        assertTrue(isFakeHotkeyEnabled(osName = "Mac OS X", environmentValue = "true", packagedAppPath = null))
        assertTrue(isFakeHotkeyEnabled(osName = "Linux", environmentValue = "true", packagedAppPath = null))
    }

    @Test
    fun `環境変数が未指定またはtrue以外なら有効にしない`() {
        assertFalse(isFakeHotkeyEnabled(osName = "Mac OS X", environmentValue = null, packagedAppPath = null))
        assertFalse(isFakeHotkeyEnabled(osName = "Mac OS X", environmentValue = "", packagedAppPath = null))
        assertFalse(isFakeHotkeyEnabled(osName = "Mac OS X", environmentValue = "1", packagedAppPath = null))
        assertFalse(isFakeHotkeyEnabled(osName = "Mac OS X", environmentValue = "false", packagedAppPath = null))
    }

    @Test
    fun `Windowsでは有効にしない`() {
        assertFalse(isFakeHotkeyEnabled(osName = "Windows 11", environmentValue = "true", packagedAppPath = null))
    }

    @Test
    fun `配布版では有効にしない`() {
        assertFalse(
            isFakeHotkeyEnabled(
                osName = "Mac OS X",
                environmentValue = "true",
                packagedAppPath = "/Applications/KoDriver.app/Contents/MacOS/KoDriver",
            ),
        )
    }
}
