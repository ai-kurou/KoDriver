@file:Suppress("FunctionNaming")

package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import kotlin.math.roundToInt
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
        var windowHeightPx = 0
        var marginPx = 0
        composeRule.setContent {
            windowHeightPx = LocalWindowInfo.current.containerSize.height
            marginPx = with(LocalDensity.current) { 96.dp.roundToPx() }
            KoDriverAlertDialog(
                onDismissRequest = {},
                confirmButton = { Text("OK") },
                text = { Spacer(Modifier.height(1000.dp)) },
                windowPosture = posture,
            )
        }
        composeRule.waitForIdle()

        assertEquals(((300f - windowHeightPx) / 2).roundToInt(), dialogOffsetY())
        assertTrue(dialogOffsetY() < 0)
        assertEquals(
            300 - marginPx,
            composeRule
                .onNode(isDialog())
                .fetchSemanticsNode()
                .size.height,
        )

        posture = Posture()
        composeRule.waitForIdle()

        assertEquals(0, dialogOffsetY())
    }

    private fun dialogOffsetY() = checkNotNull(ShadowDialog.getLatestDialog().window).attributes.y
}
