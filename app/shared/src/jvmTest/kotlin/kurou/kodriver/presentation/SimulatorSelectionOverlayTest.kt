package kurou.kodriver.presentation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.width
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SimulatorSelectionOverlayTest {
    @get:Rule
    val rule = createComposeRule()

    private fun openSelection(layoutType: NavigationSuiteType = NavigationSuiteType.NavigationBar) {
        rule.setContent {
            AppScreenContent(
                layoutType = layoutType,
                selectedSimulatorId = "lmu_windows",
                onSimulatorSelected = {},
            )
        }
        rule.onNodeWithTag("primarySimulatorNavItem").performClick()
        rule.waitForIdle()
    }

    private fun screenBounds() = rule.onNodeWithTag("simulatorSelectionScreen").getBoundsInRoot()

    private fun iconWidth() = rule.onNodeWithTag("primarySimulatorIcon", useUnmergedTree = true).getBoundsInRoot().width

    @Test
    fun `決定すると選択ボタンへ向かって縮み アイコンが弾んでから元の大きさに戻る`() {
        openSelection()
        val opened = screenBounds()
        val restingIconWidth = iconWidth()

        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("simulatorSelectionConfirm").performClick()
        rule.mainClock.advanceTimeBy(300)

        val shrinking = screenBounds()
        assertTrue(shrinking.width < opened.width)
        // ボタンは左下にあるため、左端より右端が大きく動く
        assertTrue(opened.right - shrinking.right > shrinking.left - opened.left)
        assertTrue(shrinking.top - opened.top > opened.bottom - shrinking.bottom)

        rule.mainClock.advanceTimeBy(160)
        assertTrue(iconWidth() > restingIconWidth)

        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onNodeWithTag("simulatorSelectionScreen").assertDoesNotExist()
        assertEquals(restingIconWidth, iconWidth())
    }

    @Test
    fun `左レールでは弾んだアイコンがタップ範囲からはみ出さない`() {
        openSelection(NavigationSuiteType.NavigationRail)
        val restingIconWidth = iconWidth()
        val item = rule.onNodeWithTag("primarySimulatorNavItem", useUnmergedTree = true).getBoundsInRoot()

        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("simulatorSelectionConfirm").performClick()
        rule.mainClock.advanceTimeBy(460)

        val popped = rule.onNodeWithTag("primarySimulatorIcon", useUnmergedTree = true).getBoundsInRoot()
        assertTrue(popped.width > restingIconWidth)
        assertTrue(popped.top >= item.top)
    }

    @Test
    fun `閉じるボタンでは縮まずに閉じる`() {
        openSelection()
        val opened = screenBounds()

        rule.mainClock.autoAdvance = false
        rule.onNode(hasContentDescription("閉じる")).performClick()
        rule.mainClock.advanceTimeBy(100)

        assertEquals(opened.width, screenBounds().width)
    }

    @Test
    fun `吸い込む中心はコンテナ内の割合で求め 大きさが未確定なら中央にする`() {
        assertEquals(
            TransformOrigin(0.25f, 0.75f),
            absorbTransformOrigin(Offset(35f, 95f), Rect(left = 10f, top = 20f, right = 110f, bottom = 120f)),
        )
        assertEquals(TransformOrigin.Center, absorbTransformOrigin(Offset(35f, 95f), Rect.Zero))
    }
}
