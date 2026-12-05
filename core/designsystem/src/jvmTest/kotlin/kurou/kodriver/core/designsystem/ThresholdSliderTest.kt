package kurou.kodriver.core.designsystem

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class RecordingHapticFeedback : HapticFeedback {
    val performedTypes = mutableListOf<HapticFeedbackType>()

    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        performedTypes += hapticFeedbackType
    }
}

class ThresholdSliderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `表示値の変更と操作完了をそれぞれ通知する`() {
        val changed = mutableListOf<Float>()
        val finished = mutableListOf<Float>()
        rule.setContent {
            KoDriverTheme {
                ThresholdSlider(
                    value = 3f,
                    valueRange = 1f..5f,
                    steps = 3,
                    labelFormatter = { "${it.toInt()}周" },
                    onValueChange = { changed += it },
                    onValueChangeFinished = { finished += it },
                )
            }
        }
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 1f..5f, 3)))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(5f) }
        rule.onNodeWithText("5周").assertExists()
        assertEquals(listOf(5f), changed)
        assertEquals(listOf(5f), finished)
    }

    @Test
    fun `変更通知を省略しても表示と操作完了は従来どおり更新する`() {
        val finished = mutableListOf<Float>()
        rule.setContent {
            KoDriverTheme {
                ThresholdSlider(
                    value = 3f,
                    valueRange = 1f..5f,
                    steps = 3,
                    labelFormatter = { "${it.toInt()}周" },
                    onValueChangeFinished = { finished += it },
                )
            }
        }
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 1f..5f, 3)))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }
        rule.onNodeWithText("4周").assertExists()
        assertEquals(listOf(4f), finished)
    }

    @Test
    fun `呼び出し元がドラッグ中に値を更新しても操作を完了でき外部からの値変更も表示に反映する`() {
        var current by mutableFloatStateOf(1f)
        val finished = mutableListOf<Float>()
        rule.setContent {
            KoDriverTheme {
                ThresholdSlider(
                    value = current,
                    valueRange = 1f..5f,
                    steps = 3,
                    labelFormatter = { "${it.toInt()}周" },
                    onValueChange = { current = it },
                    onValueChangeFinished = { finished += it },
                )
            }
        }
        val slider = rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        slider.performTouchInput { down(center.copy(x = width * 0.1f)) }
        // 各ステップの再コンポーズ（呼び出し元の value 更新）を挟みながらドラッグする
        listOf(0.3f, 0.5f, 0.8f).forEach { ratio ->
            slider.performTouchInput { moveTo(center.copy(x = width * ratio)) }
            rule.waitForIdle()
        }
        slider.performTouchInput { up() }
        rule.waitForIdle()
        assertEquals(1, finished.size)
        assertTrue(finished.single() > 1f)
        rule.runOnIdle { current = 2f }
        rule.onNodeWithText("2周").assertExists()
    }

    @Test
    fun `スライダー操作は振動せずリセット操作だけが振動する`() {
        val haptic = RecordingHapticFeedback()
        var reset = 0
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                KoDriverTheme {
                    ThresholdSlider(
                        value = 3f,
                        valueRange = 1f..5f,
                        steps = 3,
                        labelFormatter = { "${it.toInt()}周" },
                        onValueChangeFinished = {},
                        defaultValue = 1f,
                        onResetToDefault = { reset++ },
                        resetContentDescription = "リセット",
                    )
                }
            }
        }
        rule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(3f, 1f..5f, 3)))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }
        assertEquals(emptyList(), haptic.performedTypes)
        rule.onNode(hasContentDescription("リセット")).performClick()
        assertEquals(listOf(HapticFeedbackType.ContextClick), haptic.performedTypes)
        assertEquals(1, reset)
    }
}
