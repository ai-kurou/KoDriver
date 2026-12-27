package kurou.kodriver.feature.otherconsoleipdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.mockk.clearMocks
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsole
import kurou.kodriver.domain.serverconnection.model.DiscoveredConsoleStatus
import kurou.kodriver.domain.serverconnection.model.Ps5Game
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherConsoleIpDiscoveryDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk()

    private val consoles =
        listOf(
            DiscoveredConsole("PS5-001", "192.168.1.20", DiscoveredConsoleStatus.Ready),
            DiscoveredConsole("PS5-002", "192.168.1.21", DiscoveredConsoleStatus.Standby),
        )

    private data class TriggerCase(
        val name: String,
        val expectedCall: String,
        val perform: () -> Unit,
    )

    @Test
    fun `高さが制限されても選べるように本文をスクロールできる`() {
        rule.setContent {
            OtherConsoleIpDiscoveryDialog(
                discoveredConsoles = consoles,
                selectedDiscoveredConsole = null,
                onConsoleSelected = {},
                onConfirm = {},
                onDismiss = {},
            )
        }

        rule.onNode(hasScrollAction()).assertExists()
    }

    @Test
    fun `一覧の行・OK・キャンセルのクリックで対応するコールバックが呼ばれる`() {
        every { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) } returns Unit
        val calls = mutableListOf<String>()
        val caseIndex = mutableStateOf(0)
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                KoDriverTheme {
                    key(caseIndex.value) {
                        OtherConsoleIpDiscoveryDialog(
                            discoveredConsoles = consoles,
                            selectedDiscoveredConsole = consoles.first(),
                            onConsoleSelected = { calls.add("select:${it.hostName}") },
                            onConfirm = { calls.add("onConfirm") },
                            onDismiss = { calls.add("onDismiss") },
                        )
                    }
                }
            }
        }
        val cases =
            listOf(
                TriggerCase("スタンバイの行をクリック", "select:PS5-002") {
                    rule.onNodeWithText("PS5-002 (192.168.1.21) · スタンバイ").performClick()
                },
                TriggerCase("OKボタンをクリック", "onConfirm") { rule.onNodeWithText("OK").performClick() },
                TriggerCase("キャンセルボタンをクリック", "onDismiss") { rule.onNodeWithText("キャンセル").performClick() },
            )

        cases.forEachIndexed { index, triggerCase ->
            rule.runOnIdle {
                calls.clear()
                clearMocks(haptic, answers = false)
                caseIndex.value = index
            }
            rule.waitForIdle()

            triggerCase.perform()

            assertEquals(listOf(triggerCase.expectedCall), calls, "${triggerCase.name}: コールバックの呼び出し")
            verify(exactly = 1) { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) }
            confirmVerified(haptic)
        }
    }

    @Test
    fun `GT7の応答を確認できた起動中のPS5にだけGT7起動中を表示し、スタンバイが新しければスタンバイを優先する`() {
        rule.setContent {
            KoDriverTheme {
                OtherConsoleIpDiscoveryDialog(
                    discoveredConsoles = consoles.map { it.copy(runningGames = setOf(Ps5Game.Gt7)) },
                    selectedDiscoveredConsole = consoles.first(),
                    onConsoleSelected = {},
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }

        rule.onNodeWithText("PS5-001 (192.168.1.20) · 起動中 · GT7起動中").assertIsDisplayed()
        rule.onNodeWithText("PS5-002 (192.168.1.21) · スタンバイ").assertIsDisplayed()
    }
}
