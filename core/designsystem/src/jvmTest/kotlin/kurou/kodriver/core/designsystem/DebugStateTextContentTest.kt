package kurou.kodriver.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

private const val HEADLINE_TAG = "headline"

private fun SemanticsNodeInteraction.cornerPixel(): Int = captureToImage().toPixelMap()[0, 0].toArgb()

class DebugStateTextContentTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `見出し値は文字列があればそのまま表示する`() {
        rule.setContent { KoDriverTheme { DebugStateHeadlineValueContent("1:23.456") } }

        rule.onNodeWithText("1:23.456").assertIsDisplayed()
        rule.onNodeWithText("未取得").assertDoesNotExist()
    }

    @Test
    fun `見出し値は値が変わると背景を光らせて時間とともに消し未取得から最初の値では光らせない`() {
        val text = mutableStateOf<String?>(null)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            KoDriverTheme {
                Box(
                    Modifier.testTag(HEADLINE_TAG),
                ) { DebugStateHeadlineValueContent(text.value) }
            }
        }
        val node = rule.onNodeWithTag(HEADLINE_TAG, useUnmergedTree = true)

        text.value = "1:23.456"
        rule.mainClock.advanceTimeByFrame()
        val firstValue = node.cornerPixel()
        rule.mainClock.advanceTimeBy(1_000)
        assertEquals(node.cornerPixel(), firstValue)

        text.value = "1:22.100"
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        val highlighted = node.cornerPixel()
        rule.mainClock.advanceTimeBy(1_000)

        assertNotEquals(highlighted, node.cornerPixel())
        rule.onNodeWithText("1:22.100").assertIsDisplayed()
    }

    @Test
    fun `見出し値はnullなら未取得を表示する`() {
        rule.setContent { KoDriverTheme { DebugStateHeadlineValueContent(null) } }

        rule.onNodeWithText("未取得").assertIsDisplayed()
    }

    @Test
    fun `テキスト値は文字列があればそのまま表示する`() {
        rule.setContent { KoDriverTheme { DebugStateTextValueContent("GT3") } }

        rule.onNodeWithText("GT3").assertIsDisplayed()
        rule.onNodeWithText("未取得").assertDoesNotExist()
    }

    @Test
    fun `テキスト値はnullと空文字なら未取得を表示する`() {
        val text = mutableStateOf<String?>(null)
        rule.setContent { KoDriverTheme { DebugStateTextValueContent(text.value) } }
        rule.onNodeWithText("未取得").assertIsDisplayed()

        text.value = ""
        rule.waitForIdle()

        rule.onNodeWithText("未取得").assertIsDisplayed()
    }

    @Test
    fun `フェード表示はキーが同じなら内容を切り替えずに更新しキーが変わるとフェードで切り替える`() {
        val state = mutableStateOf("A1")
        rule.setContent {
            DebugStateFadeContent(
                state = state.value,
                contentKey = { it.take(1) },
            ) { Text(text = "表示 $it") }
        }
        rule.onNodeWithText("表示 A1").assertIsDisplayed()

        // キーが同じ間は遷移せず、古い内容と新しい内容が同時に存在しない。
        rule.mainClock.autoAdvance = false
        state.value = "A2"
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("表示 A1").assertDoesNotExist()
        rule.onNodeWithText("表示 A2").assertIsDisplayed()

        // キーが変わると遷移中は古い内容と新しい内容が同時に存在する。
        state.value = "B1"
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("表示 A2").assertExists()
        rule.onNodeWithText("表示 B1").assertExists()

        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onNodeWithText("表示 A2").assertDoesNotExist()
        rule.onNodeWithText("表示 B1").assertIsDisplayed()
    }
}
