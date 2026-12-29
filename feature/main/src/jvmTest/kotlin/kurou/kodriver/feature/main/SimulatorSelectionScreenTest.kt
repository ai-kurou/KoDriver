package kurou.kodriver.feature.main

import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import kurou.kodriver.core.designsystem.KoDriverSpacing
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class SimulatorSelectionScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `テーブルトップ姿勢ではグリッドの下端をヒンジ上端までにする`() {
        rule.setContent {
            val hingeTopPx = with(LocalDensity.current) { 300.dp.toPx() }
            val posture =
                Posture(
                    isTabletop = true,
                    hingeList =
                        listOf(
                            HingeInfo(
                                bounds = Rect(left = 0f, top = hingeTopPx, right = 1000f, bottom = hingeTopPx),
                                isFlat = false,
                                isVertical = false,
                                isSeparating = true,
                                isOccluding = false,
                            ),
                        ),
                )
            SimulatorSelectionScreen(
                selectedSimulatorId = "lmu_windows",
                onSimulatorSelected = {},
                onDismiss = {},
                windowPosture = posture,
            )
        }

        assertEquals(300.dp, rule.onNodeWithTag("simulatorSelectionGrid").getUnclippedBoundsInRoot().bottom)
    }

    @Test
    fun `すべてのシミュレーターのカードを表示する`() {
        rule.setContent {
            SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
        }

        rule.onNode(hasText("シミュレーターを選択")).assertExists()
        listOf(
            "Le Mans Ultimate（Windows版）",
            "Gran Turismo 7（PS5）",
            "Assetto Corsa EVO（Windows版）",
            "Assetto Corsa Rally（Windows版）",
            "iRacing",
        ).forEach { name ->
            rule.onNodeWithTag("simulatorSelectionGrid").performScrollToNode(hasContentDescription(name))
            rule.onNode(hasContentDescription(name)).assertExists()
            rule.onNode(hasText(name)).assertDoesNotExist()
        }
    }

    @Test
    fun `高さがcompactのときはカード間隔を詰める`() {
        assertEquals(
            KoDriverSpacing.medium,
            simulatorCardSpacing(WindowSizeClass(minWidthDp = 800, minHeightDp = 0)),
        )
        assertEquals(
            KoDriverSpacing.large,
            simulatorCardSpacing(
                WindowSizeClass(minWidthDp = 800, minHeightDp = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND),
            ),
        )
    }

    @Test
    fun `列数はカードの最小幅を保てる最大数で最低1列`() {
        val spacing = KoDriverSpacing.large
        assertEquals(1, simulatorGridColumnCount(0.dp, spacing))
        assertEquals(1, simulatorGridColumnCount(spacing * 2 + 280.dp, spacing))
        assertEquals(2, simulatorGridColumnCount(spacing + (280.dp + spacing) * 2, spacing))
        assertEquals(2, simulatorGridColumnCount(spacing + (280.dp + spacing) * 2 + 100.dp, spacing))
    }

    @Test
    fun `対応OSのチップを各カードに表示する`() {
        rule.setContent {
            SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
        }

        rule.onAllNodes(hasText("Windows")).assertCountEquals(4)
        rule.onAllNodes(hasText("PS5")).assertCountEquals(1)
    }

    @Test
    fun `カードをタップすると選択して閉じ振動する`() {
        val events = mutableListOf<String>()
        val feedback = mutableListOf<HapticFeedbackType>()
        val haptic =
            object : HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                    feedback += hapticFeedbackType
                }
            }
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                SimulatorSelectionScreen(
                    selectedSimulatorId = "lmu_windows",
                    onSimulatorSelected = { events += it },
                    onDismiss = { events += "dismiss" },
                )
            }
        }

        rule.onNode(hasContentDescription("Gran Turismo 7（PS5）")).performClick()
        rule.waitForIdle()

        assertEquals(listOf("gt7_ps5", "dismiss"), events)
        assertEquals(listOf(HapticFeedbackType.ContextClick), feedback)
    }

    @Test
    fun `閉じるボタンをタップすると選択せずに閉じる`() {
        val events = mutableListOf<String>()
        rule.setContent {
            SimulatorSelectionScreen(
                selectedSimulatorId = "lmu_windows",
                onSimulatorSelected = { events += it },
                onDismiss = { events += "dismiss" },
            )
        }

        rule.onNode(hasContentDescription("閉じる")).performClick()
        rule.waitForIdle()

        assertEquals(listOf("dismiss"), events)
    }
}
