@file:Suppress("FunctionNaming")

package kurou.kodriver.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KoDriverAlertDialogTabletopAndroidTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `テーブルトップ姿勢の間だけダイアログのウィンドウを上へずらす`() {
        val hinge =
            HingeInfo(
                bounds = Rect(0f, 300f, 1000f, 300f),
                isFlat = false,
                isVertical = false,
                isSeparating = true,
                isOccluding = false,
            )
        var posture by mutableStateOf(Posture(isTabletop = true, hingeList = listOf(hinge)))
        composeRule.setContent {
            KoDriverAlertDialog(
                onDismissRequest = {},
                confirmButton = { Text("OK") },
                windowPosture = posture,
            )
        }
        composeRule.waitForIdle()

        assertTrue(dialogOffsetY() < 0)

        posture = Posture()
        composeRule.waitForIdle()

        assertEquals(0, dialogOffsetY())
    }

    private fun dialogOffsetY() = checkNotNull(ShadowDialog.getLatestDialog().window).attributes.y
}
