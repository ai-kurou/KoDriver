package kurou.kodriver.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.window.core.layout.WindowSizeClass
import kurou.kodriver.core.designsystem.KoDriverSpacing
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SimulatorSelectionScreenTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `テーブルトップ姿勢では大きい画像をヒンジより上に一覧を下に置く`() {
        rule.setContent {
            val density = LocalDensity.current
            val hingeTopPx = with(density) { 300.dp.toPx() }
            val hingeBottomPx = with(density) { 340.dp.toPx() }
            val posture =
                Posture(
                    isTabletop = true,
                    hingeList =
                        listOf(
                            HingeInfo(
                                bounds = Rect(left = 0f, top = hingeTopPx, right = 1000f, bottom = hingeBottomPx),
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

        assertTrue(rule.onNodeWithTag("simulatorCard_lmu_windows").getUnclippedBoundsInRoot().bottom <= 300.dp)
        assertEquals(340.dp, rule.onNodeWithTag("simulatorSelectionGrid").getUnclippedBoundsInRoot().top)

        rule.onNodeWithTag("simulatorCard_gt7_ps5").performClick()

        rule.onNodeWithTag("simulatorCard_gt7_ps5").assertIsSelected()
        assertTrue(rule.onNodeWithTag("simulatorCard_gt7_ps5").getUnclippedBoundsInRoot().bottom <= 300.dp)
    }

    @Test
    fun `中央にない縦の折り目にはどのカードも重ならない`() {
        rule.setContent {
            Box(modifier = Modifier.requiredSize(800.dp, 600.dp)) {
                SimulatorSelectionScreen(
                    selectedSimulatorId = "lmu_windows",
                    onSimulatorSelected = {},
                    onDismiss = {},
                    windowPosture =
                        Posture(
                            hingeList =
                                listOf(
                                    HingeInfo(
                                        bounds = Rect(left = 500f, top = 0f, right = 520f, bottom = 600f),
                                        isFlat = true,
                                        isVertical = true,
                                        isSeparating = false,
                                        isOccluding = false,
                                    ),
                                ),
                        ),
                )
            }
        }

        assertEquals(500.dp, rule.onNodeWithTag("simulatorCard_gt7_ps5").getUnclippedBoundsInRoot().right)
        assertEquals(520.dp, rule.onNodeWithTag("simulatorCard_ace_windows").getUnclippedBoundsInRoot().left)
        assertTrue(rule.onNodeWithTag("simulatorSelectionConfirm").getUnclippedBoundsInRoot().left >= 520.dp)
    }

    @Test
    fun `横に広い画面では選んだカードがその場で横に広がる`() {
        rule.setContent {
            Box(modifier = Modifier.requiredSize(800.dp, 360.dp)) {
                SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
            }
        }
        val expanded = cardBounds("lmu_windows")
        val collapsed = cardBounds("gt7_ps5")
        assertTrue(expanded.width > collapsed.width * 4)

        rule.onNodeWithTag("simulatorCard_gt7_ps5").performClick()

        assertEquals(expanded.width, cardBounds("gt7_ps5").width)
        assertEquals(collapsed.width, cardBounds("lmu_windows").width)
    }

    @Test
    fun `縦向きの画面では選んだカードがその場で縦に広がる`() {
        rule.setContent {
            Box(modifier = Modifier.requiredSize(360.dp, 780.dp)) {
                SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
            }
        }
        val expanded = cardBounds("lmu_windows")
        val collapsed = cardBounds("gt7_ps5")
        assertTrue(expanded.height > collapsed.height)

        rule.onNodeWithTag("simulatorCard_gt7_ps5").performClick()

        assertEquals(expanded.height, cardBounds("gt7_ps5").height)
        assertEquals(collapsed.height, cardBounds("lmu_windows").height)
    }

    @Test
    fun `低いウィンドウでは広がったカードが見える位置へ送る`() {
        rule.setContent {
            Box(modifier = Modifier.requiredSize(360.dp, 360.dp)) {
                SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
            }
        }

        rule.onNodeWithTag("simulatorCard_gt7_ps5").performClick()
        rule.waitForIdle()

        val grid = rule.onNodeWithTag("simulatorSelectionGrid").getUnclippedBoundsInRoot()
        assertTrue(cardBounds("gt7_ps5").top >= grid.top)
        assertTrue(cardBounds("gt7_ps5").bottom <= grid.bottom)
    }

    private fun cardBounds(id: String) = rule.onNodeWithTag("simulatorCard_$id").getUnclippedBoundsInRoot()

    @Test
    fun `未知のIDが渡されたときは先頭のシミュレーターを表示する`() {
        rule.setContent {
            SimulatorSelectionScreen(selectedSimulatorId = "unknown", onSimulatorSelected = {}, onDismiss = {})
        }

        rule.onNodeWithTag("simulatorCard_lmu_windows").assertIsSelected()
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
            // 選択中のカードは名前を文字で、ほかは contentDescription で読み上げる
            val matcher = hasText(name) or hasContentDescription(name)
            rule.onNodeWithTag("simulatorSelectionGrid").performScrollToNode(matcher)
            rule.onNode(matcher).assertExists()
        }
    }

    @Test
    fun `高さがcompactのときは間隔を詰める`() {
        assertEquals(
            KoDriverSpacing.medium,
            simulatorSelectionSpacing(WindowSizeClass(minWidthDp = 800, minHeightDp = 0)),
        )
        assertEquals(
            KoDriverSpacing.large,
            simulatorSelectionSpacing(
                WindowSizeClass(minWidthDp = 800, minHeightDp = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND),
            ),
        )
    }

    @Test
    fun `選択中のカードにシミュレーターの対応OSを表示し切り替えに追従する`() {
        rule.setContent {
            SimulatorSelectionScreen(selectedSimulatorId = "lmu_windows", onSimulatorSelected = {}, onDismiss = {})
        }

        rule.onAllNodes(hasText("Windows")).assertCountEquals(1)
        rule.onNodeWithTag("simulatorCard_lmu_windows").assertIsSelected()

        rule.onNodeWithTag("simulatorCard_gt7_ps5").performClick()

        rule.onNodeWithTag("simulatorCard_gt7_ps5").assertIsSelected()
        rule.onAllNodes(hasText("PS5")).assertCountEquals(1)
        rule.onAllNodes(hasText("Windows")).assertCountEquals(0)
    }

    @Test
    fun `カードをタップして決定すると選択して閉じ振動する`() {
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
        assertEquals(emptyList(), events)
        rule.onNodeWithTag("simulatorSelectionConfirm").performClick()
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
