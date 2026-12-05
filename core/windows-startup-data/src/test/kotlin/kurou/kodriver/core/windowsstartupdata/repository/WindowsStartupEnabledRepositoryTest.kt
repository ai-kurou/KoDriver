package kurou.kodriver.core.windowsstartupdata.repository

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WindowsStartupEnabledRepositoryTest {
    @Test
    fun `isEnabledはレジストリへの登録状態を返す`() =
        runTest {
            val registered = WindowsStartupEnabledRepository(FakeWindowsStartupRegistrySource(registered = true))
            val unregistered = WindowsStartupEnabledRepository(FakeWindowsStartupRegistrySource(registered = false))

            assertTrue(registered.isEnabled())
            assertFalse(unregistered.isEnabled())
        }

    @Test
    fun `isDisabledByOsはWindows側の状態を返す`() =
        runTest {
            val disabled = WindowsStartupEnabledRepository(FakeWindowsStartupRegistrySource(disabledByWindows = true))
            val enabled = WindowsStartupEnabledRepository(FakeWindowsStartupRegistrySource(disabledByWindows = false))

            assertTrue(disabled.isDisabledByOs())
            assertFalse(enabled.isDisabledByOs())
        }

    @Test
    fun `setEnabledはレジストリへの登録と解除を切り替える`() =
        runTest {
            val source = FakeWindowsStartupRegistrySource(registered = false)
            val repository = WindowsStartupEnabledRepository(source)

            repository.setEnabled(true)
            assertTrue(source.isRegistered())

            repository.setEnabled(false)
            assertFalse(source.isRegistered())
        }
}
