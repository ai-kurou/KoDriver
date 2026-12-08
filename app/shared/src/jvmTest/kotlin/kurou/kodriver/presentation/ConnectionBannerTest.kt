package kurou.kodriver.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

internal class FakeHapticFeedback : HapticFeedback {
    val performedTypes = mutableListOf<HapticFeedbackType>()

    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
        performedTypes += hapticFeedbackType
    }
}

class ConnectionBannerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `状態とアイコンタイプの組ごとにメッセージが表示される`() {
        val cases =
            listOf(
                ConnectionBannerUiState(ConnectionBannerStatus.CONNECTED, "接続済み", ConnectionBannerIconType.NETWORK),
                ConnectionBannerUiState(ConnectionBannerStatus.DISCONNECTED, "切断中", ConnectionBannerIconType.NETWORK),
                ConnectionBannerUiState(ConnectionBannerStatus.UNCHECKED, "確認中", ConnectionBannerIconType.NETWORK),
                ConnectionBannerUiState(
                    ConnectionBannerStatus.CONNECTED,
                    "LMU接続済み",
                    ConnectionBannerIconType.SIMULATOR,
                ),
                ConnectionBannerUiState(
                    ConnectionBannerStatus.DISCONNECTED,
                    "LMU未接続",
                    ConnectionBannerIconType.SIMULATOR,
                ),
            )
        var uiState by mutableStateOf(cases.first())
        composeRule.setContent { ConnectionBannerContent(uiState = uiState) }

        cases.forEach { case ->
            composeRule.runOnIdle { uiState = case }

            composeRule.onNodeWithText(case.message).assertIsDisplayed()
        }
    }

    @Test
    fun `isTappableかつonClickがある場合にタップ可能でシェブロンが表示される`() {
        var clicked = false
        composeRule.setContent {
            ConnectionBannerContent(
                uiState =
                    ConnectionBannerUiState(
                        status = ConnectionBannerStatus.UNCHECKED,
                        message = "IPアドレスが未設定です",
                        iconType = ConnectionBannerIconType.NETWORK,
                        isTappable = true,
                    ),
                onClick = { clicked = true },
            )
        }

        composeRule.onNodeWithText("IPアドレスが未設定です").assertHasClickAction()
        composeRule.onNodeWithText("IPアドレスが未設定です").performClick()
        assertEquals(true, clicked)
    }

    @Test
    fun `タップ可能な場合にタップするとハプティックフィードバックを発生させる`() {
        val haptic = FakeHapticFeedback()
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                ConnectionBannerContent(
                    uiState =
                        ConnectionBannerUiState(
                            status = ConnectionBannerStatus.UNCHECKED,
                            message = "IPアドレスが未設定です",
                            iconType = ConnectionBannerIconType.NETWORK,
                            isTappable = true,
                        ),
                    onClick = {},
                )
            }
        }

        composeRule.onNodeWithText("IPアドレスが未設定です").performClick()

        assertEquals(listOf(HapticFeedbackType.ContextClick), haptic.performedTypes)
    }

    @Test
    fun `タップ不可の場合はタップしてもハプティックフィードバックを発生させない`() {
        val haptic = FakeHapticFeedback()
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptic) {
                ConnectionBannerContent(
                    uiState =
                        ConnectionBannerUiState(
                            status = ConnectionBannerStatus.UNCHECKED,
                            message = "確認中",
                            iconType = ConnectionBannerIconType.NETWORK,
                            isTappable = false,
                        ),
                    onClick = {},
                )
            }
        }

        composeRule.onNodeWithText("確認中").performClick()

        assertEquals(emptyList(), haptic.performedTypes)
    }

    @Test
    fun `isTappableがfalseの場合はタップ不可でシェブロンが表示されない`() {
        composeRule.setContent {
            ConnectionBannerContent(
                uiState =
                    ConnectionBannerUiState(
                        status = ConnectionBannerStatus.UNCHECKED,
                        message = "確認中",
                        iconType = ConnectionBannerIconType.NETWORK,
                        isTappable = false,
                    ),
                onClick = {},
            )
        }

        composeRule.onNodeWithText("確認中").assertHasNoClickAction()
    }

    @Test
    fun `isTappableがtrueでもonClickがnullの場合はタップ不可`() {
        composeRule.setContent {
            ConnectionBannerContent(
                uiState =
                    ConnectionBannerUiState(
                        status = ConnectionBannerStatus.UNCHECKED,
                        message = "確認中",
                        iconType = ConnectionBannerIconType.NETWORK,
                        isTappable = true,
                    ),
                onClick = null,
            )
        }

        composeRule.onNodeWithText("確認中").assertHasNoClickAction()
    }

    @Test
    fun `pulseScaleとpulseAlphaはprogress0で最小値progress1で1になる`() {
        assertEquals(0.85f, pulseScale(0f))
        assertEquals(1f, pulseScale(1f))
        assertEquals(0.45f, pulseAlpha(0f))
        assertEquals(1f, pulseAlpha(1f))
    }
}
