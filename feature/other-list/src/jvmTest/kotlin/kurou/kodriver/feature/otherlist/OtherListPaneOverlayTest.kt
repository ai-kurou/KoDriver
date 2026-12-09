package kurou.kodriver.feature.otherlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.domain.overlay.model.OverlayTextSize
import org.junit.Rule
import org.junit.Test

class OtherListPaneOverlayTest {
    @get:Rule
    val rule = createComposeRule()

    private val onItemClick: (OtherListItemType) -> Unit = mockk()

    @Test
    fun `オーバーレイ設定に既定の文字サイズと文字色と背景透明度を表示する`() {
        setPane(
            OtherListUiState(
                items =
                    listOf(
                        OtherListItemType.OverlayTextSize,
                        OtherListItemType.OverlayTextColor,
                        OtherListItemType.OverlayBackgroundOpacity,
                    ),
            ),
        )

        rule.onNodeWithText("オーバーレイ設定").assertIsDisplayed()
        rule.onNode(hasText("文字サイズ") and hasText("中")).assertIsDisplayed().assertIsNotSelected()
        rule.onNodeWithText("文字色").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("#FFC107").assertIsDisplayed()
        rule.onNode(hasText("背景の透明度") and hasText("50%")).assertIsDisplayed().assertIsNotSelected()
        verify(exactly = 0) { onItemClick(OtherListItemType.OverlayTextSize) }
        verify(exactly = 0) { onItemClick(OtherListItemType.OverlayBackgroundOpacity) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `文字サイズに応じたラベルを表示する`() {
        val cases =
            listOf(
                OverlayTextSize.EXTRA_SMALL to "極小",
                OverlayTextSize.SMALL to "小",
                OverlayTextSize.MEDIUM to "中",
                OverlayTextSize.LARGE to "大",
                OverlayTextSize.EXTRA_LARGE to "特大",
                OverlayTextSize.HUGE to "超特大",
                OverlayTextSize.MAXIMUM to "最大",
            )
        val caseIndex =
            setPaneCases(
                cases.map { (textSize, _) ->
                    OtherListUiState(
                        items = listOf(OtherListItemType.OverlayTextSize),
                        overlayTextSize = textSize,
                    )
                },
            )
        cases.forEachIndexed { index, (_, label) ->
            rule.runOnIdle { caseIndex.value = index }
            withCaseName(label) {
                rule.onNode(hasText("文字サイズ") and hasText(label)).assertIsDisplayed()
                rule.onAllNodesWithText(label).assertCountEquals(1)
            }
        }
        confirmVerified(onItemClick)
    }

    @Test
    fun `背景透明度の端の値では表示される割合を表示する`() {
        val cases =
            listOf(
                OpacityCase(opacity = 0, expectedLabel = "0%"),
                OpacityCase(opacity = 100, expectedLabel = "100%"),
            )
        val caseIndex =
            setPaneCases(
                cases.map {
                    OtherListUiState(
                        items = listOf(OtherListItemType.OverlayBackgroundOpacity),
                        overlayBackgroundOpacity = it.opacity,
                    )
                },
            )
        cases.forEachIndexed { index, case ->
            rule.runOnIdle { caseIndex.value = index }
            rule.onNode(hasText("背景の透明度") and hasText(case.expectedLabel)).assertIsDisplayed()
        }
        confirmVerified(onItemClick)
    }

    private data class OpacityCase(
        val opacity: Int,
        val expectedLabel: String,
    )

    @Test
    fun `文字サイズをクリックすると選択を通知する`() {
        every { onItemClick(OtherListItemType.OverlayTextSize) } returns Unit
        setPane(OtherListUiState(items = listOf(OtherListItemType.OverlayTextSize)))

        rule.onNodeWithText("文字サイズ").assertHasClickAction().performClick()

        verify(exactly = 1) { onItemClick(OtherListItemType.OverlayTextSize) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `背景の透明度をクリックすると選択を通知する`() {
        every { onItemClick(OtherListItemType.OverlayBackgroundOpacity) } returns Unit
        setPane(OtherListUiState(items = listOf(OtherListItemType.OverlayBackgroundOpacity)))

        rule.onNodeWithText("背景の透明度").assertHasClickAction().performClick()

        verify(exactly = 1) { onItemClick(OtherListItemType.OverlayBackgroundOpacity) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `文字色をクリックすると選択を通知する`() {
        every { onItemClick(OtherListItemType.OverlayTextColor) } returns Unit
        setPane(OtherListUiState(items = listOf(OtherListItemType.OverlayTextColor)))

        rule
            .onNodeWithText("文字色")
            .assertHasClickAction()
            .performTouchInput { click() }

        verify(exactly = 1) { onItemClick(OtherListItemType.OverlayTextColor) }
        confirmVerified(onItemClick)
    }

    @Test
    fun `文字色の副テキストは保存済みのRGBを表示する`() {
        setPane(
            OtherListUiState(
                items = listOf(OtherListItemType.OverlayTextColor),
                overlayTextColor = 0x80123ABCL,
            ),
        )

        rule.onNodeWithText("文字色").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("#123ABC").assertIsDisplayed()
        confirmVerified(onItemClick)
    }

    private fun setPane(uiState: OtherListUiState) {
        rule.setContent {
            OtherListPane(
                uiState = uiState,
                onItemClick = onItemClick,
                onOverlayVisibleChange = {},
                onKeepScreenOnChange = {},
                onDynamicColorEnabledChange = {},
                onHapticFeedbackEnabledChange = {},
                onStartupEnabledChange = {},
                onAutoSwitchSimulatorEnabledChange = {},
            )
        }
    }

    /** ケースごとに Pane を作り直し、表示状態を検証できるよう key で区切る */
    private fun setPaneCases(uiStates: List<OtherListUiState>): MutableState<Int> {
        val caseIndex = mutableStateOf(0)
        rule.setContent {
            key(caseIndex.value) {
                OtherListPane(
                    uiState = uiStates[caseIndex.value],
                    onItemClick = onItemClick,
                    onOverlayVisibleChange = {},
                    onKeepScreenOnChange = {},
                    onDynamicColorEnabledChange = {},
                    onHapticFeedbackEnabledChange = {},
                    onStartupEnabledChange = {},
                    onAutoSwitchSimulatorEnabledChange = {},
                )
            }
        }
        return caseIndex
    }
}

/** Compose の assert はメッセージを渡せないため、失敗時にどのケースか分かるようケース名を付けて投げ直す */
private inline fun withCaseName(
    name: String,
    block: () -> Unit,
) {
    try {
        block()
    } catch (e: AssertionError) {
        throw AssertionError("ケース $name: ${e.message}", e)
    }
}
