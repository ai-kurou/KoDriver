@file:Suppress("FunctionNaming")

package kurou.kodriver.data.device

import android.content.Context
import android.os.VibratorManager
import androidx.test.core.app.ApplicationProvider
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class AndroidHapticFeedbackAvailabilityRepositoryAndroid12Test {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val repository = AndroidHapticFeedbackAvailabilityRepository(context)

    @Test
    fun `Android12ちょうどで振動機能の有無に応じて真偽を返す`() {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        shadowOf(manager.defaultVibrator).setHasVibrator(true)
        assertTrue(repository.isHapticFeedbackAvailable())

        shadowOf(manager.defaultVibrator).setHasVibrator(false)
        assertFalse(repository.isHapticFeedbackAvailable())
    }

    @Test
    fun `Android12以上で振動サービスが無ければ利用不可を返す`() {
        val nullContext = mockk<Context>()
        every { nullContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) } returns null
        assertFalse(AndroidHapticFeedbackAvailabilityRepository(nullContext).isHapticFeedbackAvailable())
        verify(exactly = 1) { nullContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) }

        confirmVerified(nullContext)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class AndroidHapticFeedbackAvailabilityRepositoryLegacyTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val repository = AndroidHapticFeedbackAvailabilityRepository(context)

    @Test
    fun `Android12未満で振動機能の有無に応じて真偽を返す`() {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
        shadowOf(vibrator).setHasVibrator(true)
        assertTrue(repository.isHapticFeedbackAvailable())

        shadowOf(vibrator).setHasVibrator(false)
        assertFalse(repository.isHapticFeedbackAvailable())
    }

    @Suppress("DEPRECATION")
    @Test
    fun `Android12未満で振動サービスが無ければ利用不可を返す`() {
        val nullContext = mockk<Context>()
        every { nullContext.getSystemService(Context.VIBRATOR_SERVICE) } returns null
        assertFalse(AndroidHapticFeedbackAvailabilityRepository(nullContext).isHapticFeedbackAvailable())
        verify(exactly = 1) { nullContext.getSystemService(Context.VIBRATOR_SERVICE) }
        confirmVerified(nullContext)
    }
}
