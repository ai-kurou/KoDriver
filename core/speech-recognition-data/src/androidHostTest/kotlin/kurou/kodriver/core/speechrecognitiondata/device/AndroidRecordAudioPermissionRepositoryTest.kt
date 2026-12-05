@file:Suppress("FunctionNaming")

package kurou.kodriver.core.speechrecognitiondata.device

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AndroidRecordAudioPermissionRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val repository = AndroidRecordAudioPermissionRepository(context)

    @Test
    fun `マイクの権限の許可状態をそのまま返す`() {
        val application = context as Application
        listOf(true, false).forEach { granted ->
            if (granted) {
                shadowOf(application).grantPermissions(Manifest.permission.RECORD_AUDIO)
            } else {
                shadowOf(application).denyPermissions(Manifest.permission.RECORD_AUDIO)
            }

            assertEquals(granted, repository.isGranted(), "許可=$granted")
        }
    }
}
