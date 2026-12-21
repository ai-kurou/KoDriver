package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class ManualReadoutListPaneHeaderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `正式リリース前のシミュレーターの選択時だけ最上部に正式リリース前の案内を表示する`() {
        val simulator = mutableStateOf<Simulator>(Simulator.AceWindows)
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = ManualReadoutListUiState(),
                    simulator = simulator.value,
                    simulatorName = "ACE",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        val notice =
            rule.onNodeWithText(
                "Assetto Corsa EVO（Windows版）は現在正式リリース前のため、シミュレーターとKoDriverのバージョンの組み合わせによっては正しく動作しない場合があります。",
            )
        notice.assertIsDisplayed()
        simulator.value = Simulator.LmuWindows
        notice.assertDoesNotExist()
        simulator.value = Simulator.AceWindows
        notice.assertIsDisplayed()
    }

    @Test
    fun `両セグメントは選択状態を示し未選択側のタップだけ切り替えを通知する`() {
        val playLayout = mutableStateOf(false)
        var toggleCount = 0
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = ManualReadoutListUiState(playButtonLayoutEnabled = playLayout.value),
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                    onTogglePlayButtonLayout = {
                        toggleCount++
                        playLayout.value = !playLayout.value
                    },
                )
            }
        }
        val standard = rule.onNodeWithContentDescription("標準表示")
        val playButtons = rule.onNodeWithContentDescription("再生ボタン表示")
        standard.assertIsSelected().assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        playButtons.assertIsNotSelected().assert(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton),
        )
        standard.performClick()
        rule.runOnIdle { assertEquals(0, toggleCount) }
        playButtons.performClick()
        rule.runOnIdle { assertEquals(1, toggleCount) }
        standard.assertIsNotSelected()
        playButtons.assertIsSelected().performClick()
        rule.runOnIdle { assertEquals(1, toggleCount) }
        standard.performClick()
        rule.runOnIdle { assertEquals(2, toggleCount) }
        standard.assertIsSelected()
        playButtons.assertIsNotSelected()
    }

    @Test
    fun `セット数は両表示で更新され0件では表示しない`() {
        val state = mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("first"))))
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = state.value,
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                )
            }
        }
        rule.onNodeWithText("1セット").assertIsDisplayed()
        rule.runOnIdle {
            state.value = state.value.copy(sets = listOf(ManualReadoutSet("first"), ManualReadoutSet("second")))
        }
        rule.onNodeWithText("2セット").assertIsDisplayed()
        rule.runOnIdle { state.value = state.value.copy(playButtonLayoutEnabled = true) }
        rule.onNodeWithText("2セット").assertIsDisplayed()
        rule.runOnIdle { state.value = state.value.copy(sets = emptyList()) }
        rule.onNodeWithText("2セット").assertDoesNotExist()
        rule.onNodeWithText("0セット").assertDoesNotExist()
        rule.runOnIdle { state.value = state.value.copy(playButtonLayoutEnabled = false) }
        rule.onNodeWithText("0セット").assertDoesNotExist()
    }

    @Test
    fun `開始音トグルはセットがあるときだけ表示し状態を文言で示してタップで切り替えを通知する`() {
        val state = mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("first"))))
        var toggleCount = 0
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = state.value,
                    simulator = Simulator.LmuWindows,
                    simulatorName = "LMU",
                    onAddSet = {},
                    onReadSet = {},
                    onToggleStartSound = { toggleCount++ },
                )
            }
        }
        rule.onNodeWithText("開始音 OFF").assertIsDisplayed().assertIsOff()
        rule.onNodeWithText("開始音 OFF").performClick()
        rule.runOnIdle { assertEquals(1, toggleCount) }
        rule.runOnIdle { state.value = state.value.copy(startSoundEnabled = true) }
        rule.onNodeWithText("開始音 ON").assertIsDisplayed().assertIsOn()
        rule.runOnIdle { state.value = state.value.copy(sets = emptyList()) }
        rule.onNodeWithText("開始音 ON").assertDoesNotExist()
    }

    @Test
    fun `GT7選択時（デスクトップ）だけ再生元の案内を表示する`() {
        val simulator = mutableStateOf<Simulator>(Simulator.Gt7Ps5)
        rule.setContent {
            KoDriverTheme {
                ManualReadoutListPaneContent(
                    uiState = ManualReadoutListUiState(),
                    simulator = simulator.value,
                    simulatorName = "GT7",
                    onAddSet = {},
                    onReadSet = {},
                    onTogglePlayButtonLayout = {},
                )
            }
        }
        val hint = "読み上げ音声はWindows PCから再生されます。PS5からは再生されません。"
        rule.onNodeWithText(hint).assertIsDisplayed()

        rule.runOnIdle { simulator.value = Simulator.LmuWindows }

        rule.onNodeWithText(hint).assertDoesNotExist()
    }

    @Test
    fun `見出し行は標準表示でも再生ボタン表示でも一覧と一緒にスクロールする`() {
        val playLayout = mutableStateOf(false)
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 400.dp)) {
                    ManualReadoutListPaneContent(
                        uiState =
                            ManualReadoutListUiState(
                                playButtonLayoutEnabled = playLayout.value,
                                sets = List(40) { ManualReadoutSet("set-$it") },
                            ),
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        onAddSet = {},
                        onReadSet = {},
                    )
                }
            }
        }
        listOf(false, true).forEach {
            rule.runOnIdle { playLayout.value = it }
            rule.onNodeWithText("40セット").assertIsDisplayed()
            rule.onNode(hasScrollToIndexAction()).performScrollToIndex(25)
            rule.onNodeWithText("40セット").assertDoesNotExist()
        }
    }

    @Test
    fun `空状態は高さが足りなければ見出し行ごとスクロールできる`() {
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 120.dp)) {
                    ManualReadoutListPaneContent(
                        uiState = ManualReadoutListUiState(),
                        simulator = Simulator.AceWindows,
                        simulatorName = "ACE",
                        onAddSet = {},
                        onReadSet = {},
                    )
                }
            }
        }
        rule
            .onNodeWithText("まだありません", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
    }
}
