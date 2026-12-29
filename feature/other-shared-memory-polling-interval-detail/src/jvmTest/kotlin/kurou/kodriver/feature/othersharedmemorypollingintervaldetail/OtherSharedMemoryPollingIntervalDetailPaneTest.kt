package kurou.kodriver.feature.othersharedmemorypollingintervaldetail

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherSharedMemoryPollingIntervalDetailPaneTest {
    @get:Rule
    val rule = createComposeRule()

    private val labels =
        listOf(
            "25ms（反応を優先・CPU 使用量が多い）",
            "50ms",
            "100ms（標準）",
            "200ms",
            "500ms（CPU の負荷を抑える）",
        )

    @Test
    fun `保存済みの間隔だけを選択状態にし選んだ間隔を通知する`() {
        val selections = mutableListOf<Long>()
        rule.setContent {
            KoDriverTheme {
                OtherSharedMemoryPollingIntervalDetailPaneContent(
                    uiState = OtherSharedMemoryPollingIntervalDetailUiState(intervalMs = 50L),
                    onIntervalSelected = { selections.add(it) },
                )
            }
        }

        labels.forEach { label ->
            val node = rule.onNodeWithText(label)
            if (label == "50ms") node.assertIsSelected() else node.assertIsNotSelected()
        }
        labels.forEach { rule.onNodeWithText(it).performClick() }

        assertEquals(listOf(25L, 50L, 100L, 200L, 500L), selections)
    }
}
