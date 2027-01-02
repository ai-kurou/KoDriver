package kurou.kodriver.feature.manualreadoutdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import kurou.kodriver.buildlogic.screenshottest.captureRoboImage
import kurou.kodriver.buildlogic.screenshottest.composeScreenshotTest
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.acewindows.model.aceWindowsManualReadoutItemDefinitions
import kurou.kodriver.domain.gt7ps5.model.gt7Ps5ManualReadoutItemDefinitions
import kurou.kodriver.domain.lmuwindows.model.lmuWindowsManualReadoutItemKeys
import kurou.kodriver.domain.model.AceWindowsReadoutItemKey
import kurou.kodriver.domain.model.AcrWindowsReadoutItemKey
import kurou.kodriver.domain.model.HotkeyRegistrationState
import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey
import kurou.kodriver.domain.model.LmuWindowsReadoutItemKey
import kurou.kodriver.domain.model.MANUAL_READOUT_SET_ITEM_MAX
import kurou.kodriver.domain.model.ManualReadoutHotkeyModifiers
import kurou.kodriver.domain.model.ReadoutItemKeyRegistry
import kurou.kodriver.domain.model.Simulator
import org.junit.Test

class ManualReadoutSetDetailPaneScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `セット名のインライン編集`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                        ManualReadoutSetDetailPane(
                            uiState =
                                ManualReadoutSetDetailUiState(
                                    simulator = Simulator.LmuWindows,
                                    setNumber = 1,
                                    name = "決勝用",
                                ),
                            onAddItem = {},
                            onDelete = {},
                            showHotkey = false,
                        )
                    }
                }
            }
            onNodeWithContentDescription("セット名を編集").performClick()
            onNodeWithText("3/20", useUnmergedTree = true).assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `GT7の残り燃料と周回数の文言`() = screenshot(gt7Ps5ManualReadoutItemDefinitions.keys.toList(), selected = true)

    @Test
    fun `GT7の項目追加シート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutItemPickerSheetContent(
                                itemKeys = gt7Ps5ManualReadoutItemDefinitions.keys.toList(),
                                selectedCount = 0,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("自己ベストラップ").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    // 撮影ウィンドウの高さ（1080dp）に収まらないため先頭だけを撮る。末尾は ManualReadoutItemPickerSheetBottomScreenshotTest で撮る。
    @Test
    fun `項目追加シート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutItemPickerSheetContent(
                                itemKeys = lmuWindowsManualReadoutItemKeys(),
                                selectedCount = 0,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("読み上げる項目を選択").assertIsDisplayed()
            onRoot().captureRoboImage()
        }

    @Test
    fun `項目あり`() = screenshot(lmuWindowsManualReadoutItemKeys())

    @Test
    fun `項目なし`() = screenshot(emptyList())

    @Test
    fun `戻るボタンなし`() = screenshot(lmuWindowsManualReadoutItemKeys(), canNavigateBack = false)

    @Test
    fun `削除ダイアログ`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Box(modifier = Modifier.requiredSize(480.dp, 320.dp)) {
                        ManualReadoutSetDeleteConfirmDialog({}, {})
                    }
                }
            }
            onNode(isDialog()).captureRoboImage()
        }

    @Test
    fun `タイヤ温度の文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
            ),
            selected = true,
        )

    @Test
    fun `ブレーキ温度の文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
            ),
            selected = true,
        )

    @Test
    fun `選択項目の既定文言欄`() = screenshot(lmuWindowsManualReadoutItemKeys(), selected = true)

    @Test
    fun `選択項目の既定文言欄 最下部までスクロール`() =
        screenshot(lmuWindowsManualReadoutItemKeys(), selected = true, scrollToBottom = true)

    @Test
    fun `編集文言と未知プレースホルダー警告`() {
        val keys = lmuWindowsManualReadoutItemKeys()
        screenshot(keys, selected = true, itemTexts = mapOf(keys.first() to "残量{unknown}%"))
    }

    @Test
    fun `空欄の文言`() {
        val keys = lmuWindowsManualReadoutItemKeys()
        screenshot(keys, selected = true, itemTexts = keys.associateWith { "" })
    }

    @Test
    fun `ホットキー未割り当て`() = screenshot(emptyList(), hotkey = null to null)

    @Test
    fun `GT7ではSimHub手順書リンクなし`() = screenshot(gt7Ps5ManualReadoutItemDefinitions.keys.toList(), hotkey = null to null)

    @Test
    fun `ホットキー割り当て済み`() = screenshot(emptyList(), hotkey = 0x41 to null)

    @Test
    fun `ホットキー他セット重複`() =
        screenshot(
            emptyList(),
            hotkey =
                0x30 to ManualReadoutHotkeyConflict.OtherSet(Simulator.Gt7Ps5, 2),
        )

    @Test
    fun `ホットキー登録競合と再試行`() =
        screenshot(emptyList(), hotkey = 0x41 to null, registration = HotkeyRegistrationState.Conflict)
}

class ManualReadoutHotkeyMenuScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `ホットキーの修飾キー選択メニューを開いた状態`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                            ManualReadoutSetDetailPane(
                                uiState =
                                    ManualReadoutSetDetailUiState(
                                        simulator = Simulator.LmuWindows,
                                        setNumber = 1,
                                        hotkeyVirtualKeyCode = 0x41,
                                    ),
                                showHotkey = true,
                                onAddItem = {},
                                onDelete = {},
                            )
                        }
                    }
                }
            }
            onNodeWithTag("manual_readout_hotkey_modifiers").performClick()
            onNodeWithTag("manual_readout_hotkey_modifiers_${ManualReadoutHotkeyModifiers.entries.last().name}")
                .assertIsDisplayed()
            onNode(isPopup()).captureRoboImage()
        }
}

/** 下端が撮影ウィンドウに収まらない画面を、最下部までスクロールして撮影する。 */
class ManualReadoutSetDetailPaneBottomScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `タイヤ温度の文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                LmuWindowsReadoutItemKey.TyreTemperature.Root.value,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
            ),
            selected = true,
            scrollToBottom = true,
        )

    @Test
    fun `ブレーキ温度の文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                LmuWindowsReadoutItemKey.BrakeTemperature.Root.value,
                LmuWindowsReadoutItemKey.BrakeWear.Root.value,
                LmuWindowsReadoutItemKey.TyreWear.Root.value,
            ),
            selected = true,
            scrollToBottom = true,
        )

    @Test
    fun `空欄の文言`() {
        val keys = lmuWindowsManualReadoutItemKeys()
        screenshot(keys, selected = true, itemTexts = keys.associateWith { "" }, scrollToBottom = true)
    }
}

class ManualReadoutSetDetailPaneAceScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `ACEの残り燃料の文言`() = screenshot(aceWindowsManualReadoutItemDefinitions.keys.toList(), selected = true)

    @Test
    fun `ACEのタイヤ温度の文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                AceWindowsReadoutItemKey.TyreTemperature.Root.value,
                AceWindowsReadoutItemKey.RemainingFuel.Root.value,
                AceWindowsReadoutItemKey.MyBestLap.Root.value,
            ),
            selected = true,
        )

    @Test
    fun `ACEの項目追加シート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutItemPickerSheetContent(
                                itemKeys = aceWindowsManualReadoutItemDefinitions.keys.toList(),
                                selectedCount = 0,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("タイヤ温度").assertIsDisplayed()
            onRoot().captureRoboImage()
        }
}

class ManualReadoutSetDetailPaneAcrScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `ACRのブレーキ温度の文言欄と連結プレビュー`() =
        screenshot(listOf(AcrWindowsReadoutItemKey.BrakeTemperature.Root.value), selected = true)

    @Test
    fun `ACRの項目追加シート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutItemPickerSheetContent(
                                itemKeys = manualReadoutItemKeysOf(Simulator.AcrWindows),
                                selectedCount = 0,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("残り距離").assertIsDisplayed()
            onRoot().captureRoboImage()
        }
}

class ManualReadoutSetDetailPaneIracingScreenshotTest {
    init {
        registerAllManualReadoutSimulators()
    }

    @Test
    fun `iRacingのエンジン警告とインシデントポイントの文言欄と連結プレビュー`() =
        screenshot(
            listOf(
                IracingWindowsReadoutItemKey.EngineWarning.Root.value,
                IracingWindowsReadoutItemKey.IncidentPoint.Root.value,
            ),
            selected = true,
        )

    @Test
    fun `iRacingの項目追加シート`() =
        composeScreenshotTest {
            setContent {
                KoDriverTheme {
                    Surface {
                        Column(modifier = Modifier.requiredSize(480.dp, 1080.dp)) {
                            ManualReadoutItemPickerSheetContent(
                                itemKeys = manualReadoutItemKeysOf(Simulator.IracingWindows),
                                selectedCount = 0,
                                onSelect = {},
                            )
                        }
                    }
                }
            }
            onNodeWithText("FFB出力").assertIsDisplayed()
            onRoot().captureRoboImage()
        }
}

private fun screenshot(
    keys: List<String>,
    canNavigateBack: Boolean = true,
    selected: Boolean = false,
    itemTexts: Map<String, String> = emptyMap(),
    hotkey: Pair<Int?, ManualReadoutHotkeyConflict?>? = null,
    registration: HotkeyRegistrationState = HotkeyRegistrationState.Unsupported,
    scrollToBottom: Boolean = false,
) = composeScreenshotTest {
    val showSimHubGuideLink = simulatorForKeys(keys) != Simulator.Gt7Ps5
    setContent {
        KoDriverTheme {
            Surface {
                Box(modifier = Modifier.requiredSize(1560.dp, 1080.dp)) {
                    ManualReadoutSetDetailPane(
                        uiState =
                            ManualReadoutSetDetailUiState(
                                simulator = simulatorForKeys(keys),
                                setNumber = 1,
                                availableItemKeys = keys,
                                selectedItemKeys =
                                    if (selected) keys.take(MANUAL_READOUT_SET_ITEM_MAX) else emptyList(),
                                itemTexts = itemTexts,
                                hotkeyVirtualKeyCode = hotkey?.first,
                                hotkeyConflict = hotkey?.second,
                                hotkeyRegistrationState = registration,
                            ),
                        showHotkey = hotkey != null,
                        showSimHubGuideLink = showSimHubGuideLink,
                        onAddItem = {},
                        onDelete = {},
                        canNavigateBack = canNavigateBack,
                    )
                }
            }
        }
    }
    if (hotkey != null) {
        val guideLink = onNodeWithText("ステアリングのボタンから実行する方法を見る")
        if (showSimHubGuideLink) guideLink.assertIsDisplayed() else guideLink.assertDoesNotExist()
    }
    scrollToBottomIf(scrollToBottom)
    onRoot().captureRoboImage()
}

private fun SemanticsNodeInteractionsProvider.scrollToBottomIf(enabled: Boolean) {
    if (!enabled) return
    onAllNodes(
        hasScrollAction(),
    ).onFirst().performTouchInput { repeat(SCROLL_TO_BOTTOM_SWIPE_COUNT) { swipeUp() } }
}

private fun manualReadoutItemKeysOf(simulator: Simulator): List<String> =
    checkNotNull(ReadoutItemKeyRegistry.manualReadoutSpecOf(simulator.id)).itemDefinitions.keys.toList()

private fun simulatorForKeys(keys: List<String>): Simulator =
    when {
        keys.any { it in gt7Ps5ManualReadoutItemDefinitions.keys.toList() } -> Simulator.Gt7Ps5
        keys.any { it in aceWindowsManualReadoutItemDefinitions.keys.toList() } -> Simulator.AceWindows
        keys.any { it in manualReadoutItemKeysOf(Simulator.AcrWindows) } -> Simulator.AcrWindows
        keys.any { it in manualReadoutItemKeysOf(Simulator.IracingWindows) } -> Simulator.IracingWindows
        else -> Simulator.LmuWindows
    }

private const val SCROLL_TO_BOTTOM_SWIPE_COUNT = 5
