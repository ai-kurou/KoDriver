package kurou.kodriver.feature.speechrecognition

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpeechRecognitionHistoryAnimationTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `認識履歴は消える時に縮みながら消え、消えた後は元の高さに戻り間隔も残らない`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true))
        showCard(uiState)
        rule.waitForIdle()
        val emptyHeight = cardHeight()
        uiState.value = uiState.value.copy(recognized = listOf(listOf("燃料")))
        rule.waitForIdle()
        rule.onNodeWithText("燃料").assertIsDisplayed()
        val shownHeight = cardHeight()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(recognized = emptyList())
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(100)
        // 退場中は消える直前の内容を描画したまま、高さだけが縮んでいく
        val shrinkingHeight = cardHeight()
        assertTrue(
            shrinkingHeight in (emptyHeight + 1) until shownHeight,
            "empty=$emptyHeight shrinking=$shrinkingHeight shown=$shownHeight",
        )
        assertTrue(filledPixelsBelow(emptyHeight) > 0, "退場中の履歴欄が空白になっている")
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("燃料").assertDoesNotExist()
        assertEquals(emptyHeight, cardHeight())
    }

    @Test
    fun `認識途中の文字列は消える時にも縮みながら消え、消えた後は元の高さに戻る`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true))
        showCard(uiState)
        rule.waitForIdle()
        val emptyHeight = cardHeight()
        uiState.value = uiState.value.copy(partialText = "タイ")
        rule.waitForIdle()
        rule.onNodeWithText("タイ").assertIsDisplayed()
        val shownHeight = cardHeight()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(partialText = "")
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(100)
        // 退場中も高さは0にならず、中身が空になって見た目が崩れることもない
        val shrinkingHeight = cardHeight()
        assertTrue(
            shrinkingHeight in (emptyHeight + 1) until shownHeight,
            "empty=$emptyHeight shrinking=$shrinkingHeight shown=$shownHeight",
        )
        assertTrue(filledPixelsBelow(emptyHeight) > 0, "退場中の履歴欄が空白になっている")
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("タイ").assertDoesNotExist()
        assertEquals(emptyHeight, cardHeight())
    }

    @Test
    fun `開始方法のヒントは待ち受けが始まると縮みながら消える`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = false))
        showCard(uiState)
        rule.waitForIdle()
        val stoppedHeight = cardHeight()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(status = SpeechRecognitionStatus.Listening)
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(100)
        val shrinkingHeight = cardHeight()
        rule.mainClock.advanceTimeBy(400)
        val listeningHeight = cardHeight()

        assertTrue(
            shrinkingHeight in (listeningHeight + 1) until stoppedHeight,
            "stopped=$stoppedHeight shrinking=$shrinkingHeight listening=$listeningHeight",
        )
    }

    @Test
    fun `認識履歴は現れる時に展開しながら表示される`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true))
        showCard(uiState)
        rule.waitForIdle()
        rule.onNodeWithText("ブレーキ").assertDoesNotExist()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(recognized = listOf(listOf("ブレーキ")))
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText("ブレーキ").assertExists()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("ブレーキ").assertIsDisplayed()
    }

    @Test
    fun `履歴表示中に追加された行はフェードしながら縦に展開して現れる`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true, recognized = listOf(listOf("燃料"))))
        showCard(uiState)
        rule.waitForIdle()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(recognized = listOf(listOf("ブレーキ"), listOf("燃料")))
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithText("ブレーキ").assertExists()
        val enteringHeight =
            rule
                .onNodeWithText("ブレーキ")
                .fetchSemanticsNode()
                .boundsInRoot.height
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("ブレーキ").assertIsDisplayed()
        val settledHeight =
            rule
                .onNodeWithText("ブレーキ")
                .fetchSemanticsNode()
                .boundsInRoot.height
        assertTrue(enteringHeight < settledHeight)
    }

    @Test
    fun `同じ内容の発話が続いても別の行として展開して現れる`() {
        val previous = listOf("燃料")
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true, recognized = listOf(previous)))
        showCard(uiState)
        rule.waitForIdle()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(recognized = listOf(listOf("燃料"), previous))
        rule.mainClock.advanceTimeBy(100)
        val enteringHeight =
            rule
                .onAllNodesWithText("燃料")
                .fetchSemanticsNodes()[0]
                .boundsInRoot.height
        rule.mainClock.advanceTimeBy(400)
        val settledHeight =
            rule
                .onAllNodesWithText("燃料")
                .fetchSemanticsNodes()[0]
                .boundsInRoot.height
        assertEquals(2, rule.onAllNodesWithText("燃料").fetchSemanticsNodes().size)
        assertTrue(enteringHeight < settledHeight)
    }

    @Test
    fun `履歴欄が表示された時点で既にある行は展開せず最初から表示される`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true, recognized = listOf(listOf("燃料"))))
        rule.mainClock.autoAdvance = false
        showCard(uiState)
        rule.waitForIdle()
        val initialHeight =
            rule
                .onNodeWithText("燃料")
                .fetchSemanticsNode()
                .boundsInRoot.height

        rule.mainClock.advanceTimeBy(400)
        assertTrue(initialHeight > 0f)
        assertEquals(
            initialHeight,
            rule
                .onNodeWithText("燃料")
                .fetchSemanticsNode()
                .boundsInRoot.height,
        )
    }

    @Test
    fun `同じ発話の参照が複数あってもクラッシュせず両方を表示する`() {
        val candidates = listOf("燃料")
        val uiState =
            mutableStateOf(SpeechRecognitionUiState(enabled = true, recognized = listOf(candidates, candidates)))
        showCard(uiState)
        rule.waitForIdle()
        assertEquals(2, rule.onAllNodesWithText("燃料").fetchSemanticsNodes().size)

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(recognized = listOf(candidates, candidates, candidates))
        rule.mainClock.advanceTimeBy(400)
        assertEquals(3, rule.onAllNodesWithText("燃料").fetchSemanticsNodes().size)
    }

    @Test
    fun `認識途中の文字列の更新はアニメーションせず即座に反映される`() {
        val uiState = mutableStateOf(SpeechRecognitionUiState(enabled = true, partialText = "タ"))
        showCard(uiState)
        rule.waitForIdle()

        rule.mainClock.autoAdvance = false
        uiState.value = uiState.value.copy(partialText = "タイヤ")
        // 時計を止めたまま1フレームだけ進め、更新が伸縮なしに即座に反映されることを確認する
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("タイヤ").assertIsDisplayed()
    }

    /** 高さ [fromY] 以降の帯のうち、背景と異なる画素の数。履歴欄が縮みながらも内容を描画していることの確認に使う。 */
    private fun filledPixelsBelow(fromY: Int): Int {
        val pixels = rule.onRoot().captureToImage().toPixelMap()
        val background = pixels[0, 0]
        return (0 until pixels.width).sumOf { x ->
            (fromY until pixels.height).count { y -> pixels[x, y] != background }
        }
    }

    private fun cardHeight(): Int =
        rule
            .onRoot()
            .fetchSemanticsNode()
            .size.height

    private fun showCard(uiState: MutableState<SpeechRecognitionUiState>) {
        rule.setContent {
            KoDriverTheme {
                SpeechRecognitionCard(
                    uiState = uiState.value,
                    onDeviceMenuOpen = {},
                    onDeviceSelected = {},
                )
            }
        }
    }
}
