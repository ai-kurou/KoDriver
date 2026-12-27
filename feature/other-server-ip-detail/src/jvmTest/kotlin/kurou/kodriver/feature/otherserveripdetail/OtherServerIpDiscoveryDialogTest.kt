package kurou.kodriver.feature.otherserveripdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import kurou.kodriver.domain.serverconnection.model.DiscoveredServer
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class OtherServerIpDiscoveryDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private val haptic: HapticFeedback = mockk()

    private val servers =
        listOf(
            DiscoveredServer(hostName = "DESKTOP-ABC123", ipAddress = "192.168.1.10"),
            DiscoveredServer(hostName = "DESKTOP-XYZ999", ipAddress = "192.168.1.20"),
        )

    private data class TriggerCase(
        val name: String,
        val expectedCall: String,
        val perform: () -> Unit,
    )

    @Test
    fun `高さが制限されても選べるように本文をスクロールできる`() {
        rule.setContent {
            OtherServerIpDiscoveryDialog(
                discoveredServers = servers,
                selectedDiscoveredServer = null,
                onServerSelected = {},
                onConfirm = {},
                onDismiss = {},
            )
        }

        rule.onNode(hasScrollAction()).assertExists()
    }

    @Test
    fun `OKとキャンセルのクリックでハプティックとonConfirm又はonDismissが一度ずつ呼ばれる`() {
        every { haptic.performHapticFeedback(HapticFeedbackType.ContextClick) } returns Unit
        val calls = mutableListOf<String>()
        val caseIndex = mutableStateOf(0)
        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                KoDriverTheme {
                    key(caseIndex.value) {
                        OtherServerIpDiscoveryDialog(
                            discoveredServers = servers,
                            selectedDiscoveredServer = servers.first(),
                            onServerSelected = {},
                            onConfirm = { calls.add("onConfirm") },
                            onDismiss = { calls.add("onDismiss") },
                        )
                    }
                }
            }
        }
        val cases =
            listOf(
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
}
