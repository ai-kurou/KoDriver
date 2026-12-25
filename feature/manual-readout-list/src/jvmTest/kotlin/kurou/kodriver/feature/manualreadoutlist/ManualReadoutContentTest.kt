package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.HingeInfo
import androidx.compose.material3.adaptive.Posture
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.computeWindowSizeClass
import kurou.kodriver.core.designsystem.KoDriverTheme
import kurou.kodriver.domain.model.ManualReadoutSet
import kurou.kodriver.domain.model.Simulator
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class ManualReadoutContentTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `large以上の幅では未選択時は一覧のみで選択時は一覧と詳細を表示する`() {
        val selected = mutableStateOf(false)
        val cases = listOf("large" to 1200, "extraLarge" to 1600)
        val caseWidth = mutableIntStateOf(cases.first().second)
        rule.setContent {
            KoDriverTheme {
                CompositionLocalProvider(LocalDensity provides Density(0.5f)) {
                    val minWidthDp = caseWidth.intValue
                    key(minWidthDp) {
                        val sizeClass = WindowSizeClass(minWidthDp = minWidthDp, minHeightDp = 0)
                        val directive = calculatePaneScaffoldDirective(WindowAdaptiveInfo(sizeClass, Posture()))
                        Box(modifier = Modifier.requiredSize(minWidthDp.dp, 640.dp)) {
                            ManualReadoutContentScaffold(
                                uiState =
                                    ManualReadoutListUiState(
                                        sets = listOf(ManualReadoutSet("target")),
                                        selectedSetId = if (selected.value) "target" else null,
                                    ),
                                simulator = Simulator.LmuWindows,
                                simulatorName = "LMU",
                                onAddSet = {},
                                onReadSet = {},
                                onSetClick = {},
                                onClearSelectedSet = {},
                                windowSizeClass = sizeClass,
                                scaffoldDirective = directive,
                                detailContent = { _, _, _ -> Text("詳細スロット") },
                            )
                        }
                    }
                }
            }
        }
        cases.forEach { (name, minWidthDp) ->
            rule.runOnIdle {
                selected.value = false
                caseWidth.intValue = minWidthDp
            }
            try {
                rule.onNodeWithText("LMU (Win)セット1").assertIsDisplayed()
                rule.onNodeWithText("詳細スロット").assertDoesNotExist()
                rule.runOnIdle { selected.value = true }
                rule.onNodeWithText("LMU (Win)セット1").assertIsDisplayed()
                rule.onNodeWithText("詳細スロット").assertIsDisplayed()
                rule.runOnIdle { selected.value = false }
                rule.onNodeWithText("LMU (Win)セット1").assertIsDisplayed()
                rule.onNodeWithText("詳細スロット").assertDoesNotExist()
            } catch (e: AssertionError) {
                throw AssertionError("$name: ${e.message}", e)
            }
        }
    }

    @Test
    fun `選択中のセットが削除されて選択も解除されたら詳細を残さない`() {
        val state =
            mutableStateOf(
                ManualReadoutListUiState(sets = listOf(ManualReadoutSet("target")), selectedSetId = "target"),
            )
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState = state.value,
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(360f, 640f),
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = {},
                        onClearSelectedSet = {},
                        detailContent = { id, _, _ -> Text("詳細 $id") },
                    )
                }
            }
        }
        rule.onNodeWithText("詳細 target").assertExists()
        rule.runOnIdle { state.value = ManualReadoutListUiState(sets = emptyList(), selectedSetId = null) }
        rule.onNodeWithText("詳細 target").assertDoesNotExist()
    }

    @Test
    fun `行の選択で詳細スロットへIDを渡し戻る操作で一覧へ戻す`() {
        val state = mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("target"))))
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState = state.value,
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(360f, 640f),
                        scaffoldDirective =
                            PaneScaffoldDirective(
                                maxHorizontalPartitions = 1,
                                horizontalPartitionSpacerSize = 0.dp,
                                maxVerticalPartitions = 1,
                                verticalPartitionSpacerSize = 0.dp,
                                defaultPanePreferredWidth = 360.dp,
                                excludedBounds = emptyList(),
                            ),
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = { state.value = state.value.copy(selectedSetId = it) },
                        onClearSelectedSet = { state.value = state.value.copy(selectedSetId = null) },
                        detailContent = { id, canNavigateBack, onBack ->
                            if (canNavigateBack) {
                                TextButton(onClick = onBack) { Text("詳細 $id") }
                            }
                        },
                    )
                }
            }
        }
        rule.onNodeWithText("詳細 target").assertDoesNotExist()
        rule.onNodeWithText("LMU (Win)セット1").performClick()
        rule.onNodeWithText("詳細 target").performClick()
        rule.onNodeWithText("詳細 target").assertDoesNotExist()
        rule.onNodeWithText("LMU (Win)セット1").assertExists()
    }

    @Test
    fun `選択中セットの削除を通知して一覧状態が更新されると詳細を閉じる`() {
        val state =
            mutableStateOf(
                ManualReadoutListUiState(sets = listOf(ManualReadoutSet("target")), selectedSetId = "target"),
            )
        val deleted = mutableListOf<String>()
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState = state.value,
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = {},
                        onClearSelectedSet = {},
                        onDeleteSet = {
                            deleted.add(it)
                            state.value = ManualReadoutListUiState()
                        },
                        detailContent = { id, _, _ -> Text("詳細 $id") },
                    )
                }
            }
        }
        rule.onNodeWithText("詳細 target").assertExists()
        rule.onNodeWithText("LMU (Win)セット1").performTouchInput { longClick() }
        rule.onNodeWithText("削除").performClick()
        rule.onNodeWithText("削除").performClick()
        rule.onNodeWithText("詳細 target").assertDoesNotExist()
        rule.onNodeWithText("LMUの手動読み上げセットはまだありません").assertExists()
        rule.runOnIdle { assertEquals(listOf("target"), deleted) }
    }

    @Test
    fun `2ペイン表示では開いている行の再タップで詳細を閉じ編集では閉じない`() {
        val state = mutableStateOf(ManualReadoutListUiState(sets = listOf(ManualReadoutSet("target"))))
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(840.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState = state.value,
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = { state.value = state.value.copy(selectedSetId = it) },
                        onClearSelectedSet = { state.value = state.value.copy(selectedSetId = null) },
                        detailContent = { id, _, _ -> Text("詳細 $id") },
                    )
                }
            }
        }
        rule.onNodeWithText("LMU (Win)セット1").performClick()
        rule.onNodeWithText("詳細 target").assertExists()
        rule.onNodeWithText("LMU (Win)セット1").performTouchInput { longClick() }
        rule.onNodeWithText("編集").performClick()
        rule.onNodeWithText("詳細 target").assertExists()
        rule.onNodeWithText("LMU (Win)セット1").performClick()
        rule.onNodeWithText("詳細 target").assertDoesNotExist()
        rule.onNodeWithText("LMU (Win)セット1").performClick()
        rule.onNodeWithText("詳細 target").assertExists()
    }

    @Test
    fun `再タップは選択中なら選択解除だけを未選択ならスクロールだけを要求する`() {
        var clearCount = 0
        var scrollCount = 0
        handleManualReadoutTabReselected("target", { clearCount++ }, { scrollCount++ })
        assertEquals(1, clearCount)
        assertEquals(0, scrollCount)
        handleManualReadoutTabReselected(null, { clearCount++ }, { scrollCount++ })
        assertEquals(1, clearCount)
        assertEquals(1, scrollCount)
    }

    @Test
    fun `スクロール要求が増えると一覧を先頭へ戻し同じ要求では位置を維持する`() {
        val request = mutableIntStateOf(0)
        val listState = LazyListState()
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState = ManualReadoutListUiState(sets = List(40) { ManualReadoutSet("set-$it") }),
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = {},
                        onClearSelectedSet = {},
                        scrollToTopRequest = request.intValue,
                        listState = listState,
                        detailContent = { _, _, _ -> },
                    )
                }
            }
        }
        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(25)
        rule.runOnIdle {
            assertEquals(25, listState.firstVisibleItemIndex)
            request.intValue++
        }
        rule.waitForIdle()
        rule.runOnIdle {
            assertEquals(0, listState.firstVisibleItemIndex)
            assertEquals(0, listState.firstVisibleItemScrollOffset)
        }
        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(25)
        rule.runOnIdle { assertEquals(25, listState.firstVisibleItemIndex) }
        rule.runOnIdle { request.intValue++ }
        rule.waitForIdle()
        rule.runOnIdle { assertEquals(0, listState.firstVisibleItemIndex) }
    }

    @Test
    fun `再生ボタン表示ではスクロール要求でグリッドを先頭へ戻す`() {
        val request = mutableIntStateOf(0)
        val gridState = LazyGridState()
        rule.setContent {
            KoDriverTheme {
                Box(modifier = Modifier.requiredSize(360.dp, 640.dp)) {
                    ManualReadoutContentScaffold(
                        uiState =
                            ManualReadoutListUiState(
                                playButtonLayoutEnabled = true,
                                sets = List(40) { ManualReadoutSet("set-$it") },
                            ),
                        simulator = Simulator.LmuWindows,
                        simulatorName = "LMU",
                        onAddSet = {},
                        onReadSet = {},
                        onSetClick = {},
                        onClearSelectedSet = {},
                        scrollToTopRequest = request.intValue,
                        gridState = gridState,
                        detailContent = { _, _, _ -> },
                    )
                }
            }
        }
        rule.onNode(hasScrollToIndexAction()).performScrollToIndex(25)
        rule.runOnIdle {
            assertEquals(true, gridState.firstVisibleItemIndex > 0)
            request.intValue++
        }
        rule.waitForIdle()
        rule.runOnIdle {
            assertEquals(0, gridState.firstVisibleItemIndex)
            assertEquals(0, gridState.firstVisibleItemScrollOffset)
        }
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
                        ManualReadoutContentScaffold(
                            uiState =
                                ManualReadoutListUiState(
                                    sets = listOf(ManualReadoutSet("target")),
                                    selectedSetId = "target",
                                ),
                            simulator = Simulator.LmuWindows,
                            simulatorName = "LMU",
                            onAddSet = {},
                            onReadSet = {},
                            onSetClick = {},
                            onClearSelectedSet = {},
                            windowSizeClass = WindowSizeClass.BREAKPOINTS_V1.computeWindowSizeClass(840f, 640f),
                            scaffoldDirective = hingedDirective,
                            windowPosture = Posture(),
                            detailContent = { _, _, _ ->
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
                        ManualReadoutContentScaffold(
                            uiState =
                                ManualReadoutListUiState(
                                    sets = listOf(ManualReadoutSet("target")),
                                    selectedSetId = "target",
                                ),
                            simulator = Simulator.LmuWindows,
                            simulatorName = "LMU",
                            onAddSet = {},
                            onReadSet = {},
                            onSetClick = {},
                            onClearSelectedSet = { clearCount++ },
                            scaffoldDirective = directive,
                            windowSizeClass = windowSizeClass,
                            windowPosture = windowPosture,
                            detailContent = { _, _, _ -> Box(modifier = Modifier.fillMaxSize().testTag("detail")) },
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
}
