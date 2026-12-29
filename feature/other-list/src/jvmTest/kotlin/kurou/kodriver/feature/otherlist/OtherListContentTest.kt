package kurou.kodriver.feature.otherlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import kurou.kodriver.core.designsystem.KoDriverTheme
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class OtherListContentTest {
    @get:Rule
    val rule = createComposeRule()

    private val compactWindowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(400f, 800f)

    private val singlePaneDirective =
        PaneScaffoldDirective(
            maxHorizontalPartitions = 1,
            horizontalPartitionSpacerSize = 0.dp,
            maxVerticalPartitions = 1,
            verticalPartitionSpacerSize = 0.dp,
            defaultPanePreferredWidth = 360.dp,
            excludedBounds = emptyList(),
        )

    @Test
    fun `large以上の幅では未選択時は一覧のみで選択時は一覧と詳細を表示する`() {
        val selected = mutableStateOf(false)
        val widthDp = mutableStateOf(1200)
        rule.setContent {
            val sizeClass = WindowSizeClass(minWidthDp = widthDp.value, minHeightDp = 0)
            val directive = calculatePaneScaffoldDirective(WindowAdaptiveInfo(sizeClass, Posture()))
            KoDriverTheme {
                CompositionLocalProvider(LocalDensity provides Density(0.5f)) {
                    Box(modifier = Modifier.requiredSize(widthDp.value.dp, 640.dp)) {
                        OtherListContent(
                            uiState =
                                OtherListUiState(
                                    items = listOf(OtherListItemType.VoicePitch),
                                    selectedItem = if (selected.value) OtherListItemType.VoicePitch else null,
                                ),
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowSizeClass = sizeClass,
                            scaffoldDirective = directive,
                            detailContent = { _, _, _, _, _, _ -> Text("詳細スロット") },
                        )
                    }
                }
            }
        }
        listOf(1200, 1600).forEach { width ->
            rule.runOnIdle { widthDp.value = width }
            rule.onNodeWithText("声の高さ").assertIsDisplayed()
            rule.onNodeWithText("詳細スロット").assertDoesNotExist()
            rule.runOnIdle { selected.value = true }
            rule.onNodeWithText("声の高さ").assertIsDisplayed()
            rule.onNodeWithText("詳細スロット").assertIsDisplayed()
            rule.runOnIdle { selected.value = false }
            rule.onNodeWithText("声の高さ").assertIsDisplayed()
            rule.onNodeWithText("詳細スロット").assertDoesNotExist()
        }
    }

    @Test
    fun `選択解除後の退出フェード中は詳細と添付ログIDを残しフェード後に消す`() {
        val state =
            mutableStateOf(
                OtherListUiState(
                    items = listOf(OtherListItemType.Feedback),
                    selectedItem = OtherListItemType.Feedback,
                    selectedFeedbackTelemetryLogId = 5L,
                ),
            )
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                    OtherListContent(
                        uiState = state.value,
                        onItemSelected = {},
                        onClearSelectedItem = {},
                        windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                        detailContent = { _, _, _, logId, _, _ -> Text("詳細 ログ${logId ?: "なし"}") },
                    )
                }
            }
        }
        rule.onNodeWithText("詳細 ログ5").assertExists()
        rule.mainClock.autoAdvance = false
        rule.runOnIdle { state.value = state.value.copy(selectedItem = null, selectedFeedbackTelemetryLogId = null) }
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText("詳細 ログ5").assertExists()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onNodeWithText("詳細 ログ5").assertDoesNotExist()
    }

    @Test
    fun `ログ削除ダイアログの確認とキャンセルを配線する`() {
        var confirmed = 0
        var dismissed = 0
        rule.setContent {
            KoDriverTheme {
                OtherListContent(
                    uiState = OtherListUiState(reset = OtherListResetUiState(status = ResetStatus.Confirming)),
                    onItemSelected = {},
                    onClearSelectedItem = {},
                    onResetConfirm = { confirmed++ },
                    onResetDismiss = { dismissed++ },
                )
            }
        }
        rule.onNodeWithText("すべてのシミュレーターのログを削除します。この操作は元に戻せません。").assertExists()
        rule.onNodeWithText("キャンセル").performClick()
        assertEquals(1, dismissed)
        rule.onNodeWithText("削除", substring = false).performClick()
        assertEquals(1, confirmed)
    }

    @Test
    fun `削除結果の成功と失敗をスナックバーで通知して消費する`() {
        var succeeded by mutableStateOf<Boolean?>(true)
        var consumed = 0
        rule.setContent {
            KoDriverTheme {
                OtherListContent(
                    uiState =
                        OtherListUiState(
                            reset =
                                OtherListResetUiState(
                                    status = succeeded.toResetStatus(),
                                ),
                        ),
                    onItemSelected = {},
                    onClearSelectedItem = {},
                    onResetResultConsumed = { consumed++ },
                )
            }
        }
        rule.onNodeWithText("すべてのログを削除しました").assertExists()
        rule.waitUntil(timeoutMillis = 5_000L) { consumed == 1 }
        rule.runOnIdle { succeeded = false }
        rule.onNodeWithText("ログの削除に失敗しました").assertExists()
        rule.waitUntil(timeoutMillis = 5_000L) { consumed == 2 }
    }

    @Test
    fun `削除結果の表示中にタブを離れると結果を消費する`() {
        var visible by mutableStateOf(true)
        var consumed = 0
        rule.setContent {
            KoDriverTheme {
                if (visible) {
                    OtherListContent(
                        uiState = OtherListUiState(reset = OtherListResetUiState(status = ResetStatus.Succeeded)),
                        onItemSelected = {},
                        onClearSelectedItem = {},
                        onResetResultConsumed = { consumed++ },
                    )
                }
            }
        }
        rule.onNodeWithText("すべてのログを削除しました").assertExists()
        rule.runOnIdle { visible = false }
        rule.waitUntil(timeoutMillis = 5_000L) { consumed >= 1 }
        assertTrue(consumed >= 1)
    }

    @Test
    fun `ログをすべて削除をタップしても選択や詳細遷移を行わない`() {
        var selectedItem by mutableStateOf<OtherListItemType?>(null)
        var backEnabled = false
        var detailDisplayed = false
        var resetClicked = false
        rule.setContent {
            OtherListContent(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.DeleteAllLogs),
                        selectedItem = selectedItem,
                    ),
                onResetClick = { resetClicked = true },
                onItemSelected = { selectedItem = it },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled, _, _ -> backEnabled = enabled },
                detailContent = { _, _, _, _, _, _ -> detailDisplayed = true },
            )
        }

        rule.onNodeWithText("ログをすべて削除").assertExists().performTouchInput { click() }
        rule.waitForIdle()

        assertTrue(resetClicked)
        assertEquals(null, selectedItem)
        assertFalse(backEnabled)
        assertFalse(detailDisplayed)
    }

    // 呼び出すと、開いている詳細を閉じたときのフォーカスの戻り先がこの行へ移ってしまう
    @Test
    fun `共有メモリの読み出し間隔をタップしても選択を通知しない`() {
        var selected = false
        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.SharedMemoryPollingInterval)),
                onItemSelected = { selected = true },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { _, _, _ -> },
                detailContent = { _, _, _, _, _, _ -> },
            )
        }

        rule.onNodeWithText("共有メモリの読み出し間隔").performTouchInput { click() }
        rule.waitForIdle()

        assertFalse(selected)
    }

    @Test
    fun `ウェイクワードホットキーをタップすると選択して詳細ペインへ遷移する`() {
        var selectedItem by mutableStateOf<OtherListItemType?>(null)
        var backEnabled = false
        var detailDisplayed = false

        rule.setContent {
            OtherListContent(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.WakeWordHotkey),
                        selectedItem = selectedItem,
                    ),
                onItemSelected = { selectedItem = it },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled, _, _ -> backEnabled = enabled },
                detailContent = { _, _, _, _, _, _ -> detailDisplayed = true },
            )
        }

        rule.onNodeWithText("ウェイクワードホットキー").assertExists().performTouchInput { click() }
        rule.waitForIdle()

        assertEquals(OtherListItemType.WakeWordHotkey, selectedItem)
        assertTrue(backEnabled)
        assertTrue(detailDisplayed)
    }

    @Test
    fun `文字色をタップするとダイアログを開き詳細ペインへ遷移しない`() {
        var selectedItem by mutableStateOf<OtherListItemType?>(null)
        var backEnabled = false
        var detailDisplayed = false
        var dialogOpened = false

        rule.setContent {
            OtherListContent(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.OverlayTextColor),
                        selectedItem = selectedItem,
                    ),
                onOpenOverlayTextColorDialog = { dialogOpened = true },
                onItemSelected = { selectedItem = it },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled, _, _ -> backEnabled = enabled },
                detailContent = { _, _, _, _, _, _ -> detailDisplayed = true },
            )
        }

        rule.onNodeWithText("文字色").assertExists().performTouchInput { click() }
        rule.waitForIdle()

        assertTrue(dialogOpened)
        assertEquals(null, selectedItem)
        assertFalse(backEnabled)
        assertFalse(detailDisplayed)
    }

    @Test
    fun `Windows音声設定の案内をクリックするとコールバックを呼ぶ`() {
        var opened = 0
        var selected = false
        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.WindowsSpeechUnavailable)),
                onItemSelected = { selected = true },
                onClearSelectedItem = {},
                onOpenWindowsSpeechSettings = { opened++ },
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
            )
        }

        rule.onNodeWithText("Windowsの日本語音声を設定").performClick()

        assertEquals(1, opened)
        assertFalse(selected)
    }

    @Test
    fun `ローカルネットワーク権限の項目をクリックすると権限要求のコールバックを呼び選択はしない`() {
        var requested = 0
        var selected = false
        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.AccessLocalNetworkPermission)),
                onItemSelected = { selected = true },
                onClearSelectedItem = {},
                onRequestAccessLocalNetworkPermission = { requested++ },
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
            )
        }

        rule.onNodeWithText("ローカルネットワークへのアクセス許可").performClick()

        assertEquals(1, requested)
        assertFalse(selected)
    }

    @Test
    fun `マイク権限の項目をクリックすると権限要求のコールバックを呼び選択はしない`() {
        var requested = 0
        var selected = false
        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.RecordAudioPermission)),
                onItemSelected = { selected = true },
                onClearSelectedItem = {},
                onRequestRecordAudioPermission = { requested++ },
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
            )
        }

        rule.onNodeWithText("マイクの権限").performClick()

        assertEquals(1, requested)
        assertFalse(selected)
    }

    @Test
    fun `読み上げ音声をクリックすると選択し詳細へ遷移する`() {
        var selectedItem by mutableStateOf<OtherListItemType?>(null)
        var backEnabled = false

        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.Voice), selectedItem = selectedItem),
                onItemSelected = { selectedItem = it },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled, _, _ -> backEnabled = enabled },
                detailContent = { item, _, _, _, _, _ -> Text("Detail: ${item.id}") },
            )
        }

        rule.onNodeWithText("読み上げ音声").assertExists().performClick()
        rule.waitForIdle()

        assertEquals(OtherListItemType.Voice, selectedItem)
        assertTrue(backEnabled)
        rule.onNodeWithText("Detail: voice").assertExists()
    }

    @Test
    fun `音声の用途をクリックすると選択し詳細へ遷移する`() {
        var selectedItem by mutableStateOf<OtherListItemType?>(null)
        var backEnabled = false
        rule.setContent {
            OtherListContent(
                uiState =
                    OtherListUiState(
                        items = listOf(OtherListItemType.AndroidAudioUsage),
                        selectedItem = selectedItem,
                    ),
                onItemSelected = { selectedItem = it },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled, _, _ -> backEnabled = enabled },
                detailContent = { item, _, _, _, _, _ -> Text("Detail: ${item.id}") },
            )
        }

        rule.onNodeWithText("音声の用途").assertExists().performClick()
        rule.waitForIdle()

        assertEquals(OtherListItemType.AndroidAudioUsage, selectedItem)
        assertTrue(backEnabled)
        rule.onNodeWithText("Detail: android_audio_usage").assertExists()
    }

    @Test
    fun `詳細ペインに遷移後にbackHandlerのコールバックを呼ぶと一覧に戻る`() {
        var backEnabled = false
        var githubRepositoryOpened = false
        var releasePageOpened = false
        var readoutStartSoundDialogOpened = false
        var themeDialogOpened = false
        var overlayTextSizeDialogOpened = false
        var keepScreenOn = true
        var dynamicColorEnabled = false
        var capturedOnBack: (() -> Unit)? = null
        var selectedItem by mutableStateOf<OtherListItemType?>(null)

        rule.setContent {
            OtherListContent(
                uiState =
                    OtherListUiState(
                        selectedItem = selectedItem,
                        keepScreenOn = keepScreenOn,
                        dynamicColorEnabled = dynamicColorEnabled,
                        items = OtherListUiState().items + OtherListItemType.DynamicColor,
                        appVersionLabel = "Windows版KoDriverバージョン",
                        appVersion = "1.2.3",
                    ),
                onItemSelected = { selectedItem = it },
                onOpenGitHubRepository = { githubRepositoryOpened = true },
                onOpenReleasePage = { releasePageOpened = true },
                onOpenReadoutStartSoundDialog = { readoutStartSoundDialogOpened = true },
                onOpenThemeDialog = { themeDialogOpened = true },
                onOpenOverlayTextSizeDialog = { overlayTextSizeDialogOpened = true },
                onKeepScreenOnChange = { keepScreenOn = it },
                onDynamicColorEnabledChange = { dynamicColorEnabled = it },
                onAppVersionTapped = { selectedItem = OtherListItemType.DebugState },
                onClearSelectedItem = { selectedItem = null },
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
                backHandler = { enabled: Boolean, _, onBack: () -> Unit ->
                    backEnabled = enabled
                    capturedOnBack = onBack
                },
                detailContent = {
                    item: OtherListItemType,
                    _: Boolean,
                    _: () -> Unit,
                    _: Long?,
                    _: Long,
                    _: (Long) -> Unit,
                    ->
                    Text("Detail: ${item.id}")
                },
            )
        }

        assertFalse(backEnabled)

        // 一覧は項目数が表示領域を超えるため、クリック前に必ず対象までスクロールする。
        fun clickListItem(itemText: String) {
            rule.onNode(hasScrollAction()).performScrollToNode(hasText(itemText))
            rule.onNode(hasText(itemText)).performClick()
            rule.waitForIdle()
        }

        fun navigateToDetailAndBack(
            itemText: String,
            expectedDetailText: String,
        ) {
            clickListItem(itemText)

            rule.onNodeWithText(expectedDetailText).assertExists()
            assertTrue(backEnabled)

            rule.runOnIdle { capturedOnBack?.invoke() }
            rule.waitUntil { !backEnabled }
        }

        // ConsoleIp（Desktop では ServerIp・KeepScreenOn が除外されるため最初のアイテム）
        navigateToDetailAndBack("ゲーム機・SimHubへ接続するIPアドレス", "Detail: console_ip")

        // Volume
        navigateToDetailAndBack("音量", "Detail: volume")

        // OverlayBackgroundOpacity
        navigateToDetailAndBack("背景の透明度", "Detail: overlay_background_opacity")

        // MicrophoneCutQuietSound
        navigateToDetailAndBack("小さい音をカット", "Detail: microphone_cut_quiet_sound")

        // ReadoutStartSound（ダイアログを開く）
        clickListItem("読み上げ開始音")

        assertTrue(readoutStartSoundDialogOpened)
        assertFalse(backEnabled)

        // DynamicColor（Switchで直接切り替える）
        clickListItem("ダイナミックカラー")

        assertTrue(dynamicColorEnabled)
        assertFalse(backEnabled)

        // Theme（ダイアログを開く）
        clickListItem("テーマ")

        assertTrue(themeDialogOpened)
        assertFalse(backEnabled)

        // OverlayTextSize（ダイアログを開く）
        clickListItem("文字サイズ")

        assertTrue(overlayTextSizeDialogOpened)
        assertFalse(backEnabled)

        // GitHubRepository
        clickListItem("GitHubリポジトリ")

        assertTrue(githubRepositoryOpened)
        assertFalse(backEnabled)

        // ReleasePage
        clickListItem("リリースページ")

        assertTrue(releasePageOpened)
        assertFalse(backEnabled)

        // Help（詳細あり）
        navigateToDetailAndBack("設定方法・ヘルプ", "Detail: help")

        // Support（詳細あり）
        navigateToDetailAndBack("開発を支援", "Detail: support")

        // License（詳細あり）
        clickListItem("ライセンス")

        assertTrue(backEnabled)

        rule.runOnIdle { capturedOnBack?.invoke() }
        rule.waitUntil { !backEnabled }

        assertFalse(backEnabled)

        // アプリバージョンを5回連続タップ（onAppVersionTapped経由でDebugStateの詳細ペインへ遷移）
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Windows版KoDriverバージョン"))
        repeat(5) {
            rule.onNode(hasText("Windows版KoDriverバージョン")).performClick()
            rule.waitForIdle()
        }

        rule.onNodeWithText("Detail: debug_state").assertExists()
        assertTrue(backEnabled)

        rule.runOnIdle { capturedOnBack?.invoke() }
        rule.waitUntil { !backEnabled }

        assertFalse(backEnabled)
    }

    @Test
    fun `詳細表示中に姿勢が変わっても選択を解除せずテーブルトップ姿勢では詳細だけを表示する`() {
        val nonFlatVerticalHinge =
            Posture(
                hingeList =
                    listOf(
                        HingeInfo(
                            bounds = Rect(left = 400f, top = 0f, right = 420f, bottom = 640f),
                            isFlat = false,
                            isVertical = true,
                            isSeparating = true,
                            isOccluding = false,
                        ),
                    ),
            )
        val windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f)
        val directive = calculatePaneScaffoldDirective(WindowAdaptiveInfo(windowSizeClass, Posture()))
        var windowPosture by mutableStateOf(Posture())
        var clearCount = 0
        rule.setContent {
            KoDriverTheme {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = OtherListItemType.Volume),
                            onItemSelected = {},
                            onClearSelectedItem = { clearCount++ },
                            scaffoldDirective = directive,
                            windowSizeClass = windowSizeClass,
                            windowPosture = windowPosture,
                            detailContent = {
                                _,
                                _,
                                _,
                                _,
                                _,
                                _,
                                ->
                                Box(modifier = Modifier.fillMaxSize().testTag("detail"))
                            },
                        )
                    }
                }
            }
        }
        val detailLeft = {
            rule
                .onNodeWithTag("detail")
                .fetchSemanticsNode()
                .boundsInRoot.left
        }

        rule.runOnIdle { windowPosture = Posture(isTabletop = true) }
        rule.waitForIdle()
        assertTrue(detailLeft() < 100f, "テーブルトップ姿勢の詳細ペインの左端: ${detailLeft()}")

        rule.runOnIdle { windowPosture = nonFlatVerticalHinge }
        rule.waitForIdle()
        assertTrue(detailLeft() > 300f, "平らでない縦ヒンジの詳細ペインの左端: ${detailLeft()}")
        assertEquals(0, clearCount)
    }

    @Test
    fun `音声合成アプリをインストール項目をクリックするとPlayストア誘導コールバックを呼ぶ`() {
        var ttsEnginePlayStoreOpened = false

        rule.setContent {
            OtherListContent(
                uiState = OtherListUiState(items = listOf(OtherListItemType.TtsEngineMissing)),
                onItemSelected = {},
                onOpenTtsEngineInPlayStore = { ttsEnginePlayStoreOpened = true },
                onClearSelectedItem = {},
                scaffoldDirective = singlePaneDirective,
                windowSizeClass = compactWindowSizeClass,
            )
        }

        rule.onNode(hasText("音声合成アプリをインストール")).performClick()

        assertTrue(ttsEnginePlayStoreOpened)
    }

    @Test
    fun `縦ヒンジがある場合は一覧と詳細をヒンジの左右に分けて配置する`() {
        val hingedDirective =
            calculatePaneScaffoldDirective(
                WindowAdaptiveInfo(
                    WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                    Posture(
                        hingeList =
                            listOf(
                                HingeInfo(
                                    bounds = Rect(left = 500f, top = 0f, right = 520f, bottom = 640f),
                                    isFlat = true,
                                    isVertical = true,
                                    isSeparating = true,
                                    isOccluding = false,
                                ),
                            ),
                    ),
                ),
            )
        rule.setContent {
            KoDriverTheme {
                CompositionLocalProvider(LocalDensity provides Density(1f)) {
                    Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                        OtherListContent(
                            uiState = OtherListUiState(selectedItem = OtherListItemType.Volume),
                            onItemSelected = {},
                            onClearSelectedItem = {},
                            windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                            scaffoldDirective = hingedDirective,
                            windowPosture = Posture(),
                            detailContent = { _, _, _, _, _, _ ->
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .testTag("detail"),
                                )
                            },
                        )
                    }
                }
            }
        }

        // ヒンジ（x=500〜520）より右に詳細ペインが始まること。
        val detailLeft =
            rule
                .onNodeWithTag("detail")
                .fetchSemanticsNode()
                .boundsInRoot.left
        assertTrue(detailLeft >= 520f, "詳細ペインの左端: $detailLeft")
    }
}

private fun Boolean?.toResetStatus(): ResetStatus =
    when (this) {
        true -> ResetStatus.Succeeded
        false -> ResetStatus.Failed
        null -> ResetStatus.Idle
    }
