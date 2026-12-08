package kurou.kodriver.presentation

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.window.core.layout.WindowSizeClass
import kurou.kodriver.feature.otherlist.TtsUnavailableGuidance
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class AppScreenContentTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `その他画面に選択中のシミュレーターIDとスクロール要求を渡す`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "ace_windows",
                otherListScrollToTopRequest = 3,
                otherContent = { scrollToTopRequest, selectedSimulatorId ->
                    Text("$selectedSimulatorId: $scrollToTopRequest")
                },
            )
        }

        rule.onNodeWithText("その他").performClick()
        rule.onNodeWithText("ace_windows: 3").assertIsDisplayed()
    }

    @Test
    fun `手動画面に選択中のシミュレーターIDを渡し変更時に更新する`() {
        val selectedSimulatorId = mutableStateOf("lmu_windows")
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = selectedSimulatorId.value,
                manualReadoutContent = { simulatorId, _ -> Text("手動画面: $simulatorId") },
            )
        }

        rule.onNodeWithText("手動").performClick()
        rule.onNodeWithText("手動画面: lmu_windows").assertIsDisplayed()
        rule.runOnIdle { selectedSimulatorId.value = "ace_windows" }
        rule.onNodeWithText("手動画面: ace_windows").assertIsDisplayed()
        rule.onNodeWithText("手動画面: lmu_windows").assertDoesNotExist()
    }

    @Test
    fun `IPアドレスの設定へ誘導する接続バナーをタップするとその他タブに切り替えてから処理する`() {
        var tapCount = 0
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                bannerUiState =
                    ConnectionBannerUiState(
                        message = "接続バナー",
                        isTappable = true,
                        tapNavigationTarget = ConnectionBannerNavigationTarget.ServerIp,
                    ),
                onBannerTap = { tapCount++ },
                autoReadoutContent = { Text("自動画面") },
                otherContent = { _, _ -> Text("その他画面") },
            )
        }

        rule.onNodeWithText("自動画面").assertIsDisplayed()
        rule.onNodeWithText("接続バナー").performClick()

        rule.onNodeWithText("その他画面").assertIsDisplayed()
        assertEquals(1, tapCount)
    }

    @Test
    fun `ローカルネットワーク権限の接続バナーをタップしてもタブを切り替えずに処理する`() {
        var tapCount = 0
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                bannerUiState =
                    ConnectionBannerUiState(
                        message = "接続バナー",
                        isTappable = true,
                        tapNavigationTarget = ConnectionBannerNavigationTarget.AccessLocalNetworkPermission,
                    ),
                onBannerTap = { tapCount++ },
                autoReadoutContent = { Text("自動画面") },
                otherContent = { _, _ -> Text("その他画面") },
            )
        }

        rule.onNodeWithText("接続バナー").performClick()

        rule.onNodeWithText("自動画面").assertIsDisplayed()
        rule.onNodeWithText("その他画面").assertDoesNotExist()
        assertEquals(1, tapCount)
    }

    @Test
    fun `音声タブをタップするとspeechRecognitionContentを表示する`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                speechRecognitionContent = { Text("音声画面") },
            )
        }

        rule.onNodeWithText("音声").performClick()
        rule.onNodeWithText("音声画面").assertIsDisplayed()
    }

    @Test
    fun `両バナー表示時だけ背景色の隙間を表示する`() {
        val connectionVisible = mutableStateOf(true)
        val reason = mutableStateOf<TtsUnavailableGuidance?>(TtsUnavailableGuidance.EngineMissing)
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                bannerUiState = ConnectionBannerUiState(isVisible = connectionVisible.value),
                ttsUnavailableGuidance = reason.value,
            )
        }
        rule.onNodeWithTag("connectionTtsBannerGap").assertIsDisplayed()
        rule.runOnIdle { connectionVisible.value = false }
        rule.onNodeWithTag("connectionTtsBannerGap").assertDoesNotExist()
        rule.runOnIdle { reason.value = null }
        rule.mainClock.advanceTimeBy(300)
        rule.onNodeWithTag("connectionTtsBannerGap").assertDoesNotExist()
        rule.runOnIdle { connectionVisible.value = true }
        rule.onNodeWithTag("connectionTtsBannerGap").assertDoesNotExist()
        rule.runOnIdle { reason.value = TtsUnavailableGuidance.EngineMissing }
        rule.onNodeWithTag("connectionTtsBannerGap").assertIsDisplayed()
    }

    @Test
    fun `接続状況とTTS警告を同時表示し警告をタップしてもタブは変わらない`() {
        var actionCount = 0
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                bannerUiState =
                    ConnectionBannerUiState(
                        status = ConnectionBannerStatus.CONNECTED,
                        message = "シミュレーターに接続中",
                    ),
                ttsUnavailableGuidance = TtsUnavailableGuidance.EngineMissing,
                onTtsAction = { actionCount++ },
                autoReadoutContent = { Text("読み上げ画面") },
                otherContent = { _, _ -> Text("その他画面") },
            )
        }
        rule.onNodeWithText("シミュレーターに接続中").assertIsDisplayed()
        rule.onNodeWithText("このまま使う").assertDoesNotExist()
        rule.onNodeWithText("音声読み上げを利用できません").performClick()
        rule.onNodeWithText("インストール").performClick()
        assertEquals(1, actionCount)
        rule.onNodeWithText("このまま使う").performClick()
        rule.onNodeWithText("読み上げ画面").assertIsDisplayed()
        rule.onNodeWithText("その他画面").assertDoesNotExist()
        rule.onNodeWithText("シミュレーターに接続中").assertIsDisplayed()
    }

    @Test
    fun `medium幅ではNavigationRailを使用する`() {
        val layoutType =
            WindowSizeClass(
                minWidthDp = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
                minHeightDp = 0,
            ).resolveNavigationSuiteType()

        assertEquals(NavigationSuiteType.NavigationRail, layoutType)
    }

    @Test
    fun `compact幅ではNavigationBarを使用する`() {
        val layoutType =
            WindowSizeClass(
                minWidthDp = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND - 1,
                minHeightDp = 0,
            ).resolveNavigationSuiteType()

        assertEquals(NavigationSuiteType.NavigationBar, layoutType)
    }

    @Test
    fun `自動読み上げタブを再タップするとonAutoReadoutTabReselectedが呼ばれる`() {
        var readoutReselectedCount = 0
        var otherReselectedCount = 0

        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                onAutoReadoutTabReselected = { readoutReselectedCount++ },
                onOtherTabReselected = { otherReselectedCount++ },
            )
        }

        rule.onNode(hasText("自動")).performClick()
        rule.waitForIdle()

        assertEquals(1, readoutReselectedCount)
        assertEquals(0, otherReselectedCount)
    }

    @Test
    fun `その他タブを再タップするとonOtherTabReselectedが呼ばれる`() {
        var readoutReselectedCount = 0
        var otherReselectedCount = 0

        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                onAutoReadoutTabReselected = { readoutReselectedCount++ },
                onOtherTabReselected = { otherReselectedCount++ },
            )
        }

        rule.onNode(hasText("その他")).performClick()
        rule.waitForIdle()
        assertEquals(0, otherReselectedCount)

        rule.onNode(hasText("その他")).performClick()
        rule.waitForIdle()

        assertEquals(0, readoutReselectedCount)
        assertEquals(1, otherReselectedCount)
    }

    @Test
    fun `別タブに切り替えてもreselectedコールバックは呼ばれない`() {
        var readoutReselectedCount = 0
        var otherReselectedCount = 0

        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                onAutoReadoutTabReselected = { readoutReselectedCount++ },
                onOtherTabReselected = { otherReselectedCount++ },
            )
        }

        rule.onNode(hasText("その他")).performClick()
        rule.waitForIdle()
        rule.onNode(hasText("自動")).performClick()
        rule.waitForIdle()

        assertEquals(0, readoutReselectedCount)
        assertEquals(0, otherReselectedCount)
    }

    @Test
    fun `dynamicColorEnabledがtrueでもJVMではフォールバックのテーマで描画される`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                dynamicColorEnabled = true,
            )
        }

        rule.onNode(hasText("その他")).assertExists()
    }

    @Test
    fun `hapticFeedbackEnabledがtrueの場合タップ時のハプティックが伝播する`() {
        val fakeHaptic = FakeHapticFeedback()

        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides fakeHaptic) {
                AppScreenContent(
                    layoutType = NavigationSuiteType.NavigationBar,
                    hapticFeedbackEnabled = true,
                    otherContent = { _, _ ->
                        val haptic = LocalHapticFeedback.current
                        Text(
                            text = "OtherContent",
                            modifier =
                                Modifier.clickable {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.ContextClick,
                                    )
                                },
                        )
                    },
                )
            }
        }

        rule.onNode(hasText("その他")).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("OtherContent").performClick()
        rule.waitForIdle()

        assertEquals(
            listOf(HapticFeedbackType.ContextClick, HapticFeedbackType.ContextClick),
            fakeHaptic.performedTypes,
        )
    }

    @Test
    fun `hapticFeedbackEnabledがfalseの場合タップ時のハプティックが伝播しない`() {
        val fakeHaptic = FakeHapticFeedback()

        rule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides fakeHaptic) {
                AppScreenContent(
                    layoutType = NavigationSuiteType.NavigationBar,
                    hapticFeedbackEnabled = false,
                    otherContent = { _, _ ->
                        val haptic = LocalHapticFeedback.current
                        Text(
                            text = "OtherContent",
                            modifier =
                                Modifier.clickable {
                                    haptic.performHapticFeedback(
                                        HapticFeedbackType.ContextClick,
                                    )
                                },
                        )
                    },
                )
            }
        }

        rule.onNode(hasText("その他")).performClick()
        rule.waitForIdle()
        rule.onNodeWithText("OtherContent").performClick()
        rule.waitForIdle()

        assertEquals(emptyList(), fakeHaptic.performedTypes)
    }

    @Test
    fun `selectedSimulatorIdがlmu_windowsの場合LMUが表示される`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "lmu_windows",
            )
        }

        rule.onNode(hasText("LMU (Win)")).assertExists()
    }

    @Test
    fun `選択中項目をタップするとシミュレーター選択メニューが開く`() {
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "lmu_windows",
            )
        }

        rule.onNode(hasText("LMU (Win)")).performClick()
        rule.waitForIdle()

        rule.onNode(hasContentDescription("Gran Turismo 7（PS5）")).assertExists()
    }

    @Test
    fun `メニューでシミュレーターを選択するとIDが渡され閉じる途中のタップは無視する`() {
        val selectedIds = mutableListOf<String>()

        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "lmu_windows",
                onSimulatorSelected = { selectedIds.add(it) },
            )
        }

        rule.onNode(hasText("LMU (Win)")).performClick()
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        rule.onNode(hasContentDescription("Gran Turismo 7（PS5）")).performClick()
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithTag("simulatorCard_lmu_windows").performClick()
        rule.mainClock.advanceTimeBy(500)

        rule.onNodeWithTag("simulatorSelectionScreen").assertDoesNotExist()
        assertEquals(listOf("gt7_ps5"), selectedIds)
    }

    @Test
    fun `シミュレーター選択画面は戻る操作で閉じて背面の操作に戻る`() {
        var onBack: (() -> Unit)? = null
        var selectedId: String? = null
        rule.setContent {
            AppScreenContent(
                layoutType = NavigationSuiteType.NavigationBar,
                selectedSimulatorId = "lmu_windows",
                onSimulatorSelected = { selectedId = it },
                backHandler = { _, _, back -> onBack = back },
            )
        }

        rule.onNode(hasText("LMU (Win)")).performClick()
        rule.waitForIdle()
        rule.onNode(hasText("LMU (Win)")).assertDoesNotExist()
        rule.runOnIdle { checkNotNull(onBack)() }
        rule.waitForIdle()

        rule.onNode(hasContentDescription("Gran Turismo 7（PS5）")).assertDoesNotExist()
        rule.onNode(hasText("LMU (Win)")).assertExists()
        assertEquals(null, selectedId)
    }
}
