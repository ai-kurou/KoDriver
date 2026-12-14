package kurou.kodriver.data.release

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse

class UnsupportedAppInstallerTest {
    @Test
    fun `常にインストーラーを起動できないことを返す`() =
        runTest {
            assertFalse(UnsupportedAppInstaller().install("KoDriver-update.msi"))
        }
}
